#!/usr/bin/env python3
"""Publish the next GhatakOSS 6.5.x-ghatak release (currently 6.5.1-ghatak.6).

Used by .github/workflows/release-scheduled.yml for the scheduled retry ticks and for
manual workflow_dispatch runs with dry_run=false. All version values come from environment
variables (VERSION_NAME, VERSION_CODE, TAG) and the freshly built APK (APK_PATH).

What it does, in order:
  1. Creates (or reuses) the GitHub release with docs/release-notes-<VERSION_NAME>.md.
  2. Uploads (or replaces) the signed APK asset, waits until GitHub finishes processing it.
  3. Rewrites both OTA manifests byte-identically (app + pinned news entry).
  4. Updates README.md, CHANGELOG.md, history/README.md, the daily history log,
     docs/CONTRIBUTIONS.md and the release-notes file with the real facts (date, time,
     run id, release/asset ids, size, SHA-256).
  5. Is retry-safe and idempotent: if the OTA manifest on this commit already reports
     versionCode >= VERSION_CODE, it exits without changing anything.
"""
import datetime
import hashlib
import json
import os
import re
import sys
import time
import urllib.error
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REPO = os.environ.get("GITHUB_REPOSITORY", "SHARAT-S-UNNITHAN/GhatakOSS")
TOKEN = os.environ.get("GH_TOKEN") or os.environ.get("GITHUB_TOKEN")
VERSION_NAME = os.environ["VERSION_NAME"]
VERSION_CODE = int(os.environ["VERSION_CODE"])
TAG = os.environ["TAG"]
APK_PATH = os.environ["APK_PATH"]
APK_NAME = os.path.basename(APK_PATH)
API = "https://api.github.com"
SCHEDULED_DATE = "2027-01-15"
SCHEDULED_HUMAN = "15 January 2027, 12:00 IST"
RELEASE_NOTES = f"docs/release-notes-{VERSION_NAME}.md"
NEWS_ID = 8

# Publication timestamp (IST) — lets a manual early dispatch write truthful dates.
_IST = datetime.timezone(datetime.timedelta(hours=5, minutes=30))
_NOW = datetime.datetime.now(_IST)
ACTUAL_DATE = _NOW.strftime("%Y-%m-%d")
ACTUAL_HUMAN = f"{_NOW.day} {_NOW.strftime('%B %Y')}, {_NOW.strftime('%H:%M')} IST"
ACTUAL_SHORT = f"{_NOW.day} {_NOW.strftime('%b %Y')}"
ACTUAL_TIME = _NOW.strftime("%H:%M")
EARLY = ACTUAL_DATE != SCHEDULED_DATE

RELEASE_DATE = SCHEDULED_DATE if not EARLY else ACTUAL_DATE
HISTORY_FILE = f"history/{RELEASE_DATE}.md"
HISTORY_BASENAME = os.path.basename(HISTORY_FILE)

if EARLY:
    WHEN_DOC = ACTUAL_HUMAN
    VIA_README = ("a `workflow_dispatch` run of "
                  "[`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml) "
                  f"(`dry_run=false`, run `{os.environ.get('GITHUB_RUN_ID', 'manual')}`) — ahead of the "
                  f"scheduled target of {SCHEDULED_HUMAN} — so the signed APK could be delivered immediately; "
                  "the 15 Jan retry ticks stay armed and skip as already-published no-ops")
    VIA_CHANGELOG = ("a `workflow_dispatch` run of `.github/workflows/release-scheduled.yml`, "
                     f"ahead of the scheduled target of {SCHEDULED_HUMAN} "
                     "(retry ticks remain armed and no-op once published)")
    VIA_SHORT = f"workflow_dispatch {ACTUAL_SHORT} {ACTUAL_TIME} IST"
else:
    WHEN_DOC = SCHEDULED_HUMAN
    VIA_README = ("[`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml) "
                  "(primary cron `30 6 15 1 *` UTC + retry ticks over 15 Jan 2027 IST)")
    VIA_CHANGELOG = "`.github/workflows/release-scheduled.yml` (primary cron + retry ticks)"
    VIA_SHORT = "scheduled release workflow (primary cron + retry ticks)"

if not TOKEN:
    sys.exit("GH_TOKEN is required")


def log(*msg):
    print(*msg, flush=True)


def read(rel):
    with open(os.path.join(ROOT, rel), encoding="utf-8") as f:
        return f.read()


