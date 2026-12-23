#!/usr/bin/env python3
"""Gera as texturas e o markup da página de inventário concept do RuneCore.

Tema: carvão + dourado (mesma identidade da UI de inventário do overlay no cliente),
com painéis/slots semi-transparentes.

Saída:
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvPanelPatch.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvSlot{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvSlotHovered{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvSlotActive{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvDiamondSlot{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvDiamondSlotHovered{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvDiamondSlotActive{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/InvCharacterSilhouette{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/StatBarBackground{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/StatHealthFill{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/StatManaFill{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/Inventory/StatStaminaFill{,@2x}.png
  src/main/resources/Common/UI/Custom/Pages/InventoryConcept.ui

Determinístico (PIL puro). Rode de /home/cookie/Documents/hy mods/RuneCore.
"""
from __future__ import annotations

from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
PROJECT = HERE.parent
DEST = PROJECT / "src/main/resources/Common/UI/Custom/Pages"
TEX = DEST / "Inventory"

# Paleta carvão + dourado (DESIGN.md do overlay)
CHARCOAL_DARK = (8, 9, 11)       # #08090B
PANEL_TOP = (21, 22, 26)         # #15161A
PANEL_BOTTOM = (12, 13, 16)      # #0C0D10
SLOT_TOP = (29, 30, 35)          # #1D1E23
SLOT_BOTTOM = (19, 20, 24)       # #131418
BORDER = (44, 45, 51)            # #2C2D33
BORDER_STRONG = (58, 59, 66)     # #3A3B42
GOLD = (230, 180, 80)            # #E6B450
GOLD_LIGHT = (255, 224, 138)     # #FFE08A
GOLD_DARK = (184, 137, 58)       # #B8893A
HP1, HP2, HP3 = (214, 56, 76), (244, 100, 102), (255, 140, 128)
MP1, MP2, MP3 = (26, 136, 224), (74, 198, 244), (132, 228, 255)
ST1, ST2, ST3 = (184, 137, 58), (230, 180, 80), (255, 224, 138)


def col(c, a=255):
    return (c[0], c[1], c[2], a)


def grad_img(w, h, stops, horizontal=True):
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


def chamfer(x, y, w, h, c):
    return [(x + c, y), (x + w - c, y), (x + w, y + c), (x + w, y + h - c),
            (x + w - c, y + h), (x + c, y + h), (x, y + h - c), (x, y + c)]


def diamond(cx, cy, r):
    return [(cx, cy - r), (cx + r, cy), (cx, cy + r), (cx - r, cy)]


# ---------------------------------------------------------------------------
# Texturas
# ---------------------------------------------------------------------------

def make_panel():
    """Patch 9-slice do painel: carvão semi-transparente (alpha ~200-214) com borda sutil."""
    w = h = 64
    ss = 6
    W = H = w * ss
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    outer = chamfer(2, 2, w - 4, h - 4, 10)
    g = grad_img(W, H, [(0.0, col(PANEL_TOP, 240)), (0.45, col(PANEL_TOP, 244)), (1.0, col(PANEL_BOTTOM, 248))], horizontal=False)
    m = Image.new("L", (W, H), 0)
    ImageDraw.Draw(m).polygon([(x * ss, y * ss) for x, y in outer], fill=255)
    im.paste(g, (0, 0), m)
    d.line([(x * ss, y * ss) for x, y in outer] + [(outer[0][0] * ss, outer[0][1] * ss)],
           fill=col(BORDER_STRONG, 235), width=2 * ss, joint="curve")
    inner = chamfer(6, 6, w - 12, h - 12, 8)
    d.line([(x * ss, y * ss) for x, y in inner] + [(inner[0][0] * ss, inner[0][1] * ss)],
           fill=col((255, 255, 255), 16), width=ss, joint="curve")
    d.line([(14 * ss, 4 * ss), ((w - 14) * ss, 4 * ss)], fill=col(GOLD, 95), width=ss)
    out = im.resize((w, h), Image.LANCZOS)
    out.save(TEX / "InvPanelPatch.png", format="PNG")


def make_slot(name, border, glow, fill_top, fill_bottom, fill_alpha=246):
    w = h = 74
    for scale in (1, 2):
        ss = 4
        W = H = w * scale * ss
        im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        s = scale * ss
        def poly(pts):
            return [(x * s, y * s) for x, y in pts]
        outer = chamfer(1.5, 1.5, w - 3, h - 3, 10)
        if glow:
            d.line(poly(outer) + [poly(outer)[0]], fill=col(border, 70), width=max(1, int(4 * s)), joint="curve")
        g = grad_img(W, H, [(0.0, col(fill_top, fill_alpha)), (0.55, col(PANEL_TOP, max(0, fill_alpha - 8))),
                            (1.0, col(fill_bottom, fill_alpha))], horizontal=False)
        m = Image.new("L", (W, H), 0)
        ImageDraw.Draw(m).polygon(poly(outer), fill=255)
        im.paste(g, (0, 0), m)
        d.line(poly(outer) + [poly(outer)[0]], fill=col(border, 235), width=max(1, int(1.8 * s)), joint="curve")
        inner = chamfer(5, 5, w - 10, h - 10, 8)
        d.line(poly(inner) + [poly(inner)[0]], fill=col((255, 255, 255), 16), width=max(1, int(0.9 * s)), joint="curve")
        d.line(poly([(13, 3.4), (w - 13, 3.4)]), fill=col((255, 255, 255), 30), width=max(1, int(0.8 * s)))
        out = im.resize((w * scale, h * scale), Image.LANCZOS)
        suffix = "@2x" if scale == 2 else ""
        out.save(TEX / f"{name}{suffix}.png", format="PNG")


