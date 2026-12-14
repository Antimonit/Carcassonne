"""Build a wooden figure from its flat outline: a board cut-out, extruded and seen from a fixed angle.

    extrude_figure.py OUTLINE.svg OUT.json [--pose standing|lying] [--size 164 | --units K]
                      [--yaw D] [--pitch D] [--thickness R]

OUTLINE.svg holds one path: the figure seen straight from the front, standing on its base.
The result (silhouette, face and shaded side strips) goes to
build_svg.py.

Orthographic view, so the picture is the outline under an affine map (the face), a shifted copy
of it (the back) and strips joining the two. Each strip is shaded by the direction it faces.

standing: the figure stands on the board, turned --yaw degrees about the vertical.
lying:    the figure lies on its back with its head pointing --yaw degrees right of straight away.
--pitch is how far the camera looks down. --thickness is the board thickness relative to the
figure's height.

Needs shapely.
"""
import argparse
import json
import math
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from shapely import affinity  # noqa: E402
from shapely.geometry import Polygon  # noqa: E402
from shapely.ops import unary_union  # noqa: E402
from svgpath import parse_path, polygon_path  # noqa: E402

OUTLINE = 2.6                     # outline width, units
LEVELS = 24                       # shading steps
LIGHT = (-0.60, 0.50, 0.62)       # towards the light: upper left, in front (x right, y up, z to camera)
GAIN = 0.85                       # how close a fully lit side gets to the face colour

POSES = {  # yaw, pitch, thickness
    "standing": (-32.7, 15.3, 0.447),  # measured from the original picture of the meeple
    "lying": (35.0, 25.0, 0.447),     # fitted by eye to the original farmer
}


def basis(pose, yaw):
    """Figure axes in world space: right (U), up (V), face normal (N)."""
    c, s = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    if pose == "standing":
        return (c, 0, -s), (0, 1, 0), (s, 0, c)
    head = (s, 0, -c)              # lying: head along the ground, face to the sky
    return (c, 0, s), head, (0, 1, 0)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("outline_svg")
    ap.add_argument("out_json")
    ap.add_argument("--pose", default="standing", choices=POSES)
    ap.add_argument("--size", type=float, default=164, help="larger dimension of the picture, SVG units")
    ap.add_argument("--units", type=float,
                    help="picture units per outline unit, for figures drawn to a common scale; overrides --size")
    ap.add_argument("--yaw", type=float)
    ap.add_argument("--pitch", type=float)
    ap.add_argument("--thickness", type=float)
    args = ap.parse_args()
    yaw, pitch, thickness = (
        given if given is not None else default
        for given, default in zip((args.yaw, args.pitch, args.thickness), POSES[args.pose])
    )

    d = re.search(r'<path[^>]*?\sd="([^"]+)"', open(args.outline_svg).read(), re.DOTALL).group(1)
    ring = max(parse_path(d), key=lambda r: abs(Polygon(r).area))
    flat = Polygon(ring)
    if flat.exterior.is_ccw:       # y points down in the file, so this is clockwise seen with y up
        ring = ring[::-1]
    min_x, min_y, max_x, max_y = flat.bounds
    # figure coordinates: u to the right from the centre, v up from the base
    outline = [(x - (min_x + max_x) / 2, max_y - y) for x, y in ring]
    if outline[0] == outline[-1]:
        outline.pop()
    depth = thickness * (max_y - min_y)

    U, V, N = basis(args.pose, yaw)
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    view = lambda p: (p[0], p[1] * cp - p[2] * sp, p[1] * sp + p[2] * cp)   # camera looking down
    U, V, N = view(U), view(V), view(N)
    length = math.sqrt(sum(c * c for c in LIGHT))
    light = [c / length for c in LIGHT]

    def screen(u, v, t):
        """Point of the figure t behind the face -> (x, y down, depth towards the camera)."""
        p = [u * U[k] + v * V[k] - t * N[k] for k in range(3)]
        return p[0], -p[1], p[2]

    front = [screen(u, v, 0) for u, v in outline]
    back = [screen(u, v, depth) for u, v in outline]
    face = Polygon([p[:2] for p in front]).buffer(0)

    strips = []
    for i, (a, b) in enumerate(zip(outline, outline[1:] + outline[:1])):
        j = (i + 1) % len(outline)
        du, dv = b[0] - a[0], b[1] - a[1]
        seg = math.hypot(du, dv)
        if seg < 1e-9:
            continue
        nu, nv = dv / seg, -du / seg                       # outward normal of the edge in the board plane
        normal = [nu * U[k] + nv * V[k] for k in range(3)]
        quad = Polygon([front[i][:2], front[j][:2], back[j][:2], back[i][:2]])
        if quad.area < 1e-6:
            continue
        quad = quad if quad.is_valid else quad.buffer(0)
        lit = max(0.0, sum(normal[k] * light[k] for k in range(3)))
        z = (front[i][2] + front[j][2] + back[i][2] + back[j][2]) / 4
        strips.append((quad, normal[2] > 0, z, round(min(1.0, GAIN * lit) * LEVELS)))

    silhouette = unary_union([face, Polygon([p[:2] for p in back]).buffer(0)] + [s[0] for s in strips])

    # nearest strips first: each shows only where nothing nearer covers it
    covered, shown = face, {}
    for quad, visible, _, level in sorted((s for s in strips if s[1]), key=lambda s: -s[2]):
        part = quad.difference(covered)
        if not part.is_empty:
            shown.setdefault(level, []).append(part)
        covered = covered.union(quad)

    # fit into the canvas
    x0, y0, x1, y1 = silhouette.bounds
    k = args.units or (args.size - OUTLINE) / max(x1 - x0, y1 - y0)
    print(f"{args.out_json.rsplit('/', 1)[-1]}: {k:.4f} picture units per outline unit")
    pad = OUTLINE / 2 + 1
    place = lambda g: affinity.translate(affinity.scale(g, k, k, origin=(0, 0)), pad - x0 * k, pad - y0 * k)

    def path(geometry):
        geometry = place(geometry).buffer(0)
        polygons = [geometry] if geometry.geom_type == "Polygon" else [
            g for g in getattr(geometry, "geoms", []) if g.geom_type == "Polygon"]
        rings = []
        for polygon in polygons:
            if polygon.area < 0.05:
                continue
            polygon = polygon.simplify(0.04)
            rings.append(list(polygon.exterior.coords)[:-1])
            rings += [list(hole.coords)[:-1] for hole in polygon.interiors]
        return polygon_path(rings)

    # Nested layers of the face colour: layer n covers every strip of level >= n, and each adds a
    # little opacity. Nesting leaves no seams between neighbouring levels.
    shades, previous = [], 0.0
    for level in sorted(l for l in shown if l > 0):
        region = unary_union([g for l, parts in shown.items() if l >= level for g in parts]).buffer(0.02)
        target = level / LEVELS
        data = path(region.intersection(silhouette))
        if data:
            shades.append({"d": data, "opacity": round(1 - (1 - target) / (1 - previous), 4)})
            previous = target

    json.dump(
        {
            "width": round((x1 - x0) * k + 2 * pad, 2),
            "height": round((y1 - y0) * k + 2 * pad, 2),
            "outline": OUTLINE,
            "silhouette": path(silhouette),
            "front": path(face),
            "shades": shades,
        },
        open(args.out_json, "w"),
        indent=1,
    )
    print(f"{args.pose}: yaw {yaw:g}, pitch {pitch:g}, thickness {thickness:g}; "
          f"{len(outline)} outline points, {len(shades)} shade layers")


if __name__ == "__main__":
    main()
