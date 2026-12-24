#!/usr/bin/env python3
"""Gera os assets de textura do HUD conceitual (HudConcept) para o RuneCore.

Fontes (arte 100% nossa, já gerada por PIL; NÃO usa imagens de concept do artista):
  /mnt/devhd/dev/data/projetos/hytale-ui-overlay/variants/hud-concept/overlay/
      Game/Interface/InGame/Hud/**

Saída:
  src/main/resources/Common/UI/Custom/HudConcept/

O que faz:
  - copia os @2x/@1x já existentes no overlay hud-concept;
  - gera os @1x por LANCZOS a partir dos @2x;
  - gera do zero CompassBar@2x.png (1520x60) e CompassBar.png (760x30),
    adaptando o estilo de make_compass() do gen_hud_concept.py
    (navy translúcido, borda azul-aço, pontas em seta, ticks, brilho superior,
    entalhe/ponteiro central inferior, SEM letras).

Determinístico (sem aleatoriedade). Rode de /home/cookie/Documents/hy mods/RuneCore:
  python3 scripts/generate_hud_concept_ui_assets.py
"""
from __future__ import annotations

import shutil
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
PROJECT = HERE.parent
OVERLAY = Path(
    "/mnt/devhd/dev/data/projetos/hytale-ui-overlay/variants/hud-concept/overlay/"
    "Game/Interface/InGame/Hud"
)
DEST = PROJECT / "src/main/resources/Common/UI/Custom/HudConcept"

# Paleta do concept
NAVY_DARK = (9, 17, 29)      # #09111D
NAVY = (18, 32, 51)          # #122033
NAVY_LIGHT = (28, 48, 72)
STEEL = (78, 107, 143)       # #4E6B8F
STEEL_LIGHT = (143, 176, 212)  # #8FB0D4
ICE = (195, 208, 222)        # #C3D0DE
GOLD_DARK = (184, 137, 58)   # #B8893A
GOLD = (230, 180, 80)        # #E6B450
GOLD_LIGHT = (255, 224, 138)  # #FFE08A


def col(c, a=255):
    return (c[0], c[1], c[2], a)


def grad_img(w, h, stops, horizontal=True):
    """stops = [(pos, (r,g,b,a)), ...] -> imagem RGBA (w x h)."""
    arr = np.zeros((h, w, 4), dtype=np.float32)
    pos = [s[0] for s in stops]
    ts = np.linspace(0, 1, w if horizontal else h, dtype=np.float32)
    for c in range(4):
        vals = np.interp(ts, pos, [s[1][c] for s in stops])
        if horizontal:
            arr[..., c] = vals[None, :]
        else:
            arr[..., c] = vals[:, None]
    return Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA")


class Painter:
    """Desenha em coordenadas lógicas com supersampling e reduz por LANCZOS.

    w, h: dimensões lógicas (ex.: 760x30 na bússola)
    scale: fator de saída (1 = @1x, 2 = @2x)
    ss: fator extra de supersampling sobre a saída
    """

    def __init__(self, w, h, scale=1, ss=4):
        self.w, self.h = w, h
        self.scale = scale
        self.ss = ss
        self.W, self.H = w * scale * ss, h * scale * ss
        self.s = scale * ss
        self.im = Image.new("RGBA", (self.W, self.H), (0, 0, 0, 0))

    def _p(self, pts):
        s = self.s
        return [(x * s, y * s) for x, y in pts]

    def poly(self, pts, fill=None, outline=None, width=0.0):
        d = ImageDraw.Draw(self.im)
        pp = self._p(pts)
        if fill is not None:
            d.polygon(pp, fill=fill)
        if outline is not None and width > 0:
            d.line(pp + [pp[0]], fill=outline,
                   width=max(1, int(round(width * self.s))), joint="curve")

    def gpoly(self, pts, stops, horizontal=True):
        g = grad_img(self.W, self.H, stops, horizontal=horizontal)
        m = Image.new("L", (self.W, self.H), 0)
        ImageDraw.Draw(m).polygon(self._p(pts), fill=255)
        self.im.paste(g, (0, 0), m)

    def line(self, pts, fill, width=1.0):
        d = ImageDraw.Draw(self.im)
        d.line(self._p(pts), fill=fill,
               width=max(1, int(round(width * self.s))), joint="curve")

    def finish(self):
        return self.im.resize((self.w * self.scale, self.h * self.scale),
                              Image.LANCZOS)


