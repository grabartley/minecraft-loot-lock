import sys
import xml.etree.ElementTree as ET
from pathlib import Path

REPORT = Path(sys.argv[1] if len(sys.argv) > 1 else "build/gametest-results.xml")
OUTCOMES = (("failure", "error", "Gametest failed"), ("skipped", "warning", "Optional gametest failed"))


def one_line(text):
    return " ".join((text or "no message").split())


def main():
    if not REPORT.is_file():
        print(f"No gametest report at {REPORT}.")
        return
    for case in ET.parse(REPORT).getroot().iter("testcase"):
        for tag, level, title in OUTCOMES:
            for outcome in case.findall(tag):
                print(f"::{level} title={title}::{case.get('name')}: {one_line(outcome.get('message'))}")


main()
