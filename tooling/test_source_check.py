#!/usr/bin/env python3
"""Proves that every rule of source_check.py fails on its bad sample and stays quiet on the good ones."""

import unittest
from pathlib import Path

from source_check import RULES, problems_in

SAMPLES = Path(__file__).resolve().parent / "samples"
PAGE = "feature/now/src/main/kotlin/Sample.kt"


def names(text: str, path: str = PAGE) -> set[str]:
    return {problem.split(": ")[1] for problem in problems_in(path, text)}


class SourceCheckTest(unittest.TestCase):
    def test_each_bad_sample_fails_its_own_rule(self) -> None:
        for sample in sorted((SAMPLES / "bad").glob("*.txt")):
            for line in sample.read_text(encoding="utf-8").splitlines():
                with self.subTest(sample=sample.name, line=line):
                    self.assertIn(sample.stem, names(line))

    def test_every_rule_has_a_bad_sample(self) -> None:
        samples = {sample.stem for sample in (SAMPLES / "bad").glob("*.txt")}
        self.assertEqual({check.name for check in RULES}, samples)

    def test_good_samples_pass(self) -> None:
        for sample in sorted((SAMPLES / "good").glob("*.txt")):
            with self.subTest(sample=sample.name):
                self.assertEqual(set(), names(sample.read_text(encoding="utf-8")))

    def test_design_values_are_allowed_in_the_design_module(self) -> None:
        self.assertEqual(set(), names("val gap = 12.dp", "core/design/src/main/kotlin/Sizes.kt"))

    def test_a_file_of_more_than_400_lines_fails(self) -> None:
        self.assertEqual(set(), names("val a = 1\n" * 400))
        self.assertEqual({"long-file"}, names("val a = 1\n" * 401))

    def test_the_app_may_need_every_feature(self) -> None:
        self.assertEqual(set(), names('implementation(project(":feature:chat"))', "app/build.gradle.kts"))


if __name__ == "__main__":
    unittest.main()
