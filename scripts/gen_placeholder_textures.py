import zlib, struct, random, os

def make_png(path, pixels):
    """pixels: 16x16 list of (r,g,b,a)"""
    h = w = len(pixels)
    raw = b''
    for row in pixels:
        raw += b'\x00' + b''.join(struct.pack('4B', *px) for px in row)
    def chunk(tag, data):
        c = tag + data
        return struct.pack('>I', len(data)) + c + struct.pack('>I', zlib.crc32(c) & 0xffffffff)
    png = b'\x89PNG\r\n\x1a\n'
    png += chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(raw, 9))
    png += chunk(b'IEND', b'')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(png)

def solid(color, alpha=255):
    return [[color + (alpha,)] * 16 for _ in range(16)]

def block_texture():
    # 共鸣导线：石灰底 + 铜色节点点阵（07 调色板：#9A9A9A / #C2694A）
    base = (0x9A, 0x9A, 0x9A)
    dark = (0x74, 0x74, 0x74)
    copper = (0xC2, 0x69, 0x4A)
    copper_hi = (0xD8, 0x88, 0x64)
    px = []
    random.seed(42)
    for y in range(16):
        row = []
        for x in range(16):
            c = base
            if (x + y * 2) % 7 == 3:
                c = dark
            # 中心缠绕的铜丝路径
            if 4 <= x <= 11 and (y == 6 or y == 9):
                c = copper
            if 4 <= x <= 11 and (y == 6 or y == 9) and x % 3 == 1:
                c = copper_hi
            if (x in (4, 11)) and 5 <= y <= 10:
                c = copper
            row.append(c + (255,))
        px.append(row)
    return px

def shard_texture():
    # 碎晶：透明底 + 紫水晶青 (#63C7C0) 晶体形状
    teal = (0x63, 0xC7, 0xC0)
    teal_hi = (0xA8, 0xE0, 0xDC)
    teal_dk = (0x3E, 0x8A, 0x86)
    px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    shape = [
        "................",
        "......XX........",
        ".....XXXX.......",
        "....XXXXXX......",
        "....XXXXXX......",
        "...XXXXXXXX.....",
        "...XXXXXXXX.....",
        "...XXXXXXXX.....",
        "....XXXXXX......",
        "....XXXXXX......",
        ".....XXXX.......",
        ".....XXXX.......",
        "......XX........",
        "................",
        "................",
        "................",
    ]
    for y, line in enumerate(shape):
        for x, ch in enumerate(line):
            if ch == 'X':
                c = teal
                if 3 <= x <= 5 and 3 <= y <= 6:
                    c = teal_hi
                if x >= 8 and y >= 7:
                    c = teal_dk
                px[y][x] = c + (255,)
    return px

def icon_texture():
    # 模组图标 64x64：灰底 + 青色声波环
    n = 64
    px = [[(0x1A, 0x18, 0x22, 255)] * n for _ in range(n)]
    import math
    for y in range(n):
        for x in range(n):
            cx, cy = 31.5, 31.5
            d = math.hypot(x - cx, y - cy)
            for i, r in enumerate((10, 18, 26)):
                if abs(d - r) < 1.6:
                    a = 255 - i * 60
                    px[y][x] = (0xE8, 0xF0, 0xF2, a)
            if d < 6:
                px[y][x] = (0x63, 0xC7, 0xC0, 255)
    # 手写大图 png
    raw = b''
    for row in px:
        raw += b'\x00' + b''.join(struct.pack('4B', *p) for p in row)
    def chunk(tag, data):
        c = tag + data
        return struct.pack('>I', len(data)) + c + struct.pack('>I', zlib.crc32(c) & 0xffffffff)
    png = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', n, n, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
    os.makedirs('src/main/resources/assets/resonance', exist_ok=True)
    with open('src/main/resources/assets/resonance/icon.png', 'wb') as f:
        f.write(png)

make_png('src/main/resources/assets/resonance/textures/block/resonance_wire.png', block_texture())
make_png('src/main/resources/assets/resonance/textures/item/crystal_shard.png', shard_texture())
icon_texture()
print('textures done:', os.listdir('src/main/resources/assets/resonance/textures/block'))
