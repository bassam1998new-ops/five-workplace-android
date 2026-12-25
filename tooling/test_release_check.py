#!/usr/bin/env python3
"""Proves that the release check finds a sample that slipped into the app, and lets the app's own words pass."""

from __future__ import annotations

import tempfile
import unittest
import zipfile
from pathlib import Path

import release_check


class ReleaseCheckTest(unittest.TestCase):
    def setUp(self) -> None:
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.write("main", '<string name="now_title">Good morning</string>')
        self.write(
            "debug",
            '<string name="now_sample_task">Paint the fence</string><string name="now_sample_same">Good morning</string>',
        )
        code = self.root / "feature/now/src/debug/kotlin/NowSamples.kt"
        code.parent.mkdir(parents=True)
        code.write_text("internal fun nowSample() = 1\n", encoding="utf-8")

    def write(self, folder: str, entries: str) -> None:
        file = self.root / f"feature/now/src/{folder}/res/values/strings.xml"
        file.parent.mkdir(parents=True)
        file.write_text(f"<resources>{entries}</resources>", encoding="utf-8")

    def found(self, data: bytes) -> list[str]:
        app = self.root / "app.apk"
        with zipfile.ZipFile(app, "w", zipfile.ZIP_DEFLATED) as files:
            files.writestr("resources.arsc", data)
        return release_check.found_in(app, release_check.samples(self.root))

    def test_finds_a_text_in_both_encodings(self) -> None:
        self.assertEqual(self.found(b"..Paint the fence.."), ["resources.arsc: Paint the fence"])
        self.assertEqual(self.found("Paint the fence".encode("utf-16-le")), ["resources.arsc: Paint the fence"])

    def test_finds_a_name(self) -> None:
        self.assertEqual(self.found(b"now_sample_task"), ["resources.arsc: now_sample_task"])
        self.assertEqual(self.found(b"nowSample"), ["resources.arsc: nowSample"])

    def test_lets_the_words_of_the_app_pass(self) -> None:
        self.assertEqual(self.found(b"Good morning"), [])


if __name__ == "__main__":
    unittest.main()
