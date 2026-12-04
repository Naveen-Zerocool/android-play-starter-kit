#!/usr/bin/env python3
"""Compare a project's build versions with the latest stable releases online.

Read-only: this script never modifies any file. It prints a report that the agent
turns into a proposal for the user. Nothing is changed until the user confirms.

Checks:
  * every entry in gradle/libs.versions.toml [versions] (Google Maven, Maven Central,
    Gradle Plugin Portal),
  * the Gradle wrapper version (services.gradle.org),
  * compileSdk / targetSdk in gradle.properties against the newest stable SDK platform
    (Google's SDK repository index).

Usage:
  python tools/check_versions.py [--project .] [--json]

The newest version is not always the right one. Before proposing a bump, check the
compatibility rules in docs/TECH_STACK.md (for example AGP <-> Gradle, Hilt <-> Kotlin
metadata, Compose BOM <-> compileSdk) and the release notes.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

GOOGLE = "https://dl.google.com/dl/android/maven2"
CENTRAL = "https://repo1.maven.org/maven2"
PORTAL = "https://plugins.gradle.org/m2"
GRADLE_CURRENT = "https://services.gradle.org/versions/current"
SDK_INDEX = "https://dl.google.com/android/repository/repository2-3.xml"
TIMEOUT = 20

# Version keys whose artifact can't be derived from [libraries] / [plugins].
SPECIAL = {
    "agp": ("google", "com.android.tools.build", "gradle"),
    "kotlin": ("central", "org.jetbrains.kotlin", "kotlin-gradle-plugin"),
    "ktlint": ("central", "com.pinterest.ktlint", "ktlint-cli"),
}
GOOGLE_PREFIXES = ("androidx.", "com.android.", "com.google.android.")
UNSTABLE = re.compile(r"(alpha|beta|rc|dev|snapshot|eap|preview|milestone|-m\d|\.m\d)", re.IGNORECASE)


def fetch(url: str) -> str:
    req = urllib.request.Request(url, headers={"User-Agent": "android-project-version-check"})
    with urllib.request.urlopen(req, timeout=TIMEOUT) as resp:  # noqa: S310 (fixed https URLs)
        return resp.read().decode("utf-8", errors="replace")


def version_key(v: str) -> tuple:
    return tuple(int(p) if p.isdigit() else 0 for p in re.split(r"[.\-]", v))


def latest_stable(versions: list[str]) -> str | None:
    stable = [v for v in versions if not UNSTABLE.search(v) and re.match(r"^\d", v)]
    return max(stable, key=version_key) if stable else None


def maven_latest(repo: str, group: str, artifact: str) -> tuple[str | None, str]:
    base = {"google": GOOGLE, "central": CENTRAL, "portal": PORTAL}[repo]
    url = f"{base}/{group.replace('.', '/')}/{artifact}/maven-metadata.xml"
    xml = fetch(url)
    return latest_stable(re.findall(r"<version>([^<]+)</version>", xml)), url


# ---------------------------------------------------------------- project parsing
def toml_section(text: str, name: str) -> str:
    m = re.search(rf"^\[{name}\]\s*$(.*?)(?=^\[|\Z)", text, re.S | re.M)
    return m.group(1) if m else ""


def parse_catalog(path: Path):
    text = path.read_text(encoding="utf-8")
    versions = dict(re.findall(r'^\s*([\w.-]+)\s*=\s*"([^"]+)"', toml_section(text, "versions"), re.M))
    libs = []
    for line in toml_section(text, "libraries").splitlines():
        g = re.search(r'group\s*=\s*"([^"]+)"', line)
        n = re.search(r'name\s*=\s*"([^"]+)"', line)
        r = re.search(r'version\.ref\s*=\s*"([^"]+)"', line)
        mod = re.search(r'module\s*=\s*"([^":]+):([^"]+)"', line)
        if r and (g and n or mod):
            group, name = (g.group(1), n.group(1)) if g and n else (mod.group(1), mod.group(2))
            libs.append((r.group(1), group, name))
    plugins = []
    for line in toml_section(text, "plugins").splitlines():
        i = re.search(r'id\s*=\s*"([^"]+)"', line)
        r = re.search(r'version\.ref\s*=\s*"([^"]+)"', line)
        if i and r:
            plugins.append((r.group(1), i.group(1)))
    return versions, libs, plugins


def resolve_source(key: str, libs, plugins):
    if key in SPECIAL:
        return SPECIAL[key]
    for ref, group, name in libs:
        if ref == key:
            repo = "google" if group.startswith(GOOGLE_PREFIXES) else "central"
            return repo, group, name
    for ref, plugin_id in plugins:
        if ref == key:
            return "portal", plugin_id, f"{plugin_id}.gradle.plugin"
    return None


def read_properties(path: Path) -> dict[str, str]:
    props = {}
    if path.is_file():
        for line in path.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if line and not line.startswith("#") and "=" in line:
                k, v = line.split("=", 1)
                props[k.strip()] = v.strip()
    return props


# ---------------------------------------------------------------- checks
def check_catalog_entry(key, current, source):
    if source is None:
        return {"item": key, "project": current, "latest": None, "source": "-", "status": "UNKNOWN (no artifact uses it)"}
    repo, group, artifact = source
    try:
        latest, url = maven_latest(repo, group, artifact)
    except Exception as exc:  # noqa: BLE001
        return {"item": key, "project": current, "latest": None, "source": f"{group}:{artifact}", "status": f"ERROR {exc}"}
    return {"item": key, "project": current, "latest": latest, "source": url, "status": compare(current, latest)}


def check_gradle(project: Path):
    props = read_properties(project / "gradle" / "wrapper" / "gradle-wrapper.properties")
    m = re.search(r"gradle-([\w.\-]+?)-(bin|all)\.zip", props.get("distributionUrl", ""))
    current = m.group(1) if m else None
    try:
        latest = json.loads(fetch(GRADLE_CURRENT)).get("version")
    except Exception as exc:  # noqa: BLE001
        return {"item": "gradle (wrapper)", "project": current, "latest": None, "source": GRADLE_CURRENT, "status": f"ERROR {exc}"}
    return {"item": "gradle (wrapper)", "project": current, "latest": latest, "source": GRADLE_CURRENT, "status": compare(current, latest)}


def latest_sdk() -> str | None:
    xml = fetch(SDK_INDEX)
    found = []
    for m in re.finditer(r'<remotePackage path="platforms;android-([^"]+)">(.*?)</remotePackage>', xml, re.S):
        level, body = m.group(1), m.group(2)
        channel = re.search(r'<channelRef ref="(channel-\d)"', body)
        if re.fullmatch(r"\d+(\.\d+)?", level) and channel and channel.group(1) == "channel-0":
            found.append(level)
    return max(found, key=version_key) if found else None


def check_sdk(project: Path):
    props = read_properties(project / "gradle.properties")
    try:
        latest = latest_sdk()
    except Exception as exc:  # noqa: BLE001
        latest, err = None, f"ERROR {exc}"
    else:
        err = None
    rows = []
    latest_major = latest.split(".")[0] if latest else None
    for key, label, want in (("app.compileSdk", "compileSdk", latest), ("app.targetSdk", "targetSdk", latest_major)):
        cur = props.get(key)
        rows.append({"item": label, "project": cur, "latest": want, "source": SDK_INDEX, "status": err or compare(cur, want)})
    return rows


def compare(current, latest) -> str:
    if not latest:
        return "UNKNOWN"
    if not current:
        return "MISSING"
    if version_key(current) == version_key(latest):
        return "up to date"
    if version_key(current) < version_key(latest):
        return "UPDATE AVAILABLE"
    return "newer than latest stable (pre-release?)"


# ---------------------------------------------------------------- main
def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--project", default=".", help="project root (default: current folder)")
    ap.add_argument("--json", action="store_true", help="print JSON instead of a table")
    args = ap.parse_args()

    project = Path(args.project).resolve()
    catalog = project / "gradle" / "libs.versions.toml"
    if not catalog.is_file():
        print(f"error: {catalog} not found. Run this from the project root or pass --project.", file=sys.stderr)
        return 2

    versions, libs, plugins = parse_catalog(catalog)
    with ThreadPoolExecutor(max_workers=8) as pool:
        futures = [pool.submit(check_catalog_entry, k, v, resolve_source(k, libs, plugins)) for k, v in versions.items()]
        gradle_f = pool.submit(check_gradle, project)
        sdk_f = pool.submit(check_sdk, project)
        rows = [f.result() for f in futures] + [gradle_f.result()] + sdk_f.result()

    if args.json:
        print(json.dumps(rows, indent=2))
    else:
        headers = ("Item", "Project", "Latest stable", "Status")
        table = [(r["item"], r["project"] or "-", r["latest"] or "-", r["status"]) for r in rows]
        widths = [max(len(str(x)) for x in col) for col in zip(headers, *table)]
        fmt = " | ".join(f"{{:<{w}}}" for w in widths)
        print(fmt.format(*headers))
        print("-+-".join("-" * w for w in widths))
        for row in table:
            print(fmt.format(*row))
        updates = sum(r["status"] == "UPDATE AVAILABLE" for r in rows)
        errors = sum(str(r["status"]).startswith("ERROR") for r in rows)
        print()
        print(f"{updates} update(s) available, {errors} lookup error(s). No files were changed.")
        print("Before proposing bumps: check compatibility (AGP<->Gradle, Hilt<->Kotlin metadata, KSP<->Kotlin,")
        print("Compose BOM<->compileSdk) and release notes; see docs/TECH_STACK.md. Ask the user before applying.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
