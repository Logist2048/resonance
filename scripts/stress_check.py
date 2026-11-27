#!/usr/bin/env python3
"""Build a 320-wire / 20-speaker grid, strike it, and read engine tick stats."""
import argparse
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from rcon import run


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=25575)
    parser.add_argument("--password", default="resonance")
    parser.add_argument("--y", type=int, default=100)
    args = parser.parse_args()

    def command(cmd):
        return run(args.host, args.port, args.password, cmd, 30.0)

    y = args.y
    print(command(f"forceload add -16 0 48 80"))

    command(f"fill -2 {y - 1} -2 22 {y + 1} 70 air")

    sources = []
    for index in range(20):
        z = index * 3
        command(f"fill 0 {y} {z} 13 {y} {z} resonance:resonance_wire")
        command(f"setblock 14 {y} {z} resonance:resonance_speaker")
        sources.append((0, z))
    for z in (60, 63):
        command(f"fill 0 {y} {z} 19 {y} {z} resonance:resonance_wire")
        sources.append((0, z))

    command("resonance stats reset")
    time.sleep(0.2)
    for x, z in sources:
        command(f"resonance strike {x} {y} {z} E 15")

    time.sleep(2.0)
    print(command("resonance stats"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