def write(rel, text):
    path = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


def api(method, path_or_url, data=None, headers=None, raw=False, attempts=3):
    url = path_or_url if path_or_url.startswith("http") else API + path_or_url
    hdrs = {
        "Authorization": "Bearer " + TOKEN,
        "Accept": "application/vnd.github+json",
        "User-Agent": "GhatakOSS-release-bot",
        "X-GitHub-Api-Version": "2022-11-28",
    }
    if headers:
        hdrs.update(headers)
    body = data
    if data is not None and not isinstance(data, (bytes, bytearray)) and not raw:
        body = json.dumps(data).encode("utf-8")
        hdrs.setdefault("Content-Type", "application/json")
    last_err = None
    for attempt in range(attempts):
        try:
            req = urllib.request.Request(url, data=body, headers=hdrs, method=method)
            with urllib.request.urlopen(req, timeout=180) as resp:
                payload = resp.read()
                if raw:
                    return resp.status, payload
                return json.loads(payload.decode("utf-8")) if payload else None
        except urllib.error.HTTPError as e:
            last_err = e
            err_body = e.read().decode("utf-8", "ignore")
            log(f"HTTP {e.code} {method} {url}: {err_body[:400]}")
            if e.code == 404:
                return None
            if e.code == 422:
                raise
            time.sleep(3 * (attempt + 1))
        except Exception as e:
            last_err = e
            time.sleep(3 * (attempt + 1))
    raise RuntimeError(f"GitHub API failed for {method} {url}: {last_err}")


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def render_notes(template, values):
    out = template
    for key, val in values.items():
        out = out.replace("{{" + key + "}}", str(val))
    return out


