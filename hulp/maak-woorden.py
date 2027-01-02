#!/usr/bin/env python3
"""Maakt app/src/main/assets/woorden.tsv vanuit hulp/woorden.tsv en FrequencyWords (CC-BY-SA 4.0).

Gebruik:
    python3 hulp/maak-woorden.py
    python3 hulp/maak-woorden.py --freq-dir /pad/naar/FrequencyWords/content/2018
    python3 hulp/maak-woorden.py --test-kaal
"""
from __future__ import annotations

import argparse
import sys
import tempfile
import unicodedata
import urllib.request
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
IN_FILE = ROOT / "hulp" / "woorden.tsv"
GEEN_H = {r.strip() for r in (ROOT / "hulp" / "geen-h.txt").read_text("utf-8").splitlines() if r.strip() and not r.startswith("#")}
OUT_FILE = ROOT / "app" / "src" / "main" / "assets" / "woorden.tsv"

ZONDER_SPATIES = {"zh", "yue", "ja", "th", "lo", "km", "my"}

FREQ_BASE = "https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018"
FREQ_LANGS = [
    "af", "ar", "bg", "bn", "br", "bs", "ca", "cs", "da", "de", "el", "en", "eo", "es", "et", "eu",
    "fa", "fi", "fr", "gl", "he", "hi", "hr", "hu", "hy", "id", "is", "it", "ja", "ka", "kk", "ko",
    "lt", "lv", "mk", "ml", "ms", "nl", "no", "pl", "pt", "pt_br", "ro", "ru", "si", "sk", "sl", "sq",
    "sr", "sv", "ta", "te", "th", "tl", "tr", "uk", "ur", "vi", "zh_cn", "zh_tw",
]


def kaal(tekst: str) -> str:
    """Normaliseert tekst en woorden identiek aan nl.ltc.blokker.kern.Kaal.kaal."""
    s = unicodedata.normalize("NFKC", tekst).lower()
    out: list[str] = []
    strip_mn = False
    for ch in s:
        o = ord(ch)
        if (0x0041 <= o <= 0x024F) or (0x1E00 <= o <= 0x1EFF) or (0x0370 <= o <= 0x03FF) or (0x1F00 <= o <= 0x1FFF):
            strip_mn = True
            for c in unicodedata.normalize("NFD", ch):
                if unicodedata.category(c) == "Mn":
                    continue
                if c == "\u0131":
                    out.append("i")
                else:
                    out.append(c)
        elif unicodedata.category(ch) == "Mn":
            if strip_mn:
                continue
            if (
                (0x0610 <= o <= 0x061A)
                or (0x064B <= o <= 0x065F)
                or o == 0x0670
                or (0x06D6 <= o <= 0x06DC)
                or (0x06DF <= o <= 0x06E4)
                or o in (0x06E7, 0x06E8)
                or (0x06EA <= o <= 0x06ED)
            ):
                continue
            if ch == "\u0901":
                out.append("\u0902")
            elif ch == "\u093C":
                continue
            else:
                out.append(ch)
        else:
            strip_mn = False
            if ch == "\u0640":
                continue
            elif ch in ("\u0623", "\u0625", "\u0622"):
                out.append("\u0627")
            elif ch in ("\u0649", "\u06CC"):
                out.append("\u064A")
            elif ch == "\u0629":
                out.append("\u0647")
            elif ch == "\u06A9":
                out.append("\u0643")
            else:
                out.append(ch)
    return "".join(out).strip()


# Woorden uit de islamitische rechtsleer (fiqh): nooit in H, B, S of Z
FIQH = {
    kaal(x)
    for x in [
        "nikah", "nikoh", "nikax", "نكاح", "نکاح", "الزواج", "زواج",
        "jima", "jimaa", "جماع", "الجماع", "meujimak", "meujimakhi",
        "zina", "zinah", "زنا", "زناء", "الزنا", "zinë", "zinə", "zinêkar", "mzinzi", "mazinaci", "mazinaciya",
        "hayd", "haid", "haidh", "hayz", "حيض", "الحيض", "حیض",
        "awra", "awrah", "aurat", "avret", "عورة", "عورت",
        "ghusl", "ghusul", "غسل",
        "janaba", "janabah", "junub", "جنابة", "جنب",
        "nifas", "نفاس",
        "iddah", "idda", "عدة",
        "mahram", "محرم", "محارم",
        "hijab", "حجاب", "jilbab", "جلباب",
        "taharah", "tahara", "طهارة",
        "istinja", "استنجاء",
        "ihtilam", "احتلام",
        "wudu", "wudhu", "وضوء",
        "farj", "farji", "فرج",
        "qadhf", "قذف",
        "mutah", "متعة",
    ]
}

