"""Minimal SVG path helpers shared by the figure tools."""
import re


def parse_path(d, steps=12):
    """Flatten a path into closed polylines [(x, y), ...]. Handles M L H V C S Q Z, absolute and relative."""
    tokens = re.findall(r"[MmLlHhVvCcSsQqZz]|[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?", d)
    arity = {"M": 2, "L": 2, "H": 1, "V": 1, "C": 6, "S": 4, "Q": 4, "Z": 0}
    polylines, current, pos, start, last_ctrl, cmd, i = [], [], (0.0, 0.0), (0.0, 0.0), None, None, 0
    while i < len(tokens):
        if tokens[i].isalpha():
            cmd = tokens[i]
            i += 1
        elif cmd in "Mm":  # further coordinate pairs after a moveto are linetos
            cmd = "L" if cmd == "M" else "l"
        kind, relative = cmd.upper(), cmd.islower()
        n = arity[kind]
        args = [float(t) for t in tokens[i:i + n]]
        i += n
        ox, oy = pos if relative else (0.0, 0.0)
        if kind == "Z":
            if current:
                polylines.append(current)
            current, pos, last_ctrl = [], start, None
            continue
        if kind == "M":
            if current:
                polylines.append(current)
            pos = start = (args[0] + ox, args[1] + oy)
            current, last_ctrl = [pos], None
            continue
        if kind == "L":
            pos = (args[0] + ox, args[1] + oy)
        elif kind == "H":
            pos = (args[0] + ox, pos[1])
        elif kind == "V":
            pos = (pos[0], args[0] + oy)
        else:
            pts = [(args[k] + ox, args[k + 1] + oy) for k in range(0, n, 2)]
            if kind == "S":
                reflect = last_ctrl if last_ctrl else pos
                pts = [(2 * pos[0] - reflect[0], 2 * pos[1] - reflect[1])] + pts
            if kind == "Q":
                q, end = pts
                pts = [(pos[0] + 2 / 3 * (q[0] - pos[0]), pos[1] + 2 / 3 * (q[1] - pos[1])),
                       (end[0] + 2 / 3 * (q[0] - end[0]), end[1] + 2 / 3 * (q[1] - end[1])), end]
            p0, (p1, p2, p3) = pos, pts
            for s in range(1, steps + 1):
                t = s / steps
                a, b, c, e = (1 - t) ** 3, 3 * t * (1 - t) ** 2, 3 * t * t * (1 - t), t ** 3
                current.append((a * p0[0] + b * p1[0] + c * p2[0] + e * p3[0],
                                a * p0[1] + b * p1[1] + c * p2[1] + e * p3[1]))
            pos, last_ctrl = p3, p2
            continue
        current.append(pos)
        last_ctrl = None
    if current:
        polylines.append(current)
    return polylines


def polygon_path(rings):
    """Closed polylines -> path data."""
    return " ".join(
        "M" + " L".join(f"{x:.2f},{y:.2f}" for x, y in ring) + " Z" for ring in rings if len(ring) >= 3
    )
