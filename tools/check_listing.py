"""Проверка лимитов текстов карточки Google Play: название ≤ 30, краткое ≤ 80, полное ≤ 4000.

Запуск из корня проекта: python -I tools/check_listing.py
Берёт первые три раздела «## ...» каждого файла store/listing/*.md: название, краткое, полное.
"""
import glob
import re
import sys

LIMITS = (("название", 30), ("краткое", 80), ("полное", 4000))


def sections(text: str):
    parts = re.split(r"^## .*$", text, flags=re.M)[1:]
    return [p.strip() for p in parts]


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8")
    bad = 0
    for path in sorted(glob.glob("store/listing/*.md")):
        secs = sections(open(path, encoding="utf-8").read())
        if len(secs) < 3:
            print(f"{path}: меньше трёх разделов")
            bad += 1
            continue
        for (name, limit), body in zip(LIMITS, secs[:3]):
            n = len(body)
            ok = n <= limit
            print(f"{path}: {name} {n}/{limit} {'OK' if ok else 'ПРЕВЫШЕНИЕ'}")
            bad += 0 if ok else 1
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
