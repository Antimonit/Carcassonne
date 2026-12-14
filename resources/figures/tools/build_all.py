"""Build every figure picture from the outlines: extrude, add colour and grain, export.

    build_all.py [NAME ...]

Run from the repository root with a Python that has shapely. Without names, builds all figures.
All figures are drawn to one scale. The figures a player places on tiles are centred on the same
square canvas, so the app shows them all in a box of one size; the others have a canvas of their own.
"""
import json
import os
import subprocess
import sys
import tempfile

TOOLS = os.path.dirname(os.path.abspath(__file__))
FIGURES = os.path.dirname(TOOLS)
DRAWABLE = os.path.join(FIGURES, "..", "..", "ui", "src", "commonMain", "composeResources", "drawable")

MEEPLE_HEIGHT, MEEPLE_THICKNESS = 15.98, 9.94    # mm
UNITS = 1.4208      # picture units per outline unit for the meeple, which then fills 164 units
THICKNESS = 0.447   # drawn thickness of the meeple, of its height: thinner than the real piece, as in the game's art
CANVAS = 224        # picture units, for the figures placed on tiles; the app shows it in a 54 dp box

# name: (outline, pose, height in mm, thickness in mm[, front colour, side colour for neutral figures])
# Sizes are caliper measurements of the wooden pieces, from
# https://www.carcassonnecentral.com/community/index.php?topic=28.0
# (the first post, and reply #10 for the abbot, messenger, robber, mage and witch).
# resources/figures/measurements.md records all of them, including pieces not drawn yet.
# The pieces marked "set" were not measured there: their height is taken from a
# picture of the whole set, relative to the meeple, and their thickness is assumed to be the meeple's.
FIGURES_TO_BUILD = {
    "meeple": ("meeple", "standing", 15.98, 9.94),
    "farmer": ("meeple", "lying", 15.98, 9.94),
    "large_meeple": ("meeple", "standing", 19.28, 9.88),
    "large_farmer": ("meeple", "lying", 19.28, 9.88),
    "builder": ("builder", "standing", 20.52, 9.80),
    "pig": ("pig", "standing", 11.15, 8.01),
    "mayor": ("mayor", "standing", 18.70, 10.15),
    "wagon": ("wagon", "standing", 10.08, 10.12),
    "barn": ("barn", "standing", 15.07, 18.86),
    "abbot": ("abbot", "standing", 20.98, 9.83),
    "messenger": ("messenger", "standing", 15.08, 8.81),
    "robber": ("robber", "standing", 17.72, 9.12),
    "ringmaster": ("ringmaster", "standing", 20.1, 9.94),   # set
    "shepherd": ("shepherd", "standing", 17.4, 9.94),       # set
    "fairy": ("fairy", "standing", 18.05, 10.11, "#dfdfdf", "#858585"),
    "dragon": ("dragon", "standing", 24.88, 12.03, "#a61a27", "#6e111a"),
    "witch": ("witch", "standing", 20.41, 10.20, "#b75a1b", "#6d3610"),
    "mage": ("mage", "standing", 28.65, 9.98, "#5c2c48", "#371a2b"),
}
# Not placed on a feature of a tile like a player's figure, so not shown in the shared box: the
# neutral figures, and the messenger and robber, which only stand on the scoreboard. Each has a
# canvas of its own size, at the same scale as the rest.
OWN_CANVAS = {"dragon", "fairy", "mage", "witch", "messenger", "robber"}


def run(tool, *args):
    subprocess.run([sys.executable, "-I", os.path.join(TOOLS, tool), *map(str, args)], check=True)


def main():
    names = sys.argv[1:] or list(FIGURES_TO_BUILD)
    with tempfile.TemporaryDirectory() as tmp:
        for name in names:
            outline, pose, height, thickness, *colors = FIGURES_TO_BUILD[name]
            paths = os.path.join(tmp, f"{name}.json")
            folder = os.path.join(FIGURES, name)
            os.makedirs(folder, exist_ok=True)
            master = os.path.join(folder, f"figure_{name}.svg")
            run("extrude_figure.py", os.path.join(FIGURES, "outlines", f"{outline}.svg"), paths, "--pose", pose,
                "--units", UNITS * height / MEEPLE_HEIGHT,
                "--thickness", THICKNESS * (thickness / MEEPLE_THICKNESS) * MEEPLE_HEIGHT / height)
            if colors:
                data = json.load(open(paths))
                data["front_color"], data["side_color"] = colors
                json.dump(data, open(paths, "w"))
            run("build_svg.py", paths, master, *(["--neutral"] if colors else []),
                *([] if name in OWN_CANVAS else ["--canvas", CANVAS]))
            run("export_figures.py", master, folder, DRAWABLE, *(["--neutral"] if colors else []))


if __name__ == "__main__":
    main()
