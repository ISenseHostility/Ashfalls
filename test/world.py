"""Reads what the mod saved in a world: its blocks, and the storm."""
import gzip
import re
import shutil
import struct
import zlib
from pathlib import Path


def nbt(data):
    """Reads Minecraft's own file format into dicts, lists and numbers."""
    at = 0

    def take(kind, size, amount=1):
        nonlocal at
        values = struct.unpack_from(f">{amount}{kind}", data, at)
        at += size * amount
        return values

    def text():
        nonlocal at
        size = take("H", 2)[0]
        at += size
        return data[at - size:at].decode("utf-8", "replace")

    def value(tag):
        nonlocal at
        if tag in (1, 2, 3, 4, 5, 6):
            return take(*(("b", 1), ("h", 2), ("i", 4), ("q", 8), ("f", 4), ("d", 8))[tag - 1])[0]
        if tag == 7:
            size = take("i", 4)[0]
            at += size
            return data[at - size:at]
        if tag == 8:
            return text()
        if tag == 9:
            tag = take("b", 1)[0]
            return [value(tag) for _ in range(take("i", 4)[0])]
        if tag == 10:
            found = {}
            while tag := take("b", 1)[0]:
                name = text()
                found[name] = value(tag)
            return found
        if tag == 11:
            return take("i", 4, take("i", 4)[0])
        if tag == 12:
            return take("Q", 8, take("i", 4)[0])
        raise ValueError(f"unknown tag {tag}")
    tag = take("b", 1)[0]
    text()
    return value(tag)


def overworld(world, pattern):
    """Files of the overworld, whose folder moved in 26.1."""
    return [file for file in Path(world).glob(pattern)
            if not re.search(r"DIM|the_nether|the_end", str(file.relative_to(world)))]


def state(entry):
    """A block in the palette of a chunk as text. How it's written differs per version."""
    if isinstance(entry, str):
        return entry
    name = entry.get("Name") or entry.get("id") or entry[""]
    properties = entry.get("Properties") or entry.get("properties") or {}
    return name + (f"[{','.join(f'{k}={v}' for k, v in properties.items())}]" if properties else "")


def blocks(world):
    """Every block of the mod in the overworld, by its position."""
    found = {}
    for file in overworld(world, "**/region/*.mca"):
        data = file.read_bytes()
        for i in range(1024 if len(data) > 8192 else 0):
            start = int.from_bytes(data[4 * i:4 * i + 3], "big") * 4096
            if not start:
                continue
            size, packing = int.from_bytes(data[start:start + 4], "big"), data[start + 4]
            chunk = data[start + 5:start + 4 + size]
            chunk = zlib.decompress(chunk) if packing == 2 else gzip.decompress(chunk) if packing == 1 else chunk
            if b"ashfalls:" not in chunk:
                continue
            chunk = nbt(chunk)
            for section in chunk["sections"]:
                states = section.get("block_states")
                palette = [state(entry) for entry in states["palette"]] if states else []
                if not any(name.startswith("ashfalls:") for name in palette):
                    continue
                packed = states.get("data")
                bits = max(4, (len(palette) - 1).bit_length())
                per_number, mask = 64 // bits, (1 << bits) - 1
                for j in range(4096):
                    name = palette[packed[j // per_number] >> (j % per_number * bits) & mask] if packed else palette[0]
                    if name.startswith("ashfalls:"):
                        found[chunk["xPos"] * 16 + (j & 15), section["Y"] * 16 + (j >> 8),
                              chunk["zPos"] * 16 + (j >> 4 & 15)] = name
    return found


def storm(world):
    """The saved storm of the overworld, or None. The wind is a decimal number that's saved as a whole one."""
    for file in overworld(world, "**/data/**/*.dat"):
        if "ashfalls" in str(file.relative_to(world)):
            try:
                data = nbt(gzip.decompress(file.read_bytes()))["data"]
            except (OSError, EOFError, struct.error):
                return None  # It's being written right now.
            return {**data, "wind": struct.unpack(">f", struct.pack(">i", data["wind"]))[0]}
    return None


def copy(world, folder):
    shutil.rmtree(folder, ignore_errors=True)
    shutil.copytree(world, folder, ignore=shutil.ignore_patterns("session.lock"))
