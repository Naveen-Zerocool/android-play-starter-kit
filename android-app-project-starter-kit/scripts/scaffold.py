#!/usr/bin/env python3
"""Scaffold a new Android project from the android-app-project-starter-kit templates.

Copies assets/templates/common + assets/templates/<layout>-module into --dir, fills {{PLACEHOLDERS}},
expands path tokens and, by default, sets up the Gradle wrapper jar and generates branding assets.

Path tokens in template file/folder names:
  __package__    -> package directories (com/example/app)
  __APP_CLASS__  -> PascalCase app class prefix (MyApp)
  dot_<name>     -> .<name>   (keeps dotfiles such as .gitignore/.github inert inside the skill repo)

Standard library only. Python 3.9+.
"""

from __future__ import annotations

import argparse
import datetime as _dt
import glob
import json
import os
import re
import shutil
import stat
import subprocess
import sys
import tempfile
from pathlib import Path
from xml.sax.saxutils import escape as _xml_escape

SKILL_DIR = Path(__file__).resolve().parent.parent
TEMPLATES = SKILL_DIR / "assets" / "templates"
# Scripts copied into every project as tools/ so it is self-contained.
PROJECT_TOOLS = ("check_versions.py", "generate_assets.py")


def inside_skill_folder(path: Path) -> bool:
    """True if `path` is an Agent Skill folder (or inside one, or a repo that holds one).

    The skill is a read-only boilerplate: generated projects and their assets must never be
    written into it. Projects are updated in their own folder only.
    """
    for p in (path, *path.parents):
        if (p / "SKILL.md").is_file():
            return True
        try:
            if p.is_dir() and any((c / "SKILL.md").is_file() for c in p.iterdir() if c.is_dir()):
                return True
        except OSError:
            pass
    return False
PLACEHOLDER_RE = re.compile(r"\{\{([A-Z][A-Z0-9_]*)\}\}")
PACKAGE_RE = re.compile(r"^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$")
TEXT_SUFFIXES = {
    ".kt", ".kts", ".xml", ".md", ".mdc", ".json", ".toml", ".properties", ".yml", ".yaml",
    ".pro", ".txt", ".path", ".bat", "", ".gitignore", ".editorconfig", ".gitattributes",
}
KOTLIN_JAVA_KEYWORDS = {
    "abstract", "as", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
    "continue", "default", "do", "double", "else", "enum", "extends", "false", "final", "finally", "float",
    "for", "fun", "goto", "if", "implements", "import", "in", "instanceof", "int", "interface", "is", "long",
    "native", "new", "null", "object", "package", "private", "protected", "public", "return", "short",
    "static", "strictfp", "super", "switch", "synchronized", "this", "throw", "throws", "transient", "true",
    "try", "typealias", "typeof", "val", "var", "void", "volatile", "when", "while",
}

LAYOUTS = {
    "single": {
        "folder": "single-module",
        "summary": "Single-module: one `:app` module with `ui/`, `domain/` and `data/` packages "
        "(details in `docs/PROJECT_STRUCTURE.md`).",
        "short": "single-module (`:app`)",
        "rules": "- **Packages**: features in `ui/<feature>/`, data in `data/`, models in `domain/model/`, DI in `di/`.\n"
        "  Layer direction is `ui` → `domain` → `data`; `data` never imports from `ui`.",
    },
    "multi": {
        "folder": "multi-module",
        "summary": "Multi-module (Now in Android style): `app`, `core:*`, `feature:*` and `build-logic` "
        "convention plugins (details in `docs/PROJECT_STRUCTURE.md`).",
        "short": "multi-module (`app`, `core:*`, `feature:*`, `build-logic`)",
        "rules": "- **Modules**: `feature:*` depends only on `core:*`, never on another feature (cross-feature\n"
        "  navigation goes through lambdas wired in `app`). New modules apply the `build-logic` convention plugins\n"
        "  instead of configuring AGP directly, and use type-safe accessors (`projects.core.data`).",
    },
}


def pascal_case(text: str) -> str:
    words = re.findall(r"[A-Za-z0-9]+", text)
    result = "".join(w[:1].upper() + w[1:] for w in words)
    if not result or not result[0].isalpha():
        result = "App" + result
    return result