def make_diamond_slot(name, border, glow, fill_top, fill_bottom, fill_alpha=240):
    """Slot losango (mesma silhueta da hotbar do HUD) para a hotbar flutuante do inventário."""
    w = h = 74
    for scale in (1, 2):
        ss = 4
        W = H = w * scale * ss
        im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        s = scale * ss
        def poly(pts):
            return [(x * s, y * s) for x, y in pts]
        outer = diamond(37, 37, 35)
        if glow:
            d.line(poly(outer) + [poly(outer)[0]], fill=col(border, 75), width=max(1, int(4 * s)), joint="curve")
        g = grad_img(W, H, [(0.0, col(fill_top, fill_alpha)), (0.55, col(PANEL_TOP, max(0, fill_alpha - 8))),
                            (1.0, col(fill_bottom, fill_alpha))], horizontal=False)
        m = Image.new("L", (W, H), 0)
        ImageDraw.Draw(m).polygon(poly(outer), fill=255)
        im.paste(g, (0, 0), m)
        d.line(poly(outer) + [poly(outer)[0]], fill=col(border, 232), width=max(1, int(1.8 * s)), joint="curve")
        inner = diamond(37, 37, 31)
        d.line(poly(inner) + [poly(inner)[0]], fill=col((255, 255, 255), 18), width=max(1, int(0.8 * s)), joint="curve")
        out = im.resize((w * scale, h * scale), Image.LANCZOS)
        suffix = "@2x" if scale == 2 else ""
        out.save(TEX / f"{name}{suffix}.png", format="PNG")


def make_character_silhouette():
    """Paper-doll 2D (substitui o CharacterPreviewComponent, que não renderiza em Custom UI)."""
    w, h = 290, 250
    for scale in (1, 2):
        ss = 3
        S = scale * ss
        W, H = w * S, h * S
        im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)

        def P(pts):
            return [(x * S, y * S) for x, y in pts]

        def shape(pts, fill, outline=None, width=1.6):
            pp = P(pts)
            d.polygon(pp, fill=fill)
            if outline is not None:
                d.line(pp + [pp[0]], fill=outline, width=max(1, int(width * S)), joint="curve")

        # aro/auréola atrás do personagem
        cx, cy, r = 145, 125, 104
        ring = [(cx + r * np.cos(a), cy + r * np.sin(a)) for a in np.linspace(0, 2 * np.pi, 64, endpoint=False)]
        d.line(P(ring) + [P(ring)[0]], fill=col(BORDER_STRONG, 90), width=max(1, int(2.0 * S)), joint="curve")
        inner_ring = [(cx + (r - 7) * np.cos(a), cy + (r - 7) * np.sin(a)) for a in np.linspace(0, 2 * np.pi, 64, endpoint=False)]
        d.line(P(inner_ring) + [P(inner_ring)[0]], fill=col((255, 255, 255), 22), width=max(1, int(1.0 * S)), joint="curve")

        body_fill = col(CHARCOAL_DARK, 210)
        plate_fill = col(SLOT_TOP, 225)
        edge = col(BORDER_STRONG, 235)
        edge_light = col((96, 97, 106), 190)

        # pernas
        shape([(118, 170), (142, 170), (138, 232), (114, 232)], body_fill, edge)
        shape([(148, 170), (172, 170), (176, 232), (152, 232)], body_fill, edge)
        # botas
        shape([(112, 224), (140, 224), (142, 240), (108, 240)], plate_fill, edge)
        shape([(150, 224), (178, 224), (182, 240), (148, 240)], plate_fill, edge)
        # braços
        shape([(78, 84), (102, 76), (96, 160), (74, 154)], body_fill, edge)
        shape([(188, 76), (212, 84), (216, 154), (194, 160)], body_fill, edge)
        # ombreiras
        shape([(72, 78), (104, 62), (112, 84), (82, 98)], plate_fill, edge)
        shape([(186, 62), (218, 78), (208, 98), (178, 84)], plate_fill, edge)
        # peitoral
        shape([(104, 62), (186, 62), (176, 152), (145, 168), (114, 152)], plate_fill, edge, 2.0)
        # detalhe dourado no peitoral
        d.line(P([(145, 78), (145, 140)]), fill=col(GOLD, 200), width=max(1, int(1.6 * S)))
        d.line(P([(122, 104), (168, 104)]), fill=col(GOLD, 170), width=max(1, int(1.2 * S)))
        shape([(126, 122), (164, 122), (158, 144), (145, 152), (132, 144)], col(GOLD_DARK, 160), col(GOLD, 200), 1.0)
        # cintura
        shape([(112, 152), (178, 152), (176, 168), (114, 168)], body_fill, edge)
        # capacete
        shape([(124, 18), (166, 18), (176, 36), (172, 58), (118, 58), (114, 36)], plate_fill, edge, 2.0)
        # viseira
        shape([(126, 38), (164, 38), (160, 46), (130, 46)], col(CHARCOAL_DARK, 230), edge_light, 1.0)
        # crista dourada
        shape([(141, 8), (149, 8), (152, 24), (138, 24)], col(GOLD, 210), col(GOLD_LIGHT, 230), 1.0)

        out = im.resize((w * scale, h * scale), Image.LANCZOS)
        suffix = "@2x" if scale == 2 else ""
        out.save(TEX / f"InvCharacterSilhouette{suffix}.png", format="PNG")