KAAL_VECTORS = [
    ("çıplak kadınlar", "ciplak kadinlar"),
    ("İstanbul", "istanbul"),
    ("γυμνές γυναίκες", "γυμνες γυναικες"),
    ("नंगी लड़कियां", "नंगी लडकियां"),
    ("लड़कियाँ", "लडकियां"),
    ("إَبَاحِيَّة", "اباحيه"),
    ("أفلام", "افلام"),
    ("آلة", "اله"),
    ("ننگی عورتیں", "ننگي عورتيں"),
    ("کـتاب", "كتاب"),
    ("phim khiêu dâm", "phim khieu dam"),
    ("địt", "đit"),
    ("meztelen nők", "meztelen nok"),
    ("nahé ženy", "nahe zeny"),
    ("голые женщины", "голые женщины"),
    ("голі жінки", "голі жінки"),
    ("裸の女性", "裸の女性"),
    ("色情视频", "色情视频"),
    ("ผู้หญิงเปลือย", "ผู้หญิงเปลือย"),
    ("እርቃን ሴቶች", "እርቃን ሴቶች"),
    ("შიშველი ქალები", "შიშველი ქალები"),
    ("ＰＯＲＮ ＶＩＤＥＯ", "porn video"),
]


def test_kaal() -> None:
    fouten = 0
    for invoer, verwacht in KAAL_VECTORS:
        uit = kaal(invoer)
        if uit != verwacht:
            print(f"FOUT kaal({invoer!r}): verwacht {verwacht!r}, kreeg {uit!r}", file=sys.stderr)
            fouten += 1
    if fouten:
        sys.exit(1)
    print(f"OK kaal(): {len(KAAL_VECTORS)}/{len(KAAL_VECTORS)} gelijk")


def laad_freq_woorden(freq_dir: Path | None) -> dict[str, set[str]]:
    uit: dict[str, set[str]] = defaultdict(set)
    if freq_dir is not None and freq_dir.is_dir():
        for d in sorted(freq_dir.iterdir()):
            if not d.is_dir() or d.name in ("ze_en", "ze_zh"):
                continue
            taal = "pt" if d.name == "pt_br" else ("zh" if d.name in ("zh_cn", "zh_tw") else d.name)
            pad = d / f"{d.name}_50k.txt"
            if not pad.exists():
                pad = d / f"{d.name}_full.txt"
            if not pad.exists():
                continue
            with pad.open(encoding="utf-8", errors="ignore") as f:
                for i, line in enumerate(f):
                    if i >= 5000:
                        break
                    delen = line.split()
                    if delen:
                        w = kaal(delen[0])
                        if w:
                            uit[taal].add(w)
        return uit

    cache = Path(tempfile.gettempdir()) / "ltc-freqwords-2018"
    cache.mkdir(parents=True, exist_ok=True)
    for naam in FREQ_LANGS:
        if naam in ("ze_en", "ze_zh"):
            continue
        taal = "pt" if naam == "pt_br" else ("zh" if naam in ("zh_cn", "zh_tw") else naam)
        lokaal = cache / f"{naam}.txt"
        if not lokaal.exists():
            data = None
            for suffix in ("_50k.txt", "_full.txt"):
                url = f"{FREQ_BASE}/{naam}/{naam}{suffix}"
                try:
                    data = urllib.request.urlopen(url, timeout=20).read().decode("utf-8", "ignore")
                    break
                except Exception:
                    continue
            if data is None:
                continue
            lines = data.splitlines()[:5000]
            lokaal.write_text("\n".join(lines) + "\n", encoding="utf-8")
        for line in lokaal.read_text(encoding="utf-8", errors="ignore").splitlines()[:5000]:
            delen = line.split()
            if delen:
                w = kaal(delen[0])
                if w:
                    uit[taal].add(w)
    return uit


