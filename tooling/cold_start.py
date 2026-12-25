"""Measures how long the installed app takes to its first page, and fails above the limit in SPEC.md section 19."""

import re
import statistics
import subprocess
import sys

APP = "space.thefive.workplace"
LIMIT_MS = 2000
RUNS = 7


def adb(*command: str) -> str:
    return subprocess.run(["adb", "shell", *command], check=True, capture_output=True, text=True).stdout


def launch_time(output: str) -> int:
    """Reads what `am start -W` prints. A start that was not cold does not count as one."""
    if "Status: ok" not in output or "LaunchState: COLD" not in output:
        raise ValueError(f"not a cold start:\n{output}")
    return int(re.search(r"^TotalTime: (\d+)$", output, re.MULTILINE)[1])


def main() -> int:
    times = []
    for _ in range(RUNS):
        adb("am", "force-stop", APP)
        times.append(launch_time(adb("am", "start", "-W", "-n", f"{APP}/.MainActivity")))
    middle = statistics.median(times)
    print(f"cold start: {middle:.0f} ms, the middle of {times}, limit {LIMIT_MS} ms")
    return 0 if middle < LIMIT_MS else 1


if __name__ == "__main__":
    sys.exit(main())
