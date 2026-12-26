"""Builds the README demo, the social preview card and the landing page images into docs/img.

    python assets/promo/make_promo.py

The demo is an illustration of how the app behaves, not a screen recording. All its frames are
drawn on one sheet, so the browser starts once. Needs Edge or Chrome, and Pillow.
"""
import base64
import pathlib
import shutil
import subprocess
import tempfile

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parents[2]
FONTS = ROOT / "Rebuilt/app/src/main/res/font"
OUT = ROOT / "docs/img"
BROWSERS = [r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe", r"C:\Program Files\Google\Chrome\Application\chrome.exe",
            "/usr/bin/google-chrome", "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"]
LIMIT = 26
W, H, COLUMNS = 800, 450, 4


def data(path, kind):
    return f"data:{kind};base64,{base64.b64encode(path.read_bytes()).decode()}"


STYLE = f"""<style>
@font-face{{font-family:SG;src:url({data(FONTS / 'space_grotesk_600.ttf', 'font/ttf')})}}
@font-face{{font-family:IN;src:url({data(FONTS / 'inter_500.ttf', 'font/ttf')})}}
*{{margin:0;box-sizing:border-box}}
body{{color:#f8f4ff;font-family:SG;overflow:hidden;background:#1d0f38}}
.f{{position:absolute;width:{W}px;height:{H}px;overflow:hidden;background:linear-gradient(#5b3a9e,#2c1758 60%,#1d0f38)}}
.phone{{position:absolute;left:76px;top:24px;width:226px;height:402px;border-radius:30px;border:7px solid #120823;overflow:hidden;background:#120823;box-shadow:0 0 0 1px #ffffff40}}
.reel{{position:absolute;left:0;width:212px;height:388px}}
.play{{position:absolute;left:84px;top:172px;border-left:42px solid #ffffffd0;border-top:25px solid transparent;border-bottom:25px solid transparent}}
.bar{{position:absolute;left:16px;height:8px;border-radius:4px;background:#ffffffb0}}
.dot{{position:absolute;right:14px;width:22px;height:22px;border-radius:50%;background:#ffffffb0}}
.pill{{position:absolute;left:46px;top:18px;width:120px;height:40px;border-radius:20px;background:#38206c;border:1px solid #ffffff50;font-size:18px;line-height:38px;padding-left:44px;white-space:nowrap}}
.pill svg{{position:absolute;left:8px;top:7px}}
.pill span{{color:#cbb8f0;font-size:14px}}
.lock{{position:absolute;left:0;width:212px;height:388px;background:linear-gradient(#432678,#1d0f38);text-align:center;padding-top:112px}}
.drum{{position:absolute;left:410px;top:72px;width:286px;height:196px;border-radius:26px;border:8px solid #55368f;background:#07030f;overflow:hidden}}
.col{{position:absolute;top:0;width:96px;height:180px;overflow:hidden;border-left:1px solid #ffffff28;border-right:1px solid #ffffff28;background:linear-gradient(#07030f,#5a3d98 50%,#07030f)}}
.col b{{position:absolute;left:0;width:94px;text-align:center;font-size:124px;line-height:150px;font-weight:400}}
.shade{{position:absolute;inset:0;background:linear-gradient(#07030fee,#0000 28%,#0000 72%,#07030fee)}}
.hole{{position:absolute;width:15px;height:17px;border-radius:4px;background:#000;box-shadow:0 1px 0 #ffffff50}}
.cap{{position:absolute;left:360px;width:386px;text-align:center}}
</style>"""

REELS = ["#d9577f", "#1f8f94", "#d98a35", "#4a6fe0", "#d9577f"]  # flat, because gradients band in a GIF


def shot(html, width, height):
    browser = next(b for b in BROWSERS if pathlib.Path(b).exists())
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as folder:
        page, png = pathlib.Path(folder, "p.html"), pathlib.Path(folder, "s.png")
        page.write_text(f"<!doctype html><meta charset=utf-8>{STYLE}<body style='width:{width}px;height:{height}px'>{html}", encoding="utf-8")
        subprocess.run([browser, "--headless=new", "--disable-gpu", "--hide-scrollbars", f"--user-data-dir={folder}/u",
                        f"--window-size={width},{height}", f"--screenshot={png}", page.as_uri()], check=True, capture_output=True, timeout=60)
        return Image.open(png).convert("RGB").crop((0, 0, width, height))


