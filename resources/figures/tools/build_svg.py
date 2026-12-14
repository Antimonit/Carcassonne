"""Turn the paths of extrude_figure.py (json) into the master SVG of a wooden figure.

    build_svg.py PATHS.json OUT.svg [--neutral] [--outline centred] [--canvas 208]

--neutral uses the colours given in the json (dragon, fairy, ...). Without it the figure gets
the red player colours, which export_figures.py swaps per player.
"""
import argparse
import json

TEMPLATE = """<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink"
     width="{cw}" height="{ch}" viewBox="{vx} {vy} {cw} {ch}">
  <defs>
    <!-- The two colours of the figure. For player figures export_figures.py swaps them per player. -->
    <linearGradient id="color-front"><stop stop-color="{front_color}"/></linearGradient>
    <linearGradient id="color-side"><stop stop-color="{side_color}"/></linearGradient>

    <path id="silhouette" d="{silhouette}"/>
    <path id="face" d="{front}"/>
    <clipPath id="clip-silhouette"><use xlink:href="#silhouette"/></clipPath>
    <clipPath id="clip-face"><use xlink:href="#face"/></clipPath>

    <!-- Wood grain: thin growth rings around a centre far outside the figure, wobbled a little,
         plus faint broad streaks of uneven stain along the rings. export_figures.py moves the
         centre and reseeds the noise so that every exported image has its own pattern. -->
    <radialGradient id="rings" gradientUnits="userSpaceOnUse" cx="{rx}" cy="{ry}" r="5.4" spreadMethod="reflect">
      <stop offset="0" stop-color="#000" stop-opacity="0"/>
      <stop offset="0.72" stop-color="#000" stop-opacity="0"/>
      <stop offset="1" stop-color="#000" stop-opacity="1"/>
    </radialGradient>
    <filter id="wobble" x="0" y="0" width="1" height="1" color-interpolation-filters="sRGB">
      <feTurbulence type="fractalNoise" baseFrequency="0.03" numOctaves="2" seed="4"/>
      <feDisplacementMap in="SourceGraphic" scale="5" xChannelSelector="R" yChannelSelector="G"/>
    </filter>
    <filter id="stain-dark" x="0" y="0" width="1" height="1" color-interpolation-filters="sRGB">
      <feTurbulence type="fractalNoise" baseFrequency="0.005 0.09" numOctaves="2" seed="11"/>
      <feColorMatrix values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  3 0 0 0 -1.5"/>
    </filter>
    <filter id="stain-light" x="0" y="0" width="1" height="1" color-interpolation-filters="sRGB">
      <feTurbulence type="fractalNoise" baseFrequency="0.005 0.09" numOctaves="2" seed="11"/>
      <feColorMatrix values="0 0 0 0 1  0 0 0 0 1  0 0 0 0 1  -3 0 0 0 1.5"/>
    </filter>

    <linearGradient id="face-light" x1="0.3" y1="0" x2="0.7" y2="1">
      <stop offset="0" stop-color="#fff" stop-opacity="0.10"/>
      <stop offset="0.55" stop-color="#fff" stop-opacity="0"/>
      <stop offset="1" stop-color="#000" stop-opacity="0.16"/>
    </linearGradient>
  </defs>

{outline_under}  <g clip-path="url(#clip-silhouette)">
    <use xlink:href="#silhouette" fill="url(#color-side)"/>
{shades}    <use xlink:href="#face" fill="url(#color-front)"/>
    <use xlink:href="#face" fill="url(#face-light)"/>
    <g id="grain">
      <rect x="{gx}" y="{gy}" width="{gs}" height="{gs}" fill="url(#rings)" filter="url(#wobble)" opacity="0.13"/>
      <g id="stain" transform="rotate(-65 {cx} {cy})">
        <rect x="{gx}" y="{gy}" width="{gs}" height="{gs}" filter="url(#stain-dark)" opacity="0.10"/>
        <rect x="{gx}" y="{gy}" width="{gs}" height="{gs}" filter="url(#stain-light)" opacity="0.07"/>
      </g>
    </g>
    <!-- bevel between the face and the sides; on outer edges it shows as a faint light rim -->
    <use xlink:href="#face" fill="none" stroke="#fff" stroke-opacity="0.22" stroke-width="0.9"/>
  </g>
{outline_over}</svg>
"""


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("paths_json")
    ap.add_argument("out_svg")
    ap.add_argument("--neutral", action="store_true")
    ap.add_argument("--canvas", type=float,
                    help="side of a square canvas with the figure centred in it, so that figures of "
                         "different sizes share one picture size")
    ap.add_argument("--outline", choices=("outside", "centred"), default="outside",
                    help="centred: the black outline straddles the figure's edge; outside: it lies wholly outside it")
    args = ap.parse_args()

    p = json.load(open(args.paths_json))
    # side strips lit to different degrees, as layers of the face colour
    shades = "".join(
        f'      <path d="{shade["d"]}" fill="url(#color-front)" fill-opacity="{shade["opacity"]:g}"/>\n'
        for shade in p["shades"]
    )
    if shades:
        shades = "    <g id=\"sides\">\n" + shades + "    </g>\n"
    w, h = p["width"], p["height"]
    size = round(1.5 * max(w, h))
    # An outside outline is a stroke of twice the width under the figure, so only its outer half
    # shows; the canvas grows by half an outline on every side to hold it.
    outside = args.outline == "outside"
    grow = p["outline"] / 2 if outside else 0
    stroke = ('  <use xlink:href="#silhouette" fill="none" stroke="#0c0a0a" stroke-width="{:g}" '
              'stroke-linejoin="round"/>\n').format(p["outline"] * (2 if outside else 1))
    cw, ch = (args.canvas, args.canvas) if args.canvas else (w + 2 * grow, h + 2 * grow)
    if cw < w + 2 * grow - 2 or ch < h + 2 * grow - 2:     # the figure's own canvas has 1 unit to spare per side
        raise SystemExit(f"{args.out_svg}: figure of {w:g} x {h:g} does not fit a canvas of {args.canvas:g}")
    open(args.out_svg, "w").write(TEMPLATE.format(
        cw=f"{cw:g}", ch=f"{ch:g}", vx=f"{(w - cw) / 2:g}", vy=f"{(h - ch) / 2:g}",
        outline_under=stroke if outside else "", outline_over="" if outside else stroke,
        cx=f"{w / 2:g}", cy=f"{h / 2:g}",
        gx=f"{w / 2 - size / 2:g}", gy=f"{h / 2 - size / 2:g}", gs=size,
        rx=f"{w / 2 + 240:g}", ry=f"{h / 2 + 112:g}",
        front_color=p["front_color"] if args.neutral else "#db2026",
        side_color=p["side_color"] if args.neutral else "#88070b",
        silhouette=p["silhouette"], front=p["front"],
        shades=shades,
    ))


if __name__ == "__main__":
    main()
