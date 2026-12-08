"""Проверка узбекских текстов в новой латинице (Ö Ğ Ş Ç ʼ).

Запуск: python -I tools/check_uz_text.py <файл> [маркер-начала-секции]

Ищет:
  * кириллицу внутри латинских слов (частая опечатка: русская «е», «с», «о» вместо латинских);
  * остатки старой латиницы: oʻ/o‘/o', gʻ/g‘/g', sh, ch (кроме английских слов из белого списка);
  * символ ü (его нет в новом алфавите).
"""
import re
import sys

ALLOW = {
    "google", "android", "keyboard", "sdk", "sdklari", "chrome", "whatsapp", "instagram", "telegram",
    "search", "switch", "english", "russian", "shift", "enter", "backspace", "tools", "check", "details",
    "mailto", "charset", "width", "children", "push",
}
APOS = "'‘’ʻʼ`´"


def main() -> int:
    # вывод в UTF-8 даже при перенаправлении в файл на Windows (иначе cp1251 не печатает ç, ş, ğ)
    sys.stdout.reconfigure(encoding="utf-8")
    path = sys.argv[1]
    marker = sys.argv[2] if len(sys.argv) > 2 else None
    text = open(path, encoding="utf-8").read()
    if marker:
        i = text.find(marker)
        if i < 0:
            print("маркер не найден:", marker)
            return 2
        text = text[i:]
    problems = 0
    for lineno, line in enumerate(text.splitlines(), 1):
        for m in re.finditer(r"[A-Za-zÀ-ɏʼʻ]*[Ѐ-ӿ]+[A-Za-zÀ-ɏ]*", line):
            if re.search(r"[A-Za-z]", m.group(0)):
                print(f"{lineno}: смесь кириллицы и латиницы: {m.group(0)!r}")
                problems += 1
        for w in re.findall(r"[A-Za-zÀ-ɏʼʻ'‘’`´]+", line):
            lw = w.lower()
            if lw in ALLOW:
                continue
            bad = re.search(r"[oOgG][" + re.escape(APOS) + r"]", w) or "ʻ" in w or re.search(r"sh|ch", lw) or "ü" in lw
            if bad:
                print(f"{lineno}: возможно старая латиница: {w}")
                problems += 1
    print("проблем:", problems)
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
