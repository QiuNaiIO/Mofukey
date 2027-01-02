#!/usr/bin/env python3
"""Render the horizontal release illustration for Mofukey.

The release workflow and the in-app update dialog use a wide illustration instead
of an app screenshot. Keep one image per tag under docs/releases/ so older
release notes never point at a file that a future release overwrites.
"""

from __future__ import annotations

import argparse
import math
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont, ImageOps


ROOT = Path(__file__).resolve().parent.parent
DRAWABLE = ROOT / "app/src/main/res/drawable-nodpi"
W, H = 1600, 800

INK = (24, 55, 47)
MUTED = (78, 113, 101)
GREEN = (47, 122, 98)
GREEN_SOFT = (225, 239, 230)
CREAM = (249, 249, 243)

THEMES = [
    {
        "name": "Mochi",
        "login": "QiuNaiIO",
        "rim": (140, 198, 174),
        "soft": (225, 242, 233),
        "avatar": "user_avatar.jpg",
    },
    {
        "name": "Material 3",
        "login": "top-xiaoshi",
        "rim": (180, 164, 228),
        "soft": (239, 234, 250),
        "avatar": "contributor_top_xiaoshi.jpg",
    },
    {
        "name": "iOS",
        "login": "feice11",
        "rim": (119, 184, 234),
        "soft": (227, 242, 252),
        "avatar": "contributor_feice11.jpg",
    },
    {
        "name": "Nothing",
        "login": "MovTery",
        "rim": (60, 62, 68),
        "soft": (235, 235, 233),
        "avatar": "contributor_movtery.jpg",
    },
]


def font(path: str, size: int, index: int = 0) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(path, size=size, index=index)


def font_or_fallback(candidates: list[tuple[str, int]], size: int) -> ImageFont.FreeTypeFont:
    for path, index in candidates:
        try:
            return font(path, size, index)
        except OSError:
            continue
    return ImageFont.load_default(size=size)


def bold(size: int) -> ImageFont.FreeTypeFont:
    return font_or_fallback(
        [
            ("/system/fonts/NotoSansCJK-Bold.ttc", 2),
            ("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 2),
            ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 0),
        ],
        size,
    )


def regular(size: int) -> ImageFont.FreeTypeFont:
    return font_or_fallback(
        [
            ("/system/fonts/NotoSansCJK-Regular.ttc", 2),
            ("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", 2),
            ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 0),
        ],
        size,
    )


def latin_bold(size: int) -> ImageFont.FreeTypeFont:
    return font_or_fallback(
        [
            ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 0),
            ("/system/fonts/NotoSansCJK-Bold.ttc", 2),
        ],
        size,
    )


def latin_regular(size: int) -> ImageFont.FreeTypeFont:
    return font_or_fallback(
        [
            ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 0),
            ("/system/fonts/NotoSansCJK-Regular.ttc", 2),
        ],
        size,
    )


def rounded_mask(size: tuple[int, int], radius: int) -> Image.Image:
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size[0] - 1, size[1] - 1), radius=radius, fill=255)
    return mask


def paste_shadow(canvas: Image.Image, box: tuple[int, int, int, int], blur: int, alpha: int = 70) -> None:
    shadow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(shadow)
    d.ellipse(box, fill=(30, 70, 54, alpha))
    shadow = shadow.filter(ImageFilter.GaussianBlur(blur))
    canvas.alpha_composite(shadow)


def circle_avatar(path: Path, size: int) -> Image.Image:
    image = Image.open(path).convert("RGB")
    image = ImageOps.fit(image, (size, size), method=Image.Resampling.LANCZOS, centering=(0.5, 0.5))
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
    result = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    result.paste(image, (0, 0), mask)
    return result


