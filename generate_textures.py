#!/usr/bin/env python3
"""Génère toutes les textures pixel art 16x16 de Caliber & Forge (plus l'icône du mod).

Le script n'utilise que la bibliothèque standard Python (zlib, struct, random).
Relancez-le après avoir modifié le pixel art :

    python generate_textures.py

Les fichiers sont écrits dans src/main/resources/assets/caliberforge/.
"""

from __future__ import annotations

import math
import os
import random
import struct
import zlib

ROOT = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "caliberforge")
BLOCK_DIR = os.path.join(ASSETS, "textures", "block")
ITEM_DIR = os.path.join(ASSETS, "textures", "item")
GUI_DIR = os.path.join(ASSETS, "textures", "gui")


# ---------------------------------------------------------------------------
# PNG writer (stdlib only)
# ---------------------------------------------------------------------------

def _chunk(tag: bytes, data: bytes) -> bytes:
    return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)


def save_png(path: str, canvas: "Canvas") -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    raw = bytearray()
    for row in canvas.px:
        raw.append(0)
        for r, g, b, a in row:
            raw += bytes((r, g, b, a))
    png = b"\x89PNG\r\n\x1a\n"
    png += _chunk(b"IHDR", struct.pack(">IIBBBBB", canvas.w, canvas.h, 8, 6, 0, 0, 0))
    png += _chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    png += _chunk(b"IEND", b"")
    with open(path, "wb") as handle:
        handle.write(png)


def rgba(rgb, alpha=255):
    if len(rgb) == 4:
        return rgb
    return (rgb[0], rgb[1], rgb[2], alpha)


class Canvas:
    def __init__(self, w=16, h=16, fill=(0, 0, 0, 0)):
        self.w = w
        self.h = h
        self.px = [[rgba(fill) for _ in range(w)] for _ in range(h)]

    def set(self, x, y, color):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[y][x] = rgba(color)

    def rect(self, x, y, w, h, color):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.set(xx, yy, color)

    def frame(self, x, y, w, h, color):
        for xx in range(x, x + w):
            self.set(xx, y, color)
            self.set(xx, y + h - 1, color)
        for yy in range(y, y + h):
            self.set(x, yy, color)
            self.set(x + w - 1, yy, color)

    def sprite(self, rows, palette, ox=0, oy=0):
        assert len(rows) == 16, f"sprite must have 16 rows, got {len(rows)}"
        for y, row in enumerate(rows):
            assert len(row) == 16, f"row {y} has {len(row)} chars: {row!r}"
            for x, ch in enumerate(row):
                if ch != "." and ch in palette:
                    self.set(ox + x, oy + y, palette[ch])


# ---------------------------------------------------------------------------
# Palettes
# ---------------------------------------------------------------------------

STONE = [(125, 125, 125), (118, 118, 118), (134, 134, 134), (110, 110, 110), (142, 142, 142)]
DEEPSLATE = [(78, 78, 82), (70, 70, 75), (86, 86, 90), (62, 62, 67), (94, 94, 98)]
NETHERRACK = [(104, 52, 50), (94, 46, 44), (116, 60, 58), (84, 38, 38), (124, 66, 62)]

LEAD = {"main": (96, 106, 128), "light": (146, 158, 182), "dark": (60, 66, 84)}
TITANIUM = {"main": (196, 205, 216), "light": (240, 246, 250), "dark": (126, 136, 150)}
SULFUR = {"main": (218, 192, 56), "light": (248, 232, 110), "dark": (150, 124, 28)}
NITRE = {"main": (224, 218, 198), "light": (250, 246, 232), "dark": (156, 148, 124)}


# ---------------------------------------------------------------------------
# Block textures
# ---------------------------------------------------------------------------

def stone_base(seed, palette, strata=False):
    rnd = random.Random(seed)
    cv = Canvas()
    for y in range(16):
        for x in range(16):
            color = rnd.choice(palette)
            # occasional darker pebble
            if rnd.random() < 0.12:
                color = palette[3]
            cv.set(x, y, color)
    if strata:
        for y in (3, 7, 11, 14):
            for x in range(16):
                if rnd.random() < 0.7:
                    base = cv.px[y][x]
                    cv.set(x, y, (max(base[0] - 12, 0), max(base[1] - 12, 0), max(base[2] - 12, 0)))
    # small cracks
    for _ in range(3):
        cx, cy = rnd.randrange(1, 13), rnd.randrange(1, 13)
        cv.set(cx, cy, palette[3])
        cv.set(cx + 1, cy + 1, palette[3])
        if rnd.random() < 0.5:
            cv.set(cx + 2, cy + 1, palette[3])
    return cv


