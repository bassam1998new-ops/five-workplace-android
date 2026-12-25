#!/usr/bin/env python3
"""Fetches Material Symbols (rounded) from Google Fonts into core/design. Usage: fetch_symbols.py name[:fill] ..."""

import re
import sys
import urllib.request
from pathlib import Path

SOURCE = "https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsrounded/{name}/{style}/24px.xml"
TARGET = Path(__file__).resolve().parent.parent / "core/design/src/main/res/drawable"


def fetch(name: str, filled: bool) -> None:
    url = SOURCE.format(name=name, style="fill1" if filled else "default")
    with urllib.request.urlopen(url, timeout=30) as answer:
        vector = answer.read().decode()
    vector = re.sub(r'\s*android:tint="[^"]*"', "", vector)
    suffix = "_filled" if filled else ""
    (TARGET / f"design_ic_{name}{suffix}.xml").write_text(vector.strip() + "\n", encoding="utf-8")


for argument in sys.argv[1:]:
    symbol, _, style = argument.partition(":")
    fetch(symbol, style == "fill")
