#!/usr/bin/env python3
"""Fails when a built release app holds a sample: a text, a resource name or a class of a src/debug folder."""

from __future__ import annotations

import re
import sys
import zipfile
from pathlib import Path
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parent.parent
SHORTEST = 6
SAMPLE_CLASS = re.compile(r"^(?:internal |private )?(?:val|fun|class|object) (?:\w+\.)?(\w*[Ss]ample\w*)", re.MULTILINE)


def texts(folder: str, root: Path) -> dict[str, str]:
    """Every text of the string files under src/<folder>, with its name."""
    found = {}
    for file in sorted(root.glob(f"**/src/{folder}/res/values*/*.xml")):
        for entry in ElementTree.parse(file).getroot().iter("string"):
            found["".join(entry.itertext()).replace("\\'", "'")] = entry.attrib["name"]
    return found


def samples(root: Path) -> set[str]:
    """What only samples say. A word the app itself also uses, and one too short to be told apart, cannot be searched."""
    own = " ".join(texts("main", root))
    said = {text for text in texts("debug", root) if len(text) >= SHORTEST and text not in own and "%" not in text}
    names = {name for name in texts("debug", root).values()}
    kotlin = [file.read_text(encoding="utf-8") for file in root.glob("**/src/debug/kotlin/**/*.kt")]
    return said | names | {name for code in kotlin for name in SAMPLE_CLASS.findall(code)}


def found_in(app: Path, words: set[str]) -> list[str]:
    with zipfile.ZipFile(app) as files:
        inside = {name: files.read(name) for name in files.namelist()}
    return [
        f"{name}: {word}"
        for name, data in inside.items()
        for word in sorted(words)
        if word.encode() in data or word.encode("utf-16-le") in data
    ]


def main(arguments: list[str]) -> int:
    words = samples(ROOT)
    if not arguments or not words:
        print("release check needs the built app, and samples to search for", file=sys.stderr)
        return 1
    found = [problem for app in arguments for problem in found_in(Path(app), words)]
    for problem in found:
        print(problem, file=sys.stderr)
    print(f"release check: {len(words)} samples searched, {len(found)} found")
    return 1 if found else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
