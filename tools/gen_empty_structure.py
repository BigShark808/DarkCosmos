"""Writes data/darkcosmos/structures/empty.nbt: a 3x3x3 air template used by GameTests."""
import gzip, os, struct

def s(name):
    b = name.encode()
    return struct.pack(">H", len(b)) + b

def tag_int(name, v): return b"\x03" + s(name) + struct.pack(">i", v)
def tag_list_int(name, vals): return b"\x09" + s(name) + b"\x03" + struct.pack(">i", len(vals)) + b"".join(struct.pack(">i", v) for v in vals)
def tag_list_empty(name): return b"\x09" + s(name) + b"\x00" + struct.pack(">i", 0)

body = tag_int("DataVersion", 3465) + tag_list_int("size", [3, 3, 3]) + tag_list_empty("blocks") + tag_list_empty("palette") + tag_list_empty("entities") + b"\x00"
data = b"\x0a" + s("") + body
out = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "data", "darkcosmos", "structures", "empty.nbt")
os.makedirs(os.path.dirname(out), exist_ok=True)
with gzip.open(out, "wb") as f:
    f.write(data)
