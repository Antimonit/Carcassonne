"""Make a figure outline from a vector drawing of its front view.

    outline_from_vector.py DRAWING.svg OUTLINE.svg

DRAWING.svg is an SVG whose paths use absolute coordinates. The
curves are kept as they are, only moved and scaled so the outline is 100 units tall.
Standard library only.
"""
import re
import sys

PAIR = re.compile(r"(-?\d+\.?\d*),(-?\d+\.?\d*)")
MARGIN = 5


def main(drawing_svg, outline_svg):
    d = " ".join(re.findall(r'<path[^>]*?\sd="([^"]+)"', open(drawing_svg).read()))
    if re.search(r"[a-df-z]", d):
        raise SystemExit("relative path commands are not supported")
    points = [(float(x), float(y)) for x, y in PAIR.findall(d)]
    x0, x1 = min(p[0] for p in points), max(p[0] for p in points)
    y0, y1 = min(p[1] for p in points), max(p[1] for p in points)
    k = 100 / (y1 - y0)
    d = PAIR.sub(lambda m: f"{(float(m.group(1)) - x0) * k + MARGIN:.2f},{(float(m.group(2)) - y0) * k + MARGIN:.2f}", d)
    w = (x1 - x0) * k + 2 * MARGIN
    open(outline_svg, "w").write(
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{w:.2f}" height="{100 + 2 * MARGIN}" '
        f'viewBox="0 0 {w:.2f} {100 + 2 * MARGIN}">\n'
        '  <!-- The figure seen straight from the front, standing on its base. extrude_figure.py turns it into the pictures. -->\n'
        f'  <path id="outline" fill="#b0b0b0" stroke="#000" stroke-width="0.5" d="{d}"/>\n'
        '</svg>\n'
    )
    print(f"{outline_svg.rsplit('/', 1)[-1]}: {len(points)} points, {w - 2 * MARGIN:.0f} x 100")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
