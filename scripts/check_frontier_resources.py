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

import gzip
import io
for item in ("ash_fang","guardian_heart","ruin_sigil","guardian_axe","frostsilver_helmet","frostsilver_chestplate","frostsilver_leggings","frostsilver_boots"):
    png_check(assets / "textures/item" / (item+".png"),16,16)
    assert (assets / "models/item" / (item+".json")).is_file()
for n in (1,2):
    png_check(assets / "textures/models/armor" / f"frostsilver_layer_{n}.png",64,32)
png_check(assets / "textures/entity/ash_crawler.png",64,32)
png_check(assets / "textures/entity/ruin_guardian.png",64,64)
def read_nbt(path):
    stream = io.BytesIO(gzip.decompress(path.read_bytes()))
    def read(fmt):
        n = struct.calcsize(fmt)
        data = stream.read(n)
        assert len(data) == n
        return struct.unpack(fmt,data)[0]
    def string():
        return stream.read(read(">H")).decode("utf-8")
    def payload(t, depth=0):
        assert depth < 32
        if t == 2: return read(">h")
        if t == 3: return read(">i")
        if t == 8: return string()
        if t == 9:
            elem, n = read(">B"), read(">i")
            assert 0 <= n <= 10000
            return [payload(elem,depth+1) for _ in range(n)]
        if t == 10:
            result = {}
            while True:
                tag = read(">B")
                if tag == 0: return result
                name = string()
                result[name] = payload(tag,depth+1)
        raise AssertionError(f"Unexpected NBT type {t}")
    assert read(">B") == 10
    string()
    result = payload(10)
    assert not stream.read()
    return result
shrine = read_nbt(data / "structures/forgotten_shrine.nbt")
assert shrine["size"] == [13,7,11] and shrine["DataVersion"] == 3465
assert len(shrine["blocks"]) == 1001
assert len({tuple(b["pos"]) for b in shrine["blocks"]}) == 1001
for b in shrine["blocks"]:
    assert all(0 <= v < s for v,s in zip(b["pos"],shrine["size"]))
    assert 0 <= b["state"] < len(shrine["palette"])
assert any(b.get("nbt",{}).get("LootTable") == "mine_rpg:chests/forgotten_shrine" for b in shrine["blocks"])
assert any(shrine["palette"][b["state"]]["Name"] == "minecraft:chiseled_stone_bricks" for b in shrine["blocks"])
for p in ("worldgen/structure/forgotten_shrine.json","worldgen/structure_set/forgotten_shrine.json","worldgen/template_pool/forgotten_shrine/start.json","loot_tables/chests/forgotten_shrine.json","loot_tables/entities/ash_crawler.json","loot_tables/entities/ruin_guardian.json"):
    assert (data / p).is_file(), p
print("Shrine NBT, new models, textures and loot resources passed")

for item in ("adventurer_bag","return_stone"):
    png_check(assets / "textures/item" / (item+".png"),16,16)
    assert (assets / "models/item" / (item+".json")).is_file()
    recipe=json.loads((data / "recipes" / (item+".json")).read_text())
    assert recipe["result"]["item"] == "mine_rpg:"+item
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets / "lang" / (lang+".json")).read_text(encoding="utf-8"))
print("Adventure item resource checks passed")

for ore in ("stormcrystal_ore","shadowstone_ore"):
    png_check(assets / "textures/block" / (ore+".png"),16,16)
    for p in (assets / "blockstates",assets / "models/block",assets / "models/item",data / "loot_tables/blocks",
              data / "worldgen/configured_feature",data / "worldgen/placed_feature",data / "forge/biome_modifier"):
        assert (p / (ore+".json")).is_file()
for item in ("raw_stormcrystal","raw_shadowstone","stormcrystal","shadowstone_ingot","elite_shard","dune_scale","wraith_essence","storm_sword","shadow_dagger"):
    png_check(assets / "textures/item" / (item+".png"),16,16)
    assert (assets / "models/item" / (item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets / "lang" / (lang+".json")).read_text(encoding="utf-8"))
