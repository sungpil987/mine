"""Validate JSON syntax, required assets, and PNG checksums/scanlines without extra packages."""
import json
import pathlib
import struct
import zlib

root = pathlib.Path("src/main/resources")
for file in root.rglob("*.json"):
    json.loads(file.read_text(encoding="utf-8"))
assets = root / "assets/mine_rpg"
data = root / "data/mine_rpg"
ores = ("frostsilver_ore", "emberstone_ore")
items = ("raw_frostsilver", "raw_emberstone", "frostsilver_ingot", "emberstone_ingot", "rime_core",
         "frostblade", "emberblade", "frostsilver_pickaxe")
def png_check(path, w, h):
    b = path.read_bytes()
    assert b[:8] == bytes.fromhex("89504e470d0a1a0a"), path
    offset, compressed, ended = 8, b"", False
    while offset < len(b):
        size = struct.unpack_from(">I", b, offset)[0]
        kind = b[offset+4:offset+8]
        content = b[offset+8:offset+8+size]
        checksum = struct.unpack_from(">I", b, offset+8+size)[0]
        assert zlib.crc32(kind+content) == checksum, path
        if kind == b"IHDR":
            assert struct.unpack(">IIBBBBB", content) == (w,h,8,6,0,0,0), path
        elif kind == b"IDAT":
            compressed += content
        elif kind == b"IEND":
            ended = True
        offset += 12 + size
    assert ended and offset == len(b), path
    raw = zlib.decompress(compressed)
    assert len(raw) == h*(1+w*4), path
    assert all(raw[y*(1+w*4)] == 0 for y in range(h)), path
for ore in ores:
    png_check(assets / "textures/block" / (ore+".png"),16,16)
    for p in (assets / "blockstates", assets / "models/block", assets / "models/item",
              data / "loot_tables/blocks", data / "worldgen/configured_feature",
              data / "worldgen/placed_feature", data / "forge/biome_modifier"):
        assert (p / (ore+".json")).is_file(), p
for item in items:
    png_check(assets / "textures/item" / (item+".png"),16,16)
    assert (assets / "models/item" / (item+".json")).is_file()
png_check(assets / "textures/entity/frost_revenant.png",64,64)
assert (data / "loot_tables/entities/frost_revenant.json").is_file()
assert (data / "forge/biome_modifier/frost_revenant.json").is_file()
for lang in ("ko_kr","en_us"):
    keys = json.loads((assets / "lang" / (lang+".json")).read_text(encoding="utf-8"))
    for ore in ores:
        assert "block.mine_rpg."+ore in keys
    for item in items:
        assert "item.mine_rpg."+item in keys
    assert "entity.mine_rpg.frost_revenant" in keys
for item in ("frostblade","emberblade","frostsilver_pickaxe"):
    recipe = json.loads((data / "recipes" / (item+".json")).read_text())
    assert recipe["result"]["item"] == "mine_rpg:"+item
print("Frontier resource and texture checks passed")
