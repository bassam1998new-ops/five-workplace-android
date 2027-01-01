#!/usr/bin/env python3
"""Fails on unfinished code, skipped tests, comments that say nothing, long files, unsafe nulls,
features that need each other, and design values typed outside core/design.
"""

from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path
from typing import NamedTuple

ROOT = Path(__file__).resolve().parent.parent
SAMPLES = "tooling/samples/"
SELF = {"tooling/source_check.py", "tooling/test_source_check.py"}
CODE = {".kt", ".kts", ".java", ".xml", ".toml", ".properties", ".pro", ".yml", ".yaml", ".sh", ".py"}
KOTLIN = {".kt", ".kts", ".java"}
LONGEST_FILE = 400


class Rule(NamedTuple):
    name: str
    pattern: re.Pattern[str]
    suffixes: set[str]
    only_under: tuple[str, ...] = ()
    not_in_tests: bool = False


def rule(name: str, pattern: str, suffixes: set[str], **options: object) -> Rule:
    return Rule(name, re.compile(pattern), suffixes, **options)


RULES = [
    rule("unfinished", r"\b(TODO|FIXME|XXX|HACK)\b", CODE),
    rule("unfinished", r"(?i)\bnot (yet )?implemented\b|NotImplementedError|lorem ipsum", CODE),
    rule("skipped-test", r"@(Ignore|Disabled|DisabledOn\w+)\b|\bassume(True|False|That|NoException)\s*\(", KOTLIN),
    rule("skipped-test", r"\.exclude(TestsMatching|Categories)|ignoreFailures|continue-on-error:\s*true", CODE),
    rule("hidden-warning", r"@Suppress(Lint|Warnings)?\s*\((?!.*\) // because )", KOTLIN),
    rule("empty-catch", r"catch\s*\([^)]*\)\s*\{\s*\}", KOTLIN),
    rule("comment-narrates", r"(?i)//\s*(step \d|now we|first,|then,|finally,|note:|let's|here we|as you can)", KOTLIN),
    rule("comment-history", r"(?i)//\s*(changed|updated|added|removed|fixed|new:|old:)\b", KOTLIN),
    rule("comment-banner", r"//\s*[=\-*#]{4,}|/\*{4,}", KOTLIN),
    rule("commented-out-code", r"^\s*//\s*(val|var|fun|import|return|if \(|for \(|@\w+)\b.*[;){=]?\s*$", KOTLIN),
    rule("unsafe-null", r"[\w)\]]!!", KOTLIN, not_in_tests=True),
    rule(
        "feature-needs-feature",
        r"project\(\s*\":feature:|\bprojects\.feature\b",
        KOTLIN,
        only_under=("feature/", "core/", "build-logic/"),
    ),
    rule(
        "design-value-in-page",
        r"\bColor\s*\(\s*(0x|red|\d)|\bColor\.(?!Transparent|Unspecified)[A-Z]\w+|\b\d+(\.\d+)?f?\.(dp|sp)\b"
        r"|\bTextStyle\s*\(|\bFontWeight\b|\bfontSize\s*=",
        {".kt"},
        only_under=("feature/", "app/", "core/shell/"),
        not_in_tests=True,
    ),
]


def is_test(path: str) -> bool:
    return "/src/test" in path or "/src/androidTest" in path


def applies(check: Rule, path: str) -> bool:
    if Path(path).suffix not in check.suffixes:
        return False
    if check.only_under and not path.startswith(check.only_under):
        return False
    return not (check.not_in_tests and is_test(path))


def problems_in(path: str, text: str) -> list[str]:
    found = []
    for check in RULES:
        if not applies(check, path):
            continue
        for number, line in enumerate(text.splitlines(), start=1):
            if check.pattern.search(line):
                found.append(f"{path}:{number}: {check.name}: {line.strip()}")
    length = len(text.splitlines())
    if Path(path).suffix in KOTLIN and length > LONGEST_FILE:
        found.append(f"{path}:{length}: long-file: more than {LONGEST_FILE} lines")
    return found


def project_files() -> list[str]:
    listed = subprocess.run(
        ["git", "ls-files", "--cached", "--others", "--exclude-standard"],
        cwd=ROOT, check=True, capture_output=True, text=True,
    ).stdout.splitlines()
    return [
        path for path in listed
        if Path(path).suffix in CODE
        and not path.startswith(SAMPLES)
        and path not in SELF
        and (ROOT / path).is_file()
    ]


def main() -> int:
    files = project_files()
    if not any(path.endswith(".kt") for path in files):
        print("source check looked at no Kotlin file", file=sys.stderr)
        return 1
    found = [problem for path in files for problem in problems_in(path, (ROOT / path).read_text(encoding="utf-8"))]
    for problem in found:
        print(problem, file=sys.stderr)
    print(f"source check: {len(files)} files, {len(found)} problems")
    return 1 if found else 0


if __name__ == "__main__":
    sys.exit(main())