def frame(count, lock):
    """One picture: `count` may lie between two reels mid-swipe, `lock` runs from 0 to 1."""
    first, whole = LIMIT - 3, int(count + 0.5)
    reels = "".join(
        f"<div class=reel style='top:{(i - (count - first)) * 388:.1f}px;background:{color}'><i class=play></i>"
        "<i class=dot style='top:226px'></i><i class=dot style='top:262px'></i><i class=dot style='top:298px'></i>"
        "<i class=bar style='top:340px;width:112px'></i><i class=bar style='top:356px;width:74px;opacity:.6'></i></div>"
        for i, color in enumerate(REELS))
    ring = 69.1 * whole / LIMIT
    pill = (f"<div class=pill><svg width=26 height=26><circle cx=13 cy=13 r=11 fill=none stroke='#ffffff40' stroke-width=3 />"
            f"<circle cx=13 cy=13 r=11 fill=none stroke='#ffd08a' stroke-width=3 stroke-dasharray='{ring:.1f} 99' transform='rotate(-90 13 13)'/></svg>"
            f"{whole} <span>/ {LIMIT}</span></div>")
    locked = (f"<div class=lock style='top:{(1 - lock) * 388:.1f}px'><div style='font-size:60px;line-height:1'>{LIMIT}</div>"
              "<div style='font-size:19px;margin-top:20px'>That’s today’s Reels</div>"
              "<div style='font:12px/1.5 IN;color:#cbb8f0;margin-top:8px'>Feeds reopen at midnight.<br>DMs stay open.</div></div>") if lock else ""
    ones = "".join(f"<b style='top:{15 + (n - count) * 150:.1f}px'>{n % 10}</b>" for n in range(first - 1, LIMIT + 2))
    tens = "".join(f"<b style='top:{15 + (n - 2) * 150}px'>{n}</b>" for n in (1, 2, 3))
    holes = "".join(f"<i class=hole style='left:{x}px;top:{y}px'></i>" for x in (14, 240) for y in (30, 81, 132))
    title, sub = ("At your limit, the feed closes.", "Only the feed. The rest of the app stays open.") if lock else \
        ("Every reel you watch, counted.", "Instagram · YouTube · Facebook · Snapchat")
    return (f"<div class=phone>{reels}{pill}{locked}</div><div class=drum><div class=col style='left:38px'>{tens}</div>"
            f"<div class=col style='left:135px'>{ones}</div>{holes}<div class=shade></div></div>"
            f"<div class=cap style='top:304px;font-size:25px'>{title}</div><div class=cap style='top:344px;font:15px IN;color:#cbb8f0'>{sub}</div>")


def demo():
    ease = lambda t: t * t * (3 - 2 * t)
    states = [(LIMIT - 3, 0, 900)]
    for start in range(LIMIT - 3, LIMIT):
        states += [(start + ease(step / 7), 0, 50) for step in range(1, 7)] + [(start + 1, 0, 800)]
    states += [(LIMIT, ease(step / 7), 50) for step in range(1, 7)] + [(LIMIT, 1, 2800)]
    rows = -(-len(states) // COLUMNS)
    sheet = shot("".join(f"<div class=f style='left:{i % COLUMNS * W}px;top:{i // COLUMNS * H}px'>{frame(c, l)}</div>"
                         for i, (c, l, _) in enumerate(states)), W * COLUMNS, H * rows)
    palette = sheet.resize((W, H * rows // COLUMNS)).quantize(255, method=Image.Quantize.MEDIANCUT)
    frames = [sheet.crop((i % COLUMNS * W, i // COLUMNS * H, i % COLUMNS * W + W, i // COLUMNS * H + H))
              .quantize(palette=palette, dither=Image.Dither.NONE) for i in range(len(states))]
    frames[0].save(OUT / "demo.gif", save_all=True, append_images=frames[1:], duration=[s[2] for s in states], loop=0, optimize=True)


def social():
    logo = data(ROOT / "assets/brand/reeler-logo.svg", "image/svg+xml")
    shot(f"""<div style="position:absolute;inset:0;background:linear-gradient(#5b3a9e,#2c1758 60%,#1d0f38)">
<div style="position:absolute;left:80px;top:80px;display:flex;align-items:center;gap:24px;font-size:44px"><img src="{logo}" style="width:88px;border-radius:20px">Reeler</div>
<div style="position:absolute;left:80px;top:212px;width:720px;font-size:72px;line-height:1.1;letter-spacing:-2px">How many reels did you watch today?</div>
<div style="position:absolute;left:80px;top:486px;width:700px;font:28px/1.5 IN;color:#ffd08a">Counts every one. Closes the feed at your limit.<br><span style="color:#cbb8f0">Android · no account · no ads · no tracking</span></div>
<img src="{data(ROOT / 'assets/play/screenshot-1.png', 'image/png')}" style="position:absolute;left:810px;top:-90px;width:440px;clip-path:inset(118px 64px 0 64px round 30px)"></div>""",
         1280, 640).save(OUT / "social-preview.png", optimize=True)


OUT.mkdir(parents=True, exist_ok=True)
demo()
social()
for number in range(1, 5):
    Image.open(ROOT / f"assets/play/screenshot-{number}.png").convert("RGB").resize((540, 960), Image.Resampling.LANCZOS) \
        .save(OUT / f"screen-{number}.webp", quality=84, method=6)
Image.open(ROOT / "assets/brand/play-icon-512.png").resize((192, 192), Image.Resampling.LANCZOS).save(OUT / "icon.png", optimize=True)
for font in ("space_grotesk_600.ttf", "inter_400.ttf"):
    shutil.copy(FONTS / font, OUT / font)
for made in sorted(OUT.iterdir()):
    print(f"{made.stat().st_size // 1024:>6} KB  {made.name}")