def make_recipe_selected_overlay():
    """Overlay 56x56 transparente com borda dourada para a receita selecionada."""
    w = h = 56
    for scale in (1, 2):
        ss = 4
        S = scale * ss
        W = H = w * S
        im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        outer = chamfer(1.5, 1.5, w - 3, h - 3, 8)
        pts = [(x * S, y * S) for x, y in outer]
        d.line(pts + [pts[0]], fill=col(GOLD_LIGHT, 90), width=max(1, int(4.0 * S)), joint="curve")
        d.line(pts + [pts[0]], fill=col(GOLD, 245), width=max(1, int(2.0 * S)), joint="curve")
        inner = chamfer(5, 5, w - 10, h - 10, 6)
        ipts = [(x * S, y * S) for x, y in inner]
        d.line(ipts + [ipts[0]], fill=col(GOLD_LIGHT, 120), width=max(1, int(0.8 * S)), joint="curve")
        out = im.resize((w * scale, h * scale), Image.LANCZOS)
        suffix = "@2x" if scale == 2 else ""
        out.save(TEX / f"InvRecipeSelected{suffix}.png", format="PNG")


def make_tab_icons():
    """Ícones 40x40 das abas laterais (craft, mochila, bolsa de runas, memórias)."""
    w = h = 40
    for scale in (1, 2):
        ss = 4
        S = scale * ss
        W = H = w * S

        def save(im, name):
            out = im.resize((w * scale, h * scale), Image.LANCZOS)
            suffix = "@2x" if scale == 2 else ""
            out.save(TEX / f"{name}{suffix}.png", format="PNG")

        def new():
            im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
            return im, ImageDraw.Draw(im)

        def P(pts):
            return [(x * S, y * S) for x, y in pts]

        # Martelo (craft) — cabo diagonal + cabeça perpendicular, dourado
        im, d = new()
        d.line(P([(10, 30), (25, 15)]), fill=col(GOLD_DARK, 245), width=max(2, int(5.2 * S)))
        d.line(P([(10, 30), (25, 15)]), fill=col(GOLD, 235), width=max(1, int(3.0 * S)))
        d.polygon(P([(20, 6), (34, 20), (29, 25), (15, 11)]), fill=col(GOLD_LIGHT, 250))
        d.line(P([(20, 6), (34, 20), (29, 25), (15, 11), (20, 6)]), fill=col(GOLD_DARK, 235), width=max(1, int(1.4 * S)), joint="curve")
        d.line(P([(22, 9), (31, 18)]), fill=col((255, 244, 200), 200), width=max(1, int(1.0 * S)))
        save(im, "TabCraft")

        # Mochila — corpo arredondado, alça, aba e fivela
        im, d = new()
        d.arc([x * S for x in (12, 4, 28, 22)], 180, 360, fill=col(GOLD_LIGHT, 240), width=max(1, int(2.4 * S)))
        d.rounded_rectangle([x * S for x in (7, 12, 33, 34)], radius=5 * S, fill=col(SLOT_TOP, 245), outline=col(GOLD, 245), width=max(1, int(1.8 * S)))
        d.rounded_rectangle([x * S for x in (8, 13, 32, 22)], radius=4 * S, fill=col((44, 42, 36), 245), outline=col(GOLD_LIGHT, 220), width=max(1, int(1.2 * S)))
        d.rounded_rectangle([x * S for x in (17, 20, 23, 26)], radius=1.5 * S, fill=col(GOLD_LIGHT, 250), outline=col(GOLD_DARK, 240), width=max(1, int(1.0 * S)))
        save(im, "TabBackpack")

        # Bolsa de runas — livro aberto com losango dourado
        im, d = new()
        d.polygon(P([(6, 8), (20, 11), (34, 8), (34, 30), (20, 34), (6, 30)]), fill=col(SLOT_TOP, 245), outline=col(GOLD, 245))
        d.line(P([(6, 8), (20, 11), (34, 8), (34, 30), (20, 34), (6, 30), (6, 8)]), fill=col(GOLD, 245), width=max(1, int(1.4 * S)), joint="curve")
        d.line(P([(20, 11), (20, 34)]), fill=col(GOLD_LIGHT, 230), width=max(1, int(1.2 * S)))
        d.polygon(P([(20, 15), (24, 20), (20, 25), (16, 20)]), fill=col(GOLD_LIGHT, 245), outline=col(GOLD_DARK, 230))
        save(im, "TabRuneBag")

        # Memórias — cadeado prateado
        im, d = new()
        d.arc([x * S for x in (12, 5, 28, 25)], 180, 360, fill=col((168, 172, 182), 240), width=max(1, int(2.8 * S)))
        d.rounded_rectangle([x * S for x in (8, 17, 32, 34)], radius=4 * S, fill=col((112, 116, 128), 248), outline=col((184, 188, 198), 245), width=max(1, int(1.3 * S)))
        d.ellipse([x * S for x in (18, 22, 23, 27)], fill=col(CHARCOAL_DARK, 245))
        d.rectangle([x * S for x in (19, 25, 22, 31)], fill=col(CHARCOAL_DARK, 235))
        save(im, "TabMemories")


def make_recipe_selected_overlay():
    """Overlay 56x56 transparente com borda dourada para a receita selecionada."""
    w = h = 56
    for scale in (1, 2):
        ss = 4
        S = scale * ss
        W = H = w * S
        im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        outer = chamfer(1.5, 1.5, w - 3, h - 3, 8)
        pts = [(x * S, y * S) for x, y in outer]
        d.line(pts + [pts[0]], fill=col(GOLD_LIGHT, 90), width=max(1, int(4.0 * S)), joint="curve")
        d.line(pts + [pts[0]], fill=col(GOLD, 245), width=max(1, int(2.0 * S)), joint="curve")
        inner = chamfer(5, 5, w - 10, h - 10, 6)
        ipts = [(x * S, y * S) for x, y in inner]
        d.line(ipts + [ipts[0]], fill=col(GOLD_LIGHT, 120), width=max(1, int(0.8 * S)), joint="curve")
        out = im.resize((w * scale, h * scale), Image.LANCZOS)
        suffix = "@2x" if scale == 2 else ""
        out.save(TEX / f"InvRecipeSelected{suffix}.png", format="PNG")


