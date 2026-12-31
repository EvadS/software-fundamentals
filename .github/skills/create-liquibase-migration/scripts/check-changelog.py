#!/usr/bin/env python3

import re
import sys
from pathlib import Path

REQUIRED_PATTERNS = {
    "databaseChangeLog declaration": re.compile(r"(?m)^\s*databaseChangeLog\s*:"),
    "changeSet declaration": re.compile(r"(?m)^\s*-\s*changeSet\s*:"),
    "changeSet id": re.compile(r"(?m)^\s+id\s*:\s*\S+"),
    "changeSet author": re.compile(r"(?m)^\s+author\s*:\s*\S+"),
    "rollback section": re.compile(r"(?m)^\s+rollback\s*:"),
}


def main(arguments: list[str]) -> int:
    if len(arguments) != 1:
        print("Usage: check-changelog.py <changeset-yaml-file>")
        return 2

    path = Path(arguments[0])
    if not path.is_file():
        print(f"File not found: {path}")
        return 2

    content = path.read_text(encoding="utf-8")
    missing = [
        label
        for label, pattern in REQUIRED_PATTERNS.items()
        if pattern.search(content) is None
    ]

    if missing:
        for label in missing:
            print(f"{path}: missing {label}")
        return 1

    print(f"{path}: required changeset markers found.")
    print("This check does not validate YAML syntax or execute Liquibase.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))