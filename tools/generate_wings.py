"""
Builds the shared "wings" Bedrock pack for the Geyser companion plugin (beta).

Bedrock can only glide with a real vanilla elytra in the chest slot, and newer Geyser builds send every worn
glider as one. This pack replaces the look of the vanilla elytra (attachables/elytra.json): it reads four
integer properties on the player (set by the plugin through the ElytrasGeyser Geyser extension) and draws
the right wings, trim, chestplate and chestplate trim. So gliding stays native and everyone, the wearer
included, sees the real look.

  python3 tools/generate_wings.py <vanilla java textures (26.x)> <output folder>

Uses the Customizable Elytras textures in itemsadder/ and the recipes in datapacks/26.x/ of this repo, and the
vanilla Java textures for the vanilla wings, the chestplates and all trims.
Writes <output>/ElytrasGeyser_Wings.mcpack and <output>/wings.json (the id table the plugin reads).
Needs Pillow:  pip install pillow
"""
import json, os, sys, glob, uuid, zipfile, io
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MC = sys.argv[1] if len(sys.argv) > 1 else 'tools/source/minecraft-assets/assets/minecraft/textures'
OUT = sys.argv[2] if len(sys.argv) > 2 else 'tools/out'
VERSION = [2, 0, 1]   # bump on every change, Bedrock caches packs by uuid + version
CE = f'{ROOT}/itemsadder/customizable_elytras/resourcepack/assets'
RECIPES = f'{ROOT}/datapacks/26.x/data/nydros_colored_elytras/recipe'
NS = 'galaxymodz'
P_SKIN, P_WTRIM, P_CHEST, P_CTRIM = (f'{NS}:wing_skin', f'{NS}:wing_trim', f'{NS}:chest', f'{NS}:chest_trim')

def img(p): return Image.open(p).convert('RGBA')
def row(im): return [im.getpixel((x, 0)) for x in range(im.width)]

# ---------------- trim palettes (26.x layout, falls back to the older trims/color_palettes) ----------------
if os.path.exists(f'{MC}/palettes/trim_base.png'):
    KEY = [p if isinstance(p, int) else p[0] for p in row(Image.open(f'{MC}/palettes/trim_base.png').convert('L'))]
    def pal(name): return [p[:3] for p in row(img(f'{MC}/palettes/trim/{name}.png'))]
    def has_pal(name): return os.path.exists(f'{MC}/palettes/trim/{name}.png')
else:
    KEY = [p[0] for p in row(img(f'{MC}/trims/color_palettes/trim_palette.png'))]
    def pal(name): return [p[:3] for p in row(img(f'{MC}/trims/color_palettes/{name}.png'))]
    def has_pal(name): return os.path.exists(f'{MC}/trims/color_palettes/{name}.png')
def recolor(im, palette):
    lut = dict(zip(KEY, palette))
    out = Image.new('RGBA', im.size); dst = out.load(); src = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = src[x, y]
            if a == 0: continue
            n = lut.get(r)
            dst[x, y] = (n[0], n[1], n[2], a) if n else (r, g, b, a)
    return out
def tint(im, rgb):
    out = im.copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a: px[x, y] = (r * rgb[0] // 255, g * rgb[1] // 255, b * rgb[2] // 255, a)
    return out

MATS = ['quartz', 'iron', 'netherite', 'redstone', 'copper', 'gold', 'emerald', 'diamond', 'lapis', 'amethyst', 'resin']
PATS = sorted(f[:-4] for f in os.listdir(f'{MC}/trims/entity/humanoid') if f.endswith('.png'))
DARK = [m for m in ['iron', 'gold', 'diamond', 'netherite', 'copper'] if has_pal(m + '_darker')]

files = {}   # path in pack -> bytes
def put_png(rel, im):
    b = io.BytesIO(); im.save(b, 'PNG'); files[rel + '.png'] = b.getvalue(); return rel
def put_json(rel, obj, pretty=False):
    files[rel] = json.dumps(obj, indent=1 if pretty else None, separators=None if pretty else (',', ':')).encode()

# ---------------- Customizable Elytras: wing skins ----------------
skins = {}             # item model (or '#dyed') -> id; 0 = vanilla elytra
skin_tex = ['textures/models/armor/elytra']   # id 0 = Bedrock's own elytra texture
for f in sorted(glob.glob(f'{RECIPES}/*_smithing.json')):
    c = json.load(open(f))['result'].get('components', {})
    model = c.get('minecraft:item_model'); asset = (c.get('minecraft:equippable') or {}).get('asset_id')
    if not model or not asset or not model.startswith('nydros_colored_elytras:'): continue
    eq = json.load(open(f'{CE}/nydros_colored_elytras/equipment/{asset.split(":")[1]}.json'))['layers']['wings'][0]['texture']
    ns, path = eq.split(':')
    if model in skins: continue
    skins[model] = len(skin_tex)
    skin_tex.append(put_png(f'textures/gw/s/{len(skin_tex)}', img(f'{CE}/{ns}/textures/entity/equipment/wings/{path}.png')))
dyed = img(f'{MC}/entity/equipment/wings/elytra.png')
dyed.alpha_composite(img(f'{CE}/nydros_colored_elytras/textures/entity/equipment/wings/dyed_elytra.png').resize(dyed.size, Image.NEAREST))
skins['#dyed'] = len(skin_tex); skin_tex.append(put_png(f'textures/gw/s/{len(skin_tex)}', dyed))
# 1.21.4 "clear" elytra uses its own model but looks vanilla
skins['nydros_colored_elytras:elytra'] = 0

# wing trims: index 1 + pattern * len(MATS) + material
wtrim_tex = []
wing_pats = sorted(f[:-4] for f in os.listdir(f'{CE}/minecraft/textures/trims/entity/wings') if f.endswith('.png'))
assert wing_pats == PATS, (wing_pats, PATS)
for pi, p in enumerate(PATS):
    src = img(f'{CE}/minecraft/textures/trims/entity/wings/{p}.png')
    for mi, m in enumerate(MATS):
        wtrim_tex.append(put_png(f'textures/gw/wt/{pi}_{mi}', recolor(src, pal(m))))

# ---------------- Elytra Chestplates: chestplates ----------------
ARMORS = [('leather', 'leather', None), ('chainmail', 'chainmail', None), ('iron', 'iron', 'iron'), ('golden', 'gold', 'gold'),
          ('diamond', 'diamond', 'diamond'), ('netherite', 'netherite', 'netherite'), ('copper', 'copper', 'copper')]
LEATHER = (0xA0, 0x65, 0x40)
chests, chest_dark, chest_tex = {}, {}, [None]
for key, tex, dark in ARMORS:
    im = img(f'{MC}/entity/equipment/humanoid/{tex}.png')
    if key == 'leather':
        im = tint(im, LEATHER); im.alpha_composite(img(f'{MC}/entity/equipment/humanoid/leather_overlay.png'))
    model = f'elytrachestplates:elytra_{key}_chestplate'
    chests[model] = len(chest_tex)
    if dark in DARK: chest_dark[model] = dark
    chest_tex.append(put_png(f'textures/gw/c/{len(chest_tex)}', im))
# chest trims: 1 + pattern * len(MATS) + material, then the darker palettes: 1 + P*M + pattern * len(DARK) + dark
ctrim_tex = []
for pi, p in enumerate(PATS):
    src = img(f'{MC}/trims/entity/humanoid/{p}.png')
    for mi, m in enumerate(MATS):
        ctrim_tex.append(put_png(f'textures/gw/ct/{pi}_{mi}', recolor(src, pal(m))))
for pi, p in enumerate(PATS):
    src = img(f'{MC}/trims/entity/humanoid/{p}.png')
    for di, m in enumerate(DARK):
        ctrim_tex.append(put_png(f'textures/gw/cd/{pi}_{di}', recolor(src, pal(m + '_darker'))))

# ---------------- geometry: trim layers drawn a hair above the wings / chestplate ----------------
put_json('models/entity/gw.geo.json', {'format_version': '1.8.0',
    'geometry.gw_wing_trim:geometry.elytra': {'bones': [{'name': 'left_wing', 'inflate': 0.02}, {'name': 'right_wing', 'inflate': 0.02}]},
    'geometry.gw_chest_trim:geometry.player.armor.chestplate': {'bones': [
        {'name': 'body', 'inflate': 1.04}, {'name': 'rightArm', 'inflate': 1.03}, {'name': 'leftArm', 'inflate': 1.03}]}}, pretty=True)

# ---------------- attachable: replaces the vanilla elytra ----------------
tex = {'enchanted': 'textures/misc/enchanted_actor_glint'}
def arr(prefix, paths):
    names = []
    for i, p in enumerate(paths):
        if p is None: continue
        tex[f'{prefix}{i}'] = p; names.append(f'Texture.{prefix}{i}')
    return names
A_S, A_WT, A_C, A_CT = arr('s', skin_tex), arr('wt', wtrim_tex), arr('c', chest_tex), arr('ct', ctrim_tex)
def prop(name, hi):
    return f"q.owner_identifier == 'minecraft:player' ? math.clamp(math.floor(q.property('{name}')), 0, {hi}) : 0"
put_json('attachables/elytra.json', {'format_version': '1.10.0', 'minecraft:attachable': {'description': {
    'identifier': 'minecraft:elytra',
    'materials': {'default': 'elytra', 'enchanted': 'elytra_glint', 'armor': 'armor', 'armor_glint': 'armor_enchanted'},
    'textures': tex,
    'geometry': {'default': 'geometry.elytra', 'wing_trim': 'geometry.gw_wing_trim',
                 'chest': 'geometry.player.armor.chestplate', 'chest_trim': 'geometry.gw_chest_trim'},
    'animations': {'default_controller': 'controller.animation.elytra.default', 'default': 'animation.elytra.default',
                   'gliding': 'animation.elytra.gliding', 'sneaking': 'animation.elytra.sneaking',
                   'sleeping': 'animation.elytra.sleeping', 'swimming': 'animation.elytra.swimming',
                   'offset': 'animation.armor.chestplate.offset'},
    'scripts': {'parent_setup': 'variable.chest_layer_visible = 0.0;',
                'pre_animation': [f'v.gw_s = {prop(P_SKIN, len(A_S) - 1)};', f'v.gw_t = {prop(P_WTRIM, len(A_WT))};',
                                  f'v.gw_c = {prop(P_CHEST, len(chest_tex) - 1)};', f'v.gw_ct = {prop(P_CTRIM, len(A_CT))};'],
                'animate': ['default_controller', {'offset': 'v.gw_c > 0'}]},
    'render_controllers': ['controller.render.gw_wings', {'controller.render.gw_wing_trim': 'v.gw_t > 0'},
                           {'controller.render.gw_chest': 'v.gw_c > 0'}, {'controller.render.gw_chest_trim': 'v.gw_c > 0 && v.gw_ct > 0'}]}}}, pretty=True)
glint_w = 'variable.is_enchanted ? Material.enchanted : Material.default'
glint_c = 'variable.is_enchanted ? Material.armor_glint : Material.armor'
put_json('render_controllers/gw.render_controllers.json', {'format_version': '1.8.0', 'render_controllers': {
    'controller.render.gw_wings': {'arrays': {'textures': {'Array.s': A_S}}, 'geometry': 'Geometry.default',
        'materials': [{'*': glint_w}], 'textures': ['Array.s[v.gw_s]', 'Texture.enchanted']},
    'controller.render.gw_wing_trim': {'arrays': {'textures': {'Array.wt': A_WT}}, 'geometry': 'Geometry.wing_trim',
        'materials': [{'*': 'Material.default'}], 'textures': ['Array.wt[v.gw_t - 1]', 'Texture.enchanted']},
    'controller.render.gw_chest': {'arrays': {'textures': {'Array.c': ['Texture.enchanted'] + A_C}}, 'geometry': 'Geometry.chest',
        'materials': [{'*': glint_c}], 'textures': ['Array.c[v.gw_c]', 'Texture.enchanted']},
    'controller.render.gw_chest_trim': {'arrays': {'textures': {'Array.ct': A_CT}}, 'geometry': 'Geometry.chest_trim',
        'materials': [{'*': 'Material.armor'}], 'textures': ['Array.ct[v.gw_ct - 1]', 'Texture.enchanted']}}}, pretty=True)

put_json('manifest.json', {'format_version': 2, 'header': {
    'name': 'ElytrasGeyser Wings', 'description': 'Custom elytra wings and elytra chestplates for Bedrock (GalaxyModz)',
    'uuid': str(uuid.uuid5(uuid.NAMESPACE_DNS, 'galaxymodz.elytrasgeyser.wings.header')), 'version': VERSION,
    'min_engine_version': [1, 21, 0]},
    'modules': [{'type': 'resources', 'uuid': str(uuid.uuid5(uuid.NAMESPACE_DNS, 'galaxymodz.elytrasgeyser.wings.res')), 'version': VERSION}]}, pretty=True)
icon = f'{ROOT}/datapacks/26.x/pack.png'
if os.path.exists(icon):
    b = io.BytesIO(); Image.open(icon).convert('RGBA').resize((256, 256), Image.NEAREST).save(b, 'PNG'); files['pack_icon.png'] = b.getvalue()

table = {'version': 1, 'properties': {'skin': P_SKIN, 'wing_trim': P_WTRIM, 'chest': P_CHEST, 'chest_trim': P_CTRIM},
         'skins': skins, 'patterns': PATS, 'materials': MATS, 'chests': chests, 'chest_dark': chest_dark, 'dark_materials': DARK,
         'max': {'skin': len(A_S) - 1, 'wing_trim': len(A_WT), 'chest': len(chest_tex) - 1, 'chest_trim': len(A_CT)}}
put_json('wings.json', table, pretty=True)

os.makedirs(OUT, exist_ok=True)
with zipfile.ZipFile(f'{OUT}/ElytrasGeyser_Wings.mcpack', 'w', zipfile.ZIP_DEFLATED) as z:
    for k in sorted(files): z.writestr(k, files[k])
json.dump(table, open(f'{OUT}/wings.json', 'w'), indent=1)
print('skins', len(A_S), 'wing trims', len(A_WT), 'chests', len(A_C), 'chest trims', len(A_CT), 'files', len(files),
      'longest path', max(map(len, files)))