def make_tab_icons():
    """Ícones 36x36 das abas laterais (craft, mochila, bolsa de runas, memórias bloqueadas)."""
    w = h = 36
    for scale in (1, 2):
        ss = 4
        S = scale * ss
        W = H = w * S
        def save(im, name):
            out = im.resize((w * scale, h * scale), Image.LANCZOS)
            suffix = "@2x" if scale == 2 else ""
            out.save(TEX / f"{name}{suffix}.png", format="PNG")

        def new():
            im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
            return im, ImageDraw.Draw(im)

        def P(pts):
            return [(x * S, y * S) for x, y in pts]

        # Martelo (craft)
        im, d = new()
        d.polygon(P([(8, 26), (12, 30), (26, 16), (22, 12)]), fill=col(GOLD, 235))
        d.polygon(P([(7, 9), (13, 5), (27, 13), (23, 19), (19, 17), (15, 21), (11, 17), (15, 13)]), fill=col(GOLD_LIGHT, 245))
        d.line(P([(8, 26), (12, 30), (26, 16), (22, 12), (8, 26)]), fill=col(GOLD_DARK, 230), width=max(1, int(1.0 * S)))
        save(im, "TabCraft")

        # Mochila
        im, d = new()
        d.rounded_rectangle([x * S for x in (7, 11, 29, 31)], radius=4 * S, fill=col(SLOT_TOP, 240), outline=col(GOLD, 235), width=max(1, int(1.6 * S)))
        d.arc([x * S for x in (11, 5, 25, 19)], 180, 360, fill=col(GOLD, 235), width=max(1, int(1.6 * S)))
        d.rectangle([x * S for x in (13, 19, 23, 23)], fill=col(GOLD_LIGHT, 235))
        save(im, "TabBackpack")

        # Bolsa de runas (livro)
        im, d = new()
        d.polygon(P([(7, 8), (18, 11), (29, 8), (29, 28), (18, 31), (7, 28)]), fill=col(SLOT_TOP, 240), outline=col(GOLD, 235))
        d.line(P([(18, 11), (18, 31)]), fill=col(GOLD, 220), width=max(1, int(1.2 * S)))
        d.line(P([(10, 15), (15, 16)]), fill=col(GOLD_LIGHT, 220), width=max(1, int(1.0 * S)))
        d.line(P([(21, 16), (26, 15)]), fill=col(GOLD_LIGHT, 220), width=max(1, int(1.0 * S)))
        save(im, "TabRuneBag")

        # Cadeado (memórias bloqueadas)
        im, d = new()
        d.arc([x * S for x in (11, 5, 25, 23)], 180, 360, fill=col((138, 142, 152), 235), width=max(1, int(2.2 * S)))
        d.rounded_rectangle([x * S for x in (8, 15, 28, 31)], radius=3 * S, fill=col((96, 100, 110), 240), outline=col((160, 164, 174), 235), width=max(1, int(1.2 * S)))
        d.ellipse([x * S for x in (16, 20, 20, 24)], fill=col(CHARCOAL_DARK, 240))
        save(im, "TabMemories")


def make_stat_bars():
    """Barras de progresso (fundo + fills de HP/MP/Stamina) no estilo das barras do HUD."""
    w, h = 330, 16
    for scale in (1, 2):
        ss = 4
        S = scale * ss
        W, H = w * S, h * S
        im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)

        def P(pts):
            return [(x * S, y * S) for x, y in pts]

        outer = chamfer(1, 1, w - 2, h - 2, 4)
        g = grad_img(W, H, [(0.0, col(PANEL_TOP, 215)), (1.0, col(PANEL_BOTTOM, 225))], horizontal=False)
        m = Image.new("L", (W, H), 0)
        ImageDraw.Draw(m).polygon(P(outer), fill=255)
        im.paste(g, (0, 0), m)
        d.line(P(outer) + [P(outer)[0]], fill=col(BORDER_STRONG, 235), width=max(1, int(1.2 * S)), joint="curve")
        d.line(P([(6, 1.8), (w - 6, 1.8)]), fill=col((255, 255, 255), 24), width=max(1, int(0.8 * S)))
        out = im.resize((w * scale, h * scale), Image.LANCZOS)
        suffix = "@2x" if scale == 2 else ""
        out.save(TEX / f"StatBarBackground{suffix}.png", format="PNG")

    bw, bh = 320, 10
    for name, (c1, c2, c3) in (
            ("StatHealthFill", (HP1, HP2, HP3)),
            ("StatManaFill", (MP1, MP2, MP3)),
            ("StatStaminaFill", (ST1, ST2, ST3)),
    ):
        for scale in (1, 2):
            ss = 4
            S = scale * ss
            W, H = bw * S, bh * S
            im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
            d = ImageDraw.Draw(im)

            def P(pts):
                return [(x * S, y * S) for x, y in pts]

            outer = chamfer(0.8, 0.8, bw - 1.6, bh - 1.6, 3)
            g = grad_img(W, H, [(0.0, col(c1, 255)), (0.5, col(c2, 255)), (1.0, col(c3, 255))], horizontal=True)
            m = Image.new("L", (W, H), 0)
            ImageDraw.Draw(m).polygon(P(outer), fill=255)
            im.paste(g, (0, 0), m)
            d.line(P([(6, 1.4), (bw - 6, 1.4)]), fill=col((255, 255, 255), 110), width=max(1, int(0.8 * S)))
            out = im.resize((bw * scale, bh * scale), Image.LANCZOS)
            suffix = "@2x" if scale == 2 else ""
            out.save(TEX / f"{name}{suffix}.png", format="PNG")


