#!/usr/bin/env python3

import re
import sys
from pathlib import Path

FORBIDDEN_PATTERNS = {
    "System.out.println": re.compile(r"\bSystem\s*\.\s*out\s*\.\s*println\s*\("),
    "wildcard import": re.compile(r"^\s*import\s+[\w.]+\.\*\s*;", re.MULTILINE),
    "Lombok import": re.compile(r"^\s*import\s+lombok\.", re.MULTILINE),
    "Lombok annotation": re.compile(
        r"^\s*@(Data|Builder|Getter|Setter|RequiredArgsConstructor)\b",
        re.MULTILINE,
    ),
}


def main(arguments: list[str]) -> int:
    if not arguments:
        print("Usage: check-java-rules.py <Java-file> [<Java-file> ...]")
        return 2

    violations_found = False

    for argument in arguments:
        path = Path(argument)
        if not path.is_file() or path.suffix != ".java":
            print(f"Not a Java file: {path}")
            violations_found = True
            continue

        content = path.read_text(encoding="utf-8")
        for rule_name, pattern in FORBIDDEN_PATTERNS.items():
            for match in pattern.finditer(content):
                line_number = content.count("\n", 0, match.start()) + 1
                print(f"{path}:{line_number}: forbidden {rule_name}")
                violations_found = True

    if violations_found:
        return 1

    print("No configured Java-style violations found.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))