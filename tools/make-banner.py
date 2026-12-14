#!/usr/bin/env python3
"""Gambar ilustrasi banner SlotMuse (slotmuse.jpg) dari nol dengan Pillow.

Mockup HP di kanan meniru tampilan asli aplikasi: daftar slot akun,
sakelar keep-alive, dan tombol Buka. Jalankan: python3 tools/make-banner.py
"""
from PIL import Image, ImageDraw, ImageFilter, ImageFont
import os

W, H = 1600, 900
INK = (18, 38, 63)
MUTED = (74, 99, 128)
ACCENT = (21, 101, 192)
ACCENT_SOFT = (210, 232, 248)
CARD = (255, 255, 255)

BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
REG = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"


def font(path, size):
    return ImageFont.truetype(path, size)


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


# --- latar gradien diagonal biru muda adem ---
img = Image.new("RGB", (W, H))
px = img.load()
top, bottom = (222, 240, 252), (147, 197, 240)
for y in range(H):
    for x in range(0, W, 4):
        c = lerp(top, bottom, (x / W * 0.45 + y / H * 0.55))
        for dx in range(4):
            if x + dx < W:
                px[x + dx, y] = c
img = img.convert("RGBA")
d = ImageDraw.Draw(img, "RGBA")

# lingkaran dekoratif
for (cx, cy, r, a) in [(140, 120, 210, 46), (1510, 90, 260, 40),
                       (1450, 830, 300, 34), (90, 850, 180, 40),
                       (820, 60, 110, 30)]:
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(255, 255, 255, a))
# titik-titik grid kiri bawah
for gx in range(690, 1000, 44):
    for gy in range(660, 850, 44):
        d.ellipse([gx, gy, gx + 9, gy + 9], fill=(21, 101, 192, 70))

# --- teks kiri ---
icon_path = os.path.join(os.path.dirname(__file__), "..", "res",
                         "mipmap-xxxhdpi", "ic_launcher.png")
icon = Image.open(icon_path).convert("RGBA").resize((118, 118), Image.LANCZOS)
img.alpha_composite(icon, (92, 96))
d = ImageDraw.Draw(img, "RGBA")
d.text((236, 112), "SlotMuse", font=font(BOLD, 84), fill=INK)
d.text((240, 208), "untuk PakGun", font=font(REG, 34), fill=MUTED)

d.text((96, 300), "10 akun Muse,", font=font(BOLD, 76), fill=INK)
d.text((96, 392), "satu aplikasi.", font=font(BOLD, 76), fill=ACCENT)
d.text((98, 508), "Tiap slot login sendiri. Cookie dan data\n"
                   "terpisah total, tidak saling tercampur.",
       font=font(REG, 35), fill=MUTED, spacing=10)

# pil fitur
pills = ["10 Slot Terpisah", "Keep-Alive", "Reset per Slot"]
x = 96
for p in pills:
    f = font(BOLD, 29)
    tw = d.textlength(p, font=f)
    d.rounded_rectangle([x, 646, x + tw + 48, 712], radius=33,
                        fill=(255, 255, 255, 225))
    d.text((x + 24, 663), p, font=f, fill=ACCENT)
    x += tw + 72

d.text((98, 772), "Android 9+  •  61 KB  •  Tanpa iklan",
       font=font(REG, 30), fill=MUTED)

# --- mockup HP ---
PW, PH = 430, 800
phone = Image.new("RGBA", (PW + 60, PH + 60), (0, 0, 0, 0))
pd = ImageDraw.Draw(phone, "RGBA")
# bayangan
shadow = Image.new("RGBA", phone.size, (0, 0, 0, 0))
ImageDraw.Draw(shadow).rounded_rectangle(
    [38, 44, 38 + PW, 44 + PH], radius=54, fill=(10, 40, 80, 110))
phone.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(22)))
pd = ImageDraw.Draw(phone, "RGBA")
# bingkai + layar
pd.rounded_rectangle([30, 30, 30 + PW, 30 + PH], radius=54, fill=(16, 32, 54, 255))
pd.rounded_rectangle([42, 42, 18 + PW, 18 + PH], radius=44, fill=(232, 243, 251, 255))
# notch
pd.rounded_rectangle([PW // 2 - 46, 54, PW // 2 + 76, 76], radius=11,
                     fill=(16, 32, 54, 255))

sx = 42  # kiri layar
pd.text((sx + 34, 96), "SlotMuse", font=font(BOLD, 40), fill=INK)
pd.text((sx + 34, 146), "10 slot Muse, login terpisah",
        font=font(REG, 21), fill=MUTED)

# kartu keep-alive
pd.rounded_rectangle([sx + 26, 196, sx + PW - 50, 272], radius=20, fill=CARD)
pd.text((sx + 48, 212), "Jaga tetap hidup", font=font(BOLD, 24), fill=INK)
pd.text((sx + 48, 244), "Berlaku saat slot dibuka", font=font(REG, 19), fill=MUTED)
# sakelar on
swx, swy = sx + PW - 138, 218
pd.rounded_rectangle([swx, swy, swx + 68, swy + 38], radius=19, fill=ACCENT)
pd.ellipse([swx + 34, swy + 4, swx + 64, swy + 34], fill=(255, 255, 255, 255))

slots = [("1", "Sekolah", "5 menit lalu"),
         ("2", "Pribadi", "1 jam lalu"),
         ("3", "Blog", "Kemarin"),
         ("4", "Akun 4", "Belum dibuka"),
         ("5", "Akun 5", "Belum dibuka")]
y = 292
for num, name, status in slots:
    pd.rounded_rectangle([sx + 26, y, sx + PW - 50, y + 84], radius=20, fill=CARD)
    pd.ellipse([sx + 44, y + 16, sx + 96, y + 68], fill=ACCENT_SOFT)
    fnum = font(BOLD, 28)
    tw = pd.textlength(num, font=fnum)
    pd.text((sx + 70 - tw / 2, y + 26), num, font=fnum, fill=ACCENT)
    pd.text((sx + 114, y + 14), name, font=font(BOLD, 25), fill=INK)
    pd.text((sx + 114, y + 48), status, font=font(REG, 19), fill=MUTED)
    bx = sx + PW - 150
    pd.rounded_rectangle([bx, y + 20, bx + 82, y + 64], radius=13, fill=ACCENT)
    fb = font(BOLD, 22)
    tw = pd.textlength("Buka", font=fb)
    pd.text((bx + 41 - tw / 2, y + 29), "Buka", font=fb, fill=(255, 255, 255))
    y += 100

img.alpha_composite(phone, (1035, 52))
d = ImageDraw.Draw(img, "RGBA")

# lencana melayang
for (bx, by, label) in [(748, 176, "Login terpisah ✓"),
                        (696, 742, "Tetap hidup di latar ✓")]:
    f = font(BOLD, 27)
    tw = d.textlength(label, font=f)
    d.rounded_rectangle([bx, by, bx + tw + 44, by + 58], radius=29,
                        fill=(255, 255, 255, 242))
    d.text((bx + 22, by + 13), label, font=f, fill=ACCENT)

out = os.path.join(os.path.dirname(__file__), "..", "slotmuse.jpg")
img.convert("RGB").save(out, quality=90)
print("ditulis", os.path.normpath(out), os.path.getsize(out), "byte")