# ---------------------------------------------------------------------------
# Markup
# ---------------------------------------------------------------------------

def grid_block(grid_id: str, left: int, top: int, width: int, height: int,
               slots_per_row: int, section_id: int, style: str = "@InvGridStyle") -> str:
    return f'''      ItemGrid #{grid_id} {{
        Anchor: (Left: {left}, Top: {top}, Width: {width}, Height: {height});
        SlotsPerRow: {slots_per_row};
        Padding: 0;
        RenderItemQualityBackground: false;
        InfoDisplay: None;
        AreItemsDraggable: true;
        InventorySectionId: {section_id};
        Style: {style};
      }}
'''


def hotbar_grid(letter: str, left: int, top: int, grid_id: str, section_id: int,
                active_id: str | None = None) -> str:
    active = ''
    if active_id:
        active = f'''  Group #{active_id} {{
    Visible: false;
    HitTestVisible: false;
    Anchor: (Left: -19, Top: -19, Width: 112, Height: 112);
    Background: "../HudConcept/ActiveSlot.png";
  }}
'''
    return f'''  Group {{
    Anchor: (Left: {left}, Top: {top}, Width: 74, Height: 74);
    ItemGrid #{grid_id} {{
      Anchor: (Full: 0);
      SlotsPerRow: 1;
      Padding: 0;
      RenderItemQualityBackground: false;
      InfoDisplay: None;
      AreItemsDraggable: true;
      InventorySectionId: {section_id};
      Style: @InvDiamondGridStyle;
    }}
{active}  Label {{
    HitTestVisible: false;
    Anchor: (Left: 0, Right: 0, Top: 49, Height: 16);
    Text: "{letter}";
    Style: (FontSize: 12, RenderBold: true, TextColor: #C9C6BF, HorizontalAlignment: Center, VerticalAlignment: Center);
  }}
  }}
'''


def stat_row(label: str, label_id: str, bar_id: str, fill: str, top: int, color: str) -> str:
    return f'''      Label #{label_id} {{
        Anchor: (Left: 16, Top: {top}, Width: 64, Height: 16);
        Style: (FontSize: 11, RenderBold: true, RenderUppercase: true, TextColor: {color}, VerticalAlignment: Center);
        Text: "";
      }}
      Group {{
        Anchor: (Left: 84, Top: {top}, Width: 270, Height: 16);
        Background: "Inventory/StatBarBackground.png";
        ProgressBar #{bar_id} {{
          Anchor: (Left: 5, Top: 3, Width: 260, Height: 10);
          BarTexturePath: "Inventory/{fill}.png";
          Value: 1;
        }}
      }}
'''


