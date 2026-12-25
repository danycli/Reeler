"""Draws the Reeler logo once and writes every form of it.

    python assets/brand/make_logo.py

Writes the Android vectors, reeler-logo.svg, the README PNG and the 512 px Play Store icon.
The PNGs need Edge or Chrome, and Pillow.

The mark is one solid R cut like film: the bowl's counter is a play button and the stem carries
sprocket holes. Units are the 108 dp adaptive-icon canvas; the mark stays in its 66 dp safe circle.
"""
import math
import pathlib
import shutil
import subprocess
import sys
import tempfile

ROOT = pathlib.Path(__file__).resolve().parents[2]
RES = ROOT / "Rebuilt/app/src/main/res"
DEPTH = 5.0


# --- geometry -------------------------------------------------------------------------------------

def rounded(points):
    """Polygon with each corner (x, y, radius) cut by a quadratic curve, flattened to points."""
    out, n = [], len(points)
    for i, (x, y, r) in enumerate(points):
        if r == 0:
            out.append((x, y))
            continue
        ends = []
        for px, py, _ in (points[i - 1], points[(i + 1) % n]):
            d = math.hypot(px - x, py - y)
            ends.append((x + (px - x) * r / d, y + (py - y) * r / d))
        (ax, ay), (bx, by) = ends
        for k in range(9):
            t = k / 8
            out.append(((1 - t) ** 2 * ax + 2 * t * (1 - t) * x + t * t * bx,
                        (1 - t) ** 2 * ay + 2 * t * (1 - t) * y + t * t * by))
    return out


def outline():
    cx, cy, r = 58.0, 44.5, 14.5
    end = math.atan2(57 - cy, 65.35 - cx)
    bowl = [(cx + r * math.cos(a), cy + r * math.sin(a), 0)
            for a in (-math.pi / 2 + (end + math.pi / 2) * k / 48 for k in range(49))]
    return rounded([(32, 30, 3)] + bowl + [(76, 73, 2.6), (62.4, 73, 2), (53.2, 59, 1.2), (44, 59, 1.2), (44, 73, 2), (32, 73, 3)])


HOLES = [rounded([(51.4, 35.6, 2.2), (66.4, 44.5, 2.6), (51.4, 53.4, 2.2)])]
for middle in (36.8, 46.6, 56.4, 66.2):
    HOLES.append(rounded([(35.7, middle - 2.3, 1.1), (40.3, middle - 2.3, 1.1), (40.3, middle + 2.3, 1.1), (35.7, middle + 2.3, 1.1)]))
RINGS = [outline()] + HOLES


def path(rings, dy=0.0):
    return "".join("M" + "L".join(f"{x:.2f},{y + dy:.2f}" for x, y in ring) + "Z" for ring in rings)


def walls():
    """Every edge swept down by DEPTH: with the two faces, exactly the solid's silhouette."""
    quads = []
    for ring in RINGS:
        for (ax, ay), (bx, by) in zip(ring, ring[1:] + ring[:1]):
            if abs(ax - bx) < 0.005:
                continue
            if ax > bx:
                ax, ay, bx, by = bx, by, ax, ay
            quads.append([(ax, ay), (bx, by), (bx, by + DEPTH), (ax, ay + DEPTH)])
    return path(quads)


FACE, FOOT, WALLS = path(RINGS), path(RINGS, DEPTH), walls()

# --- paint: (kind, path, fill rule, colour stops, start, end) -------------------------------------

SIDE = [(0, "#C0803A"), (1, "#6E4017")]
GOLD = [(0, "#FFF0D2"), (0.45, "#FFD08A"), (1, "#F2AE57")]
GLINT = [(0, "#FFFFFFFF"), (0.55, "#33FFFFFF"), (1, "#00FFFFFF")]
BODY = [(0, "#7450C4"), (0.55, "#452880"), (1, "#24123F")]
SHADE = [(0, "#8C0B0420"), (0.6, "#3D0B0420"), (1, "#000B0420")]


def svg_colour(argb):
    if len(argb) == 7:
        return f'stop-color="{argb}"'
    return f'stop-color="#{argb[3:]}" stop-opacity="{int(argb[1:3], 16) / 255:.2f}"'


def svg(corner=None, size=108):
    """The mark on its body. corner rounds the tile; None leaves a full square for Play."""
    def linear(name, stops, y0, y1):
        body = "".join(f'<stop offset="{o}" {svg_colour(c)}/>' for o, c in stops)
        return f'<linearGradient id="{name}" gradientUnits="userSpaceOnUse" x1="0" y1="{y0}" x2="0" y2="{y1}">{body}</linearGradient>'
    shade = "".join(f'<stop offset="{o}" {svg_colour(c)}/>' for o, c in SHADE)
    inset = 18  # what a launcher shows of the 108 dp canvas
    side = 108 - 2 * inset
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="{inset} {inset} {side} {side}">'
            f'<title>Reeler</title><defs>{linear("body", BODY, inset, 108 - inset)}{linear("side", SIDE, 34, 78)}'
            f'{linear("gold", GOLD, 30, 73)}{linear("glint", GLINT, 30, 73)}'
            f'<radialGradient id="shade">{shade}</radialGradient></defs>'
            f'<rect x="{inset}" y="{inset}" width="{side}" height="{side}" rx="{corner or 0}" fill="url(#body)"/>'
            f'<ellipse cx="54.5" cy="78.5" rx="29" ry="5.5" fill="url(#shade)"/>'
            f'<path d="{WALLS}" fill="url(#side)"/><path d="{FOOT}" fill="url(#side)" fill-rule="evenodd"/>'
            f'<path d="{FACE}" fill="url(#gold)" fill-rule="evenodd"/>'
            f'<path d="{FACE}" fill="none" stroke="url(#glint)" stroke-width="0.5"/></svg>\n')


