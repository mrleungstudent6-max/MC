#!/usr/bin/env python3
"""Cuts the introduction video of Game Discs from the recordings of VideoShoot (GAMEDISCS_VIDEO=<folder>, -Psmoke -Pvideo, Fabric 26.4.1 with takelava in run/mods).

  video.py <folder> [film number...]   writes gamediscs-intro.mp4 and overview.png

The game runs four times slower while it is recorded and the film is sped up four times.
Needs ffmpeg, Pillow and Noto Sans CJK.
"""
import concurrent.futures as cf
import glob, os, subprocess, sys
from PIL import Image, ImageDraw, ImageFont

OUT = sys.argv[1]
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
ITEMS = f"{ROOT}/shared/common/src/main/resources/assets/gamediscs/textures/item"
SLOW = 4
GOLD, DARK = (255, 214, 102), (8, 14, 32)
DISCS = ["flappy_bird", "slime", "blocktris", "tnt_sweeper", "pong_no_anim", "froggie", "rabbit"]

# (recording, start, length, kind, text); seconds of the film
exec(open(f"{os.path.dirname(os.path.abspath(__file__))}/video_film.py").read())

path = next(p for p in glob.glob("/usr/share/fonts/**/NotoSansCJK-Bold.ttc", recursive=True))
face = next(i for i in range(10) if ImageFont.truetype(path, 20, index=i).getname()[0] == "Noto Sans CJK TC")
font = lambda size: ImageFont.truetype(path, size, index=face)


def icon(name, size): return Image.open(f"{ITEMS}/{name}.png").convert("RGBA").resize((size, size), 0)


def card(file, lines):
    im = Image.new("RGBA", (1920, 1080), (*DARK, 120)); d = ImageDraw.Draw(im)
    im.alpha_composite(icon("gaming_console", 256), (832, 60))
    for n, disc in enumerate(DISCS): im.alpha_composite(icon(f"game_disc_{disc}", 96), (960 - 7 * 60 + 12 + n * 120, 340))
    for y, text, size, color in lines:
        d.text((960, y), text, font=font(size), fill=GOLD if color == "gold" else color, anchor="mm", stroke_width=3 if size > 30 else 2, stroke_fill=DARK)
    im.save(file)


def box(d, *rect): d.rounded_rectangle(rect, 22, fill=(14, 22, 44, 225), outline=(224, 164, 40, 255), width=4)


def caption(file, en, zh):
    im = Image.new("RGBA", (1920, 1080)); d = ImageDraw.Draw(im); a, b = font(48), font(38)
    w = max(d.textlength(en, a), d.textlength(zh, b))
    assert w < 1760, en
    box(d, 916 - w / 2, 28, 1004 + w / 2, 184)
    d.text((960, 74), en, font=a, fill="white", anchor="mm"); d.text((960, 140), zh, font=b, fill=GOLD, anchor="mm"); im.save(file)


def sides(file, disc, name, zh_name, lines, keys):
    """The console is in the middle (560 to 1360): name on the left, what to do on the right"""
    im = Image.new("RGBA", (1920, 1080)); d = ImageDraw.Draw(im)
    def text(x, y, s, size, color):
        while d.textlength(s, font(size)) > 460: size -= 1
        d.text((x, y), s, font=font(size), fill=color, anchor="mm")
    box(d, 24, 300, 536, 780); im.alpha_composite(icon(disc if disc == "gaming_console" else f"game_disc_{disc}", 192), (184, 335))
    text(280, 600, name, 58, "white"); text(280, 690, zh_name, 46, GOLD)
    box(d, 1384, 300, 1896, 780)
    for n, (en, zh) in enumerate(lines + keys):
        y = 375 + n * 130 if len(lines + keys) == 3 else 430 + n * 200
        text(1640, y, en, 40, "white"); text(1640, y + 52, zh, 34, GOLD)
    im.save(file)


def segment(job):
    n, (clip, start, length, kind, text) = job
    inputs = ["-ss", str(start * SLOW), "-t", str(length * SLOW + 1), "-i", f"{OUT}/{clip}.mkv"]
    graph = f"[0:v]setpts=(PTS-STARTPTS)/{SLOW},fps=30,tpad=stop_mode=clone:stop_duration=1"
    images = []
    if kind == "card":
        card(f"{OUT}/i{n}_1.png", text); images = [(0, 99)]
        if n: graph += ",gblur=sigma=5"
    elif kind == "sides":
        sides(f"{OUT}/i{n}_1.png", *text); images = [(0, 99)]
    else:
        for k, (since, until, en, zh) in enumerate(text, 1): caption(f"{OUT}/i{n}_{k}.png", en, zh); images.append((since, until))
    for k, (since, until) in enumerate(images, 1):
        inputs += ["-loop", "1", "-framerate", "30", "-i", f"{OUT}/i{n}_{k}.png"]
        graph += f"[v{k}];[v{k}][{k}:v]overlay=enable='gte(t,{since})*lt(t,{until})'"
    if n == 0: graph += ",fade=in:0:12"
    if n == len(FILM) - 1: graph += f",fade=out:st={length - .6}:d=0.6"
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", *inputs, "-filter_complex", graph + ",format=yuv420p[o]", "-map", "[o]", "-t", str(length), "-r", "30",
                    "-c:v", "libx264", "-crf", "20", "-threads", "2", f"{OUT}/part{n}.mp4"], check=True)


only = set(map(int, sys.argv[2:]))
with cf.ThreadPoolExecutor(2) as pool: list(pool.map(segment, [j for j in enumerate(FILM) if not only or j[0] in only]))
with open(f"{OUT}/parts.txt", "w") as f: f.writelines(f"file part{n}.mp4\n" for n in range(len(FILM)))
film = f"{OUT}/gamediscs-intro.mp4"  # with a silent sound track, which some sites want
subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-f", "concat", "-i", f"{OUT}/parts.txt", "-f", "lavfi", "-i", "anullsrc=r=48000:cl=stereo",
                "-c:v", "copy", "-c:a", "aac", "-shortest", "-movflags", "+faststart", film], check=True)
subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", film, "-vf", "fps=1/2,scale=480:-1,tile=5x7", "-frames:v", "1", f"{OUT}/overview.png"], check=True)
print(film, sum(f[2] for f in FILM), "seconds")