def build_ui() -> str:
    out = []
    out.append('''// Página de inventário concept do RuneCore.
// Grades usam ItemGrid com InventorySectionId + AreItemsDraggable (drag & drop nativo).
// Tema carvão + dourado, layout centralizado na tela.
@InvGridStyle = ItemGridStyle(
  SlotSize: 74,
  SlotIconSize: 56,
  SlotSpacing: 4,
  SlotBackground: "Inventory/InvSlot.png"
);

@InvDiamondGridStyle = ItemGridStyle(
  SlotSize: 74,
  SlotIconSize: 46,
  SlotSpacing: 0,
  SlotBackground: "Inventory/InvDiamondSlot.png"
);

@RecipeGridStyle = ItemGridStyle(
  SlotSize: 56,
  SlotIconSize: 40,
  SlotSpacing: 4,
  SlotBackground: "Inventory/InvSlot.png"
);

@BagGridStyle = ItemGridStyle(
  SlotSize: 64,
  SlotIconSize: 48,
  SlotSpacing: 4,
  SlotBackground: "Inventory/InvSlot.png"
);

@RecipeSelectedBackground = PatchStyle(TexturePath: "Inventory/InvSlotActive.png");

@TabButtonStyle = ButtonStyle(
  Default: (Background: #1D1E23(0.82)),
  Hovered: (Background: #2C2D33(0.92)),
  Pressed: (Background: #15161A(0.90))
);

@TabButtonActiveStyle = ButtonStyle(
  Default: (Background: #3A3220(0.92)),
  Hovered: (Background: #4A3E26(0.95)),
  Pressed: (Background: #2C2618(0.95))
);

@InvButtonStyle = ButtonStyle(
  Default: (Background: #1D1E23(0.78)),
  Hovered: (Background: #2C2D33(0.90)),
  Pressed: (Background: #15161A(0.86)),
  Disabled: (Background: #15161A(0.40))
);

@ButtonLabelStyle = LabelStyle(
  FontSize: 13,
  RenderBold: true,
  RenderUppercase: true,
  TextColor: #E8E4DC,
  HorizontalAlignment: Center,
  VerticalAlignment: Center
);

@ButtonLabelDisabledStyle = LabelStyle(
  FontSize: 13,
  RenderBold: true,
  RenderUppercase: true,
  TextColor: #6E6C68,
  HorizontalAlignment: Center,
  VerticalAlignment: Center
);

@IngredientOkStyle = LabelStyle(
  FontSize: 12,
  RenderBold: true,
  TextColor: #9FD68A,
  VerticalAlignment: Center
);

@IngredientMissingStyle = LabelStyle(
  FontSize: 12,
  RenderBold: true,
  TextColor: #E06C6C,
  VerticalAlignment: Center
);

@RecipeSelectedOverlay = PatchStyle(TexturePath: "Inventory/InvRecipeSelected.png");

@PanelTitle = LabelStyle(
  FontName: "Secondary",
  FontSize: 18,
  RenderBold: true,
  RenderUppercase: true,
  LetterSpacing: 1.5,
  TextColor: #E8E4DC,
  HorizontalAlignment: Center,
  VerticalAlignment: Center
);

@SmallLabel = LabelStyle(
  FontSize: 11,
  RenderBold: true,
  TextColor: #A9A69E,
  HorizontalAlignment: Center,
  VerticalAlignment: Center
);

Group {
  Anchor: (Full: 0);
  Background: #08090B(0.06);
  LayoutMode: CenterMiddle;

  Group #InventoryRoot {
    Anchor: (Width: 1620, Height: 860);

    // ============================================================
    // Painel esquerdo: personagem, armadura, utility e barras
    // ============================================================
    Group #CharacterPanel {
      Anchor: (Left: 0, Top: 0, Width: 410, Height: 860);
      Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

      Label #CharacterTitle {
        Anchor: (Left: 16, Right: 16, Top: 14, Height: 32);
        Style: @PanelTitle;
        Text: "";
      }

      CharacterPreviewComponent #CharacterPreview {
        Anchor: (Left: 20, Top: 48, Width: 310, Height: 254);
      }

      Button #TabCraft {
        Anchor: (Left: 344, Top: 64, Width: 56, Height: 60);
        Padding: 0;
        Style: @TabButtonActiveStyle;
        Group #TabCraftNormal { HitTestVisible: false; Anchor: (Left: 8, Top: 10, Width: 40, Height: 40); Background: "../HudConcept/NavCrafting.png"; }
        Group #TabCraftActive { Visible: false; HitTestVisible: false; Anchor: (Left: 8, Top: 10, Width: 40, Height: 40); Background: "../HudConcept/NavCraftingActive.png"; }
      }
      Button #TabBackpack {
        Anchor: (Left: 344, Top: 130, Width: 56, Height: 60);
        Padding: 0;
        Style: @TabButtonStyle;
        Group #TabBackpackLocked { HitTestVisible: false; Anchor: (Left: 8, Top: 10, Width: 40, Height: 40); Background: "../HudConcept/NavLockedAlert.png"; }
        Group #TabBackpackUnlocked { Visible: false; HitTestVisible: false; Anchor: (Left: 8, Top: 10, Width: 40, Height: 40); Background: "../HudConcept/NavUnlocked.png"; }
      }
      Button #TabRuneBag {
        Anchor: (Left: 344, Top: 196, Width: 56, Height: 60);
        Padding: 0;
        Style: @TabButtonStyle;
        Group { HitTestVisible: false; Anchor: (Left: 8, Top: 10, Width: 40, Height: 40); Background: "Inventory/TabRuneBag.png"; }
      }
      Button #TabMemories {
        Anchor: (Left: 344, Top: 262, Width: 56, Height: 60);
        Padding: 0;
        Style: @TabButtonStyle;
        Group { HitTestVisible: false; Anchor: (Left: 8, Top: 10, Width: 40, Height: 40); Background: "../HudConcept/NavLocked.png"; }
      }

      Label #ArmorLabel { Anchor: (Left: 16, Right: 16, Top: 310, Height: 18); Style: @SmallLabel; Text: ""; }
''')
    out.append(grid_block("ArmorGrid", 40, 332, 308, 74, 4, -3))
    for i, icon in enumerate(("EquipmentHelmet", "EquipmentChestplate", "EquipmentGloves", "EquipmentLeggings")):
        out.append(f'''      Group #ArmorEmpty{i} {{
        HitTestVisible: false;
        Anchor: (Left: {40 + i * 78 + 5}, Top: 337, Width: 64, Height: 64);
        Background: "../HudConcept/{icon}.png";
      }}
''')
    out.append('''      Label #UtilityLabel { Anchor: (Left: 16, Right: 16, Top: 414, Height: 18); Style: @SmallLabel; Text: ""; }
''')
    out.append(grid_block("UtilityGrid", 40, 436, 308, 74, 4, -5))
    out.append('''      Group #StatsBox {
        HitTestVisible: false;
        Anchor: (Left: 20, Right: 20, Top: 524, Height: 316);
        Background: #0C0D10(0.34);
''')
    out.append(stat_row("HP", "StatHealthLabel", "StatHealthBar", "StatHealthFill", 14, "#FF8C80"))
    out.append(stat_row("MP", "StatManaLabel", "StatManaBar", "StatManaFill", 48, "#84E4FF"))
    out.append(stat_row("STAMINA", "StatStaminaLabel", "StatStaminaBar", "StatStaminaFill", 82, "#FFE08A"))
    out.append('''        Group {
          Anchor: (Left: 16, Right: 16, Top: 108, Height: 1);
          Background: #3A3B42(0.8);
        }
''')
    for caption, caption_id, stat_id, left, top in (
            ("ARMOR", "CaptionArmor", "StatArmor", 16, 122),
            ("MAGIC RESIST", "CaptionMagicResist", "StatMagicResist", 190, 122),
            ("DAMAGE REDUCTION", "CaptionDamageReduction", "StatDamageReduction", 16, 168),
            ("SHIELD", "CaptionShield", "StatShield", 190, 168),
            ("PHYS DAMAGE", "CaptionPhysicalDamage", "StatPhysicalDamage", 16, 214),
            ("MAGIC DAMAGE", "CaptionMagicDamage", "StatMagicDamage", 190, 214),
    ):
        out.append(f'''        Label #{caption_id} {{
          Anchor: (Left: {left}, Top: {top}, Width: 160, Height: 14);
          Style: (FontSize: 10, RenderBold: true, RenderUppercase: true, TextColor: #8A8883, VerticalAlignment: Center);
          Text: "";
        }}
        Label #{stat_id} {{
          Anchor: (Left: {left}, Top: {top + 14}, Width: 160, Height: 22);
          Style: (FontSize: 15, RenderBold: true, TextColor: #E8E4DC, VerticalAlignment: Center);
          Text: "0";
        }}
''')
    out.append('''        Label #CursorInfo {
          Anchor: (Left: 16, Right: 16, Top: 262, Height: 44);
          Style: (FontSize: 12, TextColor: #C9C6BF, VerticalAlignment: Center, Wrap: true);
          Text: "";
        }
      }
    }

    // ============================================================
    // Painéis superiores (abas): Craft / Mochila / Bolsa de Runas / Memórias
    // ============================================================
    Group #CraftingPanel {
      Anchor: (Left: 430, Top: 0, Width: 730, Height: 300);
      Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

      Label #CraftingTitle {
        Anchor: (Left: 16, Right: 16, Top: 10, Height: 28);
        Style: @PanelTitle;
        Text: "";
      }

      ItemGrid #RecipeGrid {
        Anchor: (Left: 16, Top: 46, Width: 300, Height: 180);
        SlotsPerRow: 5;
        Padding: 0;
        RenderItemQualityBackground: false;
        InfoDisplay: None;
        AreItemsDraggable: false;
        Style: @RecipeGridStyle;
      }

      ItemIcon #RecipeOutputIcon {
        Visible: false;
        HitTestVisible: false;
        ShowItemTooltip: false;
        Anchor: (Left: 340, Top: 54, Width: 96, Height: 96);
      }

      Label #RecipeName {
        Anchor: (Left: 450, Right: 16, Top: 52, Height: 28);
        Style: (FontName: "Secondary", FontSize: 16, RenderBold: true, TextColor: #E8E4DC, VerticalAlignment: Center, ShrinkTextToFit: true);
        Text: "";
      }

      Label #RecipeDesc {
        Anchor: (Left: 450, Right: 16, Top: 82, Height: 70);
        Style: (FontSize: 12, TextColor: #C9C6BF, Wrap: true);
        Text: "";
      }

      Group #RecipeIngredients {
        Anchor: (Left: 340, Right: 16, Top: 160, Height: 74);
        Label #Ingredient0 {
          Anchor: (Left: 0, Right: 0, Top: 0, Height: 16);
          Style: @IngredientOkStyle;
          Text: "";
        }
        Label #Ingredient1 {
          Anchor: (Left: 0, Right: 0, Top: 18, Height: 16);
          Style: @IngredientOkStyle;
          Text: "";
        }
        Label #Ingredient2 {
          Anchor: (Left: 0, Right: 0, Top: 36, Height: 16);
          Style: @IngredientOkStyle;
          Text: "";
        }
        Label #Ingredient3 {
          Anchor: (Left: 0, Right: 0, Top: 54, Height: 16);
          Style: @IngredientOkStyle;
          Text: "";
        }
      }

      Button #CraftButton {
        Anchor: (Left: 450, Top: 246, Width: 120, Height: 34);
        Style: @InvButtonStyle;
        Label #CraftLabel {
          HitTestVisible: false;
          Anchor: (Full: 0);
          Style: @ButtonLabelStyle;
          Text: "";
        }
      }
      Button #Craft10Button {
        Anchor: (Left: 578, Top: 246, Width: 64, Height: 34);
        Style: @InvButtonStyle;
        Label #Craft10Label {
          HitTestVisible: false;
          Anchor: (Full: 0);
          Style: @ButtonLabelStyle;
          Text: "";
        }
      }
      Button #CraftAllButton {
        Anchor: (Left: 650, Top: 246, Width: 64, Height: 34);
        Style: @InvButtonStyle;
        Label #CraftAllLabel {
          HitTestVisible: false;
          Anchor: (Full: 0);
          Style: @ButtonLabelStyle;
          Text: "";
        }
      }
    }

    Group #BackpackPanel {
      Visible: false;
      Anchor: (Left: 430, Top: 0, Width: 730, Height: 300);
      Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

      Label #BackpackTitle {
        Anchor: (Left: 16, Right: 16, Top: 10, Height: 28);
        Style: @PanelTitle;
        Text: "";
      }

      ItemGrid #BackpackGrid {
        Anchor: (Left: 16, Top: 46, Width: 630, Height: 228);
        SlotsPerRow: 9;
        Padding: 0;
        RenderItemQualityBackground: false;
        InfoDisplay: None;
        AreItemsDraggable: true;
        InventorySectionId: -9;
        ShowScrollbar: true;
        Style: @BagGridStyle;
      }

      Label #BackpackLocked {
        Anchor: (Left: 30, Right: 30, Top: 120, Height: 60);
        Style: (FontSize: 14, TextColor: #8A8883, HorizontalAlignment: Center, VerticalAlignment: Center, Wrap: true);
        Text: "";
      }
    }

    Group #RuneBagPanel {
      Visible: false;
      Anchor: (Left: 430, Top: 0, Width: 730, Height: 300);
      Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

      Label #RuneBagTitle {
        Anchor: (Left: 16, Right: 16, Top: 10, Height: 28);
        Style: @PanelTitle;
        Text: "";
      }

      ItemGrid #RuneBagGrid {
        Anchor: (Left: 16, Top: 46, Width: 630, Height: 228);
        SlotsPerRow: 9;
        Padding: 0;
        RenderItemQualityBackground: false;
        InfoDisplay: None;
        AreItemsDraggable: true;
        InventorySectionId: -12;
        ShowScrollbar: true;
        Style: @BagGridStyle;
      }
    }

    Group #MemoriesPanel {
      Visible: false;
      Anchor: (Left: 430, Top: 0, Width: 730, Height: 300);
      Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

      Label #MemoriesTitle {
        Anchor: (Left: 16, Right: 16, Top: 10, Height: 28);
        Style: @PanelTitle;
        Text: "";
      }

      Label #MemoriesLocked {
        Anchor: (Left: 30, Right: 30, Top: 120, Height: 60);
        Style: (FontSize: 14, TextColor: #8A8883, HorizontalAlignment: Center, VerticalAlignment: Center, Wrap: true);
        Text: "";
      }
    }

    // ============================================================
    // Painel central: grade de armazenamento 9x4
    // ============================================================
    Group #StoragePanel {
      Anchor: (Left: 430, Top: 316, Width: 730, Height: 380);
      Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

      Label #StorageTitle {
        Anchor: (Left: 16, Right: 16, Top: 12, Height: 32);
        Style: @PanelTitle;
        Text: "";
      }
''')
    out.append(grid_block("StorageGrid", 16, 50, 698, 308, 9, -2))
    out.append('''    }

    // ============================================================
    // Hotbar flutuante (clonada do HUD): cada losango é um ItemGrid 1x1
    // ============================================================
    Group #HotbarHoneycomb {
      Anchor: (Left: 563, Top: 712, Width: 464, Height: 132);
''')
    # top row: slots 1,3,5,7,9
    for i, left in enumerate((39, 117, 195, 273, 351)):
        slot = i * 2
        out.append(hotbar_grid(str(slot + 1), left, 0, f"HotbarGrid{slot + 1}", -1, f"ActiveHotbar{slot + 1}"))
    out.append(hotbar_grid("Z", 0, 58, "UtilityGridActive", -5))
    for i, left in enumerate((78, 156, 234, 312)):
        slot = i * 2 + 1
        out.append(hotbar_grid(str(slot + 1), left, 58, f"HotbarGrid{slot + 1}", -1, f"ActiveHotbar{slot + 1}"))
    out.append(hotbar_grid("X", 390, 58, "ToolGridActive", -8))
    out.append('''    }

    // ============================================================
    // Painel direito: item selecionado (alinhado ao topo dos demais)
    // ============================================================
    Group #ItemInfoPanel {
      Anchor: (Left: 1180, Top: 0, Width: 440, Height: 860);
      Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

      Label #ItemInfoTitle {
        Anchor: (Left: 16, Right: 16, Top: 14, Height: 32);
        Style: @PanelTitle;
        Text: "";
      }

      Group #InfoPreviewBox {
        Anchor: (Left: 125, Top: 64, Width: 190, Height: 190);
        Background: (TexturePath: "Inventory/InvPanelPatch.png", Border: 16);

        ItemIcon #InfoPreviewSlot {
          Visible: false;
          HitTestVisible: false;
          ShowItemTooltip: false;
          Anchor: (Left: 35, Top: 35, Width: 120, Height: 120);
        }

        Label #InfoEmpty {
          HitTestVisible: false;
          Anchor: (Left: 20, Right: 20, Top: 66, Height: 56);
          Style: (FontSize: 13, TextColor: #8A8883, HorizontalAlignment: Center, VerticalAlignment: Center, Wrap: true);
          Text: "";
        }
      }

      Label #InfoName {
        Anchor: (Left: 24, Right: 24, Top: 274, Height: 30);
        Style: (FontName: "Secondary", FontSize: 17, RenderBold: true, TextColor: #E8E4DC, HorizontalAlignment: Center, VerticalAlignment: Center, ShrinkTextToFit: true);
        Text: "";
      }

      Label #InfoDesc {
        Anchor: (Left: 24, Right: 24, Top: 312, Height: 170);
        Style: (FontSize: 13, TextColor: #C9C6BF, HorizontalAlignment: Center, Wrap: true);
        Text: "";
      }

      Label #InfoMeta {
        Anchor: (Left: 24, Right: 24, Top: 492, Height: 90);
        Style: (FontSize: 12, RenderBold: true, TextColor: #E6B450, HorizontalAlignment: Center, Wrap: true);
        Text: "";
      }

      Button #CloseButton {
        Anchor: (Left: 110, Bottom: 18, Width: 220, Height: 36);
        Style: @InvButtonStyle;
        Label #CloseLabel {
          HitTestVisible: false;
          Anchor: (Full: 0);
          Style: (FontSize: 14, RenderBold: true, RenderUppercase: true, TextColor: #E8E4DC, HorizontalAlignment: Center, VerticalAlignment: Center);
          Text: "";
        }
      }
    }
  }
}
''')
    return "".join(out)