def slug(text: str) -> str:
    s = re.sub(r"[^a-z0-9]", "", text.lower())
    if not s or not s[0].isalpha():
        s = "app" + s
    return s


def find_gradle() -> str | None:
    """Return a gradle executable: one on PATH, or the newest distribution in the wrapper cache."""
    exe = shutil.which("gradle")
    if exe:
        return exe
    home = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle"))
    name = "gradle.bat" if os.name == "nt" else "gradle"
    candidates = glob.glob(str(home / "wrapper" / "dists" / "gradle-*-*" / "*" / "gradle-*" / "bin" / name))

    def version_key(path: str):
        match = re.search(r"gradle-(\d+(?:\.\d+)*)", Path(path).parent.parent.name)
        return [int(x) for x in match.group(1).split(".")] if match else [0]

    candidates.sort(key=version_key)
    return candidates[-1] if candidates else None


def setup_wrapper_jar(project: Path) -> str:
    """Create gradle/wrapper/gradle-wrapper.jar by running `gradle wrapper` in an empty temp project."""
    props = project / "gradle" / "wrapper" / "gradle-wrapper.properties"
    match = re.search(r"gradle-([\d.]+)-(?:bin|all)\.zip", props.read_text(encoding="utf-8"))
    version = match.group(1) if match else None
    gradle = find_gradle()
    if not gradle:
        return "skipped (no Gradle found: open the project in Android Studio, or run `gradle wrapper` in it)"
    with tempfile.TemporaryDirectory() as tmp:
        Path(tmp, "settings.gradle.kts").write_text('rootProject.name = "wrapper"\n', encoding="utf-8")
        cmd = [gradle, "wrapper", "-q", "--no-daemon"] + (["--gradle-version", version] if version else [])
        # Only the jar is needed (the properties come from the template), so skip the online check of the
        # distribution URL, which fails on slow networks. Older Gradle versions don't know the flag: retry without it.
        error: Exception | None = None
        for extra in (["--no-validate-url"], []):
            try:
                subprocess.run(cmd + extra, cwd=tmp, check=True, capture_output=True, text=True, timeout=600)
                error = None
                break
            except (subprocess.SubprocessError, OSError) as exc:
                error = exc
        if error is not None:
            return f"skipped (`gradle wrapper` failed: {error})"
        jar = Path(tmp, "gradle", "wrapper", "gradle-wrapper.jar")
        if not jar.exists():
            return "skipped (gradle did not produce a wrapper jar)"
        shutil.copy2(jar, project / "gradle" / "wrapper" / "gradle-wrapper.jar")
    return f"created with {gradle}"


def build_values(args: argparse.Namespace) -> dict[str, str]:
    layout = LAYOUTS[args.layout]
    project_slug = slug(args.name)
    app_class = pascal_case(args.name)
    values = {
        "APP_NAME": args.name,
        "APP_CLASS": app_class,
        "PROJECT_NAME": app_class,
        "PROJECT_SLUG": project_slug,
        "PACKAGE": args.package,
        "PACKAGE_PATH": args.package.replace(".", "/"),
        "MIN_SDK": str(args.min_sdk),
        "COMPILE_SDK": args.compile_sdk,
        "TARGET_SDK": args.compile_sdk.split(".")[0],
        "DATE": _dt.date.today().isoformat(),
        "DESCRIPTION": args.description or f"{args.name} Android app.",
        "LAYOUT": args.layout,
        "LAYOUT_SUMMARY": layout["summary"],
        "LAYOUT_SUMMARY_SHORT": layout["short"],
        "LAYOUT_RULES": layout["rules"],
        "RES_DIR": "app/src/main/res",
        "BUILD_LOGIC_LIBRARIES": "",
        "CONVENTION_PLUGINS": "",
    }
    if args.layout == "multi":
        values["BUILD_LOGIC_LIBRARIES"] = (
            "\n# build-logic (convention plugins) compile-only dependencies\n"
            'android-gradleApiPlugin = { group = "com.android.tools.build", name = "gradle-api", version.ref = "agp" }\n'
            'kotlin-gradlePlugin = { group = "org.jetbrains.kotlin", name = "kotlin-gradle-plugin", version.ref = "kotlin" }\n'
            'compose-gradlePlugin = { group = "org.jetbrains.kotlin", name = "compose-compiler-gradle-plugin", version.ref = "kotlin" }\n'
            'ksp-gradlePlugin = { group = "com.google.devtools.ksp", name = "com.google.devtools.ksp.gradle.plugin", version.ref = "ksp" }\n'
            'room-gradlePlugin = { group = "androidx.room", name = "room-gradle-plugin", version.ref = "androidxRoom" }\n'
        )
        ids = [
            "android.application", "android.application.compose", "android.library",
            "android.library.compose", "android.feature", "android.room", "hilt", "jvm.library",
        ]
        lines = ["", "# Convention plugins (build-logic/convention)"]
        for plugin_id in ids:
            alias = f"{project_slug}-{plugin_id.replace('.', '-')}"
            lines.append(f'{alias} = {{ id = "{project_slug}.{plugin_id}" }}')
        values["CONVENTION_PLUGINS"] = "\n".join(lines) + "\n"
    return values


