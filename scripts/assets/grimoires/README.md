# Grimoire generator base assets

These two 64x64 PNGs are copies of the vanilla Purple Grimoire assets used as the
base for the recolored RuneCore themed grimoire icons/textures:

- `base_grimoire_icon.png` — vanilla `Icons/ItemsGenerated/Weapon_Spellbook_Grimoire_Purple.png` (`Common/Icons/ItemsGenerated/Weapon_Spellbook_Grimoire_Purple.png` in the game pack; the legacy grimoire item keeps this native path)
- `base_grimoire_texture.png` — `Common/Items/Weapons/Spellbook/Grimoire_Purple_Texture.png`

`scripts/generate_grimoires.py` reads them by default and can be pointed at other
64x64 base images with `--source-icon` / `--source-texture`. The generated 3D
texture preserves the original UV layout because it is only recolored; the item
JSON keeps the vanilla `Items/Weapons/Spellbook/Grimoire.blockymodel` model path.
