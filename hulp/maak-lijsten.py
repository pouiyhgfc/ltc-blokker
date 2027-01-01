#!/usr/bin/env python3
"""Maakt de lijsten die in de app zitten. Met "extra" erachter alleen de eigen lijst. Zelfde berekening als HashLijst.kt."""
import struct, sys, urllib.request
BRONNEN = {
    "oisd": "https://nsfw.oisd.nl/domainswild2",
    "hagezi": "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/wildcard/nsfw-onlydomains.txt",
    "doh": "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/wildcard/doh-onlydomains.txt",
}
def hash_(d):
    h = 0xcbf29ce484222325
    for b in d.encode(): h = ((h ^ b) * 0x100000001b3) & 0xffffffffffffffff
    return h - (1 << 64) if h >> 63 else h
def regel(r):
    d = r.split("#")[0].strip().lower().split()
    if not d: return None
    d = (d[1] if len(d) > 1 else d[0]).removeprefix("*.")
    return d if "." in d and not d[-1].isdigit() and "/" not in d else None
def haal(url):
    v = urllib.request.Request(url, headers={"User-Agent": "ltc-blokker"})
    return urllib.request.urlopen(v, timeout=120).read().decode("utf-8", "ignore").splitlines()
def schrijf(naam, hashes):
    with open(f"{sys.argv[1]}/{naam}.bin", "wb") as f:
        for h in sorted(hashes): f.write(struct.pack(">q", h))
    print(naam, len(hashes))
if "extra" not in sys.argv[2:]:
    lijsten = {n: {hash_(d) for d in map(regel, haal(u)) if d} for n, u in BRONNEN.items()}
    schrijf("achttien", lijsten["oisd"] | lijsten["hagezi"])
    schrijf("doh", lijsten["doh"])
# Zelf samengesteld: populaire sites die OISD en HaGeZi missen, los nagekeken bij 1.1.1.3 (zie docs/referenties.md)
schrijf("extra", {hash_(d) for d in map(regel, open(__file__.rsplit("/", 1)[0] + "/extra-sites.txt")) if d})