def ore_blob(cv, x, y, pal, big=True):
    """Draws a 2x2 or 3x2 mineral cluster with highlight and shadow."""
    cv.set(x, y, pal["light"])
    cv.set(x + 1, y, pal["main"])
    cv.set(x, y + 1, pal["main"])
    cv.set(x + 1, y + 1, pal["dark"])
    if big:
        cv.set(x + 2, y, pal["main"])
        cv.set(x + 2, y + 1, pal["dark"])
        cv.set(x + 1, y - 1, pal["light"])
        cv.set(x, y - 1, pal["main"])
    else:
        cv.set(x - 1, y + 1, pal["dark"])
        cv.set(x + 1, y + 2, pal["dark"])


def make_ore(path, seed, base_palette, strata, pal, blobs, extra_specks=None):
    cv = stone_base(seed, base_palette, strata=strata)
    for (x, y, big) in blobs:
        ore_blob(cv, x, y, pal, big)
    if extra_specks:
        for (x, y) in extra_specks:
            cv.set(x, y, pal["light"])
            cv.set(x + 1, y, pal["main"])
    save_png(path, cv)


def make_storage_block(path, seed, pal, accent=None):
    rnd = random.Random(seed)
    main, light, dark = pal["main"], pal["light"], pal["dark"]
    cv = Canvas(fill=main)
    # brushed metal interior
    for y in range(16):
        for x in range(16):
            delta = rnd.choice((-8, 0, 0, 6, 10))
            cv.set(x, y, tuple(min(255, max(0, c + delta)) for c in main))
    # bevel
    cv.frame(0, 0, 16, 16, dark)
    for x in range(1, 15):
        cv.set(x, 1, light)
        cv.set(x, 14, dark)
    for y in range(1, 15):
        cv.set(1, y, light)
        cv.set(14, y, dark)
    # inner panel edge
    cv.frame(2, 2, 12, 12, tuple(max(0, c - 26) for c in main))
    # diagonal sheen
    for x in range(3, 13):
        for y in range(3, 13):
            if x + y in (13, 14) and (x + y) % 2 == 0:
                cv.set(x, y, light)
            elif x + y in (10, 11):
                cv.set(x, y, tuple(min(255, c + 22) for c in main))
    # corner rivets
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        cv.set(x, y, light if (x + y) % 2 == 1 else dark)
    if accent:
        cv.set(7, 7, accent)
        cv.set(8, 7, accent)
        cv.set(7, 8, accent)
        cv.set(8, 8, accent)
        cv.set(6, 8, accent)
        cv.set(9, 7, accent)
    save_png(path, cv)


def make_raw_block(path, seed, pal):
    rnd = random.Random(seed)
    main, light, dark = pal["main"], pal["light"], pal["dark"]
    cv = Canvas(fill=tuple(max(0, c - 34) for c in main))
    for y in range(16):
        for x in range(16):
            if rnd.random() < 0.5:
                base = tuple(max(0, c - 34) for c in main)
                cv.set(x, y, tuple(min(255, max(0, c + rnd.choice((-10, 0, 10)))) for c in base))
    chunks = [(2, 2), (7, 2), (11, 3), (2, 7), (6, 6), (11, 8), (2, 11), (7, 11), (11, 12), (5, 13)]
    for (x, y) in chunks:
        cv.set(x, y, light)
        cv.set(x + 1, y, main)
        cv.set(x + 2, y, main)
        cv.set(x + 3, y + 1, dark)
        cv.set(x, y + 1, main)
        cv.set(x + 1, y + 1, main)
        cv.set(x + 2, y + 1, dark)
        cv.set(x + 1, y + 2, dark)
        if rnd.random() < 0.6:
            cv.set(x, y + 2, dark)
            cv.set(x + 2, y + 2, dark)
    cv.frame(0, 0, 16, 16, tuple(max(0, c - 60) for c in main))
    save_png(path, cv)


