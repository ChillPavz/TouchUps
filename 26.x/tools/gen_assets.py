"""Write the assets derived from the Minecraft jar: the Glowing Torchflower pack, the milk overlay
and the Aquatic Torch.

Glowing Torchflower: vanilla's torchflower textures are cut in two by colour, the flower head
(its reds, oranges and yellows) and the rest. The pack's models draw the rest as usual and the
head as a second layer with light_emission 15, so only the flower glows. The pack lives in
shared/resources/resourcepacks/glowing_torchflower and is switched on by the mod while the
tweak is on; a model there overrides vanilla's torchflower, potted torchflower and crop models.

Milk: vanilla's grey potion overlay redrawn in the milk bucket's three milk colours (by
brightness), so a Bottle of Milk reads as milk; the potion item models select it for the milk
potion.

Aquatic Torch: the lit redstone torch with its reds swapped for the glow ink sac's colours.

USAGE
    py -3 tools/gen_assets.py <minecraft 26.4 jar>
"""
import colorsys
import io
import json
import os
import sys
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SHARED = os.path.join(ROOT, 'shared', 'resources')
PACK = os.path.join(SHARED, 'resourcepacks', 'glowing_torchflower')
GLOW = 15


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(obj, f, indent=2)
        f.write('\n')


def is_flower(r, g, b):
    h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    return (h < 0.17 or h > 0.95) and s > 0.45 and v > 0.5


def split(z, name):
    im = Image.open(io.BytesIO(z.read('assets/minecraft/textures/block/%s.png' % name))).convert('RGBA')
    stem, bloom = im.copy(), im.copy()
    sp, bp, src = stem.load(), bloom.load(), im.load()
    flowers = 0
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r, g, b, a = src[x, y]
            if a and is_flower(r, g, b):
                sp[x, y] = (0, 0, 0, 0)
                flowers += 1
            else:
                bp[x, y] = (0, 0, 0, 0)
    tex = os.path.join(PACK, 'assets', 'touchups', 'textures', 'block')
    os.makedirs(tex, exist_ok=True)
    mcmeta = z.read('assets/minecraft/textures/block/torchflower.png.mcmeta')
    for part, img in (('stem', stem), ('bloom', bloom)):
        img.save(os.path.join(tex, '%s_%s.png' % (name, part)))
        with open(os.path.join(tex, '%s_%s.png.mcmeta' % (name, part)), 'wb') as f:
            f.write(mcmeta)
    return flowers


def layered(elements, texture_key):
    """The given plant elements twice: once with the stem, once with the glowing bloom."""
    out = []
    for part, glow in (('stem', 0), ('bloom', GLOW)):
        for e in elements:
            e2 = json.loads(json.dumps(e))
            for face in e2['faces'].values():
                if face['texture'] == '#' + texture_key:
                    face['texture'] = '#' + part
            if glow:
                e2['light_emission'] = glow
            out.append(e2)
    return out


def torchflower_pack(z):
    cross = json.loads(z.read('assets/minecraft/models/block/cross.json'))
    pot = json.loads(z.read('assets/minecraft/models/block/flower_pot_cross.json'))
    models = os.path.join(PACK, 'assets', 'minecraft', 'models', 'block')
    for name, model in (('torchflower', 'torchflower'), ('torchflower_crop_stage1', 'torchflower_crop_stage1')):
        print('%s: %d flower pixels' % (name, split(z, name)))
        write_json(os.path.join(models, model + '.json'), {
            'ambientocclusion': False,
            'textures': {'particle': 'minecraft:block/' + name, 'stem': 'touchups:block/%s_stem' % name,
                         'bloom': 'touchups:block/%s_bloom' % name},
            'elements': layered(cross['elements'], 'cross'),
        })
    plant = [e for e in pot['elements'] if any(f['texture'] == '#plant' for f in e['faces'].values())]
    rest = [e for e in pot['elements'] if e not in plant]
    textures = dict(pot['textures'])
    textures.update({'stem': 'touchups:block/torchflower_stem', 'bloom': 'touchups:block/torchflower_bloom'})
    write_json(os.path.join(models, 'potted_torchflower.json'), {
        'ambientocclusion': False, 'textures': textures, 'elements': rest + layered(plant, 'plant')})
    write_json(os.path.join(PACK, 'pack.mcmeta'), {'pack': {
        'description': {'translate': 'touchups.pack.glowing_torchflower.description'},
        'pack_format': PACK_FORMAT, 'min_format': PACK_FORMAT, 'max_format': PACK_FORMAT}})


def milk(z):
    ov = Image.open(io.BytesIO(z.read('assets/minecraft/textures/item/potion_overlay.png'))).convert('RGBA')
    px = ov.load()
    greys = sorted({px[x, y][0] for y in range(ov.size[1]) for x in range(ov.size[0]) if px[x, y][3]})
    palette = [(0xac, 0xcc, 0xd5), (0xdd, 0xf3, 0xf5), (0xff, 0xff, 0xff)]
    for y in range(ov.size[1]):
        for x in range(ov.size[0]):
            r, g, b, a = px[x, y]
            if a:
                px[x, y] = palette[min(2, greys.index(r) * 3 // len(greys))] + (a,)
    out = os.path.join(SHARED, 'assets', 'touchups', 'textures', 'item', 'milk_potion_overlay.png')
    os.makedirs(os.path.dirname(out), exist_ok=True)
    ov.save(out)


# Redstone torch red -> glow ink sac colour. The stick's browns are kept.
AQUATIC = {
    (0xfd, 0x00, 0x00): (0x3a, 0xb5, 0xb2),
    (0xaf, 0x00, 0x00): (0x15, 0x73, 0x74),
    (0xff, 0x4e, 0x4e): (0x4b, 0xde, 0xba),
    (0xff, 0x77, 0x77): (0x4b, 0xde, 0xba),
    (0xff, 0xb0, 0xb0): (0x80, 0xff, 0xc0),
    (0xff, 0xd7, 0xd7): (0x80, 0xff, 0xc0),
}


def aquatic_torch(z):
    im = Image.open(io.BytesIO(z.read('assets/minecraft/textures/block/redstone_torch.png'))).convert('RGBA')
    px = im.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r, g, b, a = px[x, y]
            if a and (r, g, b) in AQUATIC:
                px[x, y] = AQUATIC[r, g, b] + (a,)
            elif a and r > 2 * max(g, b):
                sys.exit('redstone torch has a red with no colour here: %02x%02x%02x' % (r, g, b))
    out = os.path.join(SHARED, 'assets', 'touchups', 'textures', 'block', 'aquatic_torch.png')
    os.makedirs(os.path.dirname(out), exist_ok=True)
    im.save(out)


PACK_FORMAT = 104

if __name__ == '__main__':
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    with zipfile.ZipFile(sys.argv[1]) as jar:
        torchflower_pack(jar)
        milk(jar)
        aquatic_torch(jar)
