"""Write the 26.4 band's recipes, recipe-book advancements and tags.

Every file under common/src/main/resources/data comes from
here; edit this script, not the JSON. The More Blasting set is derived from the Minecraft jar
itself: every smelting recipe that is not food and has no blasting version gets one, with the
same cooking time and experience vanilla's own blasting recipes use (26.4 writes blasting
recipes at the furnace's time and lets the blast furnace run faster).

USAGE
    py -3 tools/gen_data.py <minecraft 26.4 jar>      (the merged or client jar)
"""
import json
import os
import shutil
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, 'common', 'src', 'main', 'resources', 'data', 'touchups')
NS = 'touchups'


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(obj, f, indent=2)
        f.write('\n')


def recipe(tweak, name, body, unlock_items, book):
    """One recipe plus the advancement that puts it in the recipe book when a player holds an ingredient."""
    rid = '%s:%s/%s' % (NS, tweak, name)
    write_json(os.path.join(DATA, 'recipe', tweak, name + '.json'), body)
    write_json(os.path.join(DATA, 'advancement', 'recipes', tweak, name + '.json'), {
        'parent': 'minecraft:recipes/root',
        'criteria': {
            'has_ingredient': {'trigger': 'minecraft:inventory_changed',
                               'conditions': {'items': [{'items': unlock_items}]}},
            'has_the_recipe': {'trigger': 'minecraft:recipe_unlocked', 'conditions': {'recipes': rid}},
        },
        'requirements': [['has_the_recipe', 'has_ingredient']],
        'rewards': {'recipes': [rid]},
    })


def gunpowder():
    for source, count in (('sulfur', 6), ('magma', 3)):
        recipe('craftable_gunpowder', 'gunpowder_from_%s_powder' % source, {
            'type': 'minecraft:crafting_shapeless',
            'category': 'misc',
            'group': 'gunpowder',
            'ingredients': ['touchups:bone_powder'] * 6 + ['touchups:charcoal_powder'] * 2 + ['touchups:%s_powder' % source],
            'result': {'id': 'minecraft:gunpowder', 'count': count},
        }, 'touchups:%s_powder' % source, 'misc')


def end_portal_frame():
    recipe('end_portal_frame_recipe', 'end_portal_frame', {
        'type': 'minecraft:crafting_shaped',
        'category': 'misc',
        'pattern': ['EEE', 'EDE', 'BBB'],
        'key': {'E': 'minecraft:ender_eye', 'D': 'touchups:dragon_eye', 'B': 'minecraft:end_stone_bricks'},
        'result': {'id': 'minecraft:end_portal_frame', 'count': 6},
    }, 'touchups:dragon_eye', 'misc')


def campfire_leather():
    recipe('campfire_leather', 'leather_from_campfire_cooking', {
        'type': 'minecraft:campfire_cooking',
        'category': 'misc',
        'cookingtime': 600,
        'experience': 0.1,
        'ingredient': 'minecraft:rotten_flesh',
        'result': {'id': 'minecraft:leather'},
    }, 'minecraft:rotten_flesh', 'misc')


def glow_ink():
    recipe('craftable_glow_ink', 'glow_ink_sac', {
        'type': 'minecraft:crafting_shapeless',
        'category': 'misc',
        'ingredients': ['minecraft:ink_sac', 'minecraft:glowstone_dust'],
        'result': {'id': 'minecraft:glow_ink_sac'},
    }, 'minecraft:ink_sac', 'misc')


def aquatic_torch():
    recipe('aquatic_torch', 'aquatic_torch', {
        'type': 'minecraft:crafting_shaped',
        'category': 'misc',
        'pattern': ['X', '#'],
        'key': {'#': 'minecraft:stick', 'X': 'minecraft:glow_ink_sac'},
        'result': {'id': 'touchups:aquatic_torch', 'count': 4},
    }, 'minecraft:glow_ink_sac', 'misc')
    write_json(os.path.join(DATA, 'loot_table', 'blocks', 'aquatic_torch.json'), {
        'type': 'minecraft:block',
        'pools': [{'condition': {'type': 'minecraft:survives_explosion'},
                   'entries': [{'type': 'minecraft:item', 'name': 'touchups:aquatic_torch'}], 'rolls': 1}],
        'random_sequence': 'touchups:blocks/aquatic_torch',
    })


def more_blasting(jar):
    smelting, blasted = {}, set()
    with zipfile.ZipFile(jar) as z:
        for n in z.namelist():
            if n.startswith('data/minecraft/recipe/') and n.endswith('.json'):
                d = json.loads(z.read(n))
                key = json.dumps(d.get('ingredient'), sort_keys=True)
                if d.get('type') == 'minecraft:smelting':
                    smelting[n.rsplit('/', 1)[1][:-5]] = d
                elif d.get('type') == 'minecraft:blasting':
                    blasted.add(key)
                    blasted.add(d['result']['id'])
    made = []
    for name, d in sorted(smelting.items()):
        if d.get('category') == 'food':
            continue
        if json.dumps(d['ingredient'], sort_keys=True) in blasted or d['result']['id'] in blasted:
            continue  # vanilla already blasts it (the nugget recipes list their tools in another order)
        body = {k: v for k, v in d.items() if k != 'type'}
        body = {'type': 'minecraft:blasting', **body}
        ing = d['ingredient']
        unlock = ing if isinstance(ing, str) else ing[0]
        recipe('more_blasting', name + '_from_blasting', body, unlock, 'misc')
        made.append(name)
    return made


