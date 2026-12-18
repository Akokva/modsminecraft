#!/usr/bin/env python3
"""Генератор текстур мода «Путешественник».

Запуск:  python3 tools/gen_textures.py
Выход:   src/main/resources/assets/traveler/textures/...
"""
import os
import random

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                    "src", "main", "resources", "assets", "traveler", "textures")

random.seed(42)


def ensure(path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    return path


def rect(img, x0, y0, x1, y1, color):
    px = img.load()
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[x, y] = color


def noise_rect(img, x0, y0, x1, y1, base, amount):
    """Заливка с лёгким шумом."""
    px = img.load()
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = random.randint(-amount, amount)
            px[x, y] = tuple(max(0, min(255, c + d)) for c in base[:3]) + (
                (base[3],) if len(base) > 3 else (255,))


# ---------------------------------------------------------------- 16x16 айтемы

def gen_backpack_item():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    # Ручка сверху
    rect(img, 6, 0, 10, 2, (80, 50, 30, 255))
    # Лямки (за корпусом)
    rect(img, 4, 1, 6, 15, (74, 46, 26, 255))
    rect(img, 10, 1, 12, 15, (74, 46, 26, 255))
    # Силуэт корпуса (обводка)
    rect(img, 2, 3, 14, 16, (62, 38, 20, 255))
    # Основной корпус
    rect(img, 3, 7, 13, 15, (150, 94, 52, 255))
    # Клапан
    rect(img, 3, 4, 13, 8, (118, 70, 38, 255))
    rect(img, 3, 4, 13, 5, (138, 86, 48, 255))
    # Подсветка верха корпуса
    rect(img, 3, 7, 13, 8, (168, 110, 64, 255))
    # Застёжка
    rect(img, 6, 8, 10, 10, (235, 196, 92, 255))
    rect(img, 7, 9, 9, 10, (196, 154, 60, 255))
    # Карман
    rect(img, 5, 11, 11, 14, (132, 80, 44, 255))
    rect(img, 5, 11, 11, 12, (112, 66, 36, 255))
    return img


def gen_compass_item():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    cx, cy = 7.5, 7.5
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, y - cy
            d2 = dx * dx + dy * dy
            if d2 <= 12.0:
                px[x, y] = (226, 221, 204, 255)          # циферблат
            elif d2 <= 30.0:
                px[x, y] = (128, 128, 132, 255)          # обод
            elif d2 <= 49.0:
                px[x, y] = (72, 72, 78, 255)             # внешний обод
    # Стрелка: север — красный, юг — синий
    for y in range(16):
        for x in range(16):
            dx, dy = abs(x - cx), abs(y - cy)
            if dx + dy <= 4.2 and (dx + dy) <= 4.2:
                if y < cy:
                    px[x, y] = (198, 48, 48, 255)
                elif y > cy:
                    px[x, y] = (54, 78, 170, 255)
    # Центральная ось
    rect(img, 7, 7, 9, 9, (40, 40, 44, 255))
    return img


# ---------------------------------------------------------------- 16x16 блоки

def stripe_vertical(size, color_a, color_b, width=4, border=True):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()
    for y in range(size):
        for x in range(size):
            base = color_a if (x // width) % 2 == 0 else color_b
            d = random.randint(-7, 7)
            px[x, y] = tuple(max(0, min(255, c + d)) for c in base) + (255,)
    if border:
        for x in range(size):
            px[x, 0] = (146, 118, 84, 255)
            px[x, size - 1] = (120, 94, 66, 255)
    return img


def stripe_horizontal(size, color_a, color_b, width=4):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()
    for y in range(size):
        for x in range(size):
            base = color_a if (y // width) % 2 == 0 else color_b
            d = random.randint(-7, 7)
            px[x, y] = tuple(max(0, min(255, c + d)) for c in base) + (255,)
    return img


def gen_tent_side():
    return stripe_vertical(16, (222, 206, 172), (176, 76, 60))


def gen_tent_top():
    return stripe_horizontal(16, (214, 198, 166), (170, 74, 58))


def gen_tent_front():
    img = stripe_vertical(16, (222, 206, 172), (176, 76, 60))
    px = img.load()
    # Тёмный вход с аркой
    rect(img, 5, 2, 11, 16, (44, 30, 22, 255))
    rect(img, 6, 1, 10, 2, (44, 30, 22, 255))
    # Рамка входа
    for y in range(1, 16):
        px[4, y] = (196, 178, 142, 255)
        px[11, y] = (196, 178, 142, 255)
    for x in range(4, 12):
        px[x, 1] = (196, 178, 142, 255)
    # Откинутые створки по краям
    rect(img, 1, 4, 4, 16, (158, 66, 52, 255))
    rect(img, 12, 4, 15, 16, (158, 66, 52, 255))
    return img


def gen_campfire_base():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    noise_rect(img, 0, 0, 16, 16, (122, 122, 118, 255), 9)
    px = img.load()
    # Тёмные вкрапления
    for x, y in [(2, 3), (5, 9), (11, 4), (13, 11), (7, 13), (9, 2), (3, 12)]:
        px[x, y] = (92, 92, 88, 255)
        px[(x + 1) % 16, y] = (100, 100, 96, 255)
    # Нижняя кромка темнее
    for x in range(16):
        px[x, 15] = (96, 96, 92, 255)
    return img


def gen_campfire_log():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    noise_rect(img, 0, 0, 16, 16, (112, 76, 44, 255), 8)
    px = img.load()
    # Продольная кора
    for y in (1, 5, 9, 13):
        for x in range(16):
            r, g, b, a = px[x, y]
            px[x, y] = (max(0, r - 26), max(0, g - 20), max(0, b - 14), 255)
    for y in (3, 11):
        for x in range(0, 16, 2):
            r, g, b, a = px[x, y]
            px[x, y] = (min(255, r + 18), min(255, g + 12), min(255, b + 8), 255)
    return img


def gen_ember(lit=True):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    if lit:
        palette = [(244, 148, 44), (255, 214, 96), (226, 92, 28), (255, 178, 64), (198, 66, 22)]
    else:
        palette = [(62, 54, 50), (44, 38, 36), (82, 74, 68), (54, 48, 44)]
    for y in range(16):
        for x in range(16):
            px[x, y] = tuple(random.choice(palette)) + (255,)
    return img


# ---------------------------------------------------------------- GUI 176x166

GUI_W, GUI_H = 176, 166
SLOT_BG = (50, 34, 22, 255)
SLOT_BORDER = (26, 17, 11, 255)
SLOT_SHADOW = (32, 21, 14, 255)
SLOT_LIGHT = (96, 68, 46, 255)
PANEL = (66, 45, 30, 255)
PANEL_TOP = (78, 54, 36, 255)
EDGE_DARK = (24, 15, 9, 255)
EDGE_LIGHT = (104, 74, 50, 255)


def draw_slot(img, x, y):
    rect(img, x, y, x + 18, y + 18, SLOT_BORDER)
    rect(img, x + 1, y + 1, x + 17, y + 17, SLOT_BG)
    rect(img, x + 1, y + 1, x + 17, y + 2, SLOT_SHADOW)
    rect(img, x + 1, y + 1, x + 2, y + 17, SLOT_SHADOW)
    rect(img, x + 1, y + 16, x + 17, y + 17, SLOT_LIGHT)
    rect(img, x + 16, y + 1, x + 17, y + 17, SLOT_LIGHT)


def gen_gui():
    img = Image.new("RGBA", (GUI_W, GUI_H), PANEL)
    # Шапка
    rect(img, 0, 0, GUI_W, 14, PANEL_TOP)
    # Рамка
    rect(img, 0, 0, GUI_W, 1, EDGE_DARK)
    rect(img, 0, GUI_H - 1, GUI_W, GUI_H, EDGE_DARK)
    rect(img, 0, 0, 1, GUI_H, EDGE_DARK)
    rect(img, GUI_W - 1, 0, GUI_W, GUI_H, EDGE_DARK)
    rect(img, 1, 1, GUI_W - 1, 2, EDGE_LIGHT)
    rect(img, 1, 2, 2, GUI_H - 1, EDGE_LIGHT)
    rect(img, 1, 13, GUI_W - 1, 14, EDGE_DARK)

    # Слоты рюкзака (3x9)
    for row in range(3):
        for col in range(9):
            draw_slot(img, 8 + col * 18, 18 + row * 18)
    # Основной инвентарь
    for row in range(3):
        for col in range(9):
            draw_slot(img, 8 + col * 18, 84 + row * 18)
    # Хотбар
    for col in range(9):
        draw_slot(img, 8 + col * 18, 142)
    return img


# ---------------------------------------------------------------- запись

def save(img, rel_path):
    path = ensure(os.path.join(ROOT, rel_path))
    img.save(path)
    print("записан", os.path.relpath(path))


def main():
    save(gen_backpack_item(), os.path.join("item", "backpack.png"))
    save(gen_compass_item(), os.path.join("item", "waypoint_compass.png"))

    save(gen_tent_side(), os.path.join("block", "tent_side.png"))
    save(gen_tent_top(), os.path.join("block", "tent_top.png"))
    save(gen_tent_front(), os.path.join("block", "tent_front.png"))

    save(gen_campfire_base(), os.path.join("block", "trail_campfire_base.png"))
    save(gen_campfire_log(), os.path.join("block", "trail_campfire_log.png"))
    save(gen_ember(lit=True), os.path.join("block", "trail_campfire_ember_lit.png"))
    save(gen_ember(lit=False), os.path.join("block", "trail_campfire_ember_unlit.png"))

    save(gen_gui(), os.path.join("gui", "backpack.png"))


if __name__ == "__main__":
    main()
