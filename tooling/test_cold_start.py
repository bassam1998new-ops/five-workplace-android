"""Proves that the cold start check reads what Android prints. Run: python3 tooling/test_cold_start.py"""

import unittest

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


if __name__ == "__main__":
    unittest.main()
