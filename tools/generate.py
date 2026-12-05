"""
Generates the Bedrock pack and Geyser mappings (custom items v2) for Customizable Elytras. GalaxyModz

  python3 tools/generate.py <datapack folder> <vanilla java textures folder> <output folder>

  <datapack folder>   a clone of https://github.com/PlanetNydro/Customizable_Elytras_Datapack
  <vanilla textures>  assets/minecraft/textures of a 1.21.4+ client jar
                      (only trims/color_palettes, entity/equipment/wings/elytra.png and item/elytra*.png are used)
Writes <output>/bedrock (the Bedrock pack) and <output>/customizable_elytras.json (the Geyser mappings).
Needs Pillow:  pip install pillow
"""
import json, os, glob, shutil, uuid, subprocess, io
from PIL import Image
import sys
SRC = sys.argv[1] if len(sys.argv) > 1 else 'tools/source/Customizable_Elytras_Datapack'
MC = sys.argv[2] if len(sys.argv) > 2 else 'tools/source/minecraft-assets/assets/minecraft/textures'
OUT = sys.argv[3] if len(sys.argv) > 3 else 'tools/out'; RP = OUT + '/bedrock'
NS = 'nydros_colored_elytras'; BNS = 'nydro_elytras'; TAG = 'elytratrim:'
shutil.rmtree(OUT, ignore_errors=True)
for d in ('attachables/ne', 'textures/ne/wings', 'textures/ne/icons', 'texts'): os.makedirs(f'{RP}/{d}', exist_ok=True)
A = SRC + '/assets'
def img(p): return Image.open(p).convert('RGBA')
# ---------------- skins ----------------
skins = []   # (key, java item model, display, wings Image, icon Image, icon_broken Image)
van_w = img(MC + '/entity/equipment/wings/elytra.png'); van_i = img(MC + '/item/elytra.png'); van_ib = img(MC + '/item/elytra_broken.png')
def nice(k): return ' '.join(w.capitalize() for w in k.replace('elytra_', '').replace('wings_', '').split('_'))
for f in sorted(glob.glob(f'{SRC}/data/{NS}/recipe/*_smithing.json')):
    r = json.load(open(f)); c = r['result'].get('components', {})
    m = c.get('minecraft:item_model'); a = (c.get('minecraft:equippable') or {}).get('asset_id')
    if not m or not m.startswith(NS + ':'): continue
    key = m.split(':')[1]
    eq = json.load(open(f'{A}/{NS}/equipment/{a.split(":")[1]}.json'))['layers']['wings'][0]['texture'].split(':')
    wings = img(f'{A}/{eq[0]}/textures/entity/equipment/wings/{eq[1]}.png')
    icon = img(f'{A}/{NS}/textures/item/{key}.png'); ib = f'{A}/{NS}/textures/item/{key}_broken.png'
    disp = {'agnes_race': 'Agnes Race Elytra', 'poisonous_polytra': 'Poisonous Polytra'}.get(key)
    if not disp: disp = (nice(key) + (' Elytra' if key.startswith('elytra_') else ' Wings'))
    skins.append((key, m, disp, wings, icon, img(ib) if os.path.exists(ib) else icon))
# old 1.21.4 "clear" elytra (item model nydros_colored_elytras:elytra, vanilla look)
skins.append(('clear', f'{NS}:elytra', 'Elytra', van_w, van_i, van_ib))
# vanilla elytra with trims, and dyed elytra (default dye colour = white, Geyser can't read the real colour)
dyed_w = van_w.copy(); dyed_w.alpha_composite(img(f'{A}/{NS}/textures/entity/equipment/wings/dyed_elytra.png').resize(van_w.size, Image.NEAREST))
VANILLA = ('vanilla', 'minecraft:elytra', 'Elytra', van_w, van_i, van_ib)
DYED = ('dyed', 'minecraft:elytra', 'Dyed Elytra', dyed_w, img(f'{A}/{NS}/textures/item/elytra_dyed.png'), img(f'{A}/{NS}/textures/item/elytra_dyed_broken.png'))
# ---------------- trims ----------------
key_pal = list(img(MC + '/trims/color_palettes/trim_palette.png').getdata())
MATS = ['quartz', 'iron', 'netherite', 'redstone', 'copper', 'gold', 'emerald', 'diamond', 'lapis', 'amethyst', 'resin']
PATS = sorted(os.path.basename(p)[:-4] for p in glob.glob(f'{A}/minecraft/textures/trims/entity/wings/*.png'))
pal = {m: list(img(f'{MC}/trims/color_palettes/{m}.png').getdata()) for m in MATS}
def recolor(im, mat):
    lut = {k[:3]: v for k, v in zip(key_pal, pal[mat])}
    out = Image.new('RGBA', im.size); px = out.load(); src = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = src[x, y]
            if a == 0: continue
            n = lut.get((r, g, b))
            px[x, y] = (n[0], n[1], n[2], a) if n else (r, g, b, a)
    return out
trim_wing = {(p, m): recolor(img(f'{A}/minecraft/textures/trims/entity/wings/{p}.png'), m) for p in PATS for m in MATS}
trim_icon = {m: recolor(img(f'{A}/{NS}/textures/trims/items/elytra_trim.png'), m) for m in MATS}
# ---------------- writers ----------------
itx = {}
mapping = {'format_version': 2, 'items': {'minecraft:elytra': []}}
def save(im, rel):
    im.save(f'{RP}/{rel}.png', optimize=True); return rel
