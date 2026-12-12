#!/usr/bin/env python3
"""Uygulama simgelerini (PNG) üretir. Gereksinim: Pillow. Çıktı: app/src/main/res/mipmap-* ve drawable-*"""
import os, sys
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res")
S = 4  # süper örnekleme


def bez(p0, p1, p2, p3, n=24):
    out = []
    for i in range(n + 1):
        t = i / n
        a = (1 - t) ** 3
        b = 3 * (1 - t) ** 2 * t
        c = 3 * (1 - t) * t ** 2
        d = t ** 3
        out.append((a * p0[0] + b * p1[0] + c * p2[0] + d * p3[0], a * p0[1] + b * p1[1] + c * p2[1] + d * p3[1]))
    return out


def shield_points(cx, cy, w, h):
    """cx,cy merkez; w,h kalkan boyutu."""
    x0, y0 = cx - w / 2, cy - h / 2
    def P(u, v):
        return (x0 + u * w, y0 + v * h)
    pts = [P(0.5, 0.0), P(1.0, 0.18), P(1.0, 0.5)]
    pts += bez(P(1.0, 0.5), P(1.0, 0.78), P(0.78, 0.93), P(0.5, 1.0))[1:]
    pts += bez(P(0.5, 1.0), P(0.22, 0.93), P(0.0, 0.78), P(0.0, 0.5))[1:]
    pts += [P(0.0, 0.18)]
    return pts


def icon(size):
    W = size * S
    im = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    r = int(W * 0.225)
    d.rounded_rectangle((0, 0, W - 1, W - 1), radius=r, fill=(10, 14, 12, 255))
    # hafif yeşil ışıma
    glow = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse((W * 0.15, W * 0.1, W * 0.85, W * 0.8), fill=(34, 197, 94, 46))
    im = Image.alpha_composite(im, glow)
    mask = Image.new("L", (W, W), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, W - 1, W - 1), radius=r, fill=255)
    im.putalpha(mask)
    d = ImageDraw.Draw(im)
    pts = shield_points(W / 2, W * 0.5, W * 0.52, W * 0.6)
    d.polygon(pts, fill=(34, 197, 94, 255))
    inner = shield_points(W / 2, W * 0.5, W * 0.52 * 0.78, W * 0.6 * 0.78)
    d.polygon(inner, fill=(10, 14, 12, 255))
    # onay işareti
    c = [(W * 0.40, W * 0.50), (W * 0.47, W * 0.575), (W * 0.61, W * 0.42)]
    d.line(c, fill=(34, 197, 94, 255), width=int(W * 0.05), joint="curve")
    for p in (c[0], c[2]):
        d.ellipse((p[0] - W * 0.025, p[1] - W * 0.025, p[0] + W * 0.025, p[1] + W * 0.025), fill=(34, 197, 94, 255))
    return im.resize((size, size), Image.LANCZOS)


def stat(size):
    W = size * S
    im = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    pts = shield_points(W / 2, W / 2, W * 0.78, W * 0.9)
    d.polygon(pts, fill=(255, 255, 255, 255))
    c = [(W * 0.32, W * 0.5), (W * 0.45, W * 0.63), (W * 0.69, W * 0.36)]
    # onay işaretini şeffaf oyuk olarak aç
    hole = Image.new("L", (W, W), 255)
    hd = ImageDraw.Draw(hole)
    hd.line(c, fill=0, width=int(W * 0.1), joint="curve")
    for p in (c[0], c[2]):
        hd.ellipse((p[0] - W * 0.05, p[1] - W * 0.05, p[0] + W * 0.05, p[1] + W * 0.05), fill=0)
    a = im.getchannel("A")
    from PIL import ImageChops
    im.putalpha(ImageChops.multiply(a, hole))
    return im.resize((size, size), Image.LANCZOS)


for dpi, px in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
    p = os.path.join(ROOT, "mipmap-" + dpi)
    os.makedirs(p, exist_ok=True)
    icon(px).save(os.path.join(p, "ic_launcher.png"))
for dpi, px in (("mdpi", 24), ("xhdpi", 48)):
    p = os.path.join(ROOT, "drawable-" + dpi)
    os.makedirs(p, exist_ok=True)
    stat(px).save(os.path.join(p, "ic_stat.png"))
icon(512).save(os.path.join(ROOT, "..", "..", "..", "..", "docs-icon-512.png")) if "--store" in sys.argv else None
print("simgeler üretildi")