def make_compass(scale: int, creative: bool = False) -> Image.Image:
    """Faixa de bússola lógica 760x30 (sem letras; letras são Labels no .ui)."""
    edge = GOLD if creative else STEEL
    edge_light = GOLD_LIGHT if creative else STEEL_LIGHT
    w, h = 760, 30
    p = Painter(w, h, scale=scale, ss=4 if scale == 2 else 8)
    cy = h / 2.0
    tip = 26  # recuo das pontas em seta

    # sombra/contorno externo (mesma silhueta chanfrada em seta)
    bar = [(tip, 0.5), (w - tip, 0.5), (w - 0.5, cy),
           (w - tip, h - 0.5), (tip, h - 0.5), (0.5, cy)]
    p.poly(bar, fill=col((4, 8, 14), 150))

    # corpo navy translúcido com gradiente vertical
    inner = [(tip + 2, 1.5), (w - tip - 2, 1.5), (w - 3.5, cy),
             (w - tip - 2, h - 1.5), (tip + 2, h - 1.5), (3.5, cy)]
    p.gpoly(inner, [(0.0, col(NAVY_LIGHT, 228)),
                    (0.5, col(NAVY, 225)),
                    (1.0, col(NAVY_DARK, 230))], horizontal=False)

    # borda azul-aço + fio de brilho superior
    p.poly(inner, outline=col(edge, 235), width=1.0)
    p.line([(tip + 4, 3.2), (w - tip - 4, 3.2)], col(edge_light, 120), 0.8)

    # ticks finos superior/inferior (maiores a cada 2 ticks), simétricos ao centro
    spacing = 40
    cx = w / 2.0
    for k in range(1, 9):
        for x in (cx - k * spacing, cx + k * spacing):
            big = (k % 2 == 1)
            p.line([(x, 5), (x, 5 + (6 if big else 3.5))],
                   col(edge_light, 150 if big else 95), 1.0)
            p.line([(x, h - 5), (x, h - 5 - (4.5 if big else 3))],
                   col(edge_light, 110 if big else 70), 0.8)

    # entalhe/ponteiro central inferior
    p.poly([(cx - 7, h - 1.5), (cx + 7, h - 1.5), (cx, h - 9)],
           fill=col(NAVY_DARK, 240))
    p.line([(cx - 7, h - 1.5), (cx, h - 9), (cx + 7, h - 1.5)],
           col(edge_light, 190), 1.0)

    return p.finish()



def make_nav_slot(scale: int, creative: bool = False) -> Image.Image:
    """Losango da navegação lateral no mesmo estilo dos slots da hotbar (68x68 lógico)."""
    w = h = 68
    c = w / 2.0
    edge = GOLD if creative else STEEL
    edge_light = GOLD_LIGHT if creative else STEEL_LIGHT
    p = Painter(w, h, scale=scale, ss=4)

    outer = [(c, 0.4), (w - 0.4, c), (c, h - 0.4), (0.4, c)]
    p.poly(outer, fill=col((4, 8, 14), 150))

    inner = [(c, 2.2), (w - 2.2, c), (c, h - 2.2), (2.2, c)]
    p.gpoly(inner, [(0.0, col(NAVY_LIGHT, 248)),
                    (0.48, col(NAVY, 248)),
                    (1.0, col(NAVY_DARK, 248))], horizontal=False)

    bevel = [(c, 5.0), (w - 5.0, c), (c, h - 5.0), (5.0, c)]
    p.poly(bevel, outline=col(edge_light, 82 if creative else 68), width=0.8)

    p.poly(inner, outline=col(edge, 246), width=1.5)
    p.line([(c, 2.9), (w - 2.9, c)], col(edge_light, 138), 0.8)
    p.line([(2.9, c), (c, 2.9)], col(edge_light, 104), 0.8)
    return p.finish()


