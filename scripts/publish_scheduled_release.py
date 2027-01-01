#!/usr/bin/env python3
"""Publish the scheduled GhatakOSS 6.5.1-ghatak.5 release (Toolbox — Phase 1).

This release was already published on 1 Jan 2027 at 20:54 IST via workflow_dispatch
(dry_run=false, run 53157943482, on commit e2e922f), ahead of the 15 Jan 2027 12:00 IST
scheduled target. It created the GitHub release, uploaded the signed APK, updated both
OTA manifests byte-identically (versionCode 6515) and updated README / CHANGELOG /
history / contributions. Because the manifests now report 6515, the scheduled retry ticks
on 15 Jan 2027 exit early as already-published no-ops.

The script remains the publisher for release-scheduled.yml (primary cron + retry ticks +
workflow_dispatch dry_run=false). All values come from environment variables and the built
APK. It is retry-safe and idempotent: if the OTA manifest on this commit already points at
this version (or newer), it exits without changing anything. If dispatched on a different
IST date than the scheduled target, the docs record the real publication date/time.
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
RELEASE_NOTES = "docs/release-notes-6.5.1-ghatak.5.md"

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
                  "[`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml)"
                  " — ahead of its scheduled target of 15 January 2027, 12:00 IST — "
                  "so the signed APK could be delivered immediately; the 15 Jan retry ticks stay armed and "
                  "skip as already-published no-ops")
    VIA_CHANGELOG = ("a `workflow_dispatch` run of `.github/workflows/release-scheduled.yml`, "
                     "ahead of the scheduled target of 15 January 2027, 12:00 IST "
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


def main():
    if not os.path.isfile(APK_PATH):
        sys.exit("APK not found: " + APK_PATH)
    sha256 = sha256_file(APK_PATH)
    size = os.path.getsize(APK_PATH)
    log(f"APK {APK_NAME}: {size} bytes, sha256 {sha256}")
    log(f"Publish context: date={RELEASE_DATE} early={EARLY} history={HISTORY_FILE}")

    # Already published on this commit? Retry ticks become no-ops.
    current_manifest = json.loads(read("ghatak_manifest.json"))
    current_code = int(current_manifest.get("app", {}).get("versionCode", 0))
    if current_code >= VERSION_CODE:
        log(f"Manifest already at versionCode {current_code} (>= {VERSION_CODE}) — already published, nothing to do.")
        return

    download_url = f"https://github.com/{REPO}/releases/download/{TAG}/{APK_NAME}"
    notes = read(RELEASE_NOTES)

    # 1. Create (or fetch) the GitHub release
    release = None
    try:
        release = api("POST", f"/repos/{REPO}/releases", {
            "tag_name": TAG,
            "target_commitish": "main",
            "name": f"GhatakOSS {VERSION_NAME} — Toolbox Phase 1: web app testing tools",
            "body": notes,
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
    log(f"Uploaded asset id {asset.get('id')} state={asset.get('state')} size={asset.get('size')}")
    # Give GitHub a moment to finish processing the asset so the download URL is live
    for _ in range(20):
        a = api("GET", f"/repos/{REPO}/releases/assets/{asset['id']}")
        if a and a.get("state") == "uploaded":
            break
        time.sleep(3)

    # 3. Update both OTA manifests byte-identically
    manifest = current_manifest
    changelog = (
        f"GhatakOSS {VERSION_NAME} — Toolbox Phase 1: web app testing tools "
        f"(based on StrykerOSS 6.5.1 by zalexdev).\n\n"
        "- New Toolbox hub with Kali web tools installed on demand inside the chroot\n"
        "- SQL Injection (sqlmap) with batch mode, live log and confirmed injection findings\n"
        "- Content Discovery (ffuf) with Wordlists picker, extensions and status parsing\n"
        "- Web Server Scan (Nikto), Tech Fingerprint (WhatWeb), WordPress Scan (WPScan)\n"
        "- Inline help, live output, parsed findings and one-tap report export\n"
        "- Release workflow with retry ticks (published 1 Jan 2027 20:54 IST ahead of the 15 Jan target)\n\n"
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
        "id": 7,
        "title": f"GhatakOSS {VERSION_NAME} — Toolbox Phase 1: sqlmap, ffuf, Nikto, WhatWeb, WPScan",
        "description": (
            "The new Toolbox brings Kali web app testing tools to GhatakOSS: SQL Injection (sqlmap), "
            "Content Discovery (ffuf), Web Server Scan (Nikto), Tech Fingerprint (WhatWeb) and "
            "WordPress Scan (WPScan). Install on demand inside the chroot, run with inline help, "
            "watch live output, collect parsed findings and export the report. No root or USB adapter "
            "needed. Based on StrykerOSS 6.5.1 by zalexdev. arm64-v8a."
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
    manifest["news"] = [news] + [n for n in manifest.get("news", []) if n.get("id") != 7]
    manifest_text = json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    write("ghatak_manifest.json", manifest_text)
    write("stryker_manifest.json", manifest_text)
    log("Manifests updated at versionCode", VERSION_CODE)

    # 4. README: latest version, badges, release block
    readme = read("README.md")
    readme = readme.replace("release-v6.5.1--ghatak.4-22c55e", "release-v6.5.1--ghatak.5-22c55e")
    readme = readme.replace("next%20release-15%20Jan%202027%2012%3A00%20IST-f59e0b",
                            "latest%20release-15%20Jan%202027%2012%3A00%20IST-22c55e")
    readme = readme.replace("next release 15 Jan 2027 12:00 IST",
                            "latest release 15 Jan 2027 12:00 IST")
    readme = readme.replace("- **Version**: 6.5.1-ghatak.4 (`versionCode 6514`)",
                            "- **Version**: 6.5.1-ghatak.5 (`versionCode 6515`)")
    readme = re.sub(
        r"^- \*\*Next release\*\*:[^\n]*$",
        ("- **Latest release**: 6.5.1-ghatak.5 (`versionCode 6515`) — Toolbox Phase 1, released "
         f"**{WHEN_DOC}** via {VIA_README}; OTA manifests now point at this release"),
        readme, count=1, flags=re.M)
    released_note = (
        "<!-- SCHEDULED_RELEASE_65_START -->\n"
        "> **Released:** `v6.5.1-ghatak.5` (**Toolbox — Phase 1: web app testing**) was built, signed and "
        f"published on **{WHEN_DOC}** via {VIA_README}. "
        "OTA manifests now point at this release. SHA-256: `" + sha256 + "`.\n"
        "<!-- SCHEDULED_RELEASE_65_END -->"
    )
    readme, n = re.subn(r"<!-- SCHEDULED_RELEASE_65_START -->.*?<!-- SCHEDULED_RELEASE_65_END -->",
                        released_note, readme, flags=re.S)
    if n == 0:
        log("WARNING: scheduled release 65 markers not found in README.md")
    write("README.md", readme)

    # 5. CHANGELOG heading
    changelog_md = read("CHANGELOG.md")
    changelog_md = re.sub(r"^## \[6\.5\.1-ghatak\.5\][^\n]*$",
                          f"## [6.5.1-ghatak.5] — {RELEASE_DATE}", changelog_md, count=1, flags=re.M)
    changelog_md = re.sub(
        r"^> Version bumped in `app/build\.gradle` \(`versionCode 6515`\).*$",
        ("> Version bumped in `app/build.gradle` (`versionCode 6515`), built, signed and published on "
         f"**{WHEN_DOC}** via {VIA_CHANGELOG}. OTA manifests now point at `6.5.1-ghatak.5`."),
        changelog_md, count=1, flags=re.M)
    for drop_pat in (
            r"^> and published automatically on \*\*15 January 2027, 12:00 IST\*\*.*$",
            r"^> `6\.5\.1-ghatak\.4` until the workflow publishes this version\..*$",
            r"^> `\.github/workflows/release-scheduled\.yml` \(primary cron[^\n]*\n",
            r"^> `\*/30 \* 15 1 \*`[^\n]*\n",
            r"^> The live release and OTA manifests stay on `6\.5\.1-ghatak\.4`[^\n]*\n"):
        changelog_md = re.sub(drop_pat, "", changelog_md, count=1, flags=re.M)
    changelog_md = re.sub(r"\n{3,}", "\n\n", changelog_md)
    write("CHANGELOG.md", changelog_md)

    # 6. History daily log
    if EARLY:
        heading = f"# {RELEASE_DATE} — `{VERSION_NAME}` release (Toolbox — Phase 1)"
        time_line = f"- **Time (IST):** {ACTUAL_HUMAN} (`workflow_dispatch` of `.github/workflows/release-scheduled.yml`)"
        via_line = ("Published by a `workflow_dispatch` run of `.github/workflows/release-scheduled.yml` ahead of "
                    "the scheduled target (15 Jan 2027, 12:00 IST); the retry ticks stay armed and no-op once "
                    "published. Both OTA manifests (`ghatak_manifest.json`, `stryker_manifest.json`) updated "
                    "byte-identically.")
    else:
        heading = f"# {RELEASE_DATE} — `{VERSION_NAME}` scheduled release (Toolbox — Phase 1)"
        time_line = "- **Time (IST):** 12:00 (scheduled workflow `30 6 15 1 *` UTC + retry ticks)"
        via_line = ("Published by `.github/workflows/release-scheduled.yml` (primary cron + retry ticks); both OTA "
                    "manifests (`ghatak_manifest.json`, `stryker_manifest.json`) updated byte-identically.")
    history = (
        f"{heading}\n\n"
        f"{time_line}\n"
        f"- **Type:** Release\n"
        f"- **Commit:** `{os.environ.get('GITHUB_SHA', 'scheduled')}` (commit built by the scheduled release workflow)\n\n"
        f"## What shipped\n\n"
        f"- **Toolbox hub** with Phase 1 Kali web app testing tools: SQL Injection (sqlmap), "
        f"Content Discovery (ffuf), Web Server Scan (Nikto), Tech Fingerprint (WhatWeb), "
        f"WordPress Scan (WPScan).\n"
        f"- On-demand tool installation inside the Debian chroot / rootless VM (apt, GitHub arm64 "
        f"release, RubyGems), live output, parsed findings, inline help and report export.\n"
        f"- Scheduled release workflow uses retry ticks so a dropped GitHub cron trigger is "
        f"picked up automatically.\n\n"
        f"## Release facts\n\n"
        f"| | |\n| --- | --- |\n"
        f"| Tag | `{TAG}` |\n| Version | `{VERSION_NAME}` (`versionCode {VERSION_CODE}`) |\n"
        f"| APK | `{APK_NAME}` |\n| Size | {size} bytes |\n| SHA-256 | `{sha256}` |\n"
        f"| Release URL | https://github.com/{REPO}/releases/tag/{TAG} |\n\n"
        f"{via_line}\n"
    )
    if EARLY and os.path.exists(os.path.join(ROOT, HISTORY_FILE)):
        existing = read(HISTORY_FILE).rstrip()
        write(HISTORY_FILE, existing + "\n\n---\n\n## Release — " + heading.lstrip("# ").strip() + "\n\n"
              + history[history.index("\n") + 1:])
    else:
        write(HISTORY_FILE, history)

    hist_readme = read("history/README.md") if os.path.exists(os.path.join(ROOT, "history/README.md")) else ""
    if not EARLY and HISTORY_BASENAME not in hist_readme:
        new_row = (f"| **{ACTUAL_SHORT}** | [`{HISTORY_BASENAME}`]({HISTORY_BASENAME}) | "
                   "**`v6.5.1-ghatak.5`** — Toolbox Phase 1 (sqlmap, ffuf, Nikto, WhatWeb, WPScan), "
                   "on-demand installs, findings export, retry-safe scheduled release |")
        marker = "| **1 Jan 2027** |"
        if marker in hist_readme:
            hist_readme = hist_readme.replace(marker, new_row + "\n" + marker, 1)
    elif EARLY and "v6.5.1-ghatak.5`** released" not in hist_readme:
        hist_readme = re.sub(
            r"^(\| \*\*1 Jan 2027\*\* \| \[`2027-01-01\.md`\]\(2027-01-01\.md\) \| [^\n]*?)(\s*\|\s*)$",
            lambda m: m.group(1) + f"; later: **`v6.5.1-ghatak.5`** released {ACTUAL_TIME} IST via `workflow_dispatch`"
            + m.group(2), hist_readme, count=1, flags=re.M)
    hist_readme = hist_readme.replace("latest-v6.5.1--ghatak.4-22c55e", "latest-v6.5.1--ghatak.5-22c55e")
    hist_readme = hist_readme.replace("Next release 1 Jan 2027 12:00 IST", "Latest release 15 Jan 2027 12:00 IST")
    hist_readme = hist_readme.replace("next--1%20Jan%202027%2012%3A00%20IST-f59e0b",
                                      "latest--15%20Jan%202027%2012%3A00%20IST-22c55e")
    hist_readme = hist_readme.replace("Next release 15 Jan 2027 12:00 IST", "Latest release 15 Jan 2027 12:00 IST")
    hist_readme = hist_readme.replace("next--15%20Jan%202027%2012%3A00%20IST-f59e0b",
                                      "latest--15%20Jan%202027%2012%3A00%20IST-22c55e")
    latest_cell = (f"**`v6.5.1-ghatak.5`** — {ACTUAL_HUMAN} (Toolbox Phase 1, via `workflow_dispatch`)"
                   if EARLY else "**`v6.5.1-ghatak.5`** — 15 Jan 2027, 12:00 IST (Toolbox Phase 1, automated)")
    hist_readme = re.sub(
        r"(\|[^\n]*Latest release \| )\*\*`v6\.5\.1-ghatak\.4`\*\*[^\n]*\|",
        lambda _m: _m.group(1) + latest_cell + " |",
        hist_readme, count=1)
    hist_readme = re.sub(r"(\|[^\n]*Latest feature \| )[^\n]*\|",
                         r"\1**Toolbox — Phase 1 (web app testing)** — sqlmap, ffuf, Nikto, WhatWeb, "
                         r"WPScan with on-demand install, live output, findings and report export "
                         r"(`v6.5.1-ghatak.5`) |", hist_readme, count=1)

    def _shipped(m):
        line = m.group(0)
        if "v6.5.1-ghatak.5" in line:
            return line
        line = re.sub(r"\*\*(\d+)\*\*", lambda mm: "**" + str(int(mm.group(1)) + 1) + "**", line, count=1)
        return line.replace(" |\n", " → `v6.5.1-ghatak.5` |\n")

    hist_readme = re.sub(r"\|[^\n]*Releases shipped[^\n]*\n", _shipped, hist_readme, count=1)
    timeline = hist_readme.split("Release timeline")[-1]
    if "v6.5.1-ghatak.5" not in timeline:
        row_time = f"{ACTUAL_SHORT} · {ACTUAL_TIME}" if EARLY else f"{ACTUAL_SHORT} · 12:00"
        published_row = (
            f"| **{row_time}** | **`v6.5.1-ghatak.5`** | **Toolbox — Phase 1**: sqlmap, ffuf, Nikto, "
            "WhatWeb, WPScan with on-demand install, parsed findings and report export — published by the "
            f"{VIA_SHORT} | [release](https://github.com/{REPO}/releases/tag/{TAG}) "
            f"· [`{HISTORY_BASENAME}`]({HISTORY_BASENAME}) |\n"
        )
        m3 = re.search(r"\| \*\*1 Jan 2027 · [^\n]*\n", hist_readme)
        if m3:
            hist_readme = hist_readme[:m3.start()] + published_row + hist_readme[m3.start():]
    write("history/README.md", hist_readme)

    # 7. Contributions log
    contrib_path = os.path.join(ROOT, "docs/CONTRIBUTIONS.md")
    contrib = read("docs/CONTRIBUTIONS.md") if os.path.exists(contrib_path) else "# Contributions\n"
    marker = f"## {RELEASE_DATE} — v6.5.1-ghatak.5 (release)"
    if marker not in contrib:
        contrib = contrib.rstrip() + "\n\n" + marker + "\n\n"
        contrib += ("- Published signed APK `" + APK_NAME + "` (" + str(size) + " bytes, SHA-256 `" + sha256 + "`).\n")
        contrib += ("- OTA manifests `ghatak_manifest.json` and `stryker_manifest.json` updated byte-identically "
                    "to `6.5.1-ghatak.5` (`versionCode 6515`); README, CHANGELOG, history and release notes updated.\n")
        contrib += ("- Release built, signed, uploaded and documented by `.github/workflows/release-scheduled.yml` "
                    f"and `scripts/publish_scheduled_release.py` ({VIA_SHORT}).\n")
        write("docs/CONTRIBUTIONS.md", contrib)

    log("Publish complete.")


if __name__ == "__main__":
    main()