def make_bench_textures():
    wood = (138, 96, 56)
    wood_light = (174, 128, 78)
    wood_dark = (94, 62, 34)
    wood_deep = (66, 44, 26)
    iron = (108, 116, 126)
    iron_light = (162, 170, 182)
    iron_dark = (66, 72, 82)
    outline = (36, 34, 34)
    brass = (208, 168, 84)

    # --- Top: workbench planks, iron brackets and a central anvil plate ---
    rnd = random.Random(4101)
    top = Canvas(fill=wood)
    for y in range(16):
        for x in range(16):
            top.set(x, y, tuple(c + rnd.choice((-10, 0, 8)) for c in wood))
    for y in (3, 7, 11):
        for x in range(1, 15):
            top.set(x, y, wood_dark)
    for x in (4, 9, 13):
        for y in range(1, 15):
            if y % 4 != 3:
                top.set(x, y, wood_dark if (x + y) % 3 else wood_light)
    # outer border
    top.frame(0, 0, 16, 16, outline)
    for x in range(1, 15):
        top.set(x, 1, wood_light)
        top.set(x, 14, wood_dark)
    for y in range(1, 15):
        top.set(1, y, wood_light)
        top.set(14, y, wood_dark)
    # iron corner brackets
    for (cx, cy) in ((1, 1), (12, 1), (1, 12), (12, 12)):
        top.rect(cx, cy, 3, 3, iron_dark)
        top.rect(cx + 1, cy + 1, 1, 1, iron)
        top.set(cx, cy, iron_light)
        top.set(cx + 1, cy, iron_light)
        top.set(cx, cy + 1, iron_light)
    # central dark steel plate
    top.rect(4, 4, 8, 8, (52, 56, 64))
    top.frame(4, 4, 8, 8, (28, 30, 36))
    for x in range(5, 11):
        top.set(x, 5, (86, 94, 106))
    # anvil / gun silhouette on the plate
    top.rect(5, 8, 6, 1, iron_light)
    top.rect(6, 6, 4, 1, iron)
    top.set(9, 6, brass)
    top.set(10, 7, iron)
    top.set(5, 9, iron_dark)
    top.set(6, 9, iron_dark)
    top.set(7, 9, iron_dark)
    top.set(8, 9, iron_dark)
    top.set(6, 10, iron)
    top.set(7, 10, iron)
    top.set(8, 10, iron)
    top.set(11, 5, brass)
    top.set(12, 5, brass)
    save_png(os.path.join(BLOCK_DIR, "armory_bench_top.png"), top)

    # --- Side: crate planks with iron bands, rivets and a hanging tool ---
    side = Canvas(fill=wood)
    for y in range(16):
        for x in range(16):
            side.set(x, y, tuple(c + rnd.choice((-10, 0, 8)) for c in wood))
    for y in (4, 5, 10, 11):
        for x in range(1, 15):
            side.set(x, y, wood_dark if y in (5, 11) else wood_light)
    # vertical planks seam
    for x in (5, 10):
        for y in range(4, 12):
            side.set(x, y, wood_deep)
    side.frame(0, 0, 16, 16, outline)
    # top and bottom iron straps
    for x in range(1, 15):
        side.set(x, 1, iron_light)
        side.set(x, 2, iron)
        side.set(x, 3, iron_dark)
        side.set(x, 12, iron_dark)
        side.set(x, 13, iron)
        side.set(x, 14, iron_light)
    # rivets
    for x in (2, 5, 8, 11, 14):
        side.set(x, 2, (222, 228, 236))
        side.set(x, 13, (222, 228, 236))
    side.set(0, 2, iron)
    side.set(15, 2, iron_dark)
    side.set(0, 13, iron)
    side.set(15, 13, iron_dark)
    # hanging hammer: wooden handle and steel head
    for i in range(4):
        side.set(7, 6 + i, wood_light if i % 2 == 0 else wood_dark)
    side.rect(5, 5, 5, 2, iron)
    side.set(5, 5, iron_light)
    side.set(9, 6, iron_dark)
    side.set(8, 5, brass)
    save_png(os.path.join(BLOCK_DIR, "armory_bench_side.png"), side)

    # --- Bottom: dark planks with four iron feet ---
    bottom = Canvas(fill=wood_dark)
    for y in range(16):
        for x in range(16):
            bottom.set(x, y, tuple(c + rnd.choice((-8, 0, 6)) for c in wood_dark))
    for y in (5, 10):
        for x in range(16):
            bottom.set(x, y, wood_deep)
    for x in (8,):
        for y in range(16):
            bottom.set(x, y, wood_deep)
    bottom.frame(0, 0, 16, 16, outline)
    for (cx, cy) in ((1, 1), (12, 1), (1, 12), (12, 12)):
        bottom.rect(cx, cy, 3, 3, iron_dark)
        bottom.set(cx + 1, cy + 1, iron)
        bottom.set(cx, cy, iron)
    save_png(os.path.join(BLOCK_DIR, "armory_bench_bottom.png"), bottom)


# ---------------------------------------------------------------------------
# Item sprites (ASCII pixel art)
# ---------------------------------------------------------------------------

RAW_LUMP = [
    "................",
    "................",
    "................",
    "......aaaa......",
    "....aaddddaa....",
    "...addeedddca...",
    "..addeedddccca..",
    "..addeedddccba..",
    "..addddddcccba..",
    "..acddccccbbba..",
    "...accccccbba...",
    "....abcccbba....",
    ".....aabbba.....",
    ".......aa.......",
    "................",
    "................",
]

