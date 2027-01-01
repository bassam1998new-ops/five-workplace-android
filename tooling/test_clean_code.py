#!/usr/bin/env python3
"""Proves that clean_code.py fails on each smell and on copied code, and stays quiet on a page in order."""

import shutil
import tempfile
import unittest
from pathlib import Path

from clean_code import code_smells, copied_code

SAMPLES = Path(__file__).resolve().parent / "samples"


class CleanCodeTest(unittest.TestCase):
    def setUp(self) -> None:
        self.folder = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.folder)

    def put(self, samples: list[Path]) -> None:
        for sample in samples:
            shutil.copy(sample, self.folder / f"{sample.stem}.kt")

    def test_each_smell_is_found(self) -> None:
        samples = sorted((SAMPLES / "smells").glob("*.txt"))
        self.put(samples)
        status, output = code_smells([self.folder])
        self.assertNotEqual(0, status)
        for sample in samples:
            with self.subTest(rule=sample.stem):
                self.assertRegex(output, rf"{sample.stem}\.kt:.*\[{sample.stem}\]")

    def test_copied_code_is_found(self) -> None:
        self.put(sorted((SAMPLES / "copied").glob("*.txt")))
        status, output = copied_code([self.folder])
        self.assertNotEqual(0, status)
        self.assertIn("Found 1 clones", output)

    def test_code_in_order_passes(self) -> None:
        self.put([SAMPLES / "copied" / "One.txt"])
        for check in (code_smells, copied_code):
            with self.subTest(check=check.__name__):
                status, output = check([self.folder])
                self.assertEqual(0, status, output)


if __name__ == "__main__":
    unittest.main()
