# RuneCore

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="RuneCore" height="200">
</p>

_Leia em [inglês](https://github.com/cookieukw/RuneCore/blob/main/README.md) · [Manual do jogador](https://github.com/cookieukw/RuneCore/blob/main/RuneCore_Manual-PTBR.md)_

Derrote criaturas para coletar essências elementais e transforme o que encontrar em poções, grimórios e runas. O RuneCore adiciona nove grimórios com 25 feitiços, 46 runas equipáveis, um Cajado Arcano que você pode aprimorar e um Altar Rúnico para rituais.

**O RuneCore 2.0.0 está em desenvolvimento.**

## Por onde começar

1. [Instalação e requisitos](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#instalação-e-requisitos)
2. [Guia do jogador: do primeiro feitiço ao altar](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#guia-do-jogador-do-primeiro-feitiço-ao-altar)
3. [Os 25 feitiços](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#os-25-feitiços)
4. [46 runas: modele seu feitiço](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#46-runas-modele-seu-feitiço)
5. [RuneAlchemy e Encantamento](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#runealchemy-e-encantamento)
6. [Magia no mundo: artefatos, runas de mundo e o Altar Rúnico](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#magia-no-mundo-artefatos-runas-de-mundo-e-o-altar-rúnico)
7. [Essências, loot e receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções)
8. [Combate, atributos e efeitos de status](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#combate-atributos-e-efeitos-de-status)
9. [Por dentro: API, ferramentas e build](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#por-dentro-api-ferramentas-e-build)
10. [Identidade visual e galeria](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#identidade-visual-e-galeria)

## Instalação e requisitos

Requer **Hytale 0.9.0 pré-release (a partir da 0.9.0-pre.2)**.

1. Coloque o JAR do RuneCore na pasta `Mods` do Hytale.
2. Inicie o Hytale e entre em um mundo.
3. Colete essências e fabrique seu primeiro grimório ou sua primeira runa na Bancada de Trabalho.

---

## Guia do jogador: do primeiro feitiço ao altar

### 1. Colete essências elementais

Cace as criaturas que soltam o elemento de que você precisa. A chance-base de obter uma essência é de **25%**; consulte a [tabela de essências](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-elementais) para saber onde conseguir cada uma e como fabricar Tempo e Ácido.

### 2. Prepare suas primeiras poções

Na **Mesa de Alquimia**, combine um Frasco de Vidro, essência elemental e um ingrediente secundário. Experimente [Velocidade ou Regeneração](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#poções-na-mesa-de-alquimia) antes da próxima caçada.

### 3. Escolha um grimório temático

Fabrique um [grimório temático](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#nove-grimórios-temáticos) na Bancada de Trabalho. Fogo oferece dano direto e uma armadilha; Gelo pode congelar inimigos; Vida permite curar e remover efeitos negativos.

### 4. Monte uma linha de runas

Na **Bancada de Habilidades**, encaixe uma runa de núcleo e até duas de suporte por linha. Segure uma arma e conjure com `Ability2` ou `Ability3`. Experimente Ember ou Frost com Empower para causar +35% de dano em uma habilidade com a palavra-chave `Damage`. Veja as [receitas e os efeitos das runas](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#referência-completa-das-runas-46).

### 5. Escolha e conjure um feitiço

Segure o grimório e use [`/grimoire list`](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#spell-selector) para escolher um feitiço. Clique com o botão direito para conjurar e use `/switchspell` para alternar. Leve a essência exigida e reserve mana para a conjuração.

### 6. Aprimore um Cajado Arcano

Fabrique um [Cajado Arcano](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#equipamentos-encantáveis) e leve-o à Bancada de Encantamento. Use augments para trocar afixos, melhorar seus graus ou aprimorar o cajado até o Tier III.

### 7. Desperte o Altar Rúnico

Coloque um **Altar Rúnico** e interaja com ele segurando uma [Runa de Mundo](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#runas-de-mundo-e-rituais-do-altar) para realizar um ritual. Se estiver segurando um Artefato, o altar encerra a recarga dele.

---

## Mesas, bancadas e o Altar Rúnico

| Estação | Tipo / acesso | O que faz / receitas |
| :--- | :--- | :--- |
| **Mesa de Alquimia** (`Alchemy Bench`) | Nativa do Hytale | Cria as poções de [Essências, loot e receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções) (frasco + essência + material secundário; 4s base). |
| **Bancada de Trabalho** (`Workbench` / `Workbench_Crafting`) | Nativa do Hytale | 9 grimórios temáticos (3s), 46 runas (2s), Cajado Arcano (3s), 5 augments (2s), 4 artefatos + 4 runas de mundo (2s), Bancada de Encantamento (4s) e Altar Rúnico (4s); sem conhecimento. |
| **Bancada de Habilidades** | Estação nativa do Hytale | Encaixa runas de núcleo, suporte e passivas. |
| **Bancada de Encantamento** | Bancada de Trabalho (4s): 2 Metal + 2 Cristal + 2 Mente | Aplica augments e aprimora o Cajado Arcano. |
| **Altar Rúnico** | Bancada de Trabalho (4s): 2 Metal + 2 Cristal + 2 Terra | Consome Runas de Mundo em rituais ou encerra a recarga de um Artefato. |
---

## Os 25 feitiços

<a name="spell-selector"></a>

### Seletor de feitiços

Segure um grimório e use `/grimoire list` ou `/grimoire select` para abrir o seletor no jogo. Você começa sem nenhum feitiço selecionado. A tabela cobre todos os grimórios, mas você só pode conjurar os feitiços daquele que está segurando. Os custos indicam mana e essências elementais.

| Ícone | Feitiço | Grimório | Custo | Recarga | Efeito |
| :---: | :--- | :--- | :--- | :---: | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" alt="Fireball" height="44"> | **Fireball** `fireball` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fogo** | 20 mana + 1 Fogo | 2,0s | Lança um projétil fireball cabeça de dragão (modelo próprio, som de lançamento, explosão de chamas): dano de fogo 15 + queimadura (5s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" alt="Toxic Bolt" height="44"> | **Toxic Bolt** `toxic_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" alt="Poison Grimoire" height="28"> **Veneno** | 15 mana + 1 Veneno | 1,5s | Lança um dardo tóxico de ferrão de vespa (modelo amarelo/roxo próprio, silvo/impacto): dano 6 + `Poison_T1` real (7s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" alt="Frost Bolt" height="44"> | **Frost Bolt** `frost_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 18 mana + 1 Gelo | 1,75s | Lança um projétil cometa de neve azul (modelo 3D próprio, núcleo com floco de neve e cauda de cristais de gelo): dano de gelo 8 + congelamento (1,5s) + frio (4s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" alt="Mend" height="44"> | **Mend** `mend` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 20 mana + 1 Vida | 3,0s | Autocentrado: cura instantânea + regeneração. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" alt="Entangling Roots" height="44"> | **Entangling Roots** `entangling_roots` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 18 mana + 1 Terra | 3,0s | Prende o alvo no lugar por 5s com trava real de movimento a até **32m** e VFX de trança de raízes ancorada no chão (rangido e fibras estalando). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" alt="Toxic Spores" height="44"> | **Toxic Spores** `toxic_spores` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" alt="Poison Grimoire" height="28"> **Veneno** | 18 mana + 1 Veneno | 2,25s | Praga de esporos (DoT) por 8s com nuvem fúngica âmbar/verde pulsante e estalos nos ticks de dano. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" alt="Lightning Shock" height="44"> | **Lightning Shock** `lightning_shock` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" alt="Lightning Grimoire" height="28"> **Trovão** | 20 mana + 1 Trovão | 2,5s | Dano elétrico instantâneo + atordoamento elétrico (3s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" alt="Ice Lance" height="44"> | **Ice Lance** `ice_lance` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 18 mana + 1 Gelo | 2,25s | Lança uma lança de gelo facetada longa (modelo 3D cristalino próprio com aletas de gelo): dano de gelo 10 + congelamento (3s) + frio (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" alt="Wind Blade" height="44"> | **Wind Blade** `wind_blade` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" alt="Wind Grimoire" height="28"> **Vento** | 15 mana + 1 Vento | 1,5s | Lança uma meia-lua cortante turquesa em camadas (modelo 3D próprio com gume brilhante): dano de vento 8 + empurrão + lentidão (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" alt="Corruption Orb" height="44"> | **Corruption Orb** `corruption_orb` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" alt="Void Grimoire" height="28"> **Vazio** | 22 mana + 1 Vazio | 2,75s | Lança um orbe olho do vazio (modelo 3D próprio em obsidiana com pupila magenta luminosa): dano 6 + corrupção real (DoT de 8s) com ecos violetas periódicos. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" alt="Healing Aura" height="44"> | **Healing Aura** `healing_aura` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 25 mana + 1 Vida | 3,5s | Autocentrado: cura instantânea + aura de cura verde/dourada respirante (10s) com anéis pulsantes e sino suave. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" alt="Vulnerable Mark" height="44"> | **Vulnerable Mark** `vulnerable_mark` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Shadow.png" alt="Shadow Grimoire" height="28"> **Sombras** | 16 mana + 1 Sombra | 3,0s | Marca o alvo: mais dano físico e elemental recebido (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" alt="Healing Totem" height="44"> | **Healing Totem** `healing_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 25 mana + 1 Vida | 5,0s | Implanta um campo de totem de cura persistente do servidor por 10s: cura aliados próximos a cada pulso com santuário turquesa/dourado e sons de sino. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" alt="Slowness Totem" height="44"> | **Slowness Totem** `slowness_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 20 mana + 1 Terra | 4,5s | Implanta um campo de totem de lentidão persistente do servidor por 10s: desacelera inimigos em 5m com névoa espectral roxa baixa e bolhas abafadas. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" alt="Chain Lightning" height="44"> | **Chain Lightning** `chain_lightning` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" alt="Lightning Grimoire" height="28"> **Trovão** | 24 mana + 2 Trovão | 4,0s | Choque no alvo + salto para até 2 inimigos próximos (5m) com dano, atordoamento e arcos horizontais azul-violeta (sempre conjurador→alvo primário) com estalos distintos por salto; aliados são ignorados. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" alt="Frost Nova" height="44"> | **Frost Nova** `frost_nova` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 22 mana + 1 Gelo | 3,5s | Autocentrado: nova de 5m com dano de gelo 6 + congelamento (2s) + lentidão (5s), filtrada só para inimigos (aliados são ignorados). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" alt="Purify" height="44"> | **Purify** `purify` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 20 mana + 1 Vida | 4,0s | Autocentrado: cinzas escuras se desfazendo num anel claro, limpa efeitos negativos, cura 4 e aplica regeneração (5s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" alt="Tornado" height="44"> | **Tornado** `tornado` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" alt="Wind Grimoire" height="28"> **Vento** | 28 mana + 2 Vento | 5,0s | Tornado ancorado no mundo (5,5m) por 5s: puxão/dano inicial e depois puxão, dano e fraqueza periódicos; ignora aliados. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" alt="Blizzard" height="44"> | **Blizzard** `blizzard` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 30 mana + 2 Gelo | 5,5s | Nevasca de 6,5m por 6s: dano de gelo, lentidão e pulsos de congelamento periódicos só em inimigos. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" alt="Thorns" height="44"> | **Thorns** `thorns` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 20 mana + 1 Terra | 4,5s | Aura de espinhos autocentrada por 10s: resistência, dano/raiz periódicos em inimigos a 4m e pequena cura no conjurador. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" alt="Vine Prison" height="44"> | **Vine Prison** `vine_prison` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 24 mana + 2 Terra | 4,5s | Prende o alvo e inimigos próximos num campo de vinhas de 4,5m por 4s com dano inicial e periódico. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" alt="Fire Trap" height="44"> | **Fire Trap** `fire_trap` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fogo** | 22 mana + 1 Fogo | 4,0s | Coloca uma armadilha armada por 8s na posição do alvo; o primeiro inimigo a 2,4m dispara explosão de 4,5m com dano alto e queimadura (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" alt="Flamethrower" height="44"> | **Flamethrower** `flamethrower` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fogo** | 24 mana + 1 Fogo | 4,5s | Canal autocentrado de 3s: varre um cone de 8,5m a cada 0,2s com partículas de fogo, dano e queimadura curta em inimigos. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" alt="Summon" height="44"> | **Summon** `summon` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 30 mana + 1 Vida | 10,0s | Autocentrado: alterna 2 familiares nativos distintos por conjuração, começando por `Spirit_Root` + `Wraith` e cobrindo `Wolf_White`, `Kweebec_Razorleaf`, `Golem_Crystal_Thunder`, `Skeleton` e `Zombie` (atitude amigável definida para o conjurador). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" alt="Void Portal" height="44"> | **Void Portal** `void_portal` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" alt="Void Grimoire" height="28"> **Vazio** | 26 mana + 1 Vazio | 6,0s | Autocentrado: abre VFX de portal e teleporta o conjurador ~9m na direção da mira com queda lenta (3s). |

### Nove grimórios temáticos

Cada grimório leva 3 segundos para ser fabricado na Bancada de Trabalho. Escolha o feitiço na tabela acima e confira abaixo a receita do grimório correspondente.

| Grimório temático | ID do item | Feitiços (na ordem) | Receita (`Workbench`) |
| :--- | :--- | :--- | :--- |
| **Grimório de Fogo** | `RuneCore_Grimoire_Fire` | `fireball`, `fire_trap`, `flamethrower` | 2 Fogo + 1 Mente + 1 Caos |
| **Grimório de Gelo** | `RuneCore_Grimoire_Ice` | `frost_bolt`, `ice_lance`, `frost_nova`, `blizzard` | 2 Gelo + 1 Mente + 1 Água |
| **Grimório do Trovão** | `RuneCore_Grimoire_Lightning` | `lightning_shock`, `chain_lightning` | 2 Trovão + 1 Mente + 1 Cristal |
| **Grimório de Veneno** | `RuneCore_Grimoire_Poison` | `toxic_bolt`, `toxic_spores` | 2 Veneno + 1 Mente + 1 Morte |
| **Grimório do Vento** | `RuneCore_Grimoire_Wind` | `wind_blade`, `tornado` | 2 Vento + 1 Mente + 1 Éter |
| **Grimório da Terra** | `RuneCore_Grimoire_Earth` | `entangling_roots`, `slowness_totem`, `thorns`, `vine_prison` | 2 Terra + 1 Mente + 1 Vida |
| **Grimório da Vida** | `RuneCore_Grimoire_Life` | `mend`, `healing_aura`, `healing_totem`, `purify`, `summon` | 2 Vida + 1 Mente + 1 Luz |
| **Grimório do Vazio** | `RuneCore_Grimoire_Void` | `corruption_orb`, `void_portal` | 2 Vazio + 1 Mente + 1 Sombra |
| **Grimório das Sombras** | `RuneCore_Grimoire_Shadow` | `vulnerable_mark` | 2 Sombra + 1 Mente + 1 Vazio |

O grimório legado continua funcionando em mundos existentes e contém os 25 feitiços. Por padrão, ele não tem receita.

### Conjuração e atalhos

- **Conjurar:** clique com o botão direito segurando um grimório. A maioria dos feitiços direcionados precisa de um inimigo ao alcance. Projéteis podem ser disparados no ar, e feitiços autocentrados afetam quem os conjura.
- **Selecionar diretamente:** use `/grimoire select fireball` ou outro ID da tabela acima.
- **Consultar pelo chat:** use `/grimoire list --text`; acrescente um filtro como `frost` para restringir a lista.
- **Ver ou alternar:** `/grimoire current` mostra sua seleção; `/switchspell` passa para o próximo feitiço.

### Projéteis de feitiço (modelos 3D)
Seis feitiços disparam estes projéteis próprios.

| | | | | | |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Fireball.png" height="72" alt="Fireball — dragon-head flame projectile"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Toxic_Bolt.png" height="72" alt="Toxic Bolt — yellow/purple wasp-stinger dart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Frost_Bolt.png" height="72" alt="Frost Bolt — blue snow comet"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Ice_Lance.png" height="72" alt="Ice Lance — long faceted ice lance"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Wind_Blade.png" height="72" alt="Wind Blade — turquoise cutting crescent"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Corruption_Orb.png" height="72" alt="Corruption Orb — void eye with magenta pupil"> |
| **Fireball** | **Toxic Bolt** | **Frost Bolt** | **Ice Lance** | **Wind Blade** | **Corruption Orb** |

---

## 46 runas: modele seu feitiço

Runas de núcleo concedem habilidades, runas de suporte modificam habilidades compatíveis e runas passivas concedem bônus. Suportes repetidos acumulam seus efeitos. As passivas funcionam em espaços de suporte ou na Bolsa de Runas (até oito passivas diferentes por padrão); as encaixadas têm prioridade.

<a name="rune-icons-and-source-art"></a>

### Ícones de runa e arte-fonte

Estes 46 PNGs são os ícones que as runas usam no inventário do jogo. Consulte a referência abaixo para ver as receitas e os efeitos.

**Runas de núcleo (27):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="48" alt="Ember (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="48" alt="Venom (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" height="48" alt="Vital (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="48" alt="Frost (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png" height="48" alt="Storm (Núcleo)"> |
| **Ember (Núcleo)** | **Venom (Núcleo)** | **Vital (Núcleo)** | **Frost (Núcleo)** | **Storm (Núcleo)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png" height="48" alt="Ward (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" height="48" alt="Tempest (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" height="48" alt="Glacier (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" height="48" alt="Bramble (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" height="48" alt="Vine (Núcleo)"> |
| **Ward (Núcleo)** | **Tempest (Núcleo)** | **Glacier (Núcleo)** | **Bramble (Núcleo)** | **Vine (Núcleo)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" height="48" alt="Cinder (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" height="48" alt="Inferno (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" height="48" alt="Beast (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" height="48" alt="Rift (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" height="48" alt="Roots (Núcleo)"> |
| **Cinder (Núcleo)** | **Inferno (Núcleo)** | **Beast (Núcleo)** | **Rift (Núcleo)** | **Roots (Núcleo)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" height="48" alt="Spores (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" height="48" alt="Shock (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" height="48" alt="Lance (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" height="48" alt="Zephyr (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" height="48" alt="Corruption (Núcleo)"> |
| **Spores (Núcleo)** | **Shock (Núcleo)** | **Lance (Núcleo)** | **Zephyr (Núcleo)** | **Corruption (Núcleo)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" height="48" alt="Aura (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" height="48" alt="Hex (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" height="48" alt="Sanctuary (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" height="48" alt="Mire (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" height="48" alt="Arc (Núcleo)"> |
| **Aura (Núcleo)** | **Hex (Núcleo)** | **Sanctuary (Núcleo)** | **Mire (Núcleo)** | **Arc (Núcleo)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" height="48" alt="Nova (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" height="48" alt="Cleanse (Núcleo)"> |  |  |  |
| **Nova (Núcleo)** | **Cleanse (Núcleo)** |  |  |  |

**Runas de suporte (11):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png" height="48" alt="Empower (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png" height="48" alt="Efficiency (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png" height="48" alt="Kindling (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png" height="48" alt="Extended (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png" height="48" alt="Frostbite (Suporte)"> |
| **Empower (Suporte)** | **Efficiency (Suporte)** | **Kindling (Suporte)** | **Extended (Suporte)** | **Frostbite (Suporte)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png" height="48" alt="Overload (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png" height="48" alt="Accelerate (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png" height="48" alt="Cascade (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png" height="48" alt="Venomous (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png" height="48" alt="Searing (Suporte)"> |
| **Overload (Suporte)** | **Accelerate (Suporte)** | **Cascade (Suporte)** | **Venomous (Suporte)** | **Searing (Suporte)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png" height="48" alt="Channeling (Suporte)"> |  |  |  |  |
| **Channeling (Suporte)** |  |  |  |  |

**Runas passivas (8):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png" height="48" alt="Arcane (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png" height="48" alt="Guardian (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png" height="48" alt="Battle (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png" height="48" alt="Aegis (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png" height="48" alt="Piercing (Passiva)"> |
| **Arcane (Passiva)** | **Guardian (Passiva)** | **Battle (Passiva)** | **Aegis (Passiva)** | **Piercing (Passiva)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png" height="48" alt="Bulwark (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png" height="48" alt="Sorcery (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png" height="48" alt="Executioner (Passiva)"> |  |  |
| **Bulwark (Passiva)** | **Sorcery (Passiva)** | **Executioner (Passiva)** |  |  |

### Referência completa das runas (46)

| Ícone | Runa | Tipo | Efeito | Receita (`Workbench`) |
| :---: | :--- | :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="32"> | **Ember** (`RuneCore_Rune_Ember`) | Núcleo | 25 mana, cooldown 3s; dano de fogo + queimadura (6s) | 2 Fogo + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="32"> | **Venom** (`RuneCore_Rune_Venom`) | Núcleo | 25 mana, cooldown 4s; veneno + deterioração (8s) | 2 Veneno + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" height="32"> | **Vital** (`RuneCore_Rune_Vital`) | Núcleo | 30 mana, cooldown 8s; cura instantânea + regeneração no conjurador | 2 Vida + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="32"> | **Frost** (`RuneCore_Rune_Frost`) | Núcleo | 25 mana, cooldown 4s; dano de gelo + lentidão + congelamento breve | 2 Água + 1 Gelo |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png" height="32"> | **Storm** (`RuneCore_Rune_Storm`) | Núcleo | 30 mana, cooldown 4,5s; dano + fraqueza + clarão ofuscante | 2 Trovão + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png" height="32"> | **Ward** (`RuneCore_Rune_Ward`) | Núcleo | 30 mana, cooldown 10s; resistência + resistência ao fogo no conjurador | 2 Metal + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png" height="32"> | **Empower** (`RuneCore_Rune_Empower`) | Suporte | +35% de dano (requer keyword `Damage`) | 1 Mente + 1 Caos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png" height="32"> | **Efficiency** (`RuneCore_Rune_Efficiency`) | Suporte | -25% de custo de mana (requer `Damage`) | 1 Tempo + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png" height="32"> | **Kindling** (`RuneCore_Rune_Kindling`) | Suporte | Aplica `Burn` em habilidades de Fogo (requer `Fire`) | 1 Fogo + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png" height="32"> | **Extended** (`RuneCore_Rune_Extended`) | Suporte | +50% de duração (requer `Duration`) | 1 Tempo + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png" height="32"> | **Frostbite** (`RuneCore_Rune_Frostbite`) | Suporte | Habilidades de Água também aplicam `Frozen` (requer `Water`) | 1 Água + 1 Gelo + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png" height="32"> | **Overload** (`RuneCore_Rune_Overload`) | Suporte | +50% de dano e +35% de custo (requer `Elemental`) | 2 Caos + 1 Trovão |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png" height="32"> | **Accelerate** (`RuneCore_Rune_Accelerate`) | Suporte | -30% de cooldown (requer `Elemental`) | 1 Tempo + 1 Vento |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png" height="32"> | **Arcane** (`RuneCore_Passive_Arcane`) | Passiva | +10 dano mágico | 2 Mente + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png" height="32"> | **Guardian** (`RuneCore_Passive_Guardian`) | Passiva | +8 armadura e +4 resistência mágica | 2 Terra + 1 Metal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png" height="32"> | **Battle** (`RuneCore_Passive_Battle`) | Passiva | +6 dano físico | 2 Sangue + 1 Terra |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png" height="32"> | **Aegis** (`RuneCore_Passive_Aegis`) | Passiva | +5% de redução de dano | 2 Metal + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png" height="32"> | **Piercing** (`RuneCore_Passive_Piercing`) | Passiva | +8 penetração de armadura | 2 Cristal + 1 Sangue |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" height="32"> | **Tempest** (`RuneCore_Rune_Tempest`) | Núcleo | 35 mana, cooldown 5s; conjura `rune_tornado` (campo de tornado) | 2 Vento + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" height="32"> | **Glacier** (`RuneCore_Rune_Glacier`) | Núcleo | 35 mana, cooldown 6s; conjura `rune_blizzard` (campo de nevasca) | 2 Gelo + 1 Água |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" height="32"> | **Bramble** (`RuneCore_Rune_Bramble`) | Núcleo | 28 mana, cooldown 4,5s; conjura `rune_thorns` (aura de espinhos) | 2 Terra + 1 Vida |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" height="32"> | **Vine** (`RuneCore_Rune_Vine`) | Núcleo | 30 mana, cooldown 4,5s; conjura `rune_vine_prison` (prisão de vinhas) | 2 Terra + 1 Veneno |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" height="32"> | **Cinder** (`RuneCore_Rune_Cinder`) | Núcleo | 28 mana, cooldown 4s; conjura `rune_fire_trap` (armadilha de fogo) | 2 Fogo + 1 Terra |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" height="32"> | **Inferno** (`RuneCore_Rune_Inferno`) | Núcleo | 30 mana, cooldown 4,5s; conjura `rune_flamethrower` (cone de fogo) | 2 Fogo + 1 Caos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" height="32"> | **Beast** (`RuneCore_Rune_Beast`) | Núcleo | 35 mana, cooldown 10s; conjura `rune_summon` (duas invocações) | 2 Vida + 1 Sangue |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" height="32"> | **Rift** (`RuneCore_Rune_Rift`) | Núcleo | 32 mana, cooldown 6s; conjura `rune_void_portal` (teleporte com portal) | 2 Vazio + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png" height="32"> | **Cascade** (`RuneCore_Rune_Cascade`) | Suporte | +25% de `AoeScale` (requer `Aoe`) | 1 Vento + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png" height="32"> | **Venomous** (`RuneCore_Rune_Venomous`) | Suporte | Habilidades de Veneno também aplicam `Poison_T1` (requer `Poison`) | 1 Veneno + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png" height="32"> | **Searing** (`RuneCore_Rune_Searing`) | Suporte | Habilidades de Fogo também aplicam `Flame_Staff_Burn` (requer `Fire`) | 1 Fogo + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png" height="32"> | **Channeling** (`RuneCore_Rune_Channeling`) | Suporte | -20% de custo de mana (requer `Duration`) | 1 Tempo + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png" height="32"> | **Bulwark** (`RuneCore_Passive_Bulwark`) | Passiva | +4 armadura e +3% de redução de dano | 2 Metal + 1 Terra |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png" height="32"> | **Sorcery** (`RuneCore_Passive_Sorcery`) | Passiva | +8 penetração mágica | 2 Mente + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png" height="32"> | **Executioner** (`RuneCore_Passive_Executioner`) | Passiva | +5 de dano verdadeiro | 2 Sangue + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" height="32"> | **Roots** (`RuneCore_Rune_Roots`) | Núcleo | 24 mana, cooldown 4s; conjura `rune_entangling_roots` (raiz 5s) | 2 Terra + 1 Veneno |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" height="32"> | **Spores** (`RuneCore_Rune_Spores`) | Núcleo | 24 mana, cooldown 3s; conjura `rune_toxic_spores` (praga 8s) | 2 Veneno + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" height="32"> | **Shock** (`RuneCore_Rune_Shock`) | Núcleo | 26 mana, cooldown 3,5s; conjura `rune_lightning_shock` (atordoamento 3s) | 2 Trovão + 1 Vento |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" height="32"> | **Lance** (`RuneCore_Rune_Lance`) | Núcleo | 24 mana, cooldown 3s; conjura `rune_ice_lance` (projétil) | 2 Gelo + 1 Metal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" height="32"> | **Zephyr** (`RuneCore_Rune_Zephyr`) | Núcleo | 20 mana, cooldown 2s; conjura `rune_wind_blade` (projétil) | 2 Vento + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" height="32"> | **Corruption** (`RuneCore_Rune_Corruption`) | Núcleo | 28 mana, cooldown 3,5s; conjura `rune_corruption_orb` (projétil) | 2 Vazio + 1 Sombra |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" height="32"> | **Aura** (`RuneCore_Rune_Aura`) | Núcleo | 30 mana, cooldown 4,5s; conjura `rune_healing_aura` (cura + aura 10s) | 2 Vida + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" height="32"> | **Hex** (`RuneCore_Rune_Hex`) | Núcleo | 22 mana, cooldown 4s; conjura `rune_vulnerable_mark` (marca 6s) | 2 Sombra + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" height="32"> | **Sanctuary** (`RuneCore_Rune_Sanctuary`) | Núcleo | 30 mana, cooldown 6s; conjura `rune_healing_totem` (totem nativo) | 2 Vida + 1 Terra |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" height="32"> | **Mire** (`RuneCore_Rune_Mire`) | Núcleo | 26 mana, cooldown 5,5s; conjura `rune_slowness_totem` (totem nativo) | 2 Terra + 1 Água |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" height="32"> | **Arc** (`RuneCore_Rune_Arc`) | Núcleo | 32 mana, cooldown 5s; conjura `rune_chain_lightning` (salto em cadeia) | 2 Trovão + 1 Caos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" height="32"> | **Nova** (`RuneCore_Rune_Nova`) | Núcleo | 28 mana, cooldown 4,5s; conjura `rune_frost_nova` (nova de 5m) | 2 Gelo + 1 Água |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" height="32"> | **Cleanse** (`RuneCore_Rune_Cleanse`) | Núcleo | 24 mana, cooldown 5s; conjura `rune_purify` (limpeza + regen 5s) | 2 Vida + 1 Éter |

---

## RuneAlchemy e Encantamento

Use a Bancada de Encantamento para personalizar seu Cajado Arcano. Veja a [referência do RuneAlchemy](https://github.com/cookieukw/RuneCore/blob/main/docs/RUNEALCHEMY-PTBR.md) para mais detalhes sobre encantamento.

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Weapon_Arcane_Staff.png" height="48" alt="Cajado Arcano"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_AddAffix.png" height="48" alt="Augment: Adicionar Afixo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_RerollAffix.png" height="48" alt="Augment: Trocar Afixo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_RerollValues.png" height="48" alt="Augment: Sortear Valores"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_UpgradeRank.png" height="48" alt="Augment: Subir Rank"> |
| **Cajado Arcano** | **Augment: Adicionar Afixo** | **Augment: Trocar Afixo** | **Augment: Sortear Valores** | **Augment: Subir Rank** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_UpgradeTier.png" height="48" alt="Augment: Subir Tier"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Enchanting_Bench.png" height="48" alt="Bancada de Encantamento"> |  |  |  |
| **Augment: Subir Tier** | **Bancada de Encantamento** |  |  |  |

### Equipamentos encantáveis

| Item | ID do item | Receita (`Workbench`, 3s) |
| :--- | :--- | :--- |
| **Cajado Arcano** | `RuneCore_Weapon_Arcane_Staff` | 3 Mente + 2 Cristal + 2 Cobalt Bar |

Um cajado recém-fabricado começa no Tier I com um afixo aleatório. Aprimore-o para liberar mais espaços e aumentar a durabilidade.

### Tiers e slots

| Tier | Ofensivo | Defensivo | Utilitário | Custo de upgrade | Durabilidade extra |
| :--- | :---: | :---: | :---: | :--- | :---: |
| `RuneCore_Tier_I` | 1 | 1 | 1 | — | — |
| `RuneCore_Tier_II` | 2 | 2 | 1 | Cajado Arcano: 4 Mente + augment `UpgradeItemTier` | +50 |
| `RuneCore_Tier_III` | 2 | 2 | 2 | Cajado Arcano: 6 Mente + 3 Cristal + augment `UpgradeItemTier` | +100 |

### Afixos e pools

| Afixo | Categoria | Efeito | Rank 1 | Rank 2 | Rank 3 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `RuneCore_Affix_Arcane` | Ofensivo | Dano Elemental (multiplicativo) | +4–8% | +7–12% | +10–16% |
| `RuneCore_Affix_Ember` | Ofensivo | Dano de Fogo (multiplicativo) | +5–10% | +8–14% | +12–18% |
| `RuneCore_Affix_Elemental` | Ofensivo | Dano Elemental (multiplicativo) | +3–6% | +5–9% | +8–12% |
| `RuneCore_Affix_Focus` | Utilitário | +Mana máximo | +5–10 | +8–15 | +12–20 |
| `RuneCore_Affix_Vitality` | Utilitário | +Vida máxima | +5–10 | +8–15 | +12–20 |
| `RuneCore_Affix_Warding` | Defensivo | Resistência a dano Físico (%) | 3–6% | 5–9% | 8–12% |
| `RuneCore_Affix_Flameward` | Defensivo | Resistência a dano de Fogo (%) | 3–6% | 5–9% | 8–12% |
| `RuneCore_Affix_Spellward` | Defensivo | Resistência a dano Elemental (%) | 3–6% | 5–9% | 8–12% |

O Cajado Arcano pode receber Arcane, Elemental, Warding, Spellward, Focus e Vitality. Ember e Flameward pertencem ao conjunto legado e não aparecem no cajado.

### Augments

| Item | Ação nativa | Receita (`Workbench`) |
| :--- | :--- | :--- |
| `RuneCore_Augment_AddAffix` | `AddAffix` — adiciona afixo aleatório do pool | 2 Mente + 1 Cristal + 1 Caos |
| `RuneCore_Augment_RerollAffix` | `RerollAffix` — troca afixo por outro da mesma categoria | 2 Caos + 1 Tempo + 1 Cristal |
| `RuneCore_Augment_RerollValues` | `RerollAffixValues` — sorteia novamente os valores | 2 Tempo + 1 Cristal + 1 Éter |
| `RuneCore_Augment_UpgradeRank` | `UpgradeAffixRank` — sobe o afixo para o próximo rank | 2 Éter + 1 Mente + 1 Cristal |
| `RuneCore_Augment_UpgradeTier` | `UpgradeItemTier` — avança para o próximo tier | 2 Metal + 1 Éter + 1 Cristal |

Cada augment leva 2 segundos para ser fabricado na Bancada de Trabalho. Coloque e abra a Bancada de Encantamento, depois selecione o cajado e o augment para ver as mudanças disponíveis e os materiais exigidos.

---

## Magia no mundo: artefatos, runas de mundo e o Altar Rúnico

Clique com o botão direito segurando um Artefato para ativar seu poder. Cada Artefato tem sua própria recarga por jogador.

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_EmberHeart.png" height="48" alt="Coração de Brasa"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_FrostSigil.png" height="48" alt="Sigilo de Gelo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_GaleFeather.png" height="48" alt="Pena de Vendaval"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_VoidEye.png" height="48" alt="Olho do Vazio"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Ember.png" height="48" alt="Runa de Mundo da Brasa"> |
| **Coração de Brasa** | **Sigilo de Gelo** | **Pena de Vendaval** | **Olho do Vazio** | **Runa de Mundo da Brasa** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Frost.png" height="48" alt="Runa de Mundo do Gelo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Storm.png" height="48" alt="Runa de Mundo da Tempestade"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Void.png" height="48" alt="Runa de Mundo do Vazio"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png" height="48" alt="Altar Rúnico"> |  |
| **Runa de Mundo do Gelo** | **Runa de Mundo da Tempestade** | **Runa de Mundo do Vazio** | **Altar Rúnico** |  |

### Artefatos

| Artefato | Id do item | Recarga | Efeito | Receita (`Workbench`) |
| :--- | :--- | :---: | :--- | :--- |
| Coração de Brasa | `RuneCore_Artifact_EmberHeart` | 8s | Nova de brasas de 6m: 10 de dano de fogo + queimadura (5s) em inimigos, +2 de vida em aliados próximos | 2 Fogo + 1 Sangue + 1 Cristal |
| Sigilo de Gelo | `RuneCore_Artifact_FrostSigil` | 10s | Barreira de gelo de 5,5m: +5 de vida e resistência (6s) em aliados; 4 de dano + lentidão (4s) em inimigos | 2 Gelo + 1 Mente + 1 Cristal |
| Pena de Vendaval | `RuneCore_Artifact_GaleFeather` | 7s | Passo de vento de 10m na direção da mira com queda lenta (3s) e VFX de vento | 2 Vento + 1 Éter + 1 Cristal |
| Olho do Vazio | `RuneCore_Artifact_VoidEye` | 11s | Pulso do vazio de 7m: 6 de dano + `RuneCore_Corruption` (6s) + `RuneCore_Mark` (6s) em inimigos | 2 Vazio + 1 Sombra + 1 Cristal |

### Runas de Mundo e rituais do altar

| Runa de Mundo | Id do item | Ritual do altar (8m / corrente de tempestade 10m) | Receita (`Workbench`) |
| :--- | :--- | :--- | :--- |
| Runa de Mundo da Brasa | `RuneCore_WorldRune_Ember` | 14 de dano + queimadura (6s) em inimigos; aliados curam 4 + regeneração (5s) | 2 Fogo + 1 Caos + 1 Cristal |
| Runa de Mundo do Gelo | `RuneCore_WorldRune_Frost` | 8 de dano + congelamento (2,5s) + lentidão (6s) em inimigos; aliados curam 4 + resistência (6s) | 2 Gelo + 1 Éter + 1 Cristal |
| Runa de Mundo da Tempestade | `RuneCore_WorldRune_Storm` | Arcos em até 4 inimigos a 10m: 8 de dano + atordoamento elétrico (2,5s); aliados ganham força (5s) | 2 Trovão + 1 Vento + 1 Cristal |
| Runa de Mundo do Vazio | `RuneCore_WorldRune_Void` | Puxa e atinge até 14 inimigos: 8 de dano + corrupção (6s); aliados ganham queda lenta (4s) | 2 Vazio + 1 Sombra + 1 Cristal |

Interaja com o altar colocado no mundo enquanto segura uma Runa de Mundo. Cada ritual consome uma runa e deixa o altar em recarga por 4 segundos. Para encerrar a recarga de um Artefato, interaja com o altar segurando o Artefato.

---

## Essências, loot e receitas de poções

### Essências elementais

Criaturas possuem chance de dropar essências ao serem derrotadas por jogadores (taxa base: **25%**).

| Ícone | Essência | Mobs Origem |
| :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Fire_Essence.png" height="32"> | **Fogo** | Emberwulf, Dragão de Fogo, Criaturas de Magma/Chama |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Earth_Essence.png" height="32"> | **Terra** | Trork, Golem de Terra, Bisão, Tartaruga, Toupeira |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Wind_Essence.png" height="32"> | **Vento** | Pássaros (Falcão, Coruja, Corvo, etc.), Feran Windwalker |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Water_Essence.png" height="32"> | **Água** | Peixes (Tubarão, Piranha, etc.), Caranguejo, Sapo, Baleia |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Ice_Essence.png" height="32"> | **Gelo** | Urso Polar, Dragão de Gelo, Yeti, Esqueleto de Gelo |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Lightning_Essence.png" height="32"> | **Trovão** | Golem de Trovão, Espírito do Trovão, Faísca Viva |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Light_Essence.png" height="32"> | **Luz** | Espírito de Raiz, Kweebec de Natal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Shadow_Essence.png" height="32"> | **Sombras** | Cavaleiro das Sombras, Wraith, Skrill |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Life_Essence.png" height="32"> | **Vida** | Animais (Vaca, Porco, Ovelha, Cervo), Kweebec |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Death_Essence.png" height="32"> | **Morte** | Esqueleto, Zumbi, Ghoul |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Mind_Essence.png" height="32"> | **Mente** | Slothian, Feiticeiro Outlander |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Blood_Essence.png" height="32"> | **Sangue** | Morcego, Mosquito |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Chaos_Essence.png" height="32"> | **Caos** | Berserker Outlander, Chefe Trork |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Aether_Essence.png" height="32"> | **Éter** | Espírito de Brasa |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Void_Essence.png" height="32"> | **Vazio** | Criaturas corrompidas pelo Vazio |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Metal_Essence.png" height="32"> | **Metal** | Golem de Aço, Tanque, Torreta |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Crystal_Essence.png" height="32"> | **Cristal** | Golem de Cristal, Scarak |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Poison_Essence.png" height="32"> | **Veneno** | Cobra, Aranha, Escorpião |

**Essências fabricadas na Bancada de Trabalho:** Tempo = 1 Éter + 1 Mente + 1 Cristal. Ácido = 1 Veneno + 1 Água.

### Poções na Mesa de Alquimia

Poções são criadas na **Mesa de Alquimia** usando **Garrafa de Vidro** (`Potion_Empty`) + **Essência Elemental** + **Material Secundário** (tempo base: 4 segundos).

| Poção | Essência | Qtd | Material Secundário | Qtd |
| :--- | :--- | :---: | :--- | :---: |
| **Velocidade** | Essência de Vento | 1 | Penas (Claras) | 2 |
| **Lentidão** | Essência de Terra | 1 | Musgo de Espinhos | 2 |
| **Pressa** | Essência de Trovão | 1 | Cristal (Amarelo) | 1 |
| **Fadiga de Mineração** | Essência de Terra | 1 | Fragmento de Osso | 2 |
| **Impulso de Pulo** | Essência de Vento | 1 | Penas (Azuis) | 2 |
| **Super Pulo** | Essência de Éter | 1 | Penas (Vermelhas) | 2 |
| **Queda Lenta** | Essência de Vento | 1 | Penas (Escuras) | 3 |
| **Levitação** | Essência de Éter | 2 | Cristal (Branco) | 2 |
| **Regeneração** | Essência de Vida | 2 | Flor Rosa | 3 |
| **Veneno** | Essência de Veneno | 1 | Cogumelo Venenoso | 2 |
| **Deterioração** | Essência de Morte | 1 | Fragmento de Osso | 3 |
| **Queimadura** | Essência de Fogo | 1 | Carvão | 2 |
| **Náusea** | Essência de Caos | 1 | Cogumelo Verde | 2 |
| **Sangramento** | Essência de Sangue | 1 | Cristal (Vermelho) | 1 |
| **Congelamento** | Essência de Gelo | 1 | Cristal (Ciano) | 2 |
| **Cura Instantânea** | Essência de Vida (Concentrada) | 1 | Flor Vermelha | 3 |
| **Dano Instantâneo** | Essência do Vazio | 1 | Pó Explosivo | 2 |
| **Invisibilidade** | Essência de Sombras | 2 | Cristal (Branco) | 2 |
| **Brilho** | Essência de Luz | 1 | Cogumelo Brilhante (Laranja) | 2 |
| **Cegueira** | Essência de Sombras | 1 | Cristal (Roxo) | 2 |
| **Visão Noturna** | Essência de Luz | 1 | Cogumelo Brilhante (Azul) | 2 |
| **Respiração Aquática** | Essência de Água | 1 | Coral Azul | 3 |
| **Resistência ao Fogo** | Essência de Fogo | 2 | Cristal (Vermelho) | 2 |
| **Resistência** | Essência de Metal | 2 | Cristal (Azul) | 2 |
| **Força** | Essência de Sangue | 2 | Cristal (Vermelho) | 2 |
| **Fraqueza** | Essência de Morte | 1 | Flor Cinza | 2 |

---

## Combate, atributos e efeitos de status

Armadura reduz dano físico, e resistência mágica reduz dano mágico. Dano verdadeiro ignora as duas defesas, mas pode ser absorvido por escudos. Contra golems e Scaraks, que têm armadura alta, experimente dano mágico. Contra espíritos com resistência mágica alta, prefira uma arma física.

### Tipos de Atributos

| Categoria | Atributo | Descrição |
|-----------|----------|-----------|
| **Ofensivo** | Dano Físico | Reduzido pela Armadura do alvo |
| **Ofensivo** | Dano Mágico | Reduzido pela Resistência Mágica do alvo |
| **Ofensivo** | Dano Verdadeiro | Ignora reduções (bloqueado por escudos) |
| **Ofensivo** | Penetração de Armadura | Ignora parte da Armadura do alvo |
| **Ofensivo** | Penetração Mágica | Ignora parte da Resistência Mágica do alvo |
| **Defensivo** | Armadura | Reduz Dano Físico recebido |
| **Defensivo** | Resistência Mágica | Reduz Dano Mágico recebido |
| **Defensivo** | Redução de Dano | Redução % fixa sobre o dano recebido (cap em 90%) |
| **Defensivo** | HP de Escudo | Vida temporária consumida antes da vida base |

### Defesa das Criaturas por Família

| Família | Armadura | Res. Mágica | RD | Notas |
| :--- | ---: | ---: | ---: | :--- |
| Wildlife | 2 | 0 | — | Feras e animais base sem proteção |
| Zombies | 4 | 2 | — | Baixa resistência física/mágica |
| Spirits | 4 | 32 | — | Incorpóreos (alta resistência mágica) |
| Goblins | 5 | 3 | — | Armadura leve de couro |
| Trorks | 6 | 0 | — | Foco em combate físico |
| Ferans | 8 | 8 | — | Atributos equilibrados |
| Skeletons | 10 | 4 | — | Proteção física moderada |
| Outlanders | 12 | 6 | — | Saqueadores equipados |
| Void | 12 | 28 | — | Alta resistência mágica |
| Scaraks | 18 | 4 | — | Carapaça dura (alta armadura, baixa res. mágica) |
| Dragons | 32 | 28 | — | Altas resistências base |
| Golems | 34 | 12 | — | Alta armadura base |
| Bosses | 40 | 34 | 15% | Defesas altas + redução % plana |

### Efeitos de status

Pressa e Fadiga de Mineração alteram o dano causado a blocos por golpe. Força e Fraqueza afetam o dano físico e de projéteis que você causa. Consulte o [guia de efeitos de status](https://github.com/cookieukw/RuneCore/blob/main/docs/STATUS_EFFECTS-PTBR.md) para a referência completa.

| Ícone | ID do Efeito | Visual Nativo | Descrição |
| :---: | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="32"> | `speed` | Speed | Aumenta velocidade de movimento. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="32"> | `slowness` | Slowness | Reduz velocidade de movimento. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="32"> | `haste` | Haste | Dano de mineração por golpe +50%; ataque inalterado. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="32"> | `mining_fatigue`| Mining_Fatigue | Dano de mineração por golpe -70%; ataque inalterado. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="32"> | `jump_boost` | Jump_Boost | Aumenta a altura do pulo. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="32"> | `high_jump` | High_Jump | Aumenta significativamente a altura do pulo. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="32"> | `slow_falling` | Slow_Falling | Reduz a velocidade de queda. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="32"> | `levitation` | Levitation | Faz a entidade flutuar para cima. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="32"> | `regeneration` | Regeneration | Recupera 1 HP a cada 50 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="32"> | `poison` | Poison | Causa 1 HP de dano a cada 25 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="32"> | `decay` | Decay | Causa 1 HP de dano a cada 40 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="32"> | `darkness` | Darkness | Reduz o alcance/brilho da visão. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="32"> | `electrified` | Electrified | Dano elétrico periódico e partículas visuais. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="32"> | `burn` | Burn | Causa 1 HP de dano a cada 20 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="32"> | `nausea` | Nausea | Aplica efeito de rotação na câmera. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="32"> | `bleeding` | Bleeding | Causa 1 HP de dano a cada 20 ticks + partículas de sangue. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="32"> | `frozen` | Frozen | Impede movimento durante a duração. |
| | `instant_health`| (nenhum) | Cura instantânea (`4.0 * power`). |
| | `instant_damage`| InstantDamage | Dano instantâneo (`6.0 * power`). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="32"> | `invisibility` | Invisibility | Oculta o modelo visual da entidade. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="32"> | `blindness` | Blindness | Restringe a visão na câmera. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="32"> | `night_vision` | NightVision | Aplica luz visual de visão noturna. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="32"> | `fire_resistance`| FireResistance | Previne dano por fogo. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="32"> | `strength` | Strength | Dano físico/projétil causado +20%; não altera vida máxima. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="32"> | `weakness` | Weakness | Dano físico/projétil causado -20%; não altera vida máxima. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="32"> | `resistance` | Resistance | Resistência nativa de 20% a dano físico/projétil/elemental/ambiental; não altera vida máxima. |

### Demonstração dos efeitos no jogo

<details>
<summary><strong>Abrir a galeria de imagens do jogo</strong></summary>

<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="24" alt=""> Sangramento</h4>
<p>Causa dano ao longo do tempo e aplica um filtro visual de sangue no jogador.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/bleeding.png" alt="Sangramento" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="24" alt=""> Queimadura</h4>
<p>Incendeia o alvo, causando dano de fogo e sobreposições de tela em chamas.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/burn.png" alt="Queimadura" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="24" alt=""> Decomposição</h4>
<p>Corrói a vida da entidade ao longo do tempo com efeitos visuais necróticos.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/decay.png" alt="Decomposição" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="24" alt=""> Resistência ao Fogo</h4>
<p>Concede imunidade a dano de fogo e protege a entidade em ambientes de lava.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/fire_resistance.png" alt="Resistência ao Fogo" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="24" alt=""> Congelamento</h4>
<p>Envolve o alvo em gelo, travando movimento físico e rotação.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/frozen.png" alt="Congelamento" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/glowing.png" height="24" alt=""> Brilho</h4>
<p>Emite luz dinâmica ao redor de entidades e jogadores em locais com pouca luz.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/glowing_entity.png" alt="Brilho" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/glowing_player.png" alt="Brilho" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="24" alt=""> Fadiga de Mineração</h4>
<p>Reduz a velocidade de mineração e quebra de blocos enquanto ativo.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/mining_fatigue_1.png" alt="Fadiga de Mineração" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/mining_fatigue_2.png" alt="Fadiga de Mineração" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/mining_fatigue_3.png" alt="Fadiga de Mineração" width="32%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="24" alt=""> Pulo Alto</h4>
<p>Aumenta a velocidade vertical, lançando jogadores e entidades em pulos altos.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/high_jump.png" alt="Pulo Alto" width="100%"></p>
<h4>Vida Normal</h4>
<p>Estado padrão de vida do jogador na HUD.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/full_health.png" alt="Vida Normal" width="100%"></p>
<h4>Dano Instantâneo</h4>
<p>Subtrai pontos de vida instantaneamente ao acertar ou respingar a poção.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_damage.png" alt="Dano Instantâneo" width="100%"></p>
<h4>Vida Instantânea</h4>
<p>Restaura pontos de vida instantaneamente e atualiza a HUD do jogador.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_health.png" alt="Vida Instantânea" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="24" alt=""> Cegueira</h4>
<p>Escurece a visão e a HUD do jogador, simulando perda completa de visão.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/normal_vision.png" alt="Cegueira" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/blindness.png" alt="Cegueira" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="24" alt=""> Levitação</h4>
<p>Levanta entidades com física antigravidade, seguidas de queda ao expirar.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_rising.png" alt="Levitação" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_falling.png" alt="Levitação" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="24" alt=""> Náusea</h4>
<p>Causa forte balanço de câmera e desorientação, alternando os ângulos de visão.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_1.png" alt="Náusea" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_2.png" alt="Náusea" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_3.png" alt="Náusea" width="32%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="24" alt=""> Visão Noturna</h4>
<p>Ilumina a área ao redor do alvo.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_darkness.png" alt="Visão Noturna" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_vision.png" alt="Visão Noturna" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="24" alt=""> Veneno</h4>
<p>Causa dano contínuo de veneno ao longo do tempo, deixando os indicadores de vida verdes até expirar.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_active.png" alt="Veneno" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_ended.png" alt="Veneno" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="24" alt=""> Regeneração</h4>
<p>Cura pontos de vida ao longo do tempo, restaurando a vida periodicamente.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration.png" alt="Regeneração" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration_ended.png" alt="Regeneração" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="24" alt=""> Resistência</h4>
<p>Reduz o dano recebido de ataques físicos e mágicos.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/resistance.png" alt="Resistência" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="24" alt=""> Velocidade</h4>
<p>Aumenta a velocidade de movimento horizontal, permitindo corrida e deslocamento mais rápidos.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_1.png" alt="Velocidade" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_2.png" alt="Velocidade" width="49%"></p>

</details>

---

## Por dentro: API, ferramentas e build

- **Administração de servidores:** [Comandos e compilação do código-fonte](https://github.com/cookieukw/RuneCore/blob/main/docs/API_REFERENCE.md#29-server-commands-build-and-asset-tools), incluindo a demonstração de grimórios para admins.
- **Criação de mods:** [Guia da API](https://github.com/cookieukw/RuneCore/blob/main/API_USAGE-PTBR.md), [referência da API](https://github.com/cookieukw/RuneCore/blob/main/docs/API_REFERENCE.md) e [referência dos elementos](https://github.com/cookieukw/RuneCore/blob/main/docs/ELEMENTS-PTBR.md).

---

## Identidade visual e galeria

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png" alt="Banner do RuneCore" width="100%">
</p>

### Folhas de contato da galeria

| Essências (20) | Poções (26) | Grimórios (9) |
| :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_essences.png" height="120" alt="Galeria de essências"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_potions.png" height="120" alt="Galeria de poções"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_grimoires.png" height="120" alt="Galeria de grimórios"> |
| **Projéteis 3D (6)** | **RuneAlchemy (7)** | **Magia no mundo (9)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_projectiles.png" height="120" alt="Galeria de projéteis"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Enchanting_Bench.png" height="64" alt="Ícone RuneAlchemy"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png" height="64" alt="Ícone de magia no mundo"> |

---

## Licença

Licenciado sob a [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
Ícones localizados no diretório `/icons` seguem os mesmos termos de licença.

- **Atribuição (BY):** Você deve dar o crédito apropriado ao autor original.
- **Não Comercial (NC):** Você não pode usar o material para fins comerciais.
- **Obras derivadas:** Quem modificar pode escolher outra licença para o derivado, desde que respeite as condições acima.

Para mais detalhes, veja o arquivo [LICENSE](https://github.com/cookieukw/RuneCore/blob/main/LICENSE) ou visite o site da [Creative Commons](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
