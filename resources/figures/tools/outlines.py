"""Used by outline_from_silhouette.py: mirror symmetry and writing an outline SVG from a mask."""
import numpy as np
import potrace  # the package to install is "potracer"; "potrace" is a different library
from scipy import ndimage

MARGIN = 5


def shift(mask, dx, dy):
    out = np.zeros_like(mask)
    h, w = mask.shape
    out[max(dy, 0):h + min(dy, 0), max(dx, 0):w + min(dx, 0)] = \
        mask[max(-dy, 0):h + min(-dy, 0), max(-dx, 0):w + min(-dx, 0)]
    return out


def iou(a, b):
    return (a & b).sum() / max((a | b).sum(), 1)


def mirror_score(mask):
    """Best overlap of a mask with its mirror image, and the axis (px) it is mirrored about."""
    xs = np.flatnonzero(mask.any(axis=0))
    score = lambda axis2: iou(mask, shift(mask[:, ::-1], axis2 - (mask.shape[1] - 1), 0))
    # axis in half pixels: coarse over the middle 30% of the shape, then fine
    centre, reach = xs[0] + xs[-1], max(12, round(0.3 * (xs[-1] - xs[0])))
    step = max(1, reach // 20)
    best = max((score(a), a) for a in range(centre - reach, centre + reach + 1, step))
    best = max((score(a), a) for a in range(best[1] - step, best[1] + step + 1))
    return best[0], best[1] / 2


def write_outline(mask, blur, outline_svg, symmetric):
    """mask: the figure seen from the front (rows top to bottom). Written 100 units tall.

    symmetric: the outline is the mean of the shape and its mirror image."""
    shape = mask.astype(np.float32)
    if symmetric:
        overlap, axis = mirror_score(mask)
        print(f"mirror overlap {overlap:.3f}")
        mirrored = shift(mask[:, ::-1], round(2 * axis) - (mask.shape[1] - 1), 0)
        shape = (shape + mirrored) / 2
    shape = ndimage.gaussian_filter(shape, blur) > 0.5

    ys, xs = np.flatnonzero(shape.any(axis=1)), np.flatnonzero(shape.any(axis=0))
    k = 100 / (ys[-1] + 1 - ys[0])
    f = lambda q: f"{(q.x - xs[0]) * k + MARGIN:.2f},{(q.y - ys[0]) * k + MARGIN:.2f}"
    d = []
    # potracer treats False as ink
    for curve in potrace.Bitmap(~shape).trace(turdsize=200, alphamax=1.15, opttolerance=1.5):
        d.append(f"M{f(curve.start_point)}")
        for s in curve.segments:
            d.append(f"L{f(s.c)} L{f(s.end_point)}" if s.is_corner else f"C{f(s.c1)} {f(s.c2)} {f(s.end_point)}")
        d.append("Z")
    w = (xs[-1] + 1 - xs[0]) * k + 2 * MARGIN
    open(outline_svg, "w").write(
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{w:.2f}" height="{100 + 2 * MARGIN}" '
        f'viewBox="0 0 {w:.2f} {100 + 2 * MARGIN}">\n'
        '  <!-- The figure seen straight from the front, standing on its base. extrude_figure.py turns it into the pictures. -->\n'
        f'  <path id="outline" fill="#b0b0b0" stroke="#000" stroke-width="0.5" d="{" ".join(d)}"/>\n'
        '</svg>\n'
    )
