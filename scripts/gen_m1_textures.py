import zlib
import struct
import math
import os


def make_png(path, pixels):
    height = len(pixels)
    width = len(pixels[0])
    raw = b''
    for row in pixels:
        raw += b'\x00' + b''.join(struct.pack('4B', *px) for px in row)

    def chunk(tag, data):
        body = tag + data
        return struct.pack('>I', len(data)) + body + struct.pack('>I', zlib.crc32(body) & 0xffffffff)

    png = b'\x89PNG\r\n\x1a\n'
    png += chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(raw, 9))
    png += chunk(b'IEND', b'')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as handle:
        handle.write(png)


def wooden_hammer():
    palette = {
        'O': (0x5A, 0x46, 0x32, 255),
        'H': (0xD8, 0xC7, 0xAB, 255),
        'X': (0xB3, 0x9E, 0x80, 255),
        'D': (0x8A, 0x72, 0x56, 255),
        'C': (0xC2, 0x69, 0x4A, 255),
        'W': (0x6B, 0x5A, 0x3E, 255),
    }
    pattern = [
        "................",
        "................",
        "......OOOOOO....",
        ".....OHHHHHHO...",
        ".....OHXXXXXO...",
        ".....OXXXXXXO...",
        "......OXXXXO....",
        ".......OCCO.....",
        ".......OCCO.....",
        "......OOWWOO....",
        "......OWWWO.....",
        ".....OWWWO......",
        ".....OWWO.......",
        "....OWWO........",
        "......OO........",
        "................",
    ]
    pixels = []
    for line in pattern:
        row = []
        for ch in line:
            row.append(palette.get(ch, (0, 0, 0, 0)))
        pixels.append(row)
    return pixels


def sound_ring():
    size = 32
    center = (size - 1) / 2.0
    radius = 12.0
    pixels = []
    for y in range(size):
        row = []
        for x in range(size):
            distance = math.hypot(x - center, y - center)
            delta = abs(distance - radius)
            if delta <= 0.8:
                alpha = 255
            elif delta <= 1.8:
                alpha = int(170 * (1.0 - (delta - 0.8)))
            else:
                alpha = 0
            row.append((0xE8, 0xF0, 0xF2, alpha) if alpha > 0 else (0, 0, 0, 0))
        pixels.append(row)
    return pixels


make_png('src/main/resources/assets/resonance/textures/item/wooden_hammer.png', wooden_hammer())
make_png('src/main/resources/assets/resonance/textures/particle/sound_ring.png', sound_ring())
print('M1 textures done')