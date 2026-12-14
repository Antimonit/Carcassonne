"""Make an outline exactly mirror symmetrical by copying its left half onto the right.

    mirror_outline.py OUTLINE.svg [--right]

The axis is the middle of the drawing. --right copies the right half onto the left instead.
The outline must be one closed path of absolute M and C commands. Standard library only.
"""
import argparse
import re

NUM = re.compile(r"-?\d+\.?\d*")


def split(seg, t):
    """de Casteljau: the two halves of a cubic at t."""
    p0, p1, p2, p3 = seg
    lerp = lambda a, b: (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)
    a, b, c = lerp(p0, p1), lerp(p1, p2), lerp(p2, p3)
    d, e = lerp(a, b), lerp(b, c)
    f = lerp(d, e)
    return (p0, a, d, f), (f, e, c, p3)


def crossing(seg, axis):
    """t where the cubic crosses the axis, by bisection on its end points."""
    x = lambda t: split(seg, t)[0][3][0] - axis
    lo, hi = 0.0, 1.0
    for _ in range(50):
        mid = (lo + hi) / 2
        if (x(lo) < 0) == (x(mid) < 0):
            lo = mid
        else:
            hi = mid
    return (lo + hi) / 2


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("outline")
    parser.add_argument("--right", action="store_true")
    args = parser.parse_args()

    svg = open(args.outline).read()
    match = re.search(r'(<path id="outline"[^>]*?\sd=")([^"]+)(")', svg)
    d = match.group(2)
    if re.sub(r"[-\d.,\sC]", "", d) not in ("M", "MZ"):
        raise SystemExit("only one closed path of absolute M and C commands is supported")
    n = [float(v) for v in NUM.findall(d)]
    pts = list(zip(n[0::2], n[1::2]))
    segs = [tuple(pts[i:i + 4]) for i in range(0, len(pts) - 1, 3)]
    if segs[-1][3] != segs[0][0]:
        segs.append((segs[-1][3], segs[-1][3], segs[0][0], segs[0][0]))

    axis = float(re.search(r'viewBox="0 0 ([\d.]+)', svg).group(1)) / 2
    side = (lambda x: x > axis) if args.right else (lambda x: x < axis)

    # cut every segment at the axis and keep the pieces on the wanted side
    kept = []
    for seg in segs:
        a, b = seg[0][0], seg[3][0]
        if side(a) != side(b) and a != axis and b != axis:
            first, second = split(seg, crossing(seg, axis))
            kept.append((first if side(a) else second, side(a)))      # flag: this piece ends on the axis
        elif side(a) or side(b):
            kept.append((seg, None))
    # rotate so the chain starts where the outline enters the wanted side
    start = next(i for i, (_, ends) in enumerate(kept) if ends is False)
    half = [list(seg) for seg, _ in kept[start:] + kept[:start]]
    # end points exactly on the axis, leaving it at a right angle, so the two halves join smoothly
    half[0][0] = (axis, half[0][0][1]); half[0][1] = (half[0][1][0], half[0][0][1])
    half[-1][3] = (axis, half[-1][3][1]); half[-1][2] = (half[-1][2][0], half[-1][3][1])

    flip = lambda p: (2 * axis - p[0], p[1])
    other = [[flip(p) for p in reversed(seg)] for seg in reversed(half)]
    f = lambda p: f"{p[0]:.2f},{p[1]:.2f}"
    out = "M" + f(half[0][0]) + " " + " ".join(f"C{f(s[1])} {f(s[2])} {f(s[3])}" for s in half + other) + " Z"
    open(args.outline, "w").write(svg[:match.start(2)] + out + svg[match.end(2):])
    print(f"{args.outline.rsplit('/', 1)[-1]}: {len(half)} segments mirrored about x = {axis:.2f}")


if __name__ == "__main__":
    main()
