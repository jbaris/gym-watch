"""Turn line-art exercise SVGs into small solid silhouettes (needs Chrome and Pillow).

Usage:
  make_icons.py                     rebuild every icon in ICONS
  make_icons.py --list [word]       exercises available upstream
  make_icons.py --preview <out.png> <exercise>...   compare the 3 poses
Art: https://github.com/bryllim/workout-guide (CC BY-SA 4.0). ICONS entries are <exercise>-<frame>.
"""
import json, pathlib, subprocess, sys, tempfile, urllib.request
from PIL import Image, ImageChops, ImageDraw, ImageFilter

CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
ICONS = """machine-chest-press-2 pull-up-1 deadlift-2 standing-calf-raise-2 leg-extension-2 glute-bridge-2
crunch-2 plate-front-raise-1 bicep-curl-2 skull-crusher-3 plank-2 back-extension-2 bench-press-3 squat-2
lat-pulldown-1 hammer-curl-2 bench-dip-2 superman-1 v-up-1 side-plank-2 seated-leg-curl-2
cable-standing-hip-adduction-1 machine-shoulder-press-1 incline-bench-press-3 seated-row-2 forward-lunge-2
seated-calf-raise-2 lying-leg-curl-2 reverse-pec-deck-2 push-up-2 bird-dog-1 dumbbell-sumo-squat-1
cable-curl-2 rope-tricep-pushdown-2 lying-leg-raise-2""".split()
CELL, COLS, OUT = 512, 6, 128

REPO = "bryllim/workout-guide"
ASSETS = "packages/workout-guide/assets"
ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res/drawable-nodpi"
CACHE = ROOT / "build/icon-cache"


def fetch(url):
    with urllib.request.urlopen(url, timeout=20) as r:
        return r.read()


def svg(name):
    """Local path of <exercise>-<frame>.svg, downloaded once."""
    path = CACHE / f"{name}.svg"
    if not path.exists():
        exercise, frame = name.rsplit("-", 1)
        data = fetch(f"https://raw.githubusercontent.com/{REPO}/main/{ASSETS}/{exercise}/frame-{frame}.svg")
        CACHE.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    return path


def render(names, cols):
    """White-on-black sheet with one CELL per drawing."""
    rows = -(-len(names) // cols)
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as tmp:
        page = pathlib.Path(tmp, "s.html")
        page.write_text(f'<body style="margin:0;background:#000;line-height:0;width:{CELL * cols}px">' + "".join(
            f'<img src="file://{svg(n)}" width={CELL} height={CELL}>' for n in names))
        subprocess.run([CHROME, "--headless", "--disable-gpu", "--hide-scrollbars", f"--user-data-dir={tmp}/c",
                        "--allow-file-access-from-files", f"--window-size={CELL * cols},{CELL * rows}",
                        f"--screenshot={tmp}/s.png", f"file://{page}"],
                       check=True, stderr=subprocess.DEVNULL, timeout=60)
        return Image.open(f"{tmp}/s.png").convert("L")


if sys.argv[1:2] == ["--list"]:
    tree = json.loads(fetch(f"https://api.github.com/repos/{REPO}/git/trees/main?recursive=1"))["tree"]
    names = sorted({t["path"].split("/")[-2] for t in tree if t["path"].startswith(ASSETS) and t["path"].endswith(".svg")})
    print("\n".join(n for n in names if all(w in n for w in sys.argv[2:])))
    sys.exit()
if sys.argv[1:2] == ["--preview"]:
    poses = [f"{e}-{f}" for e in sys.argv[3:] for f in (1, 2, 3)]
    render(poses, 3).resize((768, 256 * len(sys.argv[3:]))).save(sys.argv[2])
    sys.exit()
if sys.argv[1:]:
    sys.exit(__doc__)

sheet = render(ICONS, COLS)
for i, name in enumerate(ICONS):
    x, y = i % COLS * CELL, i // COLS * CELL
    lines = Image.new("L", (CELL + 20, CELL + 20))
    lines.paste(sheet.crop((x, y, x + CELL, y + CELL)), (10, 10))
    # Close small gaps, flood the outside, keep the rest as the body.
    walls = lines.point(lambda v: 255 if v > 90 else 0).filter(ImageFilter.MaxFilter(5))
    ImageDraw.floodfill(walls, (0, 0), 128)
    body = walls.point(lambda v: 0 if v == 128 else 255).filter(ImageFilter.MinFilter(3))
    # Inner lines become darker; the outline stays white.
    inner = ImageChops.multiply(lines, body.filter(ImageFilter.MinFilter(13)))
    shade = inner.point(lambda v: 255 - v * 3 // 4)
    icon = ImageChops.multiply(ImageChops.lighter(body, lines), shade)
    icon = icon.crop(body.getbbox())
    icon.thumbnail((OUT, OUT), Image.LANCZOS)
    square = Image.new("L", (OUT, OUT))
    square.paste(icon, ((OUT - icon.width) // 2, (OUT - icon.height) // 2))
    rgba = Image.new("RGBA", (OUT, OUT), (255, 255, 255, 0))
    rgba.putalpha(square)
    rgba.save(RES / f"ex_{name.rsplit('-', 1)[0].replace('-', '_')}.png", optimize=True)