def main():
    TEX.mkdir(parents=True, exist_ok=True)
    make_panel()
    make_slot("InvSlot", BORDER_STRONG, False, SLOT_TOP, SLOT_BOTTOM, fill_alpha=248)
    make_slot("InvSlotHovered", GOLD, True, (44, 42, 36), SLOT_BOTTOM, fill_alpha=250)
    make_slot("InvSlotActive", GOLD_LIGHT, True, (60, 54, 40), PANEL_TOP, fill_alpha=254)
    make_diamond_slot("InvDiamondSlot", BORDER_STRONG, False, SLOT_TOP, SLOT_BOTTOM, fill_alpha=242)
    make_diamond_slot("InvDiamondSlotHovered", GOLD, True, (44, 42, 36), SLOT_BOTTOM, fill_alpha=250)
    make_diamond_slot("InvDiamondSlotActive", GOLD_LIGHT, True, (60, 54, 40), PANEL_TOP, fill_alpha=254)
    make_character_silhouette()
    make_tab_icons()
    make_recipe_selected_overlay()
    make_stat_bars()
    (DEST / "InventoryConcept.ui").write_text(build_ui(), encoding="utf-8")
    print("OK: InventoryConcept.ui + texturas em", TEX)


if __name__ == "__main__":
    main()
