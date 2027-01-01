#!/usr/bin/env python3
"""Fails on functions that are too long or tangled, swallowed errors, unused private code and copied code."""

from __future__ import annotations

import hashlib
import subprocess
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DETEKT = "1.23.8"
DETEKT_URL = f"https://github.com/detekt/detekt/releases/download/v{DETEKT}/detekt-cli-{DETEKT}-all.jar"
DETEKT_SHA256 = "2ce2ff952e150baf28a29cda70a363b0340b3e81a55f43e51ec5edffc3d066c1"
JSCPD = "jscpd@5.4.3"
CHECKED = ("app", "core", "feature", "build-logic")


def detekt_jar() -> Path:
    jar = ROOT / "build" / "tools" / f"detekt-{DETEKT}.jar"
    if not jar.is_file():
        jar.parent.mkdir(parents=True, exist_ok=True)
        part = jar.with_suffix(".part")
        urllib.request.urlretrieve(DETEKT_URL, part)
        part.rename(jar)
    if hashlib.sha256(jar.read_bytes()).hexdigest() != DETEKT_SHA256:
        jar.unlink()
        raise SystemExit("the downloaded detekt is not the one this repo trusts")
    return jar


def run(command: list[str]) -> tuple[int, str]:
    done = subprocess.run(command, cwd=ROOT, capture_output=True, text=True, check=False)
    return done.returncode, done.stdout + done.stderr


def code_smells(paths: list[Path]) -> tuple[int, str]:
    return run([
        "java", "-jar", str(detekt_jar()), "--build-upon-default-config", "--config", "tooling/detekt.yml",
        "--excludes", "**/build/**", "--input", ",".join(map(str, paths)),
    ])


def copied_code(paths: list[Path]) -> tuple[int, str]:
    return run(["npx", "--yes", JSCPD, "--config", ".jscpd.json", *map(str, paths)])


def main() -> int:
    modules = [ROOT / name for name in CHECKED]
    sources = [path for module in modules for path in sorted(module.glob("**/src/main"))]
    if not sources:
        print("clean code check found no source folder", file=sys.stderr)
        return 1
    failed = False
    # Tests may repeat a setup so that each one reads on its own; the app's own code may not.
    for name, (status, output) in (("detekt", code_smells(modules)), ("copied code", copied_code(sources))):
        print(f"{name}: {'ok' if status == 0 else 'failed'}")
        if status != 0:
            print(output, file=sys.stderr)
            failed = True
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
