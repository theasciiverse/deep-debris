"""Plays a short while of Deep Debris: a world with a typed seed, the menus, a new
window size, walking, hitting, saving, quitting, loading.

    python3 check.py PATH/TO/deep-debris [ANOTHER/deep-debris]

With two, the second loads what the first saved. Everything goes to a scratch
folder. Needs what play.py needs.
"""
import os
import pathlib
import sys
import tempfile
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from play import WINDOWS, Play

UP, DOWN, RIGHT = "\x1b[A", "\x1b[B", "\x1b[C"
home = tempfile.mkdtemp()
env = {"HOME": home, "LOCALAPPDATA": home, "XDG_STATE_HOME": "" if WINDOWS else home}
state = pathlib.Path(home) / "deep-debris"
state.mkdir()
(state / "options.ini").write_text("[audio]\nmaster volume = 0\n")  # silent


def start(program):
    begin = time.time()
    game = Play([os.path.abspath(program)], cols=80, rows=24, env=env)
    game.wait(r"New Game", 60)
    print(f"ok: menu after {time.time() - begin:.1f} s")
    return game


def quit():
    if code := g.exit(15):
        g.fail(f"exit code {code}")
    time.sleep(0.5)
    if "Exception" in g.raw or "Error" in g.raw:
        g.fail("errors on the screen: " + g.raw[-900:])
    print("ok: quit", flush=True)


g = start(sys.argv[1])
for _ in range(5):
    g.send(DOWN)
g.send("\r")
g.wait(r"gitlab\.com/Absthistle/debris")        # About
for _ in range(4):
    g.send(UP)
g.send("\r")                                    # Load, with nothing to load
g.send("\r")
g.send(UP)
g.send("\r")
if "New Game" in g.text():
    g.fail("not in the empty list")
g.send("\x1b", 1)
g.wait(r"New Game")
g.send(UP)
g.send("\r")
g.send("\r")                                    # yes, without the tutorial
g.wait(r"Game Mode \.+ Survival")
g.send(DOWN)
g.send(DOWN)
g.send("\r")
g.send("7")
g.send("7")
g.wait(r"Seed \.+ 77")
name = g.wait(r"New Game \.+ ([a-z ]+)")[1].strip()
g.send(DOWN)
g.send(DOWN)
g.send("\r")
for digit in "9000":                            # a world with something in it
    g.send(digit)
g.wait(r"Late Start \.+ 9000")
for _ in range(4):
    g.send(UP)
g.send("\r")
g.wait(r"@", 30)
g.wait(r"═══SU═══")
g.send("p")
g.wait(r"@.* player")
g.send("e")
g.wait(r"PROBE.*BUILD.*REPLICATE")
g.send("g")                                     # nothing to put on a hot key yet
g.send("\x1b", 1)
g.send("f")
g.send("\x1b", 1)
g.wait(r"═══SU═══")
g.resize(100, 30)
if not any(len(line) > 90 for line in g.text().splitlines()):
    g.fail("the new size is not in use")
print("ok: size")
g.send(RIGHT)
for _ in range(12):                             # hit the floor for a second
    g.send(">", 0.1)
g.wait(r"\d+\.00/\d+\.00")
g.send("\x1b", 1)
g.wait(r"Save & Quit")
g.send(DOWN)
g.send(DOWN)
g.send("\r")
g.wait(r"New Game")
if not (state / "session" / name / "session.json").is_file():
    g.fail(f"no save for {name!r}")
print("ok: saved")
g.send("\x1b", 1)
quit()

g = start(sys.argv[-1])
g.resize(100, 30)
g.send(DOWN)
g.send("\r")
g.wait(name)
g.send("\r")
g.wait(r"═══LL═══")                             # comes back paused, looking around
print("ok: loaded", flush=True)
g.send("\x1b", 1)
for _ in range(3):
    if "Save & Quit" not in g.text():
        g.send("\x1b", 1)
g.wait(r"Save & Quit")
g.send(DOWN)
g.send(DOWN)
g.send("\r")
g.wait(r"New Game")
g.send("\x1b", 1)
quit()
if (state / "debris.log").exists():
    print((state / "debris.log").read_text())
    g.fail("errors in debris.log")
os._exit(0)
