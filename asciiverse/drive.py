"""Plays Deep Debris for the preview: types into a tmux pane.

    python3 -I drive.py SOCKET PANE      (record-preview.sh does this)
"""
import subprocess
import sys
import time

SOCKET, PANE = sys.argv[1:]


def keys(names, pause=0.35, after=0.0):
    for name in names.split():
        subprocess.run(["tmux", "-L", SOCKET, "send-keys", "-t", PANE, name])
        time.sleep(pause)
    time.sleep(after)


time.sleep(1.5)
keys("Enter Enter", 0.6)
keys("Down Down Enter 7 7 Enter", 0.25, 0.3)            # the seed
keys("Down Down Enter 4 0 0 0 0 Enter", 0.25, 0.3)      # a world 40,000 ticks old
keys("Up Up Up Up", 0.15)
keys("Enter", 0, 4)
keys("l", 0.6)
keys("Down Down Right Up Right Up Up Up Left Left", 0.75)
keys(". .", 1.0)                                        # down two layers
keys("Down Left Down Left Left", 0.75, 0.5)
keys("Escape", 0.6)
keys("> " * 36, 0.1, 0.4)                                # hammer the floor
keys("Left Up Left", 0.4, 0.6)
keys("i", 0.8)
keys("Right Right Right Down Right Down Right Right", 0.7, 0.4)
keys("Escape", 0.6)
keys("s", 0, 6)                                         # fast forward
