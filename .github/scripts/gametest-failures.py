import xml.etree.ElementTree as ET
from pathlib import Path

REPORT = Path("build/gametest-results.xml")
OUTCOMES = (("failure", "error", "Gametest failed"), ("skipped", "warning", "Optional gametest failed"))


def one_line(text):
    return " ".join((text or "no message").split()).replace("%", "%25")


def main():
    if not REPORT.is_file():
        print(f"No gametest report at {REPORT}.")
        return
    try:
        cases = list(ET.parse(REPORT).getroot().iter("testcase"))
    except ET.ParseError as error:
        print(f"Gametest report at {REPORT} could not be read: {error}")
        return
    printed = 0
    for case in cases:
        for tag, level, title in OUTCOMES:
            for outcome in case.findall(tag):
                print(f"::{level} title={title}::{case.get('name')}: {one_line(outcome.get('message'))}")
                printed += 1
    if not printed:
        print(f"No failed gametests in {REPORT}.")


main()
