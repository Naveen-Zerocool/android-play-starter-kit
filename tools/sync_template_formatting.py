#!/usr/bin/env python3
"""Maintainer tool: copy ktlint/Spotless formatting from a generated project back into the templates.

Workflow after editing Kotlin templates:
  1. python android-app-project-starter-kit/scripts/scaffold.py --name "Habit Hero" --package com.example.habithero \
       --dir <tmp>/Sample --layout single
  2. (cd <tmp>/Sample && ./gradlew spotlessApply)
  3. python tools/sync_template_formatting.py --project <tmp>/Sample --layout single \
       --name "Habit Hero" --package com.example.habithero
Repeat for --layout multi. Only .kt/.kts files are synced, and a file is written back only when the reverse
substitution round-trips exactly and keeps the template's placeholder set.
"""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "android-app-project-starter-kit" / "scripts"))
import scaffold  # noqa: E402


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--project", required=True)
    parser.add_argument("--layout", required=True, choices=sorted(scaffold.LAYOUTS))
    parser.add_argument("--name", required=True)
    parser.add_argument("--package", required=True)
    args = parser.parse_args()

    ns = argparse.Namespace(
        name=args.name, package=args.package, layout=args.layout, min_sdk=26, compile_sdk="37.1", description="",
    )
    values = scaffold.build_values(ns)
    reverse = [  # longest / most specific first
        (values["PACKAGE"], "{{PACKAGE}}"),
        (values["APP_CLASS"], "{{APP_CLASS}}"),
        (values["PROJECT_SLUG"], "{{PROJECT_SLUG}}"),
    ]
    project = Path(args.project).resolve()
    roots = [scaffold.TEMPLATES / "common", scaffold.TEMPLATES / scaffold.LAYOUTS[args.layout]["folder"]]
    updated = skipped = 0
    for root in roots:
        for src in sorted(root.rglob("*")):
            if not src.is_file() or src.suffix not in {".kt", ".kts"}:
                continue
            dest = project / scaffold.target_relpath(src.relative_to(root), values)
            if not dest.exists():
                continue
            template = src.read_text(encoding="utf-8")
            generated = dest.read_text(encoding="utf-8")
            if scaffold.sort_imports(scaffold.fill(template, values, dest)) == generated:
                continue
            candidate = generated
            for value, token in reverse:
                candidate = candidate.replace(value, token)
            round_trip = scaffold.sort_imports(scaffold.fill(candidate, values, dest))
            same_tokens = set(scaffold.PLACEHOLDER_RE.findall(candidate)) == set(
                scaffold.PLACEHOLDER_RE.findall(template)
            )
            if round_trip != generated or not same_tokens:
                print(f"SKIP (manual merge needed): {src.relative_to(ROOT)}")
                skipped += 1
                continue
            with open(src, "w", encoding="utf-8", newline="\n") as fh:
                fh.write(candidate)
            print(f"updated {src.relative_to(ROOT)}")
            updated += 1
    print(f"{updated} updated, {skipped} skipped")
    return 0


if __name__ == "__main__":
    sys.exit(main())
