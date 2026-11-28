"""Extract the downloaded Stitch SVGs as tintable Android vector drawables."""

from pathlib import Path
import re
import xml.etree.ElementTree as ET
from xml.sax.saxutils import quoteattr


SOURCE = Path(__file__).resolve().parent
DRAWABLES = SOURCE.parents[2] / "app/src/main/res/drawable"


def path_data(element):
    a = element.attrib
    if element.tag == "path":
        return a["d"]
    if element.tag == "line":
        return f'M{a["x1"]},{a["y1"]} L{a["x2"]},{a["y2"]}'
    if element.tag in ("polyline", "polygon"):
        points = re.findall(r"-?\d*\.?\d+", a["points"])
        assert len(points) % 2 == 0
        return "M" + " L".join(
            f"{points[i]},{points[i+1]}" for i in range(0, len(points), 2)
        ) + (" Z" if element.tag == "polygon" else "")
    if element.tag == "circle":
        x, y, r = (float(a[key]) for key in ("cx", "cy", "r"))
        return f"M{x-r},{y} a{r},{r} 0 1,0 {2*r},0 a{r},{r} 0 1,0 {-2*r},0 Z"
    if element.tag == "rect":
        x, y = float(a.get("x", 0)), float(a.get("y", 0))
        w, h = float(a["width"]), float(a["height"])
        rx = min(float(a.get("rx", a.get("ry", 0))), w / 2)
        ry = min(float(a.get("ry", a.get("rx", 0))), h / 2)
        if not rx or not ry:
            return f"M{x},{y} h{w} v{h} h{-w} Z"
        return (
            f"M{x+rx},{y} H{x+w-rx} A{rx},{ry} 0 0,1 {x+w},{y+ry} "
            f"V{y+h-ry} A{rx},{ry} 0 0,1 {x+w-rx},{y+h} "
            f"H{x+rx} A{rx},{ry} 0 0,1 {x},{y+h-ry} "
            f"V{y+ry} A{rx},{ry} 0 0,1 {x+rx},{y} Z"
        )
    raise ValueError(f"Unsupported SVG element: {element.tag}")


def main():
    icons = re.findall(
        r'data-name="([a-z0-9-]+)"[^>]*>\s*(<svg.*?</svg>)',
        (SOURCE / "screen.html").read_text(encoding="utf-8"), re.S
    )
    assert icons and len({name for name, _ in icons}) == len(icons)
    manifest = []
    for name, svg_text in icons:
        svg = ET.fromstring(svg_text)
        assert svg.attrib["viewBox"] == "0 0 24 24"
        paths = [
            '    <path android:fillColor="@android:color/transparent" '
            'android:strokeColor="#FF000000" android:strokeWidth="2" '
            'android:strokeLineCap="round" android:strokeLineJoin="round" '
            f'android:pathData={quoteattr(path_data(element))} />'
            for element in svg
        ]
        filename = f'ic_stitch_{name.replace("-", "_")}.xml'
        vector = (
            '<?xml version="1.0" encoding="utf-8"?>\n'
            '<!-- Imported from the Expense Art Stitch icon library. -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="24dp" android:height="24dp"\n'
            '    android:viewportWidth="24" android:viewportHeight="24">\n'
            + "\n".join(paths) + '\n</vector>\n'
        )
        (DRAWABLES / filename).write_text(vector, encoding="utf-8")
        manifest.append(f"{name}: R.drawable.{filename[:-4]}")
    (SOURCE / "icons.txt").write_text("\n".join(manifest) + "\n", encoding="utf-8")
    print(f"Imported {len(icons)} Android vector drawables")


if __name__ == "__main__":
    main()