def make_nav_slots(generated: list[Path]) -> None:
    """Gera as molduras em losango da navegação normal e criativa."""
    for scale, suffix in ((2, "@2x"), (1, "")):
        for creative, prefix in ((False, "NavSlotDiamond"), (True, "CreativeNavSlotDiamond")):
            dst = DEST / f"{prefix}{suffix}.png"
            make_nav_slot(scale, creative=creative).save(dst, format="PNG")
            generated.append(dst)


def make_hotbar_dim_overlay(scale: int) -> Image.Image:
    """Overlay escuro suave (alpha 0.35) recortado nos 11 losangos da hotbar, para o fade idle."""
    w, h = 464, 132
    ss = 4
    W, H = w * scale * ss, h * scale * ss
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    def diamond(cx, cy, r=35):
        pts = [((cx) * scale * ss, (cy - r) * scale * ss),
               ((cx + r) * scale * ss, (cy) * scale * ss),
               ((cx) * scale * ss, (cy + r) * scale * ss),
               ((cx - r) * scale * ss, (cy) * scale * ss)]
        d.polygon(pts, fill=(0, 0, 0, 90))
    for left in (39, 117, 195, 273, 351):
        diamond(left + 37, 37)
    for left in (0, 78, 156, 234, 312, 390):
        diamond(left + 37, 58 + 37)
    return im.resize((w * scale, h * scale), Image.LANCZOS)



SPELL_ICON_SRC = PROJECT / "icons/spells"