INGOT = [
    "................",
    "................",
    "................",
    "................",
    ".....aaaaaaaa...",
    "...aadddddddaa..",
    "..addeedddddcca.",
    "..addeedddcccba.",
    "..addddddcccbba.",
    "..acddddccccba..",
    "...abccccccba...",
    "....abbbbbba....",
    "......aaaa......",
    "................",
    "................",
    "................",
]

NUGGET = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "......aaaa......",
    ".....adddda.....",
    "....addeedca....",
    "....addeedca....",
    "....addccbba....",
    ".....abbba......",
    "......aaa.......",
    "................",
    "................",
    "................",
    "................",
]

GUNPOWDER = [
    "................",
    "................",
    "................",
    "................",
    "................",
    ".......e........",
    ".....a.e.a......",
    "....aacaaac.....",
    "...accbccbcc....",
    "..accbbcabcca...",
    "..abccbccbbba...",
    ".aabcbcabcbcaa..",
    ".aabbbbbbbbbaa..",
    "..aaaaaaaaaaa...",
    "................",
    "................",
]

PISTOL = [
    "................",
    "...........oo...",
    "..........olmo..",
    ".........oolmmo.",
    ".......ooommmdo.",
    "...ooolllmmmdoo.",
    "..olllmmmmmdoo..",
    "..odmmmmmddoo...",
    "...ooddddoo.....",
    "....ommo........",
    "....omdo........",
    "...omdo.........",
    "...omdo.........",
    "..oaaao.........",
    "..oooo..........",
    "................",
]

SMG = [
    "................",
    "............oo..",
    "...........olmo.",
    "........ooolmmo.",
    ".....ooommmmmdo.",
    "..ooolllmmmmdoo.",
    ".oldmmmmmmmddoo.",
    ".oodddddddddoo..",
    "...oooooddoo....",
    "....omdo.omdo...",
    "....omdo.omdo...",
    "....omdo.omdo...",
    "...omdo..omdo...",
    "...oao...oao....",
    "...oo....oo.....",
    "................",
]

SHOTGUN = [
    "..............oo",
    "............oolo",
    "...........olmo.",
    "..........olmmo.",
    ".........olmmo..",
    "........olmmdo..",
    ".......oodmdo...",
    ".oooolllmmdoo...",
    ".ommmmmmmddo....",
    ".oddddddddoo....",
    "..oowwwwoo......",
    "..oWwwwko.......",
    "..oWwwko........",
    "..oWwko.........",
    "...oo...........",
    "................",
]

SNIPER = [
    "..............oo",
    "............oolo",
    "...........olmo.",
    "......oooo.olmo.",
    ".....oaaaaoolmo.",
    ".....oaaaaoolmo.",
    "......oooo.olmo.",
    ".......oooolmmo.",
    "..oooollllmmdoo.",
    ".oWWwwmmmmddo...",
    ".oWwwwkkdddo....",
    ".oWwwko.o.......",
    "..oWwko.........",
    "..oWko..........",
    "...oo...........",
    "................",
]

GUN_PALETTE = {
    "o": (22, 24, 28),
    "m": (92, 98, 108),
    "d": (54, 58, 66),
    "l": (156, 164, 176),
    "w": (126, 84, 48),
    "W": (168, 116, 66),
    "k": (82, 52, 28),
    "a": (210, 170, 84),
}


def material_sprite(pal):
    return {
        "a": tuple(max(0, c - 70) for c in pal["dark"]),
        "b": pal["dark"],
        "c": pal["main"],
        "d": pal["light"],
        "e": tuple(min(255, c + 30) for c in pal["light"]),
    }


def make_material_item(path, rows, pal, seed):
    rnd = random.Random(seed)
    cv = Canvas()
    cv.sprite(rows, material_sprite(pal))
    # A few deterministic texture accents inside opaque pixels.
    for y in range(16):
        for x in range(16):
            r, g, b, a = cv.px[y][x]
            if a == 255 and rnd.random() < 0.10:
                cv.set(x, y, (min(255, r + 14), min(255, g + 14), min(255, b + 14)))
    save_png(path, cv)