def attach(bid, texrel):
    d = {'format_version': '1.10.0', 'minecraft:attachable': {'description': {
        'identifier': f'{BNS}:{bid}', 'materials': {'default': 'elytra', 'enchanted': 'elytra_glint'},
        'textures': {'default': texrel, 'enchanted': 'textures/misc/enchanted_actor_glint'}, 'geometry': {'default': 'geometry.elytra'},
        'render_controllers': ['controller.render.armor'],
        'scripts': {'parent_setup': 'variable.chest_layer_visible = 0.0;', 'animate': ['default_controller']},
        'animations': {'default_controller': 'controller.animation.elytra.default', 'default': 'animation.elytra.default', 'gliding': 'animation.elytra.gliding',
                       'sneaking': 'animation.elytra.sneaking', 'sleeping': 'animation.elytra.sleeping', 'swimming': 'animation.elytra.swimming'}}}}
    json.dump(d, open(f'{RP}/attachables/ne/{bid}.json', 'w'), separators=(',', ':'))
def define(bid, model, name, iconrel, preds, prio):
    itx[f'ne_{bid}'] = {'textures': iconrel}
    e = {'type': 'definition', 'model': model, 'bedrock_identifier': f'{BNS}:{bid}', 'display_name': name,
         'bedrock_options': {'icon': f'ne_{bid}', 'allow_offhand': False, 'display_handheld': False, 'creative_category': 'equipment'},
         'components': {'minecraft:equippable': {'slot': 'chest'}}}
    if preds:
        e['predicate'] = preds if len(preds) > 1 else preds[0]
        if len(preds) > 1: e['predicate_strategy'] = 'and'
    if prio: e['priority'] = prio
    mapping['items']['minecraft:elytra'].append(e)
BROKEN = {'type': 'condition', 'property': 'broken'}
DYEDP = {'type': 'condition', 'property': 'has_component', 'component': 'minecraft:dyed_color'}
def tm(m): return {'type': 'match', 'property': 'trim_material', 'value': f'minecraft:{m}'}
def tp(p): return {'type': 'match', 'property': 'custom_model_data', 'value': TAG + p, 'index': 0}
n_items = 0
for key, model, name, wings, icon, icon_b in [VANILLA, DYED] + skins:
    extra = [DYEDP] if key == 'dyed' else []
    wrel = save(wings, f'textures/ne/wings/{key}')
    if key != 'vanilla':                    # plain vanilla elytra stays a real vanilla elytra on Bedrock
        define(key, model, name, save(icon, f'textures/ne/icons/{key}'), extra, 1 if extra else 0); attach(key, wrel)
        define(key + '_b', model, name, save(icon_b, f'textures/ne/icons/{key}_b'), extra + [BROKEN], 2 if extra else 1); attach(key + '_b', wrel)
        n_items += 2
    for m in MATS:
        ic = icon.copy(); ic.alpha_composite(trim_icon[m].resize(ic.size, Image.NEAREST))
        irel = save(ic, f'textures/ne/icons/{key}_{m}')
        for p in PATS:
            w = wings.copy(); w.alpha_composite(trim_wing[(p, m)].resize(w.size, Image.NEAREST))
            bid = f'{key}_{m}_{p}'
            attach(bid, save(w, f'textures/ne/wings/{bid}'))
            define(bid, model, f'{name}', irel, extra + [tm(m), tp(p)], 10 + (1 if extra else 0)); n_items += 1
json.dump({'resource_pack_name': 'nydro_elytras', 'texture_name': 'atlas.items', 'texture_data': itx}, open(f'{RP}/textures/item_texture.json', 'w'), separators=(',', ':'))
lang = '\n'.join(f'item.{BNS}:{e["bedrock_identifier"].split(":")[1]}.name={e["display_name"]}' for e in mapping['items']['minecraft:elytra'])
open(f'{RP}/texts/en_US.lang', 'w').write(lang + '\n'); json.dump(['en_US'], open(f'{RP}/texts/languages.json', 'w'))
ver = [1, 1, 0]
json.dump({'format_version': 2, 'header': {'name': 'Customizable Elytras (Geyser)', 'description': 'Bedrock port of Customizable Elytras by PlanetNydro - port by GalaxyModz',
           'uuid': str(uuid.uuid5(uuid.NAMESPACE_DNS, 'galaxymodz.nydro-elytras.header')), 'version': ver, 'min_engine_version': [1, 21, 0]},
           'modules': [{'type': 'resources', 'uuid': str(uuid.uuid5(uuid.NAMESPACE_DNS, 'galaxymodz.nydro-elytras.res')), 'version': ver}]}, open(f'{RP}/manifest.json', 'w'), indent=1)
shutil.copyfile(SRC + '/pack.png', RP + '/pack_icon.png')
# smithing table look for the plugin's Bedrock smithing menu (tools/bedrock_ui next to this script)
UI = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bedrock_ui')
if os.path.isdir(UI): shutil.copytree(UI, RP + '/ui', dirs_exist_ok=True)
json.dump(mapping, open(OUT + '/customizable_elytras.json', 'w'), separators=(',', ':'))
print('skins', len(skins) + 2, 'patterns', len(PATS), 'materials', len(MATS), 'bedrock items', n_items)