def make_spell_icons(generated: list[Path]) -> None:
    """Copia os 25 ícones de feitiço do projeto (128x128) para @2x e gera os 1x (64x64)."""
    dst_dir = DEST / "Spells"
    dst_dir.mkdir(parents=True, exist_ok=True)
    for src in sorted(SPELL_ICON_SRC.glob("*.png")):
        with Image.open(src) as im:
            im = im.convert("RGBA")
            dst2x = dst_dir / f"{src.stem}@2x.png"
            im.save(dst2x, format="PNG")
            generated.append(dst2x)
            dst1x = dst_dir / f"{src.stem}.png"
            im.resize((im.width // 2, im.height // 2), Image.LANCZOS).save(dst1x, format="PNG")
            generated.append(dst1x)



STATUS_DEST = PROJECT / "src/main/resources/Common/UI/Custom/StatusEffects"


def make_status_slot(scale: int) -> Image.Image:
    """Tile compacto 76x76 para o painel de status effects (mesma linguagem do HUD)."""
    w, h = 76, 76
    p = Painter(w, h, scale=scale, ss=4)
    outer = [(9, 1), (67, 1), (75, 9), (75, 67), (67, 75), (9, 75), (1, 67), (1, 9)]
    p.gpoly(outer, [(0.0, col(NAVY_LIGHT, 240)),
                    (0.5, col(NAVY, 238)),
                    (1.0, col(NAVY_DARK, 245))], horizontal=False)
    p.poly(outer, outline=col(STEEL, 240), width=1.5)
    inner = [(11, 4), (65, 4), (72, 11), (72, 65), (65, 72), (11, 72), (4, 65), (4, 11)]
    p.poly(inner, outline=col(STEEL_LIGHT, 55), width=0.8)
    p.line([(12, 2.6), (64, 2.6)], col(STEEL_LIGHT, 125), 0.8)
    # faixa inferior escura para o timer
    strip = [(7, 57), (69, 57), (72, 60), (72, 64), (65, 71), (11, 71), (4, 64), (4, 60)]
    p.poly(strip, fill=col((6, 12, 20), 190))
    p.line([(10, 57.6), (66, 57.6)], col(STEEL_LIGHT, 70), 0.7)
    return p.finish()


# (destino, origem relativa ao overlay HUD, gerar 1x por LANCZOS?) dos @2x
COPIES_2X = [
    ("HudSlotDiamond@2x.png", "HudSlotDiamond@2x.png", True),
    ("ActiveSlot@2x.png", "ActiveSlot@2x.png", True),
    ("HealthBackground@2x.png", "Health/HealthBackground@2x.png", True),
    ("HealthBarFill@2x.png", "Health/HealthBarFill@2x.png", True),
    ("ManaBackground@2x.png", "Mana/ManaBackground@2x.png", True),
    ("ManaFill@2x.png", "Mana/ManaFill@2x.png", True),
]

# cópias diretas sem @1x
DIRECT_COPIES = [
    ("SkillGaugeMask.png", "Abilities/Assets/SignatureEnergyGaugeMask.png"),
]



# Botões de navegação da HUD normal: silhueta branca pura (o criativo mantém o dourado).
WHITE_NAV_BASES = ("NavPrevSpell", "NavNextSpell", "NavSpellbook", "NavInventory", "NavMap")


def ensure_white_nav_icons(generated: list[Path]) -> None:
    """Garante que os 5 ícones de atalho da HUD normal fiquem brancos preservando o alpha."""
    for base in WHITE_NAV_BASES:
        for suffix in ("@2x", ""):
            path = DEST / f"{base}{suffix}.png"
            if not path.is_file():
                continue
            with Image.open(path) as im:
                src = im.convert("RGBA")
                arr = np.asarray(src).copy()
                mask = arr[..., 3] > 0
                arr[mask, 0] = 255
                arr[mask, 1] = 255
                arr[mask, 2] = 255
                out = Image.fromarray(arr, "RGBA")
            out.save(path, format="PNG")
            generated.append(path)


# ---------------------------------------------------------------------------
# Skin dourada do modo criativo (mesma linguagem visual, paleta GOLD)
# ---------------------------------------------------------------------------

def goldify(im: Image.Image) -> Image.Image:
    """Recolore para a paleta dourada preservando alpha e áreas escuras (interior navy)."""
    src = im.convert("RGBA")
    arr = np.asarray(src, dtype=np.float32)
    rgb = arr[..., :3] / 255.0
    alpha = arr[..., 3]
    lum = 0.2126 * rgb[..., 0] + 0.7152 * rgb[..., 1] + 0.0722 * rgb[..., 2]
    stops_t = np.array([0.0, 0.28, 0.55, 0.78, 1.0], dtype=np.float32)
    stops_c = np.array([
        (10, 14, 22),      # interior escuro permanece navy
        (70, 54, 24),
        GOLD_DARK,
        GOLD,
        GOLD_LIGHT,
    ], dtype=np.float32)
    out_rgb = np.stack([np.interp(lum, stops_t, stops_c[:, i]) for i in range(3)], axis=-1)
    out = np.concatenate([np.clip(out_rgb, 0, 255), alpha[..., None]], axis=-1)
    return Image.fromarray(out.astype(np.uint8), "RGBA")


def make_creative_hotbar_skin(scale: int) -> Image.Image:
    """Molduras douradas dos 11 losangos da hotbar + nada no centro (transparente)."""
    w, h = 464, 132
    ss = 4 if scale == 1 else 2
    S = scale * ss
    W, H = w * S, h * S
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    tops = [(39, 0), (117, 0), (195, 0), (273, 0), (351, 0),
            (0, 58), (78, 58), (156, 58), (234, 58), (312, 58), (390, 58)]
    for left, top in tops:
        cx, cy, r = left + 37, top + 37, 35
        pts = [((cx) * S, (cy - r) * S), ((cx + r) * S, (cy) * S),
               ((cx) * S, (cy + r) * S), ((cx - r) * S, (cy) * S)]
        d.line(pts + [pts[0]], fill=col(GOLD_LIGHT, 80), width=max(1, int(4.5 * S)), joint="curve")
        d.line(pts + [pts[0]], fill=col(GOLD, 240), width=max(1, int(2.0 * S)), joint="curve")
        # brilho superior-esquerdo
        d.line([pts[3], pts[0], pts[1]], fill=col(GOLD_LIGHT, 220), width=max(1, int(1.0 * S)), joint="curve")
    return im.resize((w * scale, h * scale), Image.LANCZOS)


def make_creative_assets() -> list[Path]:
    generated: list[Path] = []

    def save(im: Image.Image, name: str):
        dst = DEST / name
        im.save(dst, format="PNG")
        generated.append(dst)

    # Bússola dourada (borda/ticks/ponteiro)
    for scale, name in ((2, "CreativeCompassBar@2x.png"), (1, "CreativeCompassBar.png")):
        save(make_compass(scale, creative=True), name)

    # Barras: só o preenchimento muda para dourado (mantém o fundo navy)
    for base, creative_name in (("HealthBarFill", "CreativeHealthBarFill"), ("ManaFill", "CreativeManaFill")):
        for suffix in ("@2x", ""):
            src = DEST / f"{base}{suffix}.png"
            if src.is_file():
                with Image.open(src) as im:
                    save(goldify(im), f"{creative_name}{suffix}.png")

    # Ícones/tiles: recoloridos para dourado
    for base in ("SkillCircle", "SkillSword", "ActiveSlot", "InputBindingBackground"):
        for suffix in ("@2x", ""):
            src = DEST / f"{base}{suffix}.png"
            if src.is_file():
                with Image.open(src) as im:
                    save(goldify(im), f"Creative{base}{suffix}.png")

    # A navegação normal é branca pura; os ícones criativos dourados já têm arte própria e
    # não devem ser recalculados a partir da silhueta branca (perderiam o sombreado).
    for base in WHITE_NAV_BASES:
        for suffix in ("@2x", ""):
            dst = DEST / f"Creative{base}{suffix}.png"
            if dst.is_file():
                continue
            src = DEST / f"{base}{suffix}.png"
            if src.is_file():
                with Image.open(src) as im:
                    save(goldify(im), f"Creative{base}{suffix}.png")

    # Molduras douradas da hotbar
    for scale, name in ((2, "CreativeHotbarSkin@2x.png"), (1, "CreativeHotbarSkin.png")):
        save(make_creative_hotbar_skin(scale), name)

    return generated



def fix_bar_tip(background_path: Path, fill_path: Path, out_path: Path) -> None:
    """Pinta o interior da ponta esquerda (x < 10 lógico) com a cor/padrão do preenchimento.

    O ProgressBar começa em Left:10, então a seta do fundo (x 0..9) ficava com um
    triangulinho navy quase preto visível mesmo com a barra cheia. Aqui o interior da
    ponta recebe a cor do fill (vermelho/azul no normal, dourado no criativo), mantendo
    a borda aço (pixels azulados) intacta.
    """
    with Image.open(background_path) as bg_im, Image.open(fill_path) as fill_im:
        bg = bg_im.convert("RGBA")
        fill = fill_im.convert("RGBA")
        w, h = bg.size
        scale = w / 740.0
        fw, fh = fill.size
        tip_limit = int(10 * scale)
        out = bg.copy()
        px = out.load()
        fpx = fill.load()
        for x in range(min(tip_limit, w)):
            lx = x / scale
            for y in range(h):
                ly = y / scale
                r, g, b, a = px[x, y]
                if a < 30:
                    continue
                # mantém a borda aço/azulada; pinta só o interior (navy, vermelho, etc.)
                if b > r + 40 and b > g:
                    continue
                fy = max(0.0, min(10.0, ly - 2.0))
                fx = max(0.0, min(728.0, lx))
                sx = min(fw - 1, max(0, int(round(fx * scale))))
                sy = min(fh - 1, max(0, int(round(fy * scale))))
                fr, fg, fb, fa = fpx[sx, sy]
                if fa > 20:
                    px[x, y] = (fr, fg, fb, max(a, 200))
        out.save(out_path, format="PNG")


def make_bar_tips_fixed(generated: list[Path]) -> None:
    """Corrige a pontinha preta das barras normal e criativa."""
    # Normal: fundo recebe a cor do fill normal
    fix_bar_tip(DEST / "HealthBackground.png", DEST / "HealthBarFill.png", DEST / "HealthBackground.png")
    fix_bar_tip(DEST / "HealthBackground@2x.png", DEST / "HealthBarFill@2x.png", DEST / "HealthBackground@2x.png")
    fix_bar_tip(DEST / "ManaBackground.png", DEST / "ManaFill.png", DEST / "ManaBackground.png")
    fix_bar_tip(DEST / "ManaBackground@2x.png", DEST / "ManaFill@2x.png", DEST / "ManaBackground@2x.png")

    # Criativo: fundos próprios com a ponta dourada
    for base, fill_base in (("Health", "CreativeHealthBarFill"), ("Mana", "CreativeManaFill")):
        for suffix in ("@2x", ""):
            src_bg = DEST / f"{base}Background{suffix}.png"
            src_fill = DEST / f"{fill_base}{suffix}.png"
            dst = DEST / f"Creative{base}Background{suffix}.png"
            if src_bg.is_file() and src_fill.is_file():
                # parte do fundo já corrigido (ponta na cor normal) e repinta com o fill dourado
                fix_bar_tip(src_bg, src_fill, dst)
                generated.append(dst)


def main():
    DEST.mkdir(parents=True, exist_ok=True)
    generated = []

    for dst_name, src_rel, make_1x in COPIES_2X:
        src = OVERLAY / src_rel
        if not src.is_file():
            raise FileNotFoundError(f"Asset de origem ausente: {src}")
        dst2x = DEST / dst_name
        shutil.copyfile(src, dst2x)
        generated.append(dst2x)
        if make_1x:
            dst1x = DEST / dst_name.replace("@2x.png", ".png")
            with Image.open(src) as im:
                im = im.convert("RGBA")
                w, h = im.size
                out = im.resize((w // 2, h // 2), Image.LANCZOS)
                out.save(dst1x, format="PNG")
            generated.append(dst1x)

    for dst_name, src_rel in DIRECT_COPIES:
        src = OVERLAY / src_rel
        if not src.is_file():
            raise FileNotFoundError(f"Asset de origem ausente: {src}")
        dst = DEST / dst_name
        shutil.copyfile(src, dst)
        generated.append(dst)

    # Bússola gerada do zero: @2x (1520x60) e @1x (760x30)
    for scale, fname in ((2, "CompassBar@2x.png"), (1, "CompassBar.png")):
        out = make_compass(scale)
        dst = DEST / fname
        out.save(dst, format="PNG")
        generated.append(dst)

    # Overlay de fade idle (alpha 0.35 nas formas dos slots da hotbar)
    for scale, fname in ((2, "HotbarDimOverlay@2x.png"), (1, "HotbarDimOverlay.png")):
        out = make_hotbar_dim_overlay(scale)
        dst = DEST / fname
        out.save(dst, format="PNG")
        generated.append(dst)

    # Ícones dos 25 feitiços do projeto (icons/spells) para o círculo da espada
    make_spell_icons(generated)

    # Tile do painel de status effects
    STATUS_DEST.mkdir(parents=True, exist_ok=True)
    for scale, fname in ((2, "StatusSlot@2x.png"), (1, "StatusSlot.png")):
        out = make_status_slot(scale)
        dst = STATUS_DEST / fname
        out.save(dst, format="PNG")
        generated.append(dst)

    # Navegação normal branca (não regride ao rodar o gerador)
    ensure_white_nav_icons(generated)
    # Molduras em losango dos botões de navegação lateral
    make_nav_slots(generated)

    # Skin dourada do modo criativo
    generated.extend(make_creative_assets())
    # Corrige a pontinha preta das barras (normal e criativa)
    make_bar_tips_fixed(generated)

    # Relatório simples de dimensões
    print(f"Destino: {DEST}")
    for p in sorted(generated, key=lambda q: q.name):
        with Image.open(p) as im:
            print(f"  {p.name:38s} {im.size[0]}x{im.size[1]} {im.mode}")


if __name__ == "__main__":
    main()
