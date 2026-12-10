"""Tiny NBT writer: enough for structure templates."""
import gzip, struct


class Int(int): pass
class IntList(list): pass


def _s(name):
    b = name.encode()
    return struct.pack(">H", len(b)) + b


def _payload(v):
    if isinstance(v, dict):
        out = b""
        for k, val in v.items():
            out += bytes([_type(val)]) + _s(k) + _payload(val)
        return out + b"\x00"
    if isinstance(v, IntList):
        return b"\x03" + struct.pack(">i", len(v)) + b"".join(struct.pack(">i", x) for x in v)
    if isinstance(v, list):
        if not v:
            return b"\x00" + struct.pack(">i", 0)
        t = _type(v[0])
        return bytes([t]) + struct.pack(">i", len(v)) + b"".join(_payload(x) for x in v)
    if isinstance(v, str):
        return _s(v)
    if isinstance(v, int):
        return struct.pack(">i", v)
    raise TypeError(type(v))


def _type(v):
    if isinstance(v, dict): return 10
    if isinstance(v, list): return 9
    if isinstance(v, str): return 8
    if isinstance(v, int): return 3
    raise TypeError(type(v))


def write(path, root):
    with gzip.open(path, "wb") as f:
        f.write(b"\x0a" + _s("") + _payload(root))