def draw_pill(
    draw: ImageDraw.ImageDraw,
    x: int,
    y: int,
    label: str,
    face: ImageFont.FreeTypeFont,
    fill: tuple[int, int, int],
    ink: tuple[int, int, int],
    pad_x: int = 22,
    pad_y: int = 13,
) -> tuple[int, int]:
    box = draw.textbbox((0, 0), label, font=face)
    width = box[2] - box[0] + pad_x * 2
    height = box[3] - box[1] + pad_y * 2
    draw.rounded_rectangle((x, y, x + width, y + height), radius=height // 2, fill=fill)
    draw.text((x + pad_x - box[0], y + pad_y - box[1]), label, font=face, fill=ink)
    return width, height


def star(draw: ImageDraw.ImageDraw, cx: int, cy: int, radius: int, color: tuple[int, int, int, int]) -> None:
    points = []
    for i in range(8):
        angle = -math.pi / 2 + i * math.pi / 4
        r = radius if i % 2 == 0 else radius * 0.28
        points.append((cx + math.cos(angle) * r, cy + math.sin(angle) * r))
    draw.polygon(points, fill=color)


def draw_label(
    canvas: Image.Image,
    draw: ImageDraw.ImageDraw,
    cx: int,
    cy: int,
    label: str,
    theme: dict,
) -> None:
    face = bold(25)
    box = draw.textbbox((0, 0), label, font=face)
    width = box[2] - box[0] + 28
    height = 48
    x1 = cx - 101
    x0 = x1 - width
    y0 = cy - height // 2
    draw.rounded_rectangle(
        (x0, y0, x1, y0 + height),
        radius=height // 2,
        fill=(255, 255, 255, 232),
        outline=theme["rim"] + (255,),
        width=2,
    )
    draw.text(
        ((x0 + x1) // 2, cy - 1),
        label,
        font=face,
        fill=INK,
        anchor="mm",
    )


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--version", required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--subtitle", default="四套主题 · 软麻薯鸣谢")
    parser.add_argument("--library-version", default="0.8.8")
    args = parser.parse_args()

    canvas = Image.new("RGBA", (W, H), CREAM + (255,))
    gradient = Image.new("RGBA", (W, H))
    gp = gradient.load()
    for y in range(H):
        t = y / (H - 1)
        gp_row = (
            int(251 - 8 * t),
            int(251 - 3 * t),
            int(245 - 3 * t),
            255,
        )
        for x in range(W):
            gp[x, y] = gp_row
    canvas = Image.alpha_composite(canvas, gradient)

    blobs = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    bd = ImageDraw.Draw(blobs)
    bd.ellipse((-230, -280, 570, 390), fill=(192, 226, 203, 175))
    bd.ellipse((1050, -300, 1770, 330), fill=(204, 224, 244, 170))
    bd.ellipse((1010, 430, 1800, 1110), fill=(226, 215, 244, 155))
    bd.ellipse((-240, 570, 520, 1090), fill=(245, 220, 207, 150))
    bd.ellipse((1015, 95, 1635, 720), fill=(255, 255, 255, 100))
    canvas = Image.alpha_composite(canvas, blobs.filter(ImageFilter.GaussianBlur(88)))

    draw = ImageDraw.Draw(canvas)

    star(draw, 1480, 175, 25, (255, 255, 255, 190))
    star(draw, 1110, 215, 18, (255, 255, 255, 180))
    star(draw, 1550, 470, 16, (255, 255, 255, 210))
    star(draw, 1060, 660, 20, (255, 255, 255, 175))
    for x, y, r, c in [
        (1510, 350, 7, (47, 122, 98, 100)),
        (1455, 680, 8, (119, 184, 234, 140)),
    ]:
        draw.ellipse((x - r, y - r, x + r, y + r), fill=c)

    # Mofukey mascot
    logo = Image.open(DRAWABLE / "app_logo.png").convert("RGBA")
    logo.thumbnail((300, 300), Image.Resampling.LANCZOS)
    border = Image.new("RGBA", (logo.width + 28, logo.height + 28), (0, 0, 0, 0))
    border_draw = ImageDraw.Draw(border)
    border_draw.rounded_rectangle((0, 0, border.width - 1, border.height - 1), radius=78, fill=(255, 255, 255, 255))
    border.alpha_composite(logo, (14, 14))
    border = border.rotate(-5, resample=Image.Resampling.BICUBIC, expand=True)
    paste_shadow(canvas, (105, 270, 405, 610), 30, 90)
    canvas.alpha_composite(border, (78, 255))

    # Headline block
    draw = ImageDraw.Draw(canvas)
    draw.text((474, 140), "RELEASE NOTES", font=latin_bold(27), fill=GREEN)
    draw.text((470, 200), "MOFUKEY", font=latin_bold(108), fill=INK)
    version_face = latin_bold(35)
    draw_pill(draw, 474, 355, f"v{args.version}", version_face, GREEN, (255, 255, 255), pad_x=28, pad_y=14)
    draw.text((470, 445), args.subtitle, font=bold(52), fill=INK)
    draw.text((474, 530), "Mochi  ·  Material 3  ·  iOS  ·  Nothing", font=latin_regular(28), fill=MUTED)
    draw_pill(
        draw,
        474,
        620,
        f"Mochi Compose {args.library_version}",
        latin_bold(25),
        GREEN_SOFT,
        GREEN,
        pad_x=22,
        pad_y=12,
    )
    draw.text((1152, 88), "GitHub 贡献者", font=bold(26), fill=GREEN)

    # Bamboo skewer with four theme mochi avatars
    top = (1372, 145)
    bottom = (1420, 690)
    shadow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    sd.line([top, bottom], fill=(60, 80, 60, 70), width=18)
    sd.line((1335, 708, 1510, 708), fill=(60, 80, 60, 80), width=14)
    canvas.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(10)))

    draw = ImageDraw.Draw(canvas)
    draw.line([top, bottom], fill=(173, 121, 70, 255), width=14)
    draw.line([top, bottom], fill=(207, 156, 96, 255), width=7)
    draw.line((1335, 708, 1510, 708), fill=(173, 121, 70, 255), width=14)
    draw.line((1335, 706, 1510, 706), fill=(207, 156, 96, 255), width=6)

    centers = [260, 375, 490, 605]
    for index, (theme, cy) in enumerate(zip(THEMES, centers)):
        t = (cy - top[1]) / (bottom[1] - top[1])
        cx = round(top[0] + (bottom[0] - top[0]) * t)
        radius = 82
        paste_shadow(canvas, (cx - 84, cy - 70, cx + 91, cy + 105), 18, 75)
        draw = ImageDraw.Draw(canvas)
        draw.ellipse(
            (cx - radius, cy - radius, cx + radius, cy + radius),
            fill=theme["rim"] + (255,),
        )
        avatar = circle_avatar(DRAWABLE / theme["avatar"], 132)
        canvas.alpha_composite(avatar, (cx - 66, cy - 66))
        draw = ImageDraw.Draw(canvas)
        draw.ellipse(
            (cx - radius + 9, cy - radius + 9, cx + radius - 9, cy + radius - 9),
            outline=(255, 255, 255, 80),
            width=2,
        )
        highlight = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
        hd = ImageDraw.Draw(highlight)
        hd.ellipse((cx - 59, cy - 67, cx - 10, cy - 39), fill=(255, 255, 255, 90))
        canvas.alpha_composite(highlight.filter(ImageFilter.GaussianBlur(5)))
        draw = ImageDraw.Draw(canvas)
        draw_label(canvas, draw, cx, cy, f"@{theme['login']}", theme)

    output = args.output
    output.parent.mkdir(parents=True, exist_ok=True)
    canvas.convert("RGB").save(output, "PNG", optimize=True)


if __name__ == "__main__":
    main()
