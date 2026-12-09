"""Строит частотный словарь новой латиницы из текстового корпуса (старая латиница).

Запуск:  python -I tools/build_dictionary.py <corpus.txt> <out_dir> [min_count]

Выход (в out_dir, вне репозитория):
  words.tsv        слово<TAB>частота, по убыванию частоты, только слова с частотой >= min_count
  review.csv       топ-10000 слов для проверки носителем (слово, частота, старая форма, пометка)
  report.txt       статистика и что отброшено

Правила oldToNew повторяют TextConverter.oldToNew (Kotlin): sh->ş, ch->ç, o'->ö, g'->ğ,
апостроф между буквами -> ʼ. Отличие от Kotlin: shh/chh читается как s+h (mashhur), а не ş+h.
Таблица исключений (UzAutoConvert.EXCEPTIONS) пока пуста. Такие слова помечаются в review.csv как "?".
"""
import collections
import csv
import os
import re
import sys

APOS = "ʻʼ‘’`´'"
VOWELS = set("aeiouö")
# c и w вне ç не входят в новый алфавит: это бренды и латиница (facebook, huawei), в словарь не берём
ALLOWED = re.compile(r"^[abdefghijklmnopqrstuvxyzöğşçʼ]+$")


def old_to_new(w: str) -> str:
    out = []
    i = 0
    while i < len(w):
        c = w[i]
        n = w[i + 1] if i + 1 < len(w) else ""
        if n and c == "s" and n == "h" and w[i + 2:i + 3] != "h":   # mashhur: s + h, не ş
            out.append("ş"); i += 2; continue
        if n and c == "c" and n == "h":
            out.append("ç"); i += 2; continue
        if n and c == "o" and n in APOS:
            out.append("ö"); i += 2; continue
        if n and c == "g" and n in APOS:
            out.append("ğ"); i += 2; continue
        if c in APOS and i > 0 and w[i - 1].isalpha() and n.isalpha():
            out.append("ʼ")
        else:
            out.append(c)
        i += 1
    return "".join(out)


def suspicious(old: str) -> bool:
    # sh/ch перед ещё одной h (mashhur): правило s+h применено, носитель должен подтвердить
    return bool(re.search(r"[sc]hh", old))


def main() -> None:
    sys.stdout.reconfigure(encoding="utf-8")
    corpus, out_dir = sys.argv[1], sys.argv[2]
    min_count = int(sys.argv[3]) if len(sys.argv) > 3 else 3
    os.makedirs(out_dir, exist_ok=True)

    text = open(corpus, encoding="utf-8").read().lower()
    tokens = re.findall(r"[a-z" + re.escape(APOS) + r"]+", text)
    old_counts = collections.Counter(t.strip(APOS) for t in tokens)
    old_counts.pop("", None)

    new_counts = collections.Counter()
    old_form = {}
    flagged = set()
    for old, n in old_counts.items():
        new = old_to_new(old)
        new_counts[new] += n
        if new not in old_form or old_counts[old_form[new]] < n:
            old_form[new] = old
        if suspicious(old):
            flagged.add(new)

    dropped = collections.Counter()
    kept = {}
    for w, n in new_counts.items():
        if n < min_count:
            dropped["rare"] += 1
        elif not ALLOWED.match(w):
            dropped["bad_chars"] += 1
        elif not any(ch in VOWELS for ch in w):
            dropped["no_vowel"] += 1
        elif re.search(r"(.)\1\1", w):
            dropped["triple_letter"] += 1
        elif len(w) > 30:
            dropped["too_long"] += 1
        else:
            kept[w] = n

    ranked = sorted(kept.items(), key=lambda kv: (-kv[1], kv[0]))
    with open(os.path.join(out_dir, "words.tsv"), "w", encoding="utf-8", newline="\n") as f:
        for w, n in ranked:
            f.write(f"{w}\t{n}\n")
    with open(os.path.join(out_dir, "review.csv"), "w", encoding="utf-8-sig", newline="") as f:
        wr = csv.writer(f)
        wr.writerow(["rank", "word", "count", "old_form", "convert_check", "native_ok(y/n)", "correction"])
        for i, (w, n) in enumerate(ranked[:10000], 1):
            wr.writerow([i, w, n, old_form[w], "?" if w in flagged else "", "", ""])

    total = sum(kept.values())
    all_total = sum(new_counts.values())
    with open(os.path.join(out_dir, "report.txt"), "w", encoding="utf-8") as f:
        f.write(f"min_count={min_count}\n")
        f.write(f"unique before filters: {len(new_counts)}\n")
        f.write(f"kept: {len(kept)} ({total / all_total:.1%} of tokens)\n")
        f.write(f"dropped: {dict(dropped)}\n")
        f.write(f"flagged for conversion check (in kept): {sum(1 for w in kept if w in flagged)}\n")
        letters = collections.Counter(ch for w in kept for ch in w)
        f.write("letters: " + " ".join(f"{k}:{v}" for k, v in sorted(letters.items())) + "\n")
    print(open(os.path.join(out_dir, "report.txt"), encoding="utf-8").read())


if __name__ == "__main__":
    main()