def escape_for(path: Path, value: str, key: str) -> str:
    if key not in {"APP_NAME", "DESCRIPTION"}:
        return value
    if path.suffix == ".xml":
        return _xml_escape(value).replace("'", "\\'").replace('"', '\\"')
    if path.suffix == ".json":
        return json.dumps(value)[1:-1]
    if path.suffix in {".kt", ".kts"}:
        return value.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")
    return value


NL = chr(10)
IMPORT_LINE_RE = re.compile(r"^import [\w.`*]+( as \w+)?$")


def _import_key(line: str) -> tuple[int, str]:
    path = line[len("import "):].strip()
    if " as " in path:
        return 4, path  # aliases last (`^` in the ktlint layout)
    for rank, prefix in ((1, "java."), (2, "javax."), (3, "kotlin.")):
        if path.startswith(prefix):
            return rank, path
    return 0, path


def sort_imports(text: str) -> str:
    """Sort Kotlin import blocks like ktlint's android_studio layout: *, java.**, javax.**, kotlin.**, aliases.

    Templates are formatted for one sample package; the user's package changes the lexicographic order, so the
    imports are re-sorted here to keep `spotlessCheck` green from the first commit.
    """
    lines = text.split(NL)
    out: list[str] = []
    i = 0
    while i < len(lines):
        if IMPORT_LINE_RE.match(lines[i]):
            j = i
            while j < len(lines) and IMPORT_LINE_RE.match(lines[j]):
                j += 1
            out.extend(sorted(dict.fromkeys(lines[i:j]), key=_import_key))
            i = j
        else:
            out.append(lines[i])
            i += 1
    return NL.join(out)


def fill(text: str, values: dict[str, str], path: Path) -> str:
    def repl(match: re.Match) -> str:
        key = match.group(1)
        if key not in values:
            return match.group(0)  # leave unknown tokens for verify_structure.py to report
        return escape_for(path, values[key], key)

    return PLACEHOLDER_RE.sub(repl, text)


def target_relpath(rel: Path, values: dict[str, str]) -> Path:
    parts: list[str] = []
    for part in rel.parts:
        if part == "__package__":
            parts.extend(values["PACKAGE"].split("."))
            continue
        part = part.replace("__APP_CLASS__", values["APP_CLASS"])
        if part.startswith("dot_"):
            part = "." + part[4:]
        parts.append(part)
    return Path(*parts)


def copy_tree(src_root: Path, dest_root: Path, values: dict[str, str], created: list[Path]) -> None:
    for src in sorted(src_root.rglob("*")):
        if src.is_dir() or src.name in {".DS_Store", "__pycache__"} or src.suffix == ".pyc":
            continue
        rel = target_relpath(src.relative_to(src_root), values)
        dest = dest_root / rel
        dest.parent.mkdir(parents=True, exist_ok=True)
        if src.suffix in TEXT_SUFFIXES or src.name in {"gradlew"}:
            text = src.read_text(encoding="utf-8")
            newline = "\r\n" if src.suffix == ".bat" else "\n"
            content = fill(text, values, dest)
            if dest.suffix in {".kt", ".kts"}:
                content = sort_imports(content)
            with open(dest, "w", encoding="utf-8", newline=newline) as fh:
                fh.write(content)
        else:
            shutil.copy2(src, dest)
        if dest not in created:
            created.append(dest)