for mob in ("dune_hunter","cave_wraith"):
    png_check(assets / "textures/entity" / (mob+".png"),64,64)
    assert (data / "forge/biome_modifier" / (mob+".json")).is_file()
    assert (data / "loot_tables/entities" / (mob+".json")).is_file()
tower=read_nbt(data / "structures/desert_watchtower.nbt")
assert tower["size"]==[9,10,9] and tower["DataVersion"]==3465
assert len(tower["blocks"])==810 and len({tuple(b["pos"]) for b in tower["blocks"]})==810
for b in tower["blocks"]:
    assert all(0<=v<s for v,s in zip(b["pos"],tower["size"]))
    assert 0<=b["state"]<len(tower["palette"])
assert any(b.get("nbt",{}).get("LootTable")=="mine_rpg:chests/desert_watchtower" for b in tower["blocks"])
assert sum(tower["palette"][b["state"]]["Name"]=="minecraft:ladder" for b in tower["blocks"])==7
for item in ("storm_sword","shadow_dagger"):
    assert json.loads((data/"recipes"/(item+".json")).read_text())["result"]["item"]=="mine_rpg:"+item
print("Elite expansion JSON, texture and tower NBT checks passed")

for item in ("warrior_cleaver","knight_hammer","venom_knife","arcane_staff","holy_scepter","upgrade_stone","raw_cryptsteel","cryptsteel_ingot"):
    png_check(assets / "textures/item" / (item+".png"),16,16)
    assert (assets / "models/item" / (item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets / "lang" / (lang+".json")).read_text(encoding="utf-8"))
png_check(assets / "textures/block/cryptsteel_ore.png",16,16)
png_check(assets / "textures/entity/crypt_sentinel.png",64,64)
crypt=read_nbt(data/"structures/ancient_crypt.nbt")
assert crypt["size"]==[15,10,25] and crypt["DataVersion"]==3465
assert len(crypt["blocks"])==1852 and len({tuple(b["pos"]) for b in crypt["blocks"]})==1852
blocks={}
for b in crypt["blocks"]:
    assert all(0<=v<s for v,s in zip(b["pos"],crypt["size"]))
    assert 0<=b["state"]<len(crypt["palette"])
    blocks[tuple(b["pos"])]=crypt["palette"][b["state"]]["Name"]
assert sum(b.get("nbt",{}).get("id")=="minecraft:mob_spawner" for b in crypt["blocks"])==3
assert {b["nbt"]["SpawnData"]["entity"]["id"] for b in crypt["blocks"] if b.get("nbt",{}).get("id")=="minecraft:mob_spawner"}=={"mine_rpg:cave_wraith","mine_rpg:crypt_sentinel"}
assert {b["nbt"]["LootTable"] for b in crypt["blocks"] if "LootTable" in b.get("nbt",{})}=={"mine_rpg:chests/ancient_crypt","mine_rpg:chests/ancient_crypt_vault"}
# Validate continuous stair treads and two-block clearance along the central route.
for z in range(8):
    y=8-z
    assert blocks[(7,y,z)]=="minecraft:deepslate_brick_stairs"
    if y+1<10: assert blocks[(7,y+1,z)]=="minecraft:air"
for z in range(8,23):
    assert blocks[(7,1,z)]=="minecraft:air" and blocks[(7,2,z)]=="minecraft:air"
for id in ("warrior_cleaver","knight_hammer","venom_knife","arcane_staff","holy_scepter","upgrade_stone"):
    assert json.loads((data/"recipes"/(id+".json")).read_text())["result"]["item"]=="mine_rpg:"+id
print("Crypt geometry, spawner NBT, class equipment and enhancement resources passed")

