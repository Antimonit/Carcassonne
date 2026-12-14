"""Make a figure outline from a flat front-view silhouette picture: a dark shape on a light or
transparent background.

    outline_from_silhouette.py PICTURE OUTLINE.svg [--box X0,Y0,X1,Y1] [--asymmetric] [--mirror]

--box picks one silhouette out of a picture with several. The largest dark shape inside it is
used. The shape is averaged with its mirror image unless --asymmetric is given; --mirror
flips an asymmetric shape left to right.

Needs pillow, numpy, scipy and potracer.
"""
import argparse
import os
import sys

import numpy as np
from PIL import Image
from scipy import ndimage

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from outlines import write_outline  # noqa: E402

WORK = 1000  # working height in pixels


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("silhouette")
    ap.add_argument("outline_svg")
    ap.add_argument("--asymmetric", action="store_true")
    ap.add_argument("--box", help="X0,Y0,X1,Y1 in pixels")
    ap.add_argument("--mirror", action="store_true")
    args = ap.parse_args()

    picture = Image.open(args.silhouette).convert("RGBA")
    if args.box:
        picture = picture.crop(tuple(int(v) for v in args.box.split(",")))
    if args.mirror:
        picture = picture.transpose(Image.FLIP_LEFT_RIGHT)
    px = np.asarray(picture).astype(np.float32) / 255
    # brightness over a white background, rescaled so the shape is 1 and the background 0;
    # lighter guide lines and frames around the shape then stay below the threshold
    light = 1 - px[..., 3] * (1 - px[..., :3].max(axis=2))
    dark = np.percentile(light, 5)
    ink = np.clip((light.max() - light) / max(light.max() - dark, 1e-3), 0, 1)
    labels, n = ndimage.label(ink > 0.75)
    blob = labels == 1 + int(np.argmax(ndimage.sum(ink > 0.75, labels, range(1, n + 1))))
    ys, xs = np.flatnonzero(blob.any(axis=1)), np.flatnonzero(blob.any(axis=0))
    y0, y1, x0, x1 = ys[0], ys[-1] + 1, xs[0], xs[-1] + 1
    # keep the antialiased edge of the blob, drop everything not attached to it
    ink = np.where(ndimage.binary_dilation(blob, iterations=2), ink, 0)[y0:y1, x0:x1]
    ink = np.pad(ink, 2)

    scale = WORK / (y1 - y0)
    size = (round(ink.shape[1] * scale), round(ink.shape[0] * scale))
    big = np.asarray(Image.fromarray(ink).resize(size, Image.BICUBIC))
    # blur away the staircase that the antialiasing of a small picture leaves on diagonals
    mask = ndimage.gaussian_filter(big, 0.7 * scale) > 0.5
    print(f"{x1 - x0}x{y1 - y0} px silhouette")
    write_outline(mask, 0.25 * scale, args.outline_svg, symmetric=not args.asymmetric)


if __name__ == "__main__":
    main()