def print_tree(root: Path, created: list[Path]) -> None:
    dirs: dict[str, int] = {}
    for path in created:
        top = path.relative_to(root).parts[0]
        dirs[top] = dirs.get(top, 0) + 1
    print(f"\nCreated {len(created)} files in {root}:")
    for name in sorted(dirs):
        suffix = f"  ({dirs[name]} files)" if dirs[name] > 1 or (root / name).is_dir() else ""
        print(f"  {name}{'/' if (root / name).is_dir() else ''}{suffix}")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--name", required=True, help='App display name, e.g. "Habit Hero"')
    parser.add_argument("--package", required=True, help="Application id / base package, e.g. com.example.habithero")
    parser.add_argument("--dir", required=True, help="Output folder (created if missing)")
    parser.add_argument("--layout", choices=sorted(LAYOUTS), default="single")
    parser.add_argument("--min-sdk", type=int, default=26)
    parser.add_argument(
        "--compile-sdk", default="37.1",
        help='compileSdk, optionally with a minor API level (default "37.1"); targetSdk = its major level',
    )
    parser.add_argument("--description", default="", help="One-line app description")
    parser.add_argument("--force", action="store_true", help="Allow writing into a non-empty folder")
    parser.add_argument("--no-wrapper", action="store_true", help="Do not create gradle-wrapper.jar")
    parser.add_argument("--no-assets", action="store_true", help="Do not run generate_assets.py")
    args = parser.parse_args(argv)

    if not PACKAGE_RE.match(args.package):
        parser.error("--package must look like com.example.app (lowercase, at least two segments)")
    bad = [seg for seg in args.package.split(".") if seg in KOTLIN_JAVA_KEYWORDS]
    if bad:
        parser.error(f"--package segment(s) {bad} are reserved keywords")
    if not re.fullmatch(r"\d+(\.\d+)?", args.compile_sdk):
        parser.error('--compile-sdk must look like 37 or 37.1')
    if not 21 <= args.min_sdk <= int(args.compile_sdk.split(".")[0]):
        parser.error("--min-sdk must be between 21 and the --compile-sdk major level")

    dest = Path(args.dir).expanduser().resolve()
    if inside_skill_folder(dest):
        print(f"error: {dest} is inside the skill folder. The skill is a read-only boilerplate; "
              "create the project in its own folder outside the skill.", file=sys.stderr)
        return 2
    if dest.exists() and any(dest.iterdir()) and not args.force:
        print(f"error: {dest} is not empty (use --force to write into it anyway)", file=sys.stderr)
        return 2
    dest.mkdir(parents=True, exist_ok=True)

    values = build_values(args)
    created: list[Path] = []
    copy_tree(TEMPLATES / "common", dest, values, created)
    copy_tree(TEMPLATES / LAYOUTS[args.layout]["folder"], dest, values, created)

    tools = dest / "tools"
    tools.mkdir(exist_ok=True)
    for script in PROJECT_TOOLS:
        shutil.copy2(Path(__file__).resolve().parent / script, tools / script)
        created.append(tools / script)

    gradlew = dest / "gradlew"
    if gradlew.exists():
        gradlew.chmod(gradlew.stat().st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)

    print_tree(dest, created)
    print(f"\nLayout: {args.layout} | package: {args.package} | minSdk {args.min_sdk} | compileSdk {args.compile_sdk}")

    if not args.no_wrapper:
        print(f"Gradle wrapper jar: {setup_wrapper_jar(dest)}")

    if not args.no_assets:
        sys.path.insert(0, str(Path(__file__).resolve().parent))
        import generate_assets  # noqa: E402  (sibling script)

        print("\nGenerating branding assets...")
        generate_assets.main(["--project", str(dest)])

    print("\nNext: run tools/check_versions.py and research the latest guidelines, confirm changes with the user,")
    print("then edit branding/, fill docs/SPEC.md + docs/TASKS.md, run verify_structure.py and git init.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