charms=("iron_ring","rime_necklace","storm_bracelet","wind_earring","crypt_talisman","guardian_belt","phoenix_heart","abyss_pearl","star_fragment")
for item in charms+("wind_bow",):
    png_check(assets/"textures/item"/(item+".png"),16,16)
    assert (assets/"models/item"/(item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        translations=json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
        assert "item.mine_rpg."+item in translations
        if item in charms: assert "mine_rpg.charm."+item+".effect" in translations
for item in charms[:6]+("wind_bow",):
    assert json.loads((data/"recipes"/(item+".json")).read_text())["result"]["item"]=="mine_rpg:"+item
for i in range(3):
    png_check(assets/"textures/item"/f"wind_bow_pulling_{i}.png",16,16)
    assert (assets/"models/item"/f"wind_bow_pulling_{i}.json").is_file()
vault=json.loads((data/"loot_tables/chests/ancient_crypt_vault.json").read_text())
shrine_loot=json.loads((data/"loot_tables/chests/forgotten_shrine.json").read_text())
assert {"mine_rpg:phoenix_heart","mine_rpg:star_fragment","mine_rpg:wind_bow"}.issubset({e["name"] for p in vault["pools"] for e in p["entries"]})
assert "mine_rpg:abyss_pearl" in {e["name"] for p in shrine_loot["pools"] for e in p["entries"]}
print("Charm, relic and wind bow resources passed")

for item in ("raw_mooncrystal","mooncrystal_ingot","stalker_shard","colossus_core","mooncrystal_blade","crystal_aegis","mooncrystal_helmet","mooncrystal_chestplate","mooncrystal_leggings","mooncrystal_boots"):
    png_check(assets/"textures/item"/(item+".png"),16,16)
    assert (assets/"models/item"/(item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
for block in ("mooncrystal_ore","crystal_altar"):
    png_check(assets/"textures/block"/(block+".png"),16,16)
for mob in ("crystal_stalker","crystal_colossus"):
    png_check(assets/"textures/entity"/(mob+".png"),64,64)
for i in (1,2):
    png_check(assets/"textures/models/armor"/f"mooncrystal_layer_{i}.png",64,32)
room_pools={"entrance":"stage1","combat":"stage2","treasure":"stage2","ambush":"boss","gallery":"boss","boss":None}
for room,pool in room_pools.items():
    template=read_nbt(data/"structures/crystal_labyrinth"/(room+".nbt"))
    assert template["size"]==[11,7,11] and template["DataVersion"]==3465
    assert len(template["blocks"])==847 and len({tuple(b["pos"]) for b in template["blocks"]})==847
    blocks={tuple(b["pos"]):template["palette"][b["state"]]["Name"] for b in template["blocks"]}
    connectors=[b for b in template["blocks"] if b.get("nbt",{}).get("id")=="minecraft:jigsaw"]
    if room!="entrance":
        incoming=next(b for b in connectors if b["nbt"]["name"]=="mine_rpg:labyrinth/in")
        assert incoming["pos"]==[5,1,0] and template["palette"][incoming["state"]]["Properties"]["orientation"]=="north_up"
        assert blocks[(5,2,0)]==blocks[(5,3,0)]=="minecraft:air"
    if pool:
        outgoing=next(b for b in connectors if b["nbt"]["name"]=="mine_rpg:labyrinth/out")
        assert outgoing["pos"]==[5,1,10] and outgoing["nbt"]["pool"]=="mine_rpg:crystal_labyrinth/"+pool
        assert outgoing["nbt"]["target"]=="mine_rpg:labyrinth/in" and outgoing["nbt"]["final_state"]=="minecraft:air"
        assert template["palette"][outgoing["state"]]["Properties"]["orientation"]=="south_up"
        assert blocks[(5,2,10)]==blocks[(5,3,10)]=="minecraft:air"
    for z in range(2,6):
        assert blocks[(5,1,z)]==blocks[(5,2,z)]=="minecraft:air"
    if room=="boss": assert blocks[(5,1,6)]=="mine_rpg:crystal_altar"
    if room=="entrance": assert blocks[(5,6,1)]=="minecraft:ladder"
for pool,rooms in {"start":["entrance"],"stage1":["combat","treasure"],"stage2":["ambush","gallery"],"boss":["boss"]}.items():
    obj=json.loads((data/"worldgen/template_pool/crystal_labyrinth"/(pool+".json")).read_text())
    assert {e["element"]["location"] for e in obj["elements"]}=={"mine_rpg:crystal_labyrinth/"+r for r in rooms}
    assert all(e["element"]["projection"]=="rigid" and e["weight"]>0 for e in obj["elements"])
print("Crystal labyrinth modules, connectors, pools and assets passed")

for item in ("spirit_crystal","spirit_key","spirit_essence","warden_heart","spirit_blade","spirit_tea"):
    png_check(assets/"textures/item"/(item+".png"),16,16)
    assert (assets/"models/item"/(item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
for block in ("spirit_crystal_ore","spirit_bloom","spirit_altar"):
    png_check(assets/"textures/block"/(block+".png"),16,16)
for mob in ("thorn_spirit","forest_warden"):
    png_check(assets/"textures/entity"/(mob+".png"),64,64)
png_check(assets/"textures/entity/spirit_hare.png",64,32)
dimension=json.loads((data/"dimension/spirit_forest.json").read_text())
assert dimension["type"]=="mine_rpg:spirit_forest"
assert {b["biome"] for b in dimension["generator"]["biome_source"]["biomes"]}=={"mine_rpg:spirit_grove","mine_rpg:luminous_wood"}
for id in ("spirit_grove","luminous_wood"):
    biome=json.loads((data/"worldgen/biome"/(id+".json")).read_text())
    assert biome["spawners"]["monster"][0]["type"]=="mine_rpg:thorn_spirit"
    assert biome["spawners"]["creature"][0]["type"]=="mine_rpg:spirit_hare"
    assert "mine_rpg:spirit_crystal_ore" in biome["features"][6]
    assert "mine_rpg:spirit_blooms" in biome["features"][9]
shrine=read_nbt(data/"structures/spirit_shrine.nbt")
assert shrine["size"]==[19,8,19] and shrine["DataVersion"]==3465
assert len(shrine["blocks"])==2581 and len({tuple(b["pos"]) for b in shrine["blocks"]})==2581
blocks={tuple(b["pos"]):shrine["palette"][b["state"]]["Name"] for b in shrine["blocks"]}
assert blocks[(9,1,11)]=="mine_rpg:spirit_altar"
assert all(blocks[(9,y,z)]=="minecraft:air" for y in (1,2) for z in range(0,11))
assert sum(b.get("nbt",{}).get("LootTable")=="mine_rpg:chests/spirit_shrine" for b in shrine["blocks"])==2
print("Spirit Forest dimension, biome, shrine and assets passed")

assert json.loads((data/"recipes/upgrade_stone_crystal.json").read_text())["result"]["item"]=="mine_rpg:upgrade_stone"

for item in ("raw_ancient_metal","ancient_ingot","kingdom_key","royal_seal","king_crown","cursed_blade","royal_chronicle"):
    png_check(assets/"textures/item"/(item+".png"),16,16)
    assert (assets/"models/item"/(item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
for block in ("ancient_metal_ore","royal_altar"):
    png_check(assets/"textures/block"/(block+".png"),16,16)
for mob in ("fallen_knight","royal_sentinel","fallen_king"):
    png_check(assets/"textures/entity"/(mob+".png"),64,64)
kingdom=json.loads((data/"dimension/forgotten_kingdom.json").read_text())
assert kingdom["type"]=="mine_rpg:forgotten_kingdom"
assert {b["biome"] for b in kingdom["generator"]["biome_source"]["biomes"]}=={"mine_rpg:ruined_plains","mine_rpg:ashen_wood"}
for id in ("ruined_plains","ashen_wood"):
    biome=json.loads((data/"worldgen/biome"/(id+".json")).read_text())
    assert {s["type"] for s in biome["spawners"]["monster"]}=={"mine_rpg:fallen_knight","mine_rpg:royal_sentinel"}
    assert "mine_rpg:ancient_metal_ore" in biome["features"][6]
for id,size,count in (("royal_citadel",[25,12,25],5253),("ruined_quarter",[21,7,19],2003)):
    template=read_nbt(data/"structures"/(id+".nbt"))
    assert template["size"]==size and template["DataVersion"]==3465
    assert len(template["blocks"])==count and len({tuple(b["pos"]) for b in template["blocks"]})==count
    assert all(0<=v<s for b in template["blocks"] for v,s in zip(b["pos"],size))
    assert sum(b.get("nbt",{}).get("LootTable")=="mine_rpg:chests/"+id for b in template["blocks"])==2
    blocks={tuple(b["pos"]):template["palette"][b["state"]]["Name"] for b in template["blocks"]}
    if id=="royal_citadel":
        assert blocks[(12,1,20)]=="mine_rpg:royal_altar"
        assert all(blocks[(12,y,z)]=="minecraft:air" for y in (1,2) for z in range(20))
    else:
        assert all(blocks[(10,y,z)]=="minecraft:air" for y in (1,2) for z in range(19))
assert json.loads((data/"recipes/upgrade_stone_royal.json").read_text())["result"]["item"]=="mine_rpg:upgrade_stone"
print("Forgotten Kingdom dimension, biome, citadel, quarter, and resources passed")

for item in ("mana_crystal","prism_gem","titan_core","abyss_key","prism_staff"):
    png_check(assets/"textures/item"/(item+".png"),16,16)
    assert (assets/"models/item"/(item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
for block in ("mana_crystal_ore","luminous_prism","prism_altar"):
    png_check(assets/"textures/block"/(block+".png"),16,16)
for mob in ("abyss_golem","prism_wraith","prism_titan"):
    png_check(assets/"textures/entity"/(mob+".png"),64,64)
abyss=json.loads((data/"dimension/crystal_abyss.json").read_text())
assert abyss["type"]=="mine_rpg:crystal_abyss" and abyss["generator"]["settings"]=="minecraft:caves"
assert {b["biome"] for b in abyss["generator"]["biome_source"]["biomes"]}=={"mine_rpg:prism_caverns","mine_rpg:mana_depths"}
dtype=json.loads((data/"dimension_type/crystal_abyss.json").read_text())
assert dtype["has_ceiling"] and not dtype["has_skylight"] and dtype["min_y"]==-64 and dtype["height"]==192
for id in ("prism_caverns","mana_depths"):
    biome=json.loads((data/"worldgen/biome"/(id+".json")).read_text())
    assert {s["type"] for s in biome["spawners"]["monster"]}=={"mine_rpg:abyss_golem","mine_rpg:prism_wraith"}
    assert set(biome["features"][6])=={"mine_rpg:mana_crystal_ore","mine_rpg:luminous_prism_vein","mine_rpg:abyss_amethyst"}
for id,size,count in (("prism_sanctum",[23,10,23],5290),("crystal_cache",[11,6,13],858)):
    template=read_nbt(data/"structures"/(id+".nbt"))
    assert template["size"]==size and template["DataVersion"]==3465
    assert len(template["blocks"])==count and len({tuple(b["pos"]) for b in template["blocks"]})==count
    assert all(0<=v<s for b in template["blocks"] for v,s in zip(b["pos"],size))
    assert sum(b.get("nbt",{}).get("LootTable")=="mine_rpg:chests/"+id for b in template["blocks"])==2
    blocks={tuple(b["pos"]):template["palette"][b["state"]]["Name"] for b in template["blocks"]}
    mid=size[0]//2
    assert all(blocks[(mid,y,z)]=="minecraft:air" for y in (1,2) for z in range(0,5))
    if id=="prism_sanctum":
        assert blocks[(11,1,18)]=="mine_rpg:prism_altar"
        assert all(blocks[(11,y,z)]=="minecraft:air" for y in (1,2) for z in range(18))
assert json.loads((data/"recipes/upgrade_stone_prism.json").read_text())["result"]["item"]=="mine_rpg:upgrade_stone"
print("Crystal Abyss dimension, caves, sanctum, cache and resources passed")

for item in ("infernal_shard", "firelands_key", "firebrand_core", "firebrand_blade", "infernal_ingot", "infernal_helmet", "infernal_chestplate", "infernal_leggings", "infernal_boots"):
    png_check(assets/"textures/item"/(item+".png"),16,16)
    assert (assets/"models/item"/(item+".json")).is_file()
    for lang in ("ko_kr","en_us"):
        assert "item.mine_rpg."+item in json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
for lang in ("ko_kr","en_us"):
    assert "mine_rpg.firelands.heat_warning" in json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
    assert "mine_rpg.firelands.discovery_reward" in json.loads((assets/"lang"/(lang+".json")).read_text(encoding="utf-8"))
discovery=json.loads((data/"advancements/firelands_discovery.json").read_text(encoding="utf-8"))
assert discovery["criteria"]["arrive"]["trigger"]=="minecraft:changed_dimension"
assert discovery["criteria"]["arrive"]["conditions"]["to"]=="mine_rpg:immortal_firelands"
png_check(assets/"textures/block/infernal_crystal_ore.png",16,16)
png_check(assets/"textures/block/fire_altar.png",16,16)
png_check(assets/"textures/entity/fire_lord.png",64,64)
for layer in (1,2): png_check(assets/"textures/models/armor"/f"infernal_layer_{layer}.png",64,32)
assert (assets/"models/item/fire_altar.json").is_file()
assert (data/"loot_tables/entities/fire_lord.json").is_file()
assert json.loads((data/"recipes/fire_altar.json").read_text())["result"]["item"]=="mine_rpg:fire_altar"
assert json.loads((data/"recipes/firebrand_blade.json").read_text())["result"]["item"]=="mine_rpg:firebrand_blade"
for item in ("infernal_helmet","infernal_chestplate","infernal_leggings","infernal_boots"):
    assert json.loads((data/"recipes"/(item+".json")).read_text())["result"]["item"]=="mine_rpg:"+item
sanctum=read_nbt(data/"structures/infernal_sanctum.nbt")
assert sanctum["size"]==[15,9,15] and sanctum["DataVersion"]==3465
assert len(sanctum["blocks"])==len({tuple(b["pos"]) for b in sanctum["blocks"]})
assert all(all(0<=v<s for v,s in zip(b["pos"],sanctum["size"])) and 0<=b["state"]<len(sanctum["palette"]) for b in sanctum["blocks"])
assert sum(b.get("nbt",{}).get("LootTable")=="mine_rpg:chests/infernal_sanctum" for b in sanctum["blocks"])==2
blocks={tuple(b["pos"]):sanctum["palette"][b["state"]]["Name"] for b in sanctum["blocks"]}
assert blocks[(7,1,7)]=="mine_rpg:fire_altar"
assert all(blocks[(7,y,14)]=="minecraft:air" for y in (1,2))
assert all(blocks[(7,y,z)]=="minecraft:air" for y in (1,2) for z in range(1,7))
for path in ("worldgen/structure/infernal_sanctum.json","worldgen/structure_set/infernal_sanctum.json","worldgen/template_pool/infernal_sanctum/start.json","loot_tables/chests/infernal_sanctum.json"):
    assert (data/path).is_file(), path
assert json.loads((data/"advancements/fire_lord.json").read_text())["criteria"]["kill"]["conditions"]["entity"]["type"]=="mine_rpg:fire_lord"
firelands=json.loads((data/"dimension/immortal_firelands.json").read_text())
assert firelands["type"]=="mine_rpg:immortal_firelands" and firelands["generator"]["settings"]=="minecraft:nether"
assert {b["biome"] for b in firelands["generator"]["biome_source"]["biomes"]}=={"mine_rpg:ember_wastes","mine_rpg:molten_reach"}
firetype=json.loads((data/"dimension_type/immortal_firelands.json").read_text())
assert firetype["ultrawarm"] and firetype["has_ceiling"] and firetype["min_y"]==0 and firetype["height"]==256
for biome_id in ("ember_wastes","molten_reach"):
    biome=json.loads((data/"worldgen/biome"/(biome_id+".json")).read_text())
    assert biome["temperature"]>=2 and "mine_rpg:infernal_crystal_ore" in biome["features"][6]
    assert any(spawn["type"]=="minecraft:magma_cube" for spawn in biome["spawners"]["monster"])
assert json.loads((data/"recipes/firelands_key.json").read_text())["result"]["item"]=="mine_rpg:firelands_key"
print("Immortal Firelands dimension, biomes, ore, key and assets passed")
