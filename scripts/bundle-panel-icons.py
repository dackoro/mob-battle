"""Copies the settings panel icons of the game's mobs that have no icon of their own into the mod.

The server draws these icons itself (ThumbnailCache.writeIcon). Shipping the ones of the base game means the panel shows
them from the first second, instead of after the first start's long picture run. Mods' mobs are still drawn at runtime.

1. Start a world with only Mob Battle enabled and wait for "all pictures ready!" in the log.
2. python scripts/bundle-panel-icons.py [picture cache folder] [Assets.zip]
Run it again after a game update that adds mobs.
"""
import json
import os
import sys
import zipfile

app = os.environ['APPDATA'] + '/Hytale'
cache = sys.argv[1] if len(sys.argv) > 1 else app + '/UserData/MobBattleCache'
assets = sys.argv[2] if len(sys.argv) > 2 else app + '/install/release/package/game/latest/Assets.zip'
out = os.path.join(os.path.dirname(__file__), '../Common/Icons/MobBattle/Panel')

z = zipfile.ZipFile(assets)
names = set(z.namelist())
models = {os.path.splitext(os.path.basename(n))[0]: n for n in names if n.startswith('Server/Models/') and n.endswith('.json')}


def field(model, key):
    """A field of a model asset, its Parent chain included."""
    for _ in range(20):
        if model not in models:
            return None
        o = json.loads(z.read(models[model]).decode('utf-8-sig'))
        if key in o:
            return o[key]
        model = o.get('Parent')
    return None


os.makedirs(out, exist_ok=True)
for old in os.listdir(out):
    if old.startswith('MobBattle_Icon_'):
        os.remove(os.path.join(out, old))
copied = size = 0
for f in sorted(os.listdir(cache + '/icons')):
    model = f[:-4]
    if model not in models and model != 'Debug':  # Debug: built into the server
        continue  # another mod's
    icon = field(model, 'Icon')
    if 'Common/Icons/ModelsGenerated/' + f in names or icon and 'Common/' + icon in names:
        continue  # the game has one
    data = open(cache + '/icons/' + f, 'rb').read()
    open(os.path.join(out, 'MobBattle_Icon_' + f), 'wb').write(data)
    copied += 1
    size += len(data)
print(copied, 'icons,', round(size / 1024), 'KB')
