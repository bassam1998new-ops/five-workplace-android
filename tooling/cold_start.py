"""Measures how long the installed app takes to its first page, and fails above the limit in SPEC.md section 19."""

import re
import statistics
import subprocess
import sys
import time

APP = "space.thefive.workplace"
LIMIT_MS = 2000
RUNS = 7

# A phone that has just started is busy with itself for minutes, and would be measured instead of the app.
REST_SHARE = 0.7
REST_CHECKS = 3
REST_SECONDS = 5
REST_LIMIT_SECONDS = 600


def adb(*command: str) -> str:
    return subprocess.run(["adb", "shell", *command], check=True, capture_output=True, text=True).stdout


def launch_time(output: str) -> int:
    """Reads what `am start -W` prints. A start that was not cold does not count as one."""
    if "Status: ok" not in output or "LaunchState: COLD" not in output:
        raise ValueError(f"not a cold start:\n{output}")
    return int(re.search(r"^TotalTime: (\d+)$", output, re.MULTILINE)[1])


def idle_share(before: str, after: str) -> float:
    """How much of the processors was free between two readings of /proc/stat."""
    first, second = ([int(part) for part in reading.splitlines()[0].split()[1:9]] for reading in (before, after))
    spent = [new - old for old, new in zip(first, second)]
    return (spent[3] + spent[4]) / sum(spent)


def wait_for_rest() -> bool:
    """Waits until the phone is at rest in several readings in a row. False when it never comes to rest."""
    start = time.monotonic()
    calm = 0
    before = adb("cat", "/proc/stat")
    while time.monotonic() - start < REST_LIMIT_SECONDS:
        time.sleep(REST_SECONDS)
        after = adb("cat", "/proc/stat")
        share = idle_share(before, after)
        print(f"{time.monotonic() - start:4.0f} s: {share:.0%} of the phone is free", flush=True)
        calm = calm + 1 if share >= REST_SHARE else 0
        if calm == REST_CHECKS:
            return True
        before = after
    return False


def main() -> int:
    if not wait_for_rest():
        print(f"the phone did not come to rest in {REST_LIMIT_SECONDS} s, so nothing was measured")
        return 1
    times = []
    for _ in range(RUNS):
        adb("am", "force-stop", APP)
        times.append(launch_time(adb("am", "start", "-W", "-n", f"{APP}/.MainActivity")))
    middle = statistics.median(times)
    print(f"cold start: {middle:.0f} ms, the middle of {times}, limit {LIMIT_MS} ms")
    return 0 if middle < LIMIT_MS else 1


if __name__ == "__main__":
    sys.exit(main())
