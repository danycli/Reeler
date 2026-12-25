"""Builds the Play Store feature graphic and framed phone screenshots.

    python assets/play/make_store_images.py <folder with today.png, insights.png, lock.png, settings.png>

Without a folder only the feature graphic is made. Needs Edge or Chrome, and Pillow.
"""
import base64
import pathlib
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parents[1]
FONTS = ROOT / "Rebuilt/app/src/main/res/font"
BROWSERS = [r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe", r"C:\Program Files\Google\Chrome\Application\chrome.exe"]
SHOTS = [("today", "Every reel you watch, counted"), ("lock", "At your limit, the feed closes"),
         ("insights", "See your week at a glance"), ("settings", "Guard only the apps you choose")]


def data(path, kind):
    return f"data:{kind};base64,{base64.b64encode(path.read_bytes()).decode()}"


STYLE = f"""<style>
@font-face{{font-family:SG;src:url({data(FONTS / 'space_grotesk_600.ttf', 'font/ttf')})}}
@font-face{{font-family:IN;src:url({data(FONTS / 'inter_400.ttf', 'font/ttf')})}}
*{{margin:0;box-sizing:border-box}}
body{{background:linear-gradient(#5b3a9e,#2c1758 60%,#1d0f38);color:#f8f4ff;font-family:SG;overflow:hidden}}
</style>"""


def render(html, target, width, height):
    from PIL import Image
    browser = next(b for b in BROWSERS if pathlib.Path(b).exists())
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as folder:
        page, shot = pathlib.Path(folder, "p.html"), pathlib.Path(folder, "s.png")
        page.write_text(f"<!doctype html><meta charset=utf-8>{STYLE}<body style='width:{width}px;height:{height}px'>{html}", encoding="utf-8")
        subprocess.run([browser, "--headless=new", "--disable-gpu", "--hide-scrollbars", f"--user-data-dir={folder}/u",
                        f"--window-size={width},{height}", f"--screenshot={shot}", page.as_uri()], check=True, capture_output=True, timeout=60)
        Image.open(shot).convert("RGB").crop((0, 0, width, height)).save(target, optimize=True)


logo = data(ROOT / "assets/brand/reeler-logo.svg", "image/svg+xml")
render(f"""<div style="display:flex;align-items:center;height:100%;padding:0 88px;gap:64px">
<img src="{logo}" style="width:272px;height:272px;border-radius:60px;box-shadow:0 28px 56px #0008,0 0 0 1px #ffffff26">
<div><div style="font-size:96px;letter-spacing:-2px;line-height:1">Reeler</div>
<div style="font-size:34px;line-height:1.35;margin-top:20px;color:#ffd08a">Count the reels you watch.<br>Stop when you said you would.</div></div></div>""",
       HERE / "feature-graphic.png", 1024, 500)

if len(sys.argv) > 1:
    for number, (name, caption) in enumerate(SHOTS, 1):
        screen = data(pathlib.Path(sys.argv[1], f"{name}.png"), "image/png")
        # The phone's own status bar (108 px of 2460) is cut off: it shows personal notifications.
        render(f"""<div style="height:100%;text-align:center;padding:88px 60px 0">
<div style="font-size:66px;line-height:1.12;letter-spacing:-1px;height:150px">{caption}</div>
<div style="margin:56px auto 0;width:760px;height:1656px;border-radius:64px;overflow:hidden;border:10px solid #120823;
box-shadow:0 40px 90px #000a,0 0 0 2px #ffffff30"><img src="{screen}" style="width:740px;margin-top:-74px"></div></div>""",
               HERE / f"screenshot-{number}.png", 1080, 1920)
