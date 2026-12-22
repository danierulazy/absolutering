"""Membuat tekstur ikon, model item, dan file bahasa. Jalankan ulang jika warna diubah."""
import json, re
from PIL import Image, ImageDraw
A = "src/main/resources/assets/absoluterings"
src = open("src/main/java/com/absoluterings/ring/RingType.java").read()
rings = re.findall(r"^\s+([A-Z]+)\(0x(\w{6}), 0x(\w{6}), 0x(\w{6})\)", src, re.M)
rgb = lambda h: tuple(bytes.fromhex(h)) + (255,)
en, idn = {}, {}
for name, metal, accent, gem in rings:
    key = name.lower() + "_ring"
    im = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(im)
    d.ellipse((2, 4, 13, 15), outline=rgb(metal), width=2)
    d.arc((3, 5, 12, 14), 20, 160, fill=rgb(accent))
    d.polygon([(7, 1), (11, 4), (8, 7), (4, 4)], fill=rgb(gem), outline=rgb(accent))
    d.point((7, 3), fill=(255, 255, 255, 255))
    im.save(f"{A}/textures/item/{key}.png")
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"absoluterings:item/{key}"}},
              open(f"{A}/models/item/{key}.json", "w"))
    en[f"item.absoluterings.{key}"] = f"{name.title()} Ring"
    idn[f"item.absoluterings.{key}"] = f"Cincin {name.title()}"
for data, extra in ((en, ("Rings", "Left", "Right", "Open ring hands", "Casting gesture")),
                    (idn, ("Cincin", "Kiri", "Kanan", "Buka GUI cincin", "Gestur merapal"))):
    data.update({"itemGroup.absoluterings": "The 14 Absolute Rings",
                 "key.categories.absoluterings": "The 14 Absolute Rings",
                 "gui.absoluterings.rings": extra[0], "gui.absoluterings.left": extra[1],
                 "gui.absoluterings.right": extra[2], "key.absoluterings.open_rings": extra[3],
                 "key.absoluterings.cast": extra[4]})
json.dump(en, open(f"{A}/lang/en_us.json", "w"), indent=1)
json.dump(idn, open(f"{A}/lang/id_id.json", "w"), indent=1, ensure_ascii=False)
Image.new("RGBA", (16, 16), (255, 255, 255, 255)).save(f"{A}/textures/misc/white.png")
print(len(rings), "cincin")
