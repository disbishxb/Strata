#!/usr/bin/env python3
"""Refresh the bundled contributor roster and avatars from GitHub.

Run from the repository root before building. Set GITHUB_TOKEN to use the
Actions token (or a personal token) so the API rate limit is not exhausted.

Contribution counts are derived from the default-branch commit list because
the contributors endpoint can report stale counts right after merges.
"""
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

API = "https://api.github.com"
ASSET_DIR = Path("app/src/main/assets")
JSON_PATH = ASSET_DIR / "github_contributors.json"
AVATAR_DIR = ASSET_DIR / "github_contributors" / "avatars"
MAX_CONTRIBUTORS = 100
MAX_COMMIT_PAGES = 100


def request(url, accept=None, token=None, binary=False):
    headers = {
        "User-Agent": "Strata-contributors-bot",
        "Accept": accept or "application/vnd.github+json",
    }
    if token:
        headers["Authorization"] = "Bearer " + token
    last_error = None
    for attempt in range(5):
        try:
            req = urllib.request.Request(url, headers=headers)
            with urllib.request.urlopen(req, timeout=30) as response:
                data = response.read()
                return data if binary else data.decode("utf-8")
        except urllib.error.HTTPError as error:
            last_error = error
            if error.code in (403, 429) and attempt < 4:
                wait = int(error.headers.get("Retry-After", "2"))
                time.sleep(max(wait, 1))
                continue
            if error.code >= 500 and attempt < 4:
                time.sleep(2 * (attempt + 1))
                continue
            raise
        except Exception as error:  # network hiccup, retry with backoff
            last_error = error
            if attempt < 4:
                time.sleep(2 * (attempt + 1))
                continue
            raise
    raise last_error


def fetch_commit_counts(repo, token):
    counts = {}
    for page in range(1, MAX_COMMIT_PAGES + 1):
        url = f"{API}/repos/{urllib.parse.quote(repo)}/commits?per_page=100&page={page}"
        try:
            data = json.loads(request(url, token=token))
        except urllib.error.HTTPError as error:
            if error.code == 409:
                break
            raise
        if not isinstance(data, list) or not data:
            break
        for commit in data:
            author = commit.get("author") or {}
            login = author.get("login")
            if login:
                counts[login] = counts.get(login, 0) + 1
        if len(data) < 100:
            break
    return counts


def main():
    token = os.environ.get("GITHUB_TOKEN") or os.environ.get("GH_TOKEN")
    repo = os.environ.get("GITHUB_REPOSITORY") or "disbishxb/Strata"
    contributors = []
    page = 1
    while len(contributors) < MAX_CONTRIBUTORS:
        url = f"{API}/repos/{urllib.parse.quote(repo)}/contributors?per_page=100&anon=0&page={page}"
        try:
            data = json.loads(request(url, token=token))
        except urllib.error.HTTPError as error:
            if error.code == 204 or error.code == 404:
                break
            raise
        if not isinstance(data, list) or not data:
            break
        contributors.extend(data)
        if len(data) < 100:
            break
        page += 1
    contributors = [c for c in contributors if c.get("type", "User") != "Bot" and not c.get("login", "").endswith("[bot]")]
    try:
        commit_counts = fetch_commit_counts(repo, token)
    except Exception as error:
        print(f"Could not count commits: {error}; using contributors API counts", file=sys.stderr)
        commit_counts = {}

    indexed = {}
    for contributor in contributors:
        login = (contributor.get("login") or "").strip()
        if login:
            indexed[login.lower()] = contributor
    for login, count in commit_counts.items():
        if login.endswith("[bot]"):
            continue
        key = login.lower()
        if key not in indexed:
            indexed[key] = {"login": login}
        indexed[key]["contributions"] = count
    if not indexed:
        print("No contributors returned; keeping existing assets", file=sys.stderr)
        return 0

    AVATAR_DIR.mkdir(parents=True, exist_ok=True)
    for old in AVATAR_DIR.iterdir():
        if old.is_file():
            old.unlink()
    roster = []
    for contributor in sorted(indexed.values(), key=lambda c: (-int(c.get("contributions", 0)), c.get("login", "").lower()))[:MAX_CONTRIBUTORS]:
        login = contributor.get("login")
        if not login:
            continue
        profile = {}
        try:
            profile = json.loads(request(f"{API}/users/{urllib.parse.quote(login)}", token=token))
        except Exception as error:
            print(f"Could not read profile for {login}: {error}", file=sys.stderr)
        avatar_url = profile.get("avatar_url") or contributor.get("avatar_url")
        asset_path = None
        if avatar_url:
            try:
                joined = avatar_url + ("&" if "?" in avatar_url else "?") + "s=160"
                req = urllib.request.Request(joined, headers={"User-Agent": "Strata-contributors-bot"})
                with urllib.request.urlopen(req, timeout=30) as response:
                    content_type = response.headers.get("Content-Type", "").split(";")[0].strip().lower()
                    image = response.read()
                extension = {"image/png": "png", "image/jpeg": "jpg", "image/webp": "webp", "image/gif": "gif"}.get(content_type, "png")
                name = f"{login.lower()}.{extension}"
                (AVATAR_DIR / name).write_bytes(image)
                asset_path = f"github_contributors/avatars/{name}"
            except Exception as error:
                print(f"Could not download avatar for {login}: {error}", file=sys.stderr)
        roster.append({
            "login": login,
            "name": (profile.get("name") or login).strip(),
            "profileUrl": profile.get("html_url") or f"https://github.com/{login}",
            "avatarAssetPath": asset_path,
            "contributions": int(contributor.get("contributions", 0)),
        })

    JSON_PATH.parent.mkdir(parents=True, exist_ok=True)
    JSON_PATH.write_text(json.dumps(roster, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Updated {JSON_PATH} with {len(roster)} contributors")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
