#!/usr/bin/env python3
"""Adds the English narration to the film of video.py.

  voice.py <folder> <kokoro folder>   reads gamediscs-intro.mp4, writes gamediscs-intro-voice.mp4

Needs ffmpeg, `pip install kokoro-onnx soundfile` and kokoro-v1.0.onnx and voices-v1.0.bin from
https://github.com/thewh1teagle/kokoro-onnx/releases/tag/model-files-v1.0 (Apache 2.0). The voice is synthetic.
"""
import os, subprocess, sys
import numpy as np, soundfile as sf
from kokoro_onnx import Kokoro

OUT, MODEL = sys.argv[1:3]
VOICE, RATE, BEFORE, AFTER, FASTEST = "af_heart", 24000, .2, .15, 1.2
exec(open(f"{os.path.dirname(os.path.abspath(__file__))}/video_film.py").read())
LINES = [  # one for every part of FILM
    "Game Discs! Seven retro games, inside Minecraft.",
    "Smelt quartz bricks into a silicon crystal.",
    "Surround it with eight platinum nuggets to make a processor.",
    "Then use strong metal, circuits, batteries, a display and a control pad to craft your gaming console.",
    "Find game discs in loot chests.",
    "Or trick a skeleton into shooting a bee, a slime, a frog, or a rabbit.",
    "Right click to open it, and pick a game.",
    "Flappy Bee. Fly through the gaps!",
    "Slime. Eat apples, and keep growing.",
    "Blocktris. Fill the lines to clear them.",
    "TNT Sweeper. Dig, but avoid the TNT.",
    "Pong. First to ten points wins.",
    "Froggie. Cross the rails and the river.",
    "And Rabbit. Jump over the cactuses, and beat your best score!",
    "Crafting needs the mod Lava Stackable Fuel Hot Obsidian. Without it, use Creative mode or commands. Have fun!",
]
assert len(LINES) == len(FILM)
kokoro = Kokoro(f"{MODEL}/kokoro-v1.0.onnx", f"{MODEL}/voices-v1.0.bin")


def speak(line, speed):
    sound, rate = kokoro.create(line, voice=VOICE, speed=speed, lang="en-us")
    assert rate == RATE
    loud = np.flatnonzero(np.abs(sound) > .01)
    return sound[loud[0]:loud[-1] + RATE // 20]


track, start = np.zeros(int(sum(f[2] for f in FILM) * RATE) + 1, np.float32), 0
for line, (clip, _, length, *_) in zip(LINES, FILM):
    room, speed = length - BEFORE - AFTER, 1.0
    sound = speak(line, speed)
    while len(sound) / RATE > room:
        speed += .04
        assert speed <= FASTEST, f"{line!r} takes {len(sound) / RATE:.1f} s, the scene has {room:.1f} s"
        sound = speak(line, speed)
    print(f"{start:5.1f} {clip:12} {len(sound) / RATE:.1f}/{room:.1f} s  speed {speed:.2f}  {kokoro.tokenizer.phonemize(line, 'en-us')}")
    at = int((start + BEFORE) * RATE)
    track[at:at + len(sound)] += sound
    start += length
sf.write(f"{OUT}/voice.wav", track, RATE)
subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", f"{OUT}/gamediscs-intro.mp4", "-i", f"{OUT}/voice.wav", "-map", "0:v", "-map", "1:a", "-c:v", "copy",
                "-af", "loudnorm=I=-16:TP=-1.5:LRA=7,aresample=48000", "-ac", "2", "-c:a", "aac", "-b:a", "160k", "-shortest", "-movflags", "+faststart",
                f"{OUT}/gamediscs-intro-voice.mp4"], check=True)
