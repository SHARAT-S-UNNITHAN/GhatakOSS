#!/usr/bin/env python3
"""Publish the scheduled GhatakOSS 6.5.1-ghatak.4 release.

Runs inside GitHub Actions (release-scheduled.yml) on 1 Jan 2027 ~12:00 IST.
Creates the GitHub release, uploads the signed APK, updates both OTA manifests
(byte-identical) and updates README / CHANGELOG / history / contributions.
All values come from environment variables and the built APK.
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
RELEASE_DATE = "2027-01-01"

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

    download_url = f"https://github.com/{REPO}/releases/download/{TAG}/{APK_NAME}"
    notes = read("docs/release-notes-6.5.1-ghatak.4.md")

    # 1. Create (or fetch) the GitHub release
    release = None
    try:
        release = api("POST", f"/repos/{REPO}/releases", {
            "tag_name": TAG,
            "target_commitish": "main",
            "name": f"GhatakOSS {VERSION_NAME} — Soft UI themes & 24 palettes",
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
    manifest = json.loads(read("ghatak_manifest.json"))
    changelog = (
        f"GhatakOSS {VERSION_NAME} — Soft UI (Concept G), 24 themes, Neon emblem, credits & UI design archive "
        f"(based on StrykerOSS 6.5.1 by zalexdev).\n\n"
        "- Concept G Soft UI / Claymorphism implemented in the app\n"
        "- Settings > Appearance & Soft UI themes: 24 palettes with light + dark tonal roles\n"
        "- New Neon GhatakOSS Cyber Emblem app icon and brand logo\n"
        "- Creator credits for Sharat S Unnithan (GitHub, LinkedIn, YouTube, Instagram)\n"
        "- ui-designs/ folder with all 10 Material 3 concepts (A-J)\n"
        "- Released automatically on 1 Jan 2027, 12:00 IST\n\n"
        "Works rooted and rootless (arm64-v8a)."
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
        "id": 6,
        "title": f"GhatakOSS {VERSION_NAME} — Soft UI themes & 24 palettes",
        "description": (
            "Concept G Soft UI / Claymorphism is here: puffy clay cards, 24 Material 3 palettes "
            "(light + dark) under Settings > Appearance & Soft UI themes, the new Neon GhatakOSS "
            "Cyber Emblem icon and creator credits for Sharat S Unnithan. Based on StrykerOSS 6.5.1 "
            "by zalexdev. arm64-v8a."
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
    manifest["news"] = [news] + [n for n in manifest.get("news", []) if n.get("id") != 6]
    manifest_text = json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    write("ghatak_manifest.json", manifest_text)
    write("stryker_manifest.json", manifest_text)
    log("Manifests updated at versionCode", VERSION_CODE)

    # 4. README: latest version, badge, scheduled block
    readme = read("README.md")
    readme = readme.replace("release-v6.5.1--ghatak.3-22c55e", "release-v6.5.1--ghatak.4-22c55e")
    readme = readme.replace("- **Version**: 6.5.1-ghatak.3 (`versionCode 6513`)",
                            "- **Version**: 6.5.1-ghatak.4 (`versionCode 6514`)")
    released_note = (
        "<!-- SCHEDULED_RELEASE_START -->\n"
        "> **Released:** `v6.5.1-ghatak.4` was built, signed and published automatically on "
        "**1 January 2027, 12:00 IST** by "
        "[`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml) "
        f"(Workflow run triggered by the `30 6 1 1 *` UTC cron). OTA manifests now point at this release. "
        "SHA-256: `" + sha256 + "`.\n"
        "<!-- SCHEDULED_RELEASE_END -->"
    )
    readme, n = re.subn(r"<!-- SCHEDULED_RELEASE_START -->.*?<!-- SCHEDULED_RELEASE_END -->",
                        released_note, readme, flags=re.S)
    if n == 0:
        log("WARNING: scheduled release markers not found in README.md")
    write("README.md", readme)

    # 5. CHANGELOG heading
    changelog_md = read("CHANGELOG.md")
    changelog_md = re.sub(r"^## \[6\.5\.1-ghatak\.4\][^\n]*$",
                          "## [6.5.1-ghatak.4] — 2027-01-01", changelog_md, count=1, flags=re.M)
    write("CHANGELOG.md", changelog_md)

    # 6. History daily log
    history = (
        f"# 2027-01-01 — `v6.5.1-ghatak.4` scheduled release\n\n"
        f"- **Time (IST):** 12:00 (scheduled workflow `30 6 1 1 *` UTC)\n"
        f"- **Type:** Release\n"
        f"- **Commit:** `{os.environ.get('GITHUB_SHA', 'scheduled')}` (commit built by the scheduled workflow)\n\n"
        f"## What shipped\n\n"
        f"- Concept G (Soft UI / Claymorphism) redesign, 24 Material 3 palettes, Neon GhatakOSS Cyber Emblem, "
        f"creator credits for Sharat S Unnithan, `ui-designs/` archive (A–J).\n\n"
        f"## Release facts\n\n"
        f"| | |\n| --- | --- |\n"
        f"| Tag | `{TAG}` |\n| Version | `{VERSION_NAME}` (`versionCode {VERSION_CODE}`) |\n"
        f"| APK | `{APK_NAME}` |\n| Size | {size} bytes |\n| SHA-256 | `{sha256}` |\n"
        f"| Release URL | https://github.com/{REPO}/releases/tag/{TAG} |\n\n"
        f"Published automatically by `.github/workflows/release-scheduled.yml`; both OTA manifests "
        f"(`ghatak_manifest.json`, `stryker_manifest.json`) updated byte-identically.\n"
    )
    write("history/2027-01-01.md", history)
    hist_readme = read("history/README.md") if os.path.exists(os.path.join(ROOT, "history/README.md")) else ""
    if "2027-01-01.md" not in hist_readme:
        new_row = ("| **1 Jan 2027** | [`2027-01-01.md`](2027-01-01.md) | "
                   "**`v6.5.1-ghatak.4`** — Concept G Soft UI, 24 palettes, Neon emblem, creator credits, UI design archive (automated release) |")
        marker = "| **26 Dec 2026** |"
        if marker in hist_readme:
            hist_readme = hist_readme.replace(marker, new_row + "\n" + marker, 1)
        hist_readme = hist_readme.replace("latest-v6.5.1--ghatak.3-22c55e", "latest-v6.5.1--ghatak.4-22c55e")
        hist_readme = re.sub(r"\|[^\n]*Next scheduled release[^\n]*\n", "", hist_readme, count=1)
        hist_readme = re.sub(r"(Latest release \| )\*\*`v6\.5\.1-ghatak\.3`\*\*[^\n]*\|",
                             r"\1**`v6.5.1-ghatak.4`** — 1 Jan 2027, 12:00 IST (automated) |", hist_readme, count=1)

        def _shipped(m):
            line = m.group(0).replace("**3**", "**4**", 1)
            return line.replace(" |\n", " → `v6.5.1-ghatak.4` |\n")

        hist_readme = re.sub(r"\|[^\n]*Releases shipped[^\n]*\n", _shipped, hist_readme, count=1)
        published_row = (
            "| **1 Jan 2027 · 12:00** | **`v6.5.1-ghatak.4`** | Concept G Soft UI themes (24 palettes), "
            "Neon GhatakOSS Cyber Emblem, creator credits, `ui-designs/` archive — released by the scheduled workflow | "
            f"[release](https://github.com/{REPO}/releases/tag/{TAG}) · [`2027-01-01.md`](2027-01-01.md) |\n"
        )
        hist_readme, n_planned = re.subn(r"\|[^\n]*v6\.5\.1-ghatak\.4[^\n]*\(planned\)[^\n]*\n",
                                         published_row, hist_readme, count=1)
        if n_planned == 0:
            m3 = re.search(r"\| \*\*26 Dec 2026[^\n]*v6\.5\.1-ghatak\.3[^\n]*\n", hist_readme)
            if m3:
                hist_readme = hist_readme[:m3.start()] + published_row + hist_readme[m3.start():]
        write("history/README.md", hist_readme)

    # 7. Contributions log
    contrib_path = os.path.join(ROOT, "docs/CONTRIBUTIONS.md")
    contrib = read("docs/CONTRIBUTIONS.md") if os.path.exists(contrib_path) else "# Contributions\n"
    marker = "## 2027-01-01 — v6.5.1-ghatak.4"
    if marker not in contrib:
        contrib = contrib.rstrip() + "\n\n" + marker + " (scheduled release)\n\n"
        contrib += ("- `.github/workflows/release-scheduled.yml`, `scripts/publish_scheduled_release.py` — "
                    "automated 1 Jan 2027 12:00 IST build/sign/release/manifest update.\n")
        contrib += f"- Published APK `{APK_NAME}` ({size} bytes, SHA-256 `{sha256}`).\n"
        write("docs/CONTRIBUTIONS.md", contrib)

    log("Publish complete.")


if __name__ == "__main__":
    main()
