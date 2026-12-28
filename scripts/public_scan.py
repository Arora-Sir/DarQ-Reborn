"""Fails when a tracked file holds data that must not be pushed to this public repository.

Run before every push:
    python scripts/public_scan.py
"""

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RULES = {
    "private network address": r"\b(?:100\.(?:6[4-9]|[7-9]\d|1[01]\d|12[0-7])|192\.168)\.\d{1,3}\.\d{1,3}\b",
    "email address": r"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.(?:com|me|org|net|in|io|dev)\b",
    "personal folder": r"\b[A-Za-z]:[\\/]+(?:Users|Study)[\\/]",
    "token or key": r"ghp_[A-Za-z0-9]{36}|github_pat_[A-Za-z0-9_]{22,}|AKIA[0-9A-Z]{16}|BEGIN [A-Z ]*PRIVATE KEY",
}
# NOTE: The public contact address, GitHub addresses and example addresses are meant to be public.
ALLOWED = re.compile(r"^contact@mohitarora\.me$|@users\.noreply\.github\.com$|@example\.(?:com|org)$|^git@github\.com$")


def main() -> int:
    listed = subprocess.run(["git", "ls-files", "-z"], cwd=ROOT, capture_output=True, check=True).stdout
    found = []
    for name in filter(None, listed.decode().split("\0")):
        try:
            lines = (ROOT / name).read_text(encoding="utf-8").splitlines()
        except (UnicodeDecodeError, FileNotFoundError):
            continue
        for number, line in enumerate(lines, 1):
            for label, pattern in RULES.items():
                # NOTE: Licences require third party authors to stay named in their copyright lines.
                if label == "email address" and "Copyright" in line:
                    continue
                if any(not ALLOWED.search(match) for match in re.findall(pattern, line)):
                    found.append(f"{name}:{number}: {label}")
    print("\n".join(found) or "public scan: clean")
    return 1 if found else 0


if __name__ == "__main__":
    sys.exit(main())