def bouw(in_pad: Path, out_pad: Path, freq_dir: Path | None) -> None:
    ruw: list[tuple[str, str, str, str]] = []
    for nr, regel in enumerate(in_pad.read_text(encoding="utf-8").splitlines(), 1):
        if not regel.strip() or regel.startswith("#"):
            continue
        delen = regel.split("\t")
        if len(delen) != 4:
            raise ValueError(f"Regel {nr} heeft geen 4 kolommen: {regel!r}")
        taal, soort, woord, bron = [d.strip() for d in delen]
        if soort not in ("H", "B", "S", "V", "P", "G", "Z"):
            raise ValueError(f"Onbekende soort op regel {nr}: {soort!r}")
        if soort in ("H", "Z") and bron == "eigen":
            raise ValueError(f"Verboden: bron=eigen voor {soort} op regel {nr}: {regel!r}")
        w = kaal(woord)
        if not w:
            continue
        if soort in ("H", "B", "S", "Z") and w in FIQH:
            raise ValueError(f"Fiqh-woord in {soort} op regel {nr}: {taal} {woord!r}")
        if soort == "H" and w in GEEN_H:
            raise ValueError(f"Staat in geen-h.txt, dus geen H, regel {nr}: {taal} {woord!r}")
        if taal in ZONDER_SPATIES and soort in ("B", "S") and len(w) < 2:
            raise ValueError(f"B/S te kort in spatievrije taal op regel {nr}: {taal} {soort} {w!r}")
        ruw.append((taal, soort, w, bron))

    # Verzamel talen per (soort, woord) en alle internationale '*' woorden
    ster_woorden = {(s, w) for (t, s, w, _b) in ruw if t == "*"}
    talen_per_soort_woord: dict[tuple[str, str], set[str]] = defaultdict(set)
    h_per_taal: dict[str, set[str]] = defaultdict(set)
    for t, s, w, _b in ruw:
        talen_per_soort_woord[(s, w)].add(t)
        if s == "H":
            h_per_taal[t].add(w)

    freq = laad_freq_woorden(freq_dir)
    print(f"FrequencyWords talen geladen: {len(freq)}")

    resultaat: dict[tuple[str, str, str], int] = {}
    h_naar_z = 0
    z_weg = 0
    bs_botst = 0

    for t, s, w, _b in ruw:
        # Een Z-woord staat in dezelfde taal niet tegelijk als H
        if s == "Z" and w in h_per_taal[t]:
            continue

        # Internationale '*' woorden botsen nooit, en V/P/G controleren we niet
        botst = False
        if t != "*" and s in ("H", "Z", "B", "S") and (s, w) not in ster_woorden:
            eigen_talen = talen_per_soort_woord[(s, w)]
            # Alleen enkele woorden (zonder spaties) kunnen botsen met FrequencyWords-lijsten
            if " " not in w:
                for flang, fset in freq.items():
                    if flang not in eigen_talen and w in fset:
                        botst = True
                        break

        if botst:
            if s == "H":
                h_naar_z += 1
                if w not in h_per_taal[t]:
                    resultaat[(t, "Z", w)] = 0
            elif s == "Z":
                z_weg += 1
                continue
            else:  # B of S
                bs_botst += 1
                key = (t, s, w)
                resultaat[key] = max(resultaat.get(key, 0), 1)
        else:
            key = (t, s, w)
            resultaat[key] = max(resultaat.get(key, 0), 0)

    # Zorg dat een woord niet zowel H als Z is in dezelfde taal (bv. na botsing)
    h_eind = {(t, w) for (t, s, w) in resultaat if s == "H"}
    gesorteerd = sorted(
        ((t, s, w, b) for (t, s, w), b in resultaat.items() if not (s == "Z" and (t, w) in h_eind)),
        key=lambda x: (x[0], x[1], x[2]),
    )

    out_pad.parent.mkdir(parents=True, exist_ok=True)
    with out_pad.open("w", encoding="utf-8", newline="\n") as f:
        for t, s, w, b in gesorteerd:
            f.write(f"{t}\t{s}\t{w}\t{b}\n")

    talen = sorted({t for (t, _s, _w, _b) in gesorteerd if t != "*"})
    per_soort = {s: sum(1 for (_t, ss, _w, _b) in gesorteerd if ss == s) for s in "HBSVPGZ"}
    onvolledig = []
    for l in talen:
        c = {s: sum(1 for (t, ss, _w, _b) in gesorteerd if t == l and ss == s) for s in "HBSVPGZ"}
        if c["H"] < 2 or c["B"] < 1 or c["S"] < 1 or c["V"] < 2 or c["P"] < 4:
            onvolledig.append((l, c))

    print(f"Geschreven: {len(gesorteerd)} rijen, {len(talen)} talen -> {out_pad}")
    print(f"Grootte: {out_pad.stat().st_size} bytes")
    print(f"Per soort: {per_soort}")
    print(f"Botsingen: H->Z={h_naar_z}, Z weg={z_weg}, B/S botst=1={bs_botst}")
    print(f"Onvolledige talen (<2H/1B/1S/2V/4P): {len(onvolledig)}")
    for l, c in onvolledig:
        print(f"  {l:4s}: {c}")


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("--freq-dir", type=Path, default=None, help="Map FrequencyWords/content/2018")
    p.add_argument("--test-kaal", action="store_true", help="Controleer kaal() testvectoren")
    p.add_argument("--in", dest="in_pad", type=Path, default=IN_FILE)
    p.add_argument("--out", dest="out_pad", type=Path, default=OUT_FILE)
    args = p.parse_args()
    if args.test_kaal:
        test_kaal()
        return
    bouw(args.in_pad, args.out_pad, args.freq_dir)


if __name__ == "__main__":
    main()
