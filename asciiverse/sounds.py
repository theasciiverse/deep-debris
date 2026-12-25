"""Makes the ten sounds of menus and alarms that replace upstream's (PATCHES.md).
CC0.

    python3 asciiverse/sounds.py src/main/resources/debris/assets/audio/misc
"""
import math
import struct
import sys
import wave

RATE = 48000


def tone(start, end, seconds, loud, harmonics=(1, 0.3, 0.1)):
    """A plucked note that glides from one pitch to another."""
    samples, phase = [], 0.0
    for i in range(int(RATE * seconds)):
        t = i / (RATE * seconds)
        phase += 2 * math.pi * start * (end / start) ** t / RATE
        shape = min(1, i / (RATE * 0.003)) * math.exp(-5 * t) * min(1, (1 - t) * 10)
        samples.append(loud * shape * sum(
            h * math.sin((n + 1) * phase) for n, h in enumerate(harmonics)))
    return samples


def save(name, samples):
    with wave.open(f"{sys.argv[1]}/{name}.wav", "wb") as f:
        f.setparams((2, 2, RATE, 0, "NONE", ""))
        f.writeframes(b"".join(struct.pack(
            "<hh", *[int(32767 * max(-1, min(1, s)))] * 2) for s in samples))


save("menu_navigate", tone(620, 560, 0.05, 0.22))
save("menu_enter", tone(520, 540, 0.05, 0.25) + tone(780, 790, 0.09, 0.25))
save("invalid2", tone(210, 190, 0.08, 0.3, (1, 0, 0.4)) + tone(170, 150, 0.12, 0.3, (1, 0, 0.4)))
save("player_death", tone(330, 300, 0.16, 0.35, (1, 0.5, 0.3))
     + tone(247, 220, 0.18, 0.35, (1, 0.5, 0.3)) + tone(165, 70, 0.6, 0.4, (1, 0.5, 0.3)))
save("invalid", tone(260, 180, 0.14, 0.3, (1, 0, 0.4)))
save("player_alert", tone(700, 480, 0.12, 0.3, (1, 0.6, 0.4)))
save("core_alert", (tone(880, 880, 0.16, 0.3) + tone(660, 660, 0.16, 0.3)) * 2)
save("core_alert_low", tone(440, 440, 0.18, 0.3) + tone(330, 330, 0.18, 0.3))
save("core_death", tone(440, 60, 1.4, 0.4, (1, 0.6, 0.5)))
save("fumble", tone(300, 420, 0.1, 0.25) + tone(280, 120, 0.3, 0.3))