# Blast Recycling: gear melts back into its material in a blast furnace, scaled by the durability
# left (the recipe class does the scaling). Counts come from vanilla's own crafting recipes;
# gear with no recipe uses set numbers. Chainmail is not craftable: it
# counts chains where iron armour has ingots, at 11 nuggets a chain, paid out in ingots.
RECYCLE_METALS = {
    'iron': ('iron', 'minecraft:iron_ingot'),
    'gold': ('golden', 'minecraft:gold_ingot'),
    'copper': ('copper', 'minecraft:copper_ingot'),
    'diamond': ('diamond', 'minecraft:diamond'),
}
GEAR = ('pickaxe', 'shovel', 'axe', 'hoe', 'sword', 'spear', 'helmet', 'chestplate', 'leggings', 'boots')
NO_RECIPE = {'horse_armor': 7, 'nautilus_armor': 4}


def material_count(z, item):
    d = json.loads(z.read('data/minecraft/recipe/%s.json' % item))
    sticks = {k for k, v in d['key'].items() if v == 'minecraft:stick'}
    return sum(1 for row in d['pattern'] for c in row if c != ' ' and c not in sticks)


def blast_recycling(jar):
    made = {}
    with zipfile.ZipFile(jar) as z:
        def write(item, result, count):
            recipe('blast_recycling', item, {
                'type': 'touchups:blast_recycling',
                'category': 'misc',
                'cookingtime': 200,
                'experience': 0.1,
                'ingredient': 'minecraft:' + item,
                'result': {'id': result, 'count': count},
            }, 'minecraft:' + item, 'misc')
            made[item] = (result, count)
        for metal, (prefix, result) in RECYCLE_METALS.items():
            for g in GEAR:
                write('%s_%s' % (prefix, g), result, material_count(z, '%s_%s' % (prefix, g)))
            for g, n in NO_RECIPE.items():
                write('%s_%s' % (prefix, g), result, n)
        for g in ('helmet', 'chestplate', 'leggings', 'boots'):
            chains = material_count(z, 'iron_' + g)
            write('chainmail_' + g, 'minecraft:iron_ingot', chains * 11 // 9)
    # Rails: fixed returns, plain blasting recipes (not scaled; rails have no durability).
    for rail, (result, count) in {'rail': ('minecraft:iron_nugget', 3), 'powered_rail': ('minecraft:gold_ingot', 1),
                                  'detector_rail': ('minecraft:iron_ingot', 1),
                                  'activator_rail': ('minecraft:iron_ingot', 1)}.items():
        recipe('blast_recycling', rail, {
            'type': 'minecraft:blasting', 'category': 'misc', 'cookingtime': 200, 'experience': 0.1,
            'ingredient': 'minecraft:' + rail, 'result': {'id': result, 'count': count},
        }, 'minecraft:' + rail, 'misc')
        made[rail] = (result, count)
    return made


def leather_recycling():
    recipe('leather_recycling', 'leather_recycling', {'type': 'touchups:leather_recycling', 'category': 'equipment'},
           ['minecraft:leather_helmet', 'minecraft:leather_chestplate', 'minecraft:leather_leggings',
            'minecraft:leather_boots', 'minecraft:leather_horse_armor', 'minecraft:saddle'], 'equipment')


def bottled_milk():
    """Brewing has no recipe book, so these get no advancement."""
    milk = {'minecraft:potion_contents': {'potion': 'touchups:milk'}}
    for name, src, reagent, out in (('splash_milk', 'minecraft:potion', 'minecraft:gunpowder', 'minecraft:splash_potion'),
                                    ('lingering_milk', 'minecraft:splash_potion', 'minecraft:dragon_breath',
                                     'minecraft:lingering_potion')):
        write_json(os.path.join(DATA, 'recipe', 'bottled_milk', name + '.json'), {
            'type': 'minecraft:brewing',
            'input': {'item': src, 'potion_contents': {'potions': 'touchups:milk'}},
            'output': {'components': milk, 'id': out},
            'reagent': {'item': reagent},
        })


def tags():
    # A wall under a floor torch grows a post, as under vanilla's torches.
    write_json(os.path.join(os.path.dirname(DATA), 'minecraft', 'tags', 'block', 'wall_post_override.json'),
               {'values': ['touchups:aquatic_torch']})
    write_json(os.path.join(DATA, 'tags', 'block', 'rain_fed_crops.json'), {'values': [
        'minecraft:wheat', 'minecraft:carrots', 'minecraft:potatoes', 'minecraft:beetroots',
        'minecraft:torchflower_crop', 'minecraft:pitcher_crop', 'minecraft:melon_stem',
        'minecraft:pumpkin_stem', 'minecraft:sweet_berry_bush']})
    write_json(os.path.join(DATA, 'tags', 'entity_type', 'no_spawn_egg_drop.json'), {'values': [
        'minecraft:ender_dragon', 'minecraft:wither', 'minecraft:elder_guardian', 'minecraft:warden']})


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    for sub in ('recipe', 'advancement', 'tags'):
        shutil.rmtree(os.path.join(DATA, sub), ignore_errors=True)
    gunpowder()
    end_portal_frame()
    campfire_leather()
    glow_ink()
    aquatic_torch()
    made = more_blasting(sys.argv[1])
    recycled = blast_recycling(sys.argv[1])
    leather_recycling()
    bottled_milk()
    tags()
    print('blast_recycling: %d recipes' % len(recycled))
    for k, v in recycled.items():
        print('  %s -> %d %s' % (k, v[1], v[0]))
    print('more_blasting: %d recipes' % len(made))
    for m in made:
        print('  ' + m)


if __name__ == '__main__':
    main()