def vd_gradient(attribute, stops, y0, y1):
    items = "".join(f'\n                <item android:color="{c}" android:offset="{o}" />' for o, c in stops)
    return (f'\n        <aapt:attr name="android:{attribute}">\n            <gradient android:endX="0" android:endY="{y1}" '
            f'android:startX="0" android:startY="{y0}" android:type="linear">{items}\n            </gradient>\n        </aapt:attr>')


def vd_path(data, body, extra=""):
    return f'\n    <path{extra}\n        android:pathData="{data}">{body}\n    </path>'


def vd_mark():
    even = '\n        android:fillType="evenOdd"'
    shade = "".join(f'\n                    <item android:color="{c}" android:offset="{o}" />' for o, c in SHADE)
    return (f'''
    <group android:pivotX="54.5" android:pivotY="78.5" android:scaleY="0.19">
        <path android:pathData="M25.5,78.5a29,29 0,1 1,58 0a29,29 0,1 1,-58 0Z">
            <aapt:attr name="android:fillColor">
                <gradient android:centerX="54.5" android:centerY="78.5" android:gradientRadius="29" android:type="radial">{shade}
                </gradient>
            </aapt:attr>
        </path>
    </group>'''
            + vd_path(WALLS, vd_gradient("fillColor", SIDE, 34, 78))
            + vd_path(FOOT, vd_gradient("fillColor", SIDE, 34, 78), even)
            + vd_path(FACE, vd_gradient("fillColor", GOLD, 30, 73), even)
            + vd_path(FACE, vd_gradient("strokeColor", GLINT, 30, 73), '\n        android:strokeWidth="0.5"'))


def vector(body, size=108, viewport=108):
    return ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated by assets/brand/make_logo.py. Edit that instead. -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    xmlns:aapt="http://schemas.android.com/aapt"\n'
            f'    android:width="{size}dp"\n    android:height="{size}dp"\n    android:viewportWidth="{viewport}"\n    android:viewportHeight="{viewport}">'
            f'{body}\n</vector>\n')


def write(target, text):
    target.write_text(text, encoding="utf-8", newline="\n")


def render(source, target, size):
    from PIL import Image
    browser = next((b for b in (shutil.which("msedge"), shutil.which("chrome"),
                                r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
                                r"C:\Program Files\Google\Chrome\Application\chrome.exe") if b and pathlib.Path(b).exists()), None)
    if browser is None:
        sys.exit("Edge or Chrome is needed to render PNGs")
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as folder:
        page, shot = pathlib.Path(folder, "page.html"), pathlib.Path(folder, "shot.png")
        page.write_text(f"<style>*{{margin:0}}svg{{display:block;width:1024px;height:1024px}}</style>{source}", encoding="utf-8")
        subprocess.run([browser, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--default-background-color=00000000",
                        f"--user-data-dir={folder}/profile", "--window-size=1024,1024", f"--screenshot={shot}", page.as_uri()],
                       check=True, capture_output=True, timeout=60)
        Image.open(shot).convert("RGBA").resize((size, size), Image.LANCZOS).save(target, optimize=True)


if __name__ == "__main__":
    body = vd_gradient("fillColor", BODY, 18, 90)
    write(RES / "drawable/ic_launcher_background.xml", vector(vd_path("M0,0h108v108h-108z", body)))
    write(RES / "drawable/ic_launcher_foreground.xml", vector(vd_mark()))
    write(RES / "drawable/ic_launcher_monochrome.xml",
          vector(f'\n    <path\n        android:fillColor="#FFFFFFFF"\n        android:fillType="evenOdd"\n        android:pathData="{FACE}" />'))
    tile = "M34,18h40a16,16 0,0 1,16 16v40a16,16 0,0 1,-16 16h-40a16,16 0,0 1,-16 -16v-40a16,16 0,0 1,16 -16z"
    write(RES / "drawable/reeler_logo.xml",
          vector(f'\n    <group android:translateX="-18" android:translateY="-18">{vd_path(tile, body)}{vd_mark()}\n    </group>', 72, 72))
    write(ROOT / "assets/brand/reeler-logo.svg", svg(corner=16, size=512))
    render(svg(corner=16), ROOT / "assets/readme/reeler-logo.png", 512)
    render(svg(), ROOT / "assets/brand/play-icon-512.png", 512)