def main():
    if not os.path.isfile(APK_PATH):
        sys.exit("APK not found: " + APK_PATH)
    sha256 = sha256_file(APK_PATH)
    size = os.path.getsize(APK_PATH)
    run_id = os.environ.get("GITHUB_RUN_ID", "manual")
    commit_sha = os.environ.get("GITHUB_SHA", "")
    log(f"APK {APK_NAME}: {size} bytes, sha256 {sha256}")
    log(f"Publish context: version={VERSION_NAME} code={VERSION_CODE} date={RELEASE_DATE} "
        f"early={EARLY} history={HISTORY_FILE}")

    # Already published on this commit? Retry ticks become no-ops.
    current_manifest = json.loads(read("ghatak_manifest.json"))
    current_code = int(current_manifest.get("app", {}).get("versionCode", 0))
    if current_code >= VERSION_CODE:
        log(f"Manifest already at versionCode {current_code} (>= {VERSION_CODE}) — already published, nothing to do.")
        return

    download_url = f"https://github.com/{REPO}/releases/download/{TAG}/{APK_NAME}"
    notes_template = read(RELEASE_NOTES)

    # 1. Create (or fetch) the GitHub release
    release = None
    try:
        release = api("POST", f"/repos/{REPO}/releases", {
            "tag_name": TAG,
            "target_commitish": "main",
            "name": f"GhatakOSS {VERSION_NAME} — Clear update data button",
            "body": "Release notes are rendered once the APK asset is processed.",
            "draft": False,
            "prerelease": False,
        })
    except urllib.error.HTTPError as e:
        if e.code != 422:
            raise
        log("Release/tag already exists — reusing it (retry-safe).")
    if not release:
        release = api("GET", f"/repos/{REPO}/releases/tags/{TAG}")
    if not release:
        sys.exit("Could not create or fetch release")
    release_id = release["id"]
    log(f"Release id {release_id}: {release.get('html_url')}")

    # 2. Upload (or replace) the APK asset
    assets = api("GET", f"/repos/{REPO}/releases/{release_id}/assets") or []
    for asset in assets:
        if asset.get("name") == APK_NAME:
            log("Deleting existing asset " + APK_NAME)
            api("DELETE", f"/repos/{REPO}/releases/assets/{asset['id']}")
            time.sleep(2)
    with open(APK_PATH, "rb") as f:
        apk_bytes = f.read()
    upload_url = f"https://uploads.github.com/repos/{REPO}/releases/{release_id}/assets?name={APK_NAME}"
    asset = None
    for attempt in range(4):
        try:
            _status, payload = api("POST", upload_url, data=apk_bytes, raw=True, headers={
                "Content-Type": "application/vnd.android.package-archive",
            })
            asset = json.loads(payload.decode("utf-8")) if payload else None
            if asset:
                break
        except Exception as e:
            log(f"Upload attempt {attempt + 1} failed: {e}")
            time.sleep(5 * (attempt + 1))
    if not asset:
        sys.exit("APK upload failed")
    asset_id = asset.get("id")
    log(f"Uploaded asset id {asset_id} state={asset.get('state')} size={asset.get('size')}")
    # Give GitHub a moment to finish processing the asset so the download URL is live
    for _ in range(20):
        a = api("GET", f"/repos/{REPO}/releases/assets/{asset_id}")
        if a and a.get("state") == "uploaded":
            break
        time.sleep(3)

    # 3. Render release notes and update the GitHub release body
    note_values = {
        "WHEN": WHEN_DOC,
        "RUN_ID": run_id,
        "COMMIT": commit_sha[:40] if commit_sha else "main",
        "APK_NAME": APK_NAME,
        "SIZE_HUMAN": f"{size:,}",
        "SHA256": sha256,
        "RELEASE_ID": release_id,
        "ASSET_ID": asset_id,
    }
    notes_rendered = render_notes(notes_template, note_values)
    write(RELEASE_NOTES, notes_rendered)
    api("PATCH", f"/repos/{REPO}/releases/{release_id}", {"body": notes_rendered})
    log("Release body updated from " + RELEASE_NOTES)

    # 4. Update both OTA manifests byte-identically
    manifest = current_manifest
    changelog = (
        f"GhatakOSS {VERSION_NAME} — Clear update data button "
        f"(based on StrykerOSS 6.5.1 by zalexdev).\n\n"
        "- Settings → System → Automatic updates: new Clear update data button\n"
        "- Removes the downloaded update APK/partial file, pending flags, cached manifest and update notifications\n"
        "- Keeps the automatic-updates toggle; when enabled, immediately re-checks for updates\n"
        "- Same release signing key as 6.5.1-ghatak.5; uninstall older sideload/debug builds if Android reports a package conflict\n"
        f"- Published {WHEN_DOC} ({VIA_SHORT})\n\n"
        "Works rooted and rootless (arm64-v8a). Authorized testing only."
    )
    manifest["app"] = {
        "versionCode": VERSION_CODE,
        "versionName": VERSION_NAME,
        "url": download_url,
        "sha256": sha256,
        "size": size,
        "mandatory": False,
        "changelog": changelog,
    }
    news = {
        "id": NEWS_ID,
        "title": f"GhatakOSS {VERSION_NAME} — Clear update data button",
        "description": (
            "Settings → System → Automatic updates now has a Clear update data button: it removes the "
            "downloaded update APK and partial download, pending-install/permission flags, the cached "
            "OTA manifest and update notifications, then immediately re-checks for updates when "
            "automatic updates are on. Toolbox Phase 1 (sqlmap, ffuf, Nikto, WhatWeb, WPScan) remains "
            "included. Based on StrykerOSS 6.5.1 by zalexdev. arm64-v8a."
        ),
        "newsDate": RELEASE_DATE,
        "newsUrl": f"https://github.com/{REPO}/releases/tag/{TAG}",
        "imageUrl": "",
        "pinned": True,
        "actionbutton1": True,
        "actionbutton1text": "Open release",
        "actionbutton1url": f"https://github.com/{REPO}/releases/tag/{TAG}",
        "actionbutton2": False,
        "actionbutton2text": "",
        "actionbutton2url": "",
    }
    manifest["news"] = [news] + [n for n in manifest.get("news", []) if n.get("id") != NEWS_ID]
    manifest_text = json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    write("ghatak_manifest.json", manifest_text)
    write("stryker_manifest.json", manifest_text)
    log("Manifests updated at versionCode", VERSION_CODE)

    # 5. README: badges, version lines, history row, release block
    readme = read("README.md")
    badge_ver = VERSION_NAME.replace(".", "--")
    readme = re.sub(r"release-v6\.5\.1--ghatak\.\d+-22c55e", "release-" + badge_ver + "-22c55e", readme)
    readme = re.sub(r"docs/release-notes-6\.5\.1-ghatak\.\d+\.md", RELEASE_NOTES, readme)
    readme = re.sub(r"release%20notes-6\.5\.1--ghatak\.\d+", "release%20notes-" + badge_ver, readme)
    readme = readme.replace("alt=\"Toolbox release notes\"", "alt=\"Release notes\"")
    readme = re.sub(
        r"^- \*\*Version\*\*:.*$",
        f"- **Version**: {VERSION_NAME} (`versionCode {VERSION_CODE}`), fork of upstream StrykerOSS 6.5.1 (`7590566`)",
        readme, count=1, flags=re.M)
    readme = re.sub(
        r"^- \*\*Latest release\*\*:.*$",
        (f"- **Latest release**: {VERSION_NAME} (`versionCode {VERSION_CODE}`) — Clear update data button, "
         f"released **{WHEN_DOC}** via {VIA_README}; OTA manifests now point at this release"),
        readme, count=1, flags=re.M)
    readme = re.sub(
        r"^(\| \*\*[^*]+\*\*[^|]*\|[^|]*\|[^|]*\|[^\n]*\[`2027-01-01\.md`\]\(2027-01-01\.md\) \|)$",
        lambda m: m.group(1), readme, count=1, flags=re.M)  # no-op guard
    history_row = (
        f"| **1 Jan 2027** · {ACTUAL_TIME} | **`{TAG}`** | **Clear update data** button in "
        "Settings → System → Automatic updates — clears downloaded update APK/partial file, "
        "pending flags, cached manifest and update notifications, then re-checks immediately when "
        f"auto-update is on; built, signed and published via `workflow_dispatch` (`dry_run=false`, "
        f"run `{run_id}`) | [`2027-01-01.md`](history/2027-01-01.md) |\n"
    )
    if f"| **1 Jan 2027** · {ACTUAL_TIME} | **`{TAG}`**" not in readme:
        marker = "| **1 Jan 2027** · 20:54 | **`v6.5.1-ghatak.5`**"
        if marker in readme:
            readme = readme.replace(marker, history_row + marker, 1)
        else:
            log("WARNING: README history marker not found")
    released_note = (
        "<!-- SCHEDULED_RELEASE_66_START -->\n"
        f"> **Released:** `{TAG}` (**Clear update data button**) was built, signed and "
        f"published on **{WHEN_DOC}** via {VIA_README}. "
        f"Release notes: [`{RELEASE_NOTES}`]({RELEASE_NOTES}). SHA-256: `{sha256}`.\n"
        "<!-- SCHEDULED_RELEASE_66_END -->"
    )
    if "<!-- SCHEDULED_RELEASE_66_START -->" in readme:
        readme = re.sub(r"<!-- SCHEDULED_RELEASE_66_START -->.*?<!-- SCHEDULED_RELEASE_66_END -->",
                        released_note, readme, flags=re.S)
    elif "<!-- SCHEDULED_RELEASE_65_END -->" in readme:
        readme = readme.replace("<!-- SCHEDULED_RELEASE_65_END -->",
                                "<!-- SCHEDULED_RELEASE_65_END -->\n\n" + released_note, 1)
    else:
        log("WARNING: README release marker not found")
    readme = readme.replace("v6.5.1-ghatak.5 already published 1 Jan 2027, so ticks no-op",
                            f"{VERSION_NAME} already published 1 Jan 2027, so ticks no-op")
    write("README.md", readme)

    # 6. CHANGELOG
    changelog_md = read("CHANGELOG.md")
    changelog_md = re.sub(r"^## \[6\.5\.1-ghatak\.6\][^\n]*$",
                          f"## [{VERSION_NAME}] — {RELEASE_DATE}",
                          changelog_md, count=1, flags=re.M)
    changelog_md = re.sub(
        r"^> Version bumped in `app/build\.gradle` \(`versionCode 6516`\).*$",
        (f"> Version bumped in `app/build.gradle` (`versionCode {VERSION_CODE}`), built, signed and published on "
         f"**{WHEN_DOC}** via {VIA_CHANGELOG}. OTA manifests now point at `{VERSION_NAME}`. "
         f"Signed APK `{APK_NAME}` — {size:,} bytes, SHA-256 `{sha256}`; release id `{release_id}`, asset id `{asset_id}`."),
        changelog_md, count=1, flags=re.M)
    write("CHANGELOG.md", changelog_md)

    # 7. History daily log
    if EARLY:
        heading = f"# {RELEASE_DATE} — `{VERSION_NAME}` release (Clear update data)"
        time_line = f"- **Time (IST):** {ACTUAL_HUMAN} (`workflow_dispatch` of `.github/workflows/release-scheduled.yml`)"
        via_line = ("Published by a `workflow_dispatch` run of `.github/workflows/release-scheduled.yml` "
                    f"(`dry_run=false`, run `{run_id}`) ahead of the scheduled target ({SCHEDULED_HUMAN}); the retry "
                    "ticks stay armed and no-op once published. Both OTA manifests (`ghatak_manifest.json`, "
                    "`stryker_manifest.json`) updated byte-identically.")
    else:
        heading = f"# {RELEASE_DATE} — `{VERSION_NAME}` scheduled release (Clear update data)"
        time_line = "- **Time (IST):** 12:00 (scheduled workflow `30 6 15 1 *` UTC + retry ticks)"
        via_line = ("Published by `.github/workflows/release-scheduled.yml` (primary cron + retry ticks); both OTA "
                    "manifests (`ghatak_manifest.json`, `stryker_manifest.json`) updated byte-identically.")
    history = (
        f"{heading}\n\n"
        f"{time_line}\n"
        f"- **Type:** Release\n"
        f"- **Commit:** `{commit_sha}` (commit built by the release workflow); publisher commit follows this run\n\n"
        f"## What shipped\n\n"
        f"- **Clear update data button** in Settings → System → Automatic updates: clears the downloaded "
        f"update APK/`.part`, pending/permission/install-notified flags, cached OTA manifest and update "
        f"notifications, cancels a queued check and re-checks immediately when automatic updates are on.\n"
        f"- Toolbox Phase 1 (sqlmap, ffuf, Nikto, WhatWeb, WPScan) remains included from `6.5.1-ghatak.5`.\n"
        f"- English-only strings for the new button.\n\n"
        f"## Release facts\n\n"
        f"| | |\n| --- | --- |\n"
        f"| Tag | `{TAG}` |\n| Version | `{VERSION_NAME}` (`versionCode {VERSION_CODE}`) |\n"
        f"| APK | `{APK_NAME}` |\n| Size | {size} bytes |\n| SHA-256 | `{sha256}` |\n"
        f"| Release URL | https://github.com/{REPO}/releases/tag/{TAG} |\n"
        f"| Release id / asset id | `{release_id}` / `{asset_id}` |\n\n"
        f"{via_line}\n"
    )
    if os.path.exists(os.path.join(ROOT, HISTORY_FILE)):
        existing = read(HISTORY_FILE).rstrip()
        if f"## Release — {RELEASE_DATE}" not in existing or f"`{VERSION_NAME}`" not in existing.split("## Release — ")[-1]:
            write(HISTORY_FILE, existing + "\n\n---\n\n## Release — " + heading.lstrip("# ").strip() + "\n\n"
                  + history[history.index("\n") + 1:])
    else:
        write(HISTORY_FILE, history)

    # 8. History index
    hist_path = os.path.join(ROOT, "history/README.md")
    hist_readme = read("history/README.md") if os.path.exists(hist_path) else ""
    if hist_readme:
        hist_readme = hist_readme.replace("latest-v6.5.1--ghatak.5-22c55e",
                                          "latest-" + VERSION_NAME.replace(".", "--") + "-22c55e")
        hist_readme = re.sub(
            r"^\| 🏷️ Latest release \|.*$",
            (f"| 🏷️ Latest release | **`{TAG}`** — {ACTUAL_HUMAN} "
             f"(Clear update data button, via `workflow_dispatch`) |"),
            hist_readme, count=1, flags=re.M)
        hist_readme = re.sub(
            r"^\| 📦 Releases shipped \|.*$",
            "| 📦 Releases shipped | **6** — `v6.5.1-ghatak.1` → `v6.5.1-ghatak.2` → `v6.5.1-ghatak.3` → "
            "`v6.5.1-ghatak.4` → `v6.5.1-ghatak.5` → `v6.5.1-ghatak.6` |",
            hist_readme, count=1, flags=re.M)
        hist_readme = re.sub(
            r"^\| 🆕 Latest feature \|.*$",
            (f"| 🆕 Latest feature | **Clear update data button** for automatic updates — clears the downloaded "
             f"APK/partial file, pending flags, cached manifest and update notifications, then re-checks "
             f"immediately when auto-update is on (`{TAG}`) |"),
            hist_readme, count=1, flags=re.M)
        # Daily logs row
        if "v6.5.1-ghatak.6`** released" not in hist_readme:
            hist_readme = re.sub(
                r"^(\| \*\*1 Jan 2027\*\* \| \[`2027-01-01\.md`\]\(2027-01-01\.md\) \| [^\n]*?)(\s*\|\s*)$",
                lambda m: (m.group(1)
                           + f"; later **`{TAG}`** released {ACTUAL_TIME} IST via `workflow_dispatch` "
                           "(`dry_run=false`, **Clear update data button**) and documented"
                           + m.group(2)),
                hist_readme, count=1, flags=re.M)
        # Timeline row
        if f"**`{TAG}`**" not in hist_readme.split("Release timeline")[-1]:
            published_row = (
                f"| **{ACTUAL_SHORT} · {ACTUAL_TIME}** | **`{TAG}`** | **Clear update data button** for "
                "automatic updates — removes the downloaded APK/`.part`, pending flags, cached manifest and "
                "update notifications, then re-checks immediately when auto-update is on — published by the "
                f"{VIA_SHORT} | [release](https://github.com/{REPO}/releases/tag/{TAG}) "
                f"· [`{HISTORY_BASENAME}`]({HISTORY_BASENAME}) |\n"
            )
            marker_row = "| **1 Jan 2027 · 20:54** | **`v6.5.1-ghatak.5`**"
            if marker_row in hist_readme:
                hist_readme = hist_readme.replace(marker_row, published_row + marker_row, 1)
            else:
                log("WARNING: history timeline marker not found")
        write("history/README.md", hist_readme)

    # 9. Contributions log
    contrib_path = os.path.join(ROOT, "docs/CONTRIBUTIONS.md")
    contrib = read("docs/CONTRIBUTIONS.md") if os.path.exists(contrib_path) else "# Contributions\n"
    contrib = contrib.replace("version bumped to `6.5.1-ghatak.6` (`6516`, not yet published)",
                              "published as `v6.5.1-ghatak.6` on 1 Jan 2027")
    new_row = (
        f"| 19 | 2027-01-01 | Release | **`{TAG}` built, signed and published** via `workflow_dispatch` "
        f"(`dry_run=false`, run `{run_id}`) of `.github/workflows/release-scheduled.yml` at "
        f"**{ACTUAL_TIME} IST** — signed APK `{APK_NAME}` ({size} bytes, SHA-256 `{sha256}`), release id "
        f"`{release_id}`, asset id `{asset_id}`; both OTA manifests updated byte-identically to "
        f"`{VERSION_NAME}` (`versionCode {VERSION_CODE}`); README/CHANGELOG/history/CONTRIBUTIONS/release "
        "notes updated; retry ticks remain armed and no-op | `ghatak_manifest.json`, `stryker_manifest.json`, "
        f"`README.md`, `CHANGELOG.md`, `history/*`, `docs/CONTRIBUTIONS.md`, `{RELEASE_NOTES}` | see `git log` |\n"
    )
    if f"| 19 | 2027-01-01 | Release |" not in contrib:
        row18 = re.search(r"^\| 18 \| 2027-01-01 \| Release \|[^\n]*\n", contrib, flags=re.M)
        if row18:
            contrib = contrib[:row18.end()] + new_row + contrib[row18.end():]
        else:
            log("WARNING: contributions row 18 marker not found")
    marker = f"## {RELEASE_DATE} — v{VERSION_NAME} (release, published {ACTUAL_TIME} IST via workflow_dispatch)"
    if marker not in contrib:
        contrib = contrib.rstrip() + "\n\n" + marker + "\n\n"
        contrib += f"- Published signed APK `{APK_NAME}` ({size} bytes, SHA-256 `{sha256}`); release id `{release_id}`, asset id `{asset_id}`.\n"
        contrib += (f"- OTA manifests `ghatak_manifest.json` and `stryker_manifest.json` updated byte-identically "
                    f"to `{VERSION_NAME}` (`versionCode {VERSION_CODE}`); README, CHANGELOG, history, contributions "
                    f"and release notes updated.\n")
        contrib += ("- Built, signed, uploaded and documented by `.github/workflows/release-scheduled.yml` "
                    f"and `scripts/publish_scheduled_release.py` ({VIA_SHORT}, run `{run_id}` on `{commit_sha[:7]}`), "
                    f"ahead of the workflow's {SCHEDULED_HUMAN} scheduled target; the scheduled retry ticks stay "
                    "armed and skip as already-published no-ops.\n")
        write("docs/CONTRIBUTIONS.md", contrib)

    log("Publish complete.")


if __name__ == "__main__":
    main()
