#!/usr/bin/env python3
"""Export a figure master SVG to PNG and lossless WebP.

    export_figures.py figure_NAME.svg PNG_DIR WEBP_DIR [--neutral] [--scale 1]

Player figures are written in all six player colours as figure_NAME_<color>.{png,webp};
--neutral writes a single figure_NAME.{png,webp} in the master's own colours.

Every exported image gets its own wood pattern: ring centre, ring spacing and noise seeds are
drawn from a random generator seeded with the file name, so re-exporting gives the same result.

Needs Inkscape and cwebp. Standard library only.
"""
import argparse
import math
import os
import random
import re
import shutil
import subprocess
import tempfile

# front, side: sampled from the original meeple images
COLORS = {
    "black": ("#2f2e2f", "#1a1819"),
    "blue": ("#1e71b1", "#074470"),
    "green": ("#36a848", "#106d2b"),
    "pink": ("#d186a9", "#b25885"),
    "red": ("#db2026", "#88070b"),
    "yellow": ("#e9dd34", "#8e8a1d"),
}

INKSCAPE = shutil.which("inkscape") or "/Applications/Inkscape.app/Contents/MacOS/inkscape"


def sub_once(pattern, replacement, svg, what):
    svg, count = re.subn(pattern, replacement, svg, flags=re.DOTALL)
    if count != 1:
        raise SystemExit(f"expected exactly one {what} in the master, found {count}")
    return svg


def recolor(svg, front, side):
    for gradient_id, color in (("color-front", front), ("color-side", side)):
        svg = sub_once(
            rf'(<linearGradient id="{gradient_id}"><stop stop-color=")#[0-9a-fA-F]{{6}}',
            rf"\g<1>{color}", svg, f"#{gradient_id} swatch",
        )
    return svg


def vary_grain(svg, key):
    rng = random.Random(key)
    left, top, width, height = map(float, re.search(r'viewBox="([-\d.]+) ([-\d.]+) ([\d.]+) ([\d.]+)"', svg).groups())
    angle = rng.uniform(0, 360)       # where the centre of the tree lies, seen from the figure
    distance = rng.uniform(130, 420)  # the closer, the more curved the rings
    cx = left + width / 2 + distance * math.cos(math.radians(angle))
    cy = top + height / 2 + distance * math.sin(math.radians(angle))
    spacing = rng.uniform(4.4, 6.4)

    svg = sub_once(
        r'(<radialGradient id="rings"[^>]*? cx=")[^"]*(" cy=")[^"]*(" r=")[^"]*',
        rf"\g<1>{cx:.1f}\g<2>{cy:.1f}\g<3>{spacing:.2f}", svg, "#rings gradient",
    )
    svg = sub_once(r'(<filter id="wobble".*?seed=")\d+', rf"\g<1>{rng.randrange(1, 1000)}", svg, "#wobble seed")
    svg = sub_once(r'(<feDisplacementMap [^>]*?scale=")[^"]*', rf"\g<1>{rng.uniform(3, 8):.1f}", svg, "wobble scale")
    stain_seed = rng.randrange(1, 1000)
    for name in ("stain-dark", "stain-light"):
        svg = sub_once(rf'(<filter id="{name}".*?seed=")\d+', rf"\g<1>{stain_seed}", svg, f"#{name} seed")
    # the stain streaks run along the rings, i.e. across the direction to the centre
    svg = sub_once(r'(<g id="stain" transform="rotate\()[-\d.]+', rf"\g<1>{(angle + 90) % 180:.1f}", svg, "#stain group")
    return svg


def render(svg, stem, png_dir, webp_dir, scale, tmp):
    source = os.path.join(tmp, f"{stem}.svg")
    with open(source, "w") as f:
        f.write(vary_grain(svg, stem))
    png = os.path.join(png_dir, f"{stem}.png")
    webp = os.path.join(webp_dir, f"{stem}.webp")
    subprocess.run(
        [INKSCAPE, "--export-type=png", f"--export-dpi={96 * scale:g}", "-o", png, source],
        check=True, stderr=subprocess.DEVNULL,
    )
    subprocess.run(["cwebp", "-quiet", "-lossless", "-z", "9", png, "-o", webp], check=True)
    print(webp)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("master")
    ap.add_argument("png_dir")
    ap.add_argument("webp_dir")
    ap.add_argument("--neutral", action="store_true", help="single image in the master's own colours")
    ap.add_argument("--scale", type=float, default=1, help="pixels per SVG unit")
    args = ap.parse_args()

    name = os.path.splitext(os.path.basename(args.master))[0]
    svg = open(args.master).read()
    os.makedirs(args.png_dir, exist_ok=True)
    os.makedirs(args.webp_dir, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        if args.neutral:
            render(svg, name, args.png_dir, args.webp_dir, args.scale, tmp)
        else:
            for color, (front, side) in COLORS.items():
                render(recolor(svg, front, side), f"{name}_{color}", args.png_dir, args.webp_dir, args.scale, tmp)


if __name__ == "__main__":
    main()
