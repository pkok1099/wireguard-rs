#!/usr/bin/env python3
"""Inline Google Fonts (latin subsets) + the WireGuard icon into each draft,
so the HTML opens with no network at all. No external deps."""
import base64, re, sys, urllib.request
from pathlib import Path

UA = ("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
ROOT = Path(__file__).resolve().parent
ICON = ROOT / "assets" / "wireguard-icon.png"
icon_b64 = base64.b64encode(ICON.read_bytes()).decode()
ICON_URI = "data:image/png;base64," + icon_b64

LINK_RE = re.compile(r'<link[^>]*fonts\.googleapis\.com[^>]*>', re.I)
FAMILY_RE = re.compile(r'family=([^&]+)')


def fetch(url):
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    return urllib.request.urlopen(req, timeout=30).read().decode()


def latin_faces(families):
    css = fetch("https://fonts.googleapis.com/css2?family=%s&display=swap" % "&family=".join(families))
    blocks = re.findall(r'/\*\s*([a-z0-9\-\[\]]+)\s*\*/\s*(@font-face\s*\{.*?\})', css, re.S)
    out = []
    for _, block in blocks:
        if "latin" not in _:          # keep latin + latin-ext only
            continue
        m = re.search(r'url\((https://[^)]+\.woff2)\)', block)
        if not m:
            continue
        data = urllib.request.urlopen(
            urllib.request.Request(m.group(1), headers={"User-Agent": UA}), timeout=30).read()
        uri = "data:font/woff2;base64," + base64.b64encode(data).decode()
        out.append(block.replace(m.group(1), uri))
    return "\n".join(out)


def inline(path):
    html = path.read_text()
    links = LINK_RE.findall(html)
    families = []
    for l in links:
        m = FAMILY_RE.search(l.replace("&amp;", "&"))
        if m:
            families.append(m.group(1))
    faces = latin_faces(families) if families else ""
    style = '<style id="inlined-fonts">\n%s\n</style>' % faces
    html = LINK_RE.sub("", html)
    html = html.replace("</head>", style + "\n</head>")
    html = html.replace('src="../assets/wireguard-icon.png"', 'src="%s"' % ICON_URI)
    path.write_text(html)
    print("%-14s %6.1f KB  families=%s" % (path.name, len(html) / 1024, len(families)))


if __name__ == "__main__":
    for p in sorted((ROOT / "design-demos").glob("dir-*.html")):
        inline(p)
