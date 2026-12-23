# HUD conceitual do RuneCore

> **Crédito de arte:** a HUD/inventário do RuneCore foi baseada no concept art de **DJ Ostrander**
> (https://www.artstation.com/artwork/obK2dO). Não é uma cópia 100% idêntica — seguimos os conceitos
> e dicas deixados nas referências. Todos os assets são feitos do zero (sem recorte, traço ou reuso
> de pixels da referência).


O RuneCore passou a desenhar a HUD conceitual (bússola, barras de HP/MP, botão circular de skill,
hotbar em favo de 11 slots, navegação lateral e fade idle) por meio de `CustomUIHud`.
A arte é própria, gerada por `scripts/generate_hud_concept_ui_assets.py` em
`Common/UI/Custom/HudConcept/`.

## O que a HUD mostra

- **Bússola (topo-centro)**: faixa `CompassBar` com 19 Labels (`#CompassLabel0..18`, passo de 10°)
  atualizados pela rotação do jogador (`TransformComponent.getRotation().yaw()`), mostrando
  N/NE/E/SE/S/SO/O/NO com movimento mais suave. Também exibe **marcadores do mapa** vindos do
  `WorldMapTracker` do jogador (spawn, home/respawn, morte, outros jogadores e pins) na camada
  `#CompassMarkerLayer` (`#CompassMarker0..11`), usando os **ícones nativos** do jogo
  (copiados de `Common/UI/WorldMap/MapMarkers/*.png` para `HudConcept/MapMarkers/` — Spawn, Home, Death, Player, UserA–F, Portal, etc.)
  posicionados pelo rumo relativo dentro da janela de ±90°.
- **Barras HP/MP**: `#HealthBar` e `#ManaBar` lidas de `EntityStatMap`
  (`DefaultEntityStatTypes.getHealth/getMana`), com suavização por tick.
- **Skill circular**: `#SkillCharge` usa `DefaultEntityStatTypes.getSignatureEnergy()` como carga
  (arco dourado `CircularProgressBar` sobre `SkillGaugeMask.png`).
- **Hotbar em favo (11 slots)**: 5 losangos em cima (`1,3,5,7,9`) e 6 embaixo (`Z,2,4,6,8,X`).
  - Slots 1–9: `InventoryComponent.Hotbar` (ícone, quantidade, durabilidade e qualidade via
    `ItemGridSlot`/`ItemGrid.Slots`).
  - `Z`: `InventoryComponent.Utility`; `X`: `InventoryComponent.Tool`.
  - Slot ativo: overlay `#Active1..9` conforme `Hotbar.getActiveSlot()`.
- **Navegação lateral**: 5 tiles estáticos (`Quests`, `Book`, `Map`, `Inventory`, `Social`) com as
  teclas L/J/M/E/P (as teclas nativas continuam funcionando; os botões nativos `InputBindings` são
  ocultados).
- **Fade idle**: após 15 s sem atividade de hotbar (`IDLE_AFTER_MS` em `RuneCoreHudManager`),
  `#HotbarDim` fica visível — overlay escuro suave (alpha 0,35) recortado nos 11 losangos
  (`HotbarDimOverlay.png`); as barras HP/MP continuam sempre acesas. Atividade = troca de slot
  ativo, mudança de item/quantidade/durabilidade ou ações de input relacionadas a
  hotbar/uso/ataque/interação. (O elemento `Group` do Hytale não expõe `Opacity` de forma
  confiável; por isso o fade é feito por overlay.)

## Componentes vanilla ocultados

`RuneCoreHudManager.onPlayerReady` chama `HudManager.hideHudComponents` para:
`Health`, `Mana`, `Compass`, `Abilities`, `Hotbar`, `InputBindings`, `Stamina` e `StatusIcons`.
`ObjectivePanel` continua nativo por enquanto (os dados de objetivos ainda são dirigidos pelo cliente).

## Limitações conhecidas (Custom HUD é display-only)

- A hotbar e a navegação lateral são visuais: não recebem clique, hover nem drag-and-drop.
  As teclas nativas (1–9, scroll, atalhos de menu) continuam funcionando normalmente.
- O 11º slot não existe nativamente; `Z` e `X` mapeiam os slots `Utility` e `Tool` do
  `InventoryComponent`.
- Como `HudComponent.Hotbar` é ocultado, vale conferir no jogo se a linha da hotbar dentro do
  inventário continua aparecendo; se não aparecer, a visibilidade do componente pode ser alternada
  ao abrir/fechar o inventário.
- A HUD nativa do cliente não é modificável; o RuneCore apenas oculta componentes e desenha por cima.

## HUD anterior (overlay de texturas)

A variante de overlay em `hytale-ui-overlay/variants/hud-concept/` foi desinstalada do jogo e a
pasta `Game/Interface/InGame/Hud` do cliente foi restaurada para os arquivos originais.


## Sistema de feitiços pela espada (grimários absorvidos)

- **Absorver**: com um grimório na mão, clique com o **botão direito** (ou use `/grimoire absorb` / o botão **Absorver grimório** no seletor):
  consome 1 grimório e desbloqueia permanentemente todos os feitiços dele (`PlayerDataComponent.UnlockedGrimoires`).
- **Vários grimórios**: podem ser absorvidos vários; a lista de feitiços disponíveis é a união ordenada
  e sem duplicatas (`GrimoireUnlocks.unlockedSpells`). A seleção é salva por id (`SelectedSpellId`).
- **Conjurar**: tecla **R** (`RuneCore_CastSpell`) ou clique direito com item que não seja grimório nativo.
  Os casts entram numa fila (`SpellCastQueue`) e executam no próximo tick com `CommandBuffer`, então
  feitiços de projétil funcionam igual aos casts com grimório na mão.
- **Alternar feitiços**: `[` (`RuneCore_PrevSpell`) e `]` (`RuneCore_NextSpell`); **G**
  (`RuneCore_OpenGrimoire`) abre o seletor. As teclas aparecem em Controles e podem ser reatribuídas.
- **HUD**: o círculo mostra o ícone do feitiço selecionado (`#Spell_<id>`) e o arco `#SkillCharge`
  vira o progresso de recarga; sem feitiço selecionado volta a espada + energia de assinatura.
  Os ícones em `HudConcept/Spells/` usam o conjunto limpo de glifos circulares (`RuneCore_Runes_Clean`), o mesmo aplicado aos ícones das runas.
