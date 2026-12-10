"""Fails if two @SubscribeEvent handlers would get the same generated Forge handler class name.
Forge names it __<SimpleClassName>_<method>_<EventSimpleName>, so two nested classes both called
ModBus with an `overlays(RegisterGuiOverlaysEvent)` method silently collide and one runs twice."""
import pathlib, re, sys

root = pathlib.Path(__file__).resolve().parent.parent / "src" / "main" / "java"
pat_class = re.compile(r"\bclass\s+(\w+)")
pat_handler = re.compile(r"@SubscribeEvent[^\n]*\n\s*public\s+static\s+void\s+(\w+)\(\s*([\w.<>?]+)")
seen, bad = {}, False
for f in root.rglob("*.java"):
    text = f.read_text()
    for m in pat_handler.finditer(text):
        owner = pat_class.findall(text[:m.start()])[-1]
        event = re.sub(r"<.*>", "", m.group(2)).split(".")[-1]
        key = f"__{owner}_{m.group(1)}_{event}"
        if key in seen:
            print(f"Duplicate handler name {key}: {seen[key]} and {f}")
            bad = True
        seen[key] = f
print(f"{len(seen)} handlers checked")
sys.exit(1 if bad else 0)