def draw_cartridge(cv, x, y, tip_h, body_h, tip_pal, case_pal, width=3):
    outline = (24, 24, 28)
    # bullet tip
    cv.set(x + width // 2, y, tip_pal["light"])
    for row in range(1, tip_h):
        for col in range(width):
            if row == 1 and (col == 0 or col == width - 1):
                cv.set(x + col, y + row, outline)
            elif col == 0:
                cv.set(x + col, y + row, tip_pal["light"])
            elif col == width - 1:
                cv.set(x + col, y + row, tip_pal["dark"])
            else:
                cv.set(x + col, y + row, tip_pal["main"])
    # casing
    case_top = y + tip_h
    for row in range(body_h):
        yy = case_top + row
        for col in range(width):
            if col == 0:
                cv.set(x + col, yy, case_pal["light"])
            elif col == width - 1:
                cv.set(x + col, yy, case_pal["dark"])
            else:
                cv.set(x + col, yy, case_pal["main"])
    # rim
    rim_y = case_top + body_h
    for col in range(-1, width + 1):
        cv.set(x + col, rim_y, case_pal["dark"] if col in (-1, width) else case_pal["light"])
    cv.set(x + width // 2, rim_y + 1, case_pal["dark"])
    cv.set(x + width // 2 - 1, rim_y + 1, case_pal["main"])


def make_light_rounds(path):
    cv = Canvas()
    tip = {"main": (196, 112, 74), "light": (246, 176, 128), "dark": (132, 66, 44)}
    case = {"main": (194, 160, 78), "light": (242, 214, 128), "dark": (132, 102, 44)}
    draw_cartridge(cv, 2, 3, 4, 6, tip, case)
    draw_cartridge(cv, 6, 3, 4, 6, tip, case)
    draw_cartridge(cv, 10, 3, 4, 6, tip, case)
    save_png(path, cv)


def make_shotgun_shells(path):
    cv = Canvas()
    hull = {"main": (176, 52, 48), "light": (224, 92, 84), "dark": (116, 30, 30)}
    brass = {"main": (196, 162, 80), "light": (242, 214, 130), "dark": (130, 100, 44)}
    for x in (3, 9):
        # brass head at the bottom
        cv.rect(x, 11, 4, 2, brass["main"])
        cv.rect(x, 11, 1, 2, brass["light"])
        cv.rect(x + 3, 11, 1, 2, brass["dark"])
        cv.set(x + 1, 13, brass["dark"])
        cv.set(x + 2, 13, brass["dark"])
        # red hull
        cv.rect(x, 5, 4, 6, hull["main"])
        cv.rect(x, 5, 1, 6, hull["light"])
        cv.rect(x + 3, 5, 1, 6, hull["dark"])
        # crimped top
        cv.set(x, 4, hull["dark"])
        cv.set(x + 1, 4, hull["main"])
        cv.set(x + 2, 4, hull["main"])
        cv.set(x + 3, 4, hull["dark"])
        cv.set(x + 1, 7, brass["main"])
        cv.set(x + 2, 7, brass["dark"])
    save_png(path, cv)


def make_heavy_rounds(path):
    cv = Canvas()
    tip = {"main": (154, 168, 190), "light": (222, 232, 244), "dark": (92, 104, 126)}
    case = {"main": (178, 146, 72), "light": (232, 204, 122), "dark": (118, 90, 40)}
    draw_cartridge(cv, 3, 1, 6, 9, tip, case)
    draw_cartridge(cv, 9, 2, 6, 9, tip, case)
    # dark band identifiers
    cv.set(4, 9, (70, 84, 108))
    cv.set(10, 10, (70, 84, 108))
    save_png(path, cv)


def make_icon():
    size = 64
    icon = Canvas(size, size)
    # rounded dark steel background with vertical gradient
    for y in range(size):
        t = y / (size - 1)
        r = int(30 + 16 * t)
        g = int(36 + 18 * t)
        b = int(46 + 22 * t)
        for x in range(size):
            corner = (x < 5 or x >= size - 5) and (y < 5 or y >= size - 5)
            if corner and ((x < 5) == (y < 5)):
                continue
            if (x in (0, size - 1)) or (y in (0, size - 1)):
                continue
            icon.set(x, y, (r, g, b))
    # inner frame
    for x in range(4, size - 4):
        icon.set(x, 3, (78, 88, 104))
        icon.set(x, size - 4, (20, 24, 30))
    for y in range(4, size - 4):
        icon.set(3, y, (78, 88, 104))
        icon.set(size - 4, y, (20, 24, 30))
    # brass gear ring behind
    cx = cy = size // 2
    for y in range(size):
        for x in range(size):
            dx, dy = x - cx, y - cy
            dist = (dx * dx + dy * dy) ** 0.5
            if 22.0 <= dist <= 27.0:
                angle = math.atan2(dy, dx)
                tooth = int((angle + 3.1415926535) / (3.1415926535 / 16))
                if dist >= 24.0 and tooth % 2 == 1:
                    continue
                if 22.0 <= dist <= 26.5:
                    icon.set(x, y, (206, 166, 84) if dy < 4 else (150, 116, 52))
    # crossed bullet (diagonal): casing + copper tip from bottom-left to top-right
    for step in range(30):
        x = 20 + step
        y = 42 - step
        half = 5 if step < 20 else max(1, 5 - (step - 19))
        for off in range(-half, half + 1):
            xx = x + off
            yy = y + off
            if step < 17:
                col = (214, 180, 96)
                if off <= -half + 1:
                    col = (248, 222, 140)
                elif off >= half - 1:
                    col = (138, 108, 48)
            else:
                col = (198, 112, 74)
                if off <= -half + 1:
                    col = (250, 188, 142)
                elif off >= half - 1:
                    col = (130, 66, 44)
            icon.set(xx, yy, col)
    # brass glint
    icon.set(47, 15, (255, 246, 210))
    icon.set(46, 16, (255, 246, 210))
    save_png(os.path.join(ASSETS, "icon.png"), icon)


# ---------------------------------------------------------------------------
# GUI texture
# ---------------------------------------------------------------------------

def draw_slot(cv, x, y):
    """18x18 vanilla-style slot: dark top/left edge, white bottom/right edge, grey interior."""
    cv.rect(x, y, 18, 18, (139, 139, 139))
    for i in range(18):
        cv.set(x + i, y, (55, 55, 55))
        cv.set(x, y + i, (55, 55, 55))
        cv.set(x + i, y + 17, (255, 255, 255))
        cv.set(x + 17, y + i, (255, 255, 255))
    # corner pixels
    cv.set(x, y, (139, 139, 139))
    cv.set(x + 17, y, (139, 139, 139))
    cv.set(x, y + 17, (139, 139, 139))
    cv.set(x + 17, y + 17, (139, 139, 139))


def make_gui():
    # Vanilla-style 256x256 sheet: the 176x166 panel sits in the top-left corner.
    panel_w, panel_h = 176, 166
    cv = Canvas(256, 256)
    rnd = random.Random(77)
    for y in range(panel_h):
        for x in range(panel_w):
            d = rnd.choice((-3, 0, 0, 0, 3))
            cv.set(x, y, (198 + d, 198 + d, 198 + d))
    # outer border
    for x in range(panel_w):
        cv.set(x, 0, (58, 58, 58))
        cv.set(x, panel_h - 1, (58, 58, 58))
    for y in range(panel_h):
        cv.set(0, y, (58, 58, 58))
        cv.set(panel_w - 1, y, (58, 58, 58))
    for x in range(1, panel_w - 1):
        cv.set(x, 1, (255, 255, 255))
        cv.set(x, panel_h - 2, (85, 85, 85))
    for y in range(1, panel_h - 1):
        cv.set(1, y, (255, 255, 255))
        cv.set(panel_w - 2, y, (85, 85, 85))
    # header band
    cv.rect(3, 3, panel_w - 6, 12, (186, 186, 186))
    cv.rect(30, 16, 116, 40, (206, 206, 206))
    cv.frame(29, 15, 118, 42, (150, 150, 150))
    # 3x3 input slots
    for row in range(3):
        for col in range(3):
            draw_slot(cv, 30 + col * 18, 17 + row * 18)
    # result slot with brass frame
    draw_slot(cv, 124, 35)
    for x in range(122, 145):
        cv.set(x, 33, (176, 138, 68))
        cv.set(x, 54, (120, 92, 44))
    for y in range(33, 55):
        cv.set(122, y, (176, 138, 68))
        cv.set(144, y, (120, 92, 44))
    # arrow between grid and result
    for i in range(14):
        cv.set(92 + i, 43, (120, 120, 120))
        cv.set(92 + i, 44, (120, 120, 120))
    cv.set(88, 42, (120, 120, 120))
    cv.set(89, 41, (120, 120, 120))
    cv.set(90, 40, (120, 120, 120))
    cv.set(91, 41, (120, 120, 120))
    cv.set(88, 45, (120, 120, 120))
    cv.set(89, 46, (120, 120, 120))
    cv.set(90, 47, (120, 120, 120))
    cv.set(91, 46, (120, 120, 120))
    # anvil decoration above the arrow
    cv.rect(90, 24, 14, 2, (90, 90, 90))
    cv.rect(94, 26, 6, 2, (110, 110, 110))
    cv.rect(95, 28, 4, 2, (90, 90, 90))
    cv.set(91, 23, (210, 172, 90))
    cv.set(100, 23, (210, 172, 90))
    # player inventory slots
    for row in range(3):
        for col in range(9):
            draw_slot(cv, 8 + col * 18, 84 + row * 18)
    for col in range(9):
        draw_slot(cv, 8 + col * 18, 142)
    save_png(os.path.join(GUI_DIR, "armory_bench.png"), cv)


# ---------------------------------------------------------------------------
# Firearm 3D model material sheets (16x16, 8 horizontal bands of 2 rows)
# ---------------------------------------------------------------------------

GUN_MODEL_BANDS = ("steel_light", "steel", "dark", "wood", "brass", "accent", "rubber", "lens")

GUN_MODEL_PALETTES = {
    "tactical_pistol": {
        "steel_light": (150, 158, 170), "steel": (88, 96, 106), "dark": (62, 66, 73), "wood": (96, 76, 54),
        "brass": (198, 156, 78), "accent": (216, 112, 44), "rubber": (54, 57, 62), "lens": (80, 150, 200),
    },
    "smg": {
        "steel_light": (148, 152, 142), "steel": (84, 90, 92), "dark": (58, 62, 67), "wood": (120, 92, 58),
        "brass": (196, 152, 74), "accent": (212, 122, 48), "rubber": (52, 55, 60), "lens": (80, 150, 200),
    },
    "pump_shotgun": {
        "steel_light": (136, 142, 150), "steel": (78, 84, 94), "dark": (60, 62, 68), "wood": (128, 80, 42),
        "brass": (202, 158, 78), "accent": (210, 110, 44), "rubber": (52, 54, 60), "lens": (80, 150, 200),
    },
    "sniper_rifle": {
        "steel_light": (132, 142, 128), "steel": (84, 98, 76), "dark": (54, 58, 58), "wood": (104, 72, 44),
        "brass": (200, 160, 82), "accent": (206, 124, 46), "rubber": (50, 53, 56), "lens": (86, 164, 214),
    },
}


def _shade(rgb, factor):
    return tuple(max(0, min(255, int(round(channel * factor)))) for channel in rgb)


def make_gun_model_texture(path, palette, seed):
    """Builds the material sheet used by a firearm's 3D in-hand model.

    Each band (2 pixels high) is mapped to the faces of the cuboids that use the material:
    a lighter top row and a darker bottom row give a small bevel, plus material details
    (wood grain, rubber ribs, brass sheen, lens highlight).
    """
    rnd = random.Random(seed)
    cv = Canvas()
    for band_index, mat in enumerate(GUN_MODEL_BANDS):
        y0 = band_index * 2
        base = palette[mat]
        for x in range(16):
            for row in (0, 1):
                factor = 1.10 if row == 0 else 0.90
                if mat == "wood":
                    factor += rnd.choice((-0.10, 0.0, 0.0, 0.06, 0.12))
                    if x % 5 == band_index % 5:
                        factor -= 0.12
                elif mat == "rubber":
                    factor += 0.08 if (x // 2) % 2 == 0 else -0.10
                elif mat == "brass":
                    factor += 0.10 if 2 <= x <= 6 else 0.0
                elif mat == "lens":
                    factor = 1.25 - abs(x - 5) * 0.05 + (0.18 if row == 0 else -0.10)
                factor += rnd.choice((-0.045, -0.02, 0.0, 0.0, 0.02, 0.045))
                cv.set(x, y0 + row, _shade(base, factor))
    save_png(path, cv)


# ---------------------------------------------------------------------------
# Generation entry point
# ---------------------------------------------------------------------------

def main():
    # Ores
    make_ore(os.path.join(BLOCK_DIR, "lead_ore.png"), 101, STONE, False, LEAD,
             [(2, 2, True), (9, 2, False), (11, 6, True), (3, 8, True), (7, 11, True), (12, 12, False)],
             extra_specks=[(6, 5), (1, 13)])
    make_ore(os.path.join(BLOCK_DIR, "deepslate_lead_ore.png"), 102, DEEPSLATE, True, LEAD,
             [(3, 2, True), (10, 3, True), (6, 6, False), (11, 9, True), (2, 10, True), (7, 12, False)],
             extra_specks=[(13, 6), (4, 14)])
    make_ore(os.path.join(BLOCK_DIR, "titanium_ore.png"), 103, STONE, False, TITANIUM,
             [(3, 2, True), (10, 3, True), (6, 7, True), (1, 10, False), (11, 11, True)],
             extra_specks=[(8, 1), (14, 7)])
    make_ore(os.path.join(BLOCK_DIR, "deepslate_titanium_ore.png"), 104, DEEPSLATE, True, TITANIUM,
             [(2, 3, True), (8, 2, False), (11, 6, True), (4, 9, True), (9, 12, True)],
             extra_specks=[(13, 11), (1, 12)])
    make_ore(os.path.join(BLOCK_DIR, "sulfur_ore.png"), 105, NETHERRACK, False, SULFUR,
             [(2, 2, True), (9, 3, True), (5, 7, True), (11, 8, False), (2, 11, True), (8, 12, True)],
             extra_specks=[(13, 1), (14, 13)])
    make_ore(os.path.join(BLOCK_DIR, "nitre_ore.png"), 106, STONE, False, NITRE,
             [(3, 2, True), (9, 3, False), (12, 6, True), (5, 8, True), (1, 11, False), (9, 12, True)],
             extra_specks=[(7, 5), (13, 13)])
    make_ore(os.path.join(BLOCK_DIR, "deepslate_nitre_ore.png"), 107, DEEPSLATE, True, NITRE,
             [(2, 2, True), (8, 4, True), (12, 7, True), (4, 9, False), (9, 11, True)],
             extra_specks=[(1, 13), (14, 2)])

    # Raw blocks and storage blocks
    make_raw_block(os.path.join(BLOCK_DIR, "raw_lead_block.png"), 201, LEAD)
    make_raw_block(os.path.join(BLOCK_DIR, "raw_titanium_block.png"), 202, TITANIUM)
    make_raw_block(os.path.join(BLOCK_DIR, "raw_sulfur_block.png"), 203, SULFUR)
    make_raw_block(os.path.join(BLOCK_DIR, "raw_nitre_block.png"), 204, NITRE)

    make_storage_block(os.path.join(BLOCK_DIR, "lead_block.png"), 301, LEAD, accent=(184, 196, 220))
    make_storage_block(os.path.join(BLOCK_DIR, "titanium_block.png"), 302, TITANIUM, accent=(250, 252, 255))
    make_storage_block(os.path.join(BLOCK_DIR, "sulfur_block.png"), 303, SULFUR, accent=(255, 246, 170))
    make_storage_block(os.path.join(BLOCK_DIR, "nitre_block.png"), 304, NITRE, accent=(255, 255, 246))

    make_bench_textures()

    # Material items
    for name, pal, seed in (("raw_lead", LEAD, 501), ("raw_titanium", TITANIUM, 502),
                            ("raw_sulfur", SULFUR, 503), ("raw_nitre", NITRE, 504)):
        make_material_item(os.path.join(ITEM_DIR, name + ".png"), RAW_LUMP, pal, seed)
    for name, pal, seed in (("lead_ingot", LEAD, 511), ("titanium_ingot", TITANIUM, 512),
                            ("sulfur_ingot", SULFUR, 513), ("nitre_ingot", NITRE, 514)):
        make_material_item(os.path.join(ITEM_DIR, name + ".png"), INGOT, pal, seed)
    for name, pal, seed in (("lead_nugget", LEAD, 521), ("titanium_nugget", TITANIUM, 522),
                            ("sulfur_nugget", SULFUR, 523), ("nitre_nugget", NITRE, 524)):
        make_material_item(os.path.join(ITEM_DIR, name + ".png"), NUGGET, pal, seed)

    # Enhanced gunpowder
    gunpowder_palette = {
        "a": (22, 22, 27),
        "b": (52, 52, 60),
        "c": (86, 86, 98),
        "d": (214, 186, 68),
        "e": (250, 244, 214),
    }
    cv = Canvas()
    cv.sprite(GUNPOWDER, gunpowder_palette)
    save_png(os.path.join(ITEM_DIR, "enhanced_gunpowder.png"), cv)

    make_light_rounds(os.path.join(ITEM_DIR, "light_rounds.png"))
    make_shotgun_shells(os.path.join(ITEM_DIR, "shotgun_shells.png"))
    make_heavy_rounds(os.path.join(ITEM_DIR, "heavy_rounds.png"))

    # Firearms
    for name, rows in (("tactical_pistol", PISTOL), ("smg", SMG),
                       ("pump_shotgun", SHOTGUN), ("sniper_rifle", SNIPER)):
        cv = Canvas()
        cv.sprite(rows, GUN_PALETTE)
        save_png(os.path.join(ITEM_DIR, name + ".png"), cv)

    # Firearm 3D model material sheets
    for name, seed in (("tactical_pistol", 601), ("smg", 602), ("pump_shotgun", 603), ("sniper_rifle", 604)):
        make_gun_model_texture(os.path.join(ITEM_DIR, name + "_model.png"), GUN_MODEL_PALETTES[name], seed)

    make_gui()
    make_icon()

    block_files = sorted(f for f in os.listdir(BLOCK_DIR) if f.endswith(".png"))
    item_files = sorted(f for f in os.listdir(ITEM_DIR) if f.endswith(".png"))
    print(f"Caliber & Forge textures generated: {len(block_files)} block, {len(item_files)} item, 1 GUI, 1 icon.")


if __name__ == "__main__":
    main()
