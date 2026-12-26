"""Proves that the cold start check reads what Android prints. Run: python3 tooling/test_cold_start.py"""

import contextlib
import io
import itertools
import unittest
from unittest import mock

import cold_start

PRINTED = """Starting: Intent { cmp=space.thefive.workplace/.MainActivity }
Status: ok
LaunchState: COLD
Activity: space.thefive.workplace/.MainActivity
TotalTime: 812
WaitTime: 815
Complete
"""


class LaunchTime(unittest.TestCase):
    def test_reads_the_total_time(self):
        self.assertEqual(cold_start.launch_time(PRINTED), 812)

    def test_refuses_a_warm_start_and_a_failed_one(self):
        for broken in (PRINTED.replace("COLD", "WARM"), PRINTED.replace("ok", "timeout")):
            with self.assertRaises(ValueError):
                cold_start.launch_time(broken)


class IdleShare(unittest.TestCase):
    def test_counts_only_what_happened_between_the_readings(self):
        before = "cpu  100 0 100 700 100 0 0 0 0 0\ncpu0 1 1 1 1 1 1 1 1 1 1\n"
        after = "cpu  130 0 110 740 120 0 0 0 0 0\ncpu0 1 1 1 1 1 1 1 1 1 1\n"
        self.assertAlmostEqual(cold_start.idle_share(before, after), 0.6)


class Rest(unittest.TestCase):
    def measured(self, shares):
        """What main() returns and how often it starts the app, on a phone with these free shares in turn."""
        clock = iter(range(0, 100_000, cold_start.REST_SECONDS))
        calls = []

        def adb(*command):
            calls.append(command)
            return PRINTED

        with (
            mock.patch.object(cold_start, "adb", adb),
            mock.patch.object(cold_start, "idle_share", side_effect=shares),
            mock.patch.object(cold_start.time, "sleep"),
            mock.patch.object(cold_start.time, "monotonic", lambda: next(clock)),
            contextlib.redirect_stdout(io.StringIO()),
        ):
            result = cold_start.main()
        return result, sum(command[:2] == ("am", "start") for command in calls)

    def test_measures_once_the_phone_stays_at_rest(self):
        self.assertEqual(self.measured([0.1, 0.9, 0.9, 0.2, 0.9, 0.9, 0.9]), (0, cold_start.RUNS))

    def test_fails_without_measuring_when_the_phone_never_rests(self):
        self.assertEqual(self.measured(itertools.repeat(0.1)), (1, 0))


if __name__ == "__main__":
    unittest.main()
