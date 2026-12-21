# RuneCore

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="RuneCore" height="200">
</p>

_Leia em [Inglês](https://raw.githubusercontent.com/cookieukw/RuneCore/main/README.md) · [Guia da API](https://raw.githubusercontent.com/cookieukw/RuneCore/main/API_USAGE-PTBR.md) · [Referência da API](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/API_REFERENCE.md) · [Docs Técnicos](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/ELEMENTS-PTBR.md) · [Efeitos de Status](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/STATUS_EFFECTS-PTBR.md) · [Manual](https://raw.githubusercontent.com/cookieukw/RuneCore/main/RuneCore_Manual-PTBR.md) · [RuneAlchemy](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY-PTBR.md)_

**RuneCore** é um motor de magia elemental e framework de modding para Hytale. Começa num ciclo simples — derrote criaturas, colete essências elementais — e se abre numa progressão arcana completa: prepare poções na Mesa de Alquimia, escolha um entre nove grimórios temáticos, conjure 25 feitiços distintos, encaixe 46 runas, encante um Cajado Arcano até o Tier III e ofereça Runas de Mundo no Altar Rúnico.

Tudo é construído sobre as bases nativas do Hytale — `Ability`, `Itemization`, projéteis, efeitos e modelos — para encaixar no mundo como conteúdo jogável e continuar aberto como API para outros mods.

> **Status do Projeto: Em Desenvolvimento — versão 2.0.0**
>
> - **Funcional:** Comandos base, gerenciamento de status, drops de essências, combate, grimório com 25 feitiços (projéteis nativos, totens, cura em área, raio em cadeia, nova de gelo, purificação e feitiços de fantasia com campos/cones/invocações/portal do vazio), runas nativas expandidas (núcleo/suporte/passivas), configuração de passivas, **RuneAlchemy/Itemization** (Cajado Arcano encantável, 8 afixos, 3 tiers, pools de afixo, 5 augments, roll profiles de criação, visuais próprios e Bancada de Encantamento) e **magia no mundo** (4 artefatos, 4 runas de mundo e o Altar Rúnico).
> - **API:** Fase de testes.
> - **Visuais:** Logo própria, ícones de essência, ícones vetoriais das 46 runas, ícones/emblemas dos 9 grimórios temáticos, ícones de equipamentos/augments/bancada de RuneAlchemy e de artefatos/runas de mundo/altar, modelos/texturas 3D próprios para runas, grimórios, equipamentos, projéteis e blocos, e efeitos visuais próprios (`RuneCore_Windstrike`, `RuneCore_Corruption`, `RuneCore_HealingAura`, `RuneCore_Mark`, `RuneCore_FrostNova`, `RuneCore_Purify`).
> - **Requisitos:** Hytale **0.9.0** (pré-release; a partir de **0.9.0-pre.2+** e Java **27**).
> - **Próximos Passos:** Passe de balanceamento, ajustes in-game dos novos feitiços/magia no mundo e polimento extra de localização.

---

## Por onde começar

1. [Instalação e requisitos](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#instalação-e-requisitos) — coloque o JAR, confira o toolchain e compile se precisar
2. [Guia do jogador: do primeiro feitiço ao altar](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#guia-do-jogador-do-primeiro-feitiço-ao-altar) — o caminho curto e ilustrado pelo mod
3. [Os 25 feitiços](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#os-25-feitiços) — seletor visual, grimórios temáticos, comandos e projéteis 3D
4. [46 runas: modele seu feitiço](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#46-runas-modele-seu-feitiço) — runas de núcleo, suporte e passivas
5. [RuneAlchemy e Encantamento](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#runealchemy-e-encantamento) — Cajado Arcano, afixos, augments e Bancada de Encantamento
6. [Magia no mundo: artefatos, runas de mundo e o Altar Rúnico](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#magia-no-mundo-artefatos-runas-de-mundo-e-o-altar-rúnico)
7. [Essências, loot e receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções)
8. [Combate, atributos e efeitos de status](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#combate-atributos-e-efeitos-de-status)
9. [Por dentro: API, ferramentas e build](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#por-dentro-api-ferramentas-e-build)
10. [Identidade visual e galeria](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#identidade-visual-e-galeria)

## As outras trilhas

Este README é escrito para **jogadores**. Se você administra um servidor ou desenvolve mods:

- **Servidor e administração** — use a referência de comandos em [Os 25 feitiços](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#os-25-feitiços), [Combate, atributos e efeitos de status](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#combate-atributos-e-efeitos-de-status) e as ferramentas de build/validação em [Por dentro](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#por-dentro-api-ferramentas-e-build).
- **Desenvolvedores** — comece por [API_USAGE-PTBR.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/API_USAGE-PTBR.md), [docs/API_REFERENCE.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/API_REFERENCE.md), [RuneCore_Manual-PTBR.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/RuneCore_Manual-PTBR.md), [docs/ELEMENTS-PTBR.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/ELEMENTS-PTBR.md) e [docs/RUNEALCHEMY-PTBR.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY-PTBR.md).

## Visão geral rápida

- **RuneAlchemy com Itemization nativo da 0.9:** Cajado Arcano encantável, Tiers I–III, 8 afixos em 3 ranks, pools de afixo, 5 augments e Bancada de Encantamento (`OpenItemizationBench`).
- **Grimório expandido para 25 feitiços:** os 4 originais (`fireball`, `toxic_bolt`, `frost_bolt`, `mend`) disparam projéteis nativos de verdade, 13 feitiços da expansão foram adicionados (`entangling_roots`, `toxic_spores`, `lightning_shock`, `ice_lance`, `wind_blade`, `corruption_orb`, `healing_aura`, `vulnerable_mark`, `healing_totem`, `slowness_totem`, `chain_lightning`, `frost_nova`, `purify`) e 8 feitiços de fantasia (`tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon`, `void_portal`) trazem campos persistentes, cones, invocações e teleporte. `/grimoire list` abre um seletor visual nativo (com `--text`/`--chat` para a lista no chat), `/grimoire select` sem id abre o mesmo seletor, e `/grimoire select <id>` ou `--query=<id>` seleciona direto com autocompletar e feedback localizado EN/PT.
- **46 runas e nove grimórios temáticos:** 27 runas de núcleo, 11 de suporte e 8 passivas; nove grimórios temáticos craftáveis na `Workbench` dividem os 25 feitiços sem sobreposição.
- **Magia no mundo e estações de crafting:** 4 artefatos, 4 runas de mundo e o Altar Rúnico colocável, além de receitas na Mesa de Alquimia, `Workbench`, Bancada de Habilidades e Bancada de Encantamento própria.
- **Interação nativa do grimório:** `RuneCore_CastGrimoire` recebe o `CommandBuffer` da interação e dispara `ProjectileModule.spawnProjectile`; outros grimórios continuam usando o fallback `MagicListener`.
- **Novos efeitos e mecânicas:** AOE ao redor do conjurador, salto de raio entre alvos, limpeza de efeitos negativos, modificadores nativos de status para combate/mineração, projéteis configuráveis (`Server/ProjectileConfigs/RuneCore/`) e totens implantáveis.
- **Base atualizada:** Hytale `0.9.0` (pré-release; a partir de `0.9.0-pre.2+`) e Java 27.

### Recursos principais

- **20 Elementos:** Divididos em níveis Básico, Avançado, Instável e Químico.
- **API Modular:** Registro direto de essências, feitiços e efeitos de status.
- **Efeitos de Status Persistentes:** Sistema de ticks de buff/debuff com lógica integrada ao mundo.
- **Gerenciamento de Recursos:** Rastreamento de mana, stamina e atributos customizados.
- **Grimório e runas:** 25 feitiços, 9 grimórios temáticos craftáveis + grimório legado, 46 runas (27 de núcleo, 11 de suporte e 8 passivas) e comando admin `/grimoire demo [stop]`.
- **RuneAlchemy/Itemization:** Cajado Arcano encantável, 8 afixos em 3 ranks, Tiers I–III, pools de afixo, 5 augments e Bancada de Encantamento.
- **Magia no mundo:** 4 artefatos, 4 runas de mundo e o Altar Rúnico com rituais e recarga de artefatos.
- **Estações de crafting:** Mesa de Alquimia, `Workbench`, Bancada de Habilidades, Bancada de Encantamento e Altar Rúnico (detalhes e receitas em [Mesas, bancadas e o Altar Rúnico](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#mesas-bancadas-e-o-altar-rúnico)).

Para detalhes mecânicos de cada elemento, veja [**ELEMENTS-PTBR.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/ELEMENTS-PTBR.md).

### Visão geral

O RuneCore expande a base nativa do Hytale em um motor modular para interações elementais, efeitos de status, atributos customizados de RPG e receitas de alquimia. O mod oferece tanto mecânicas diretas quanto uma API extensível para integração de outros mods.

---

## Instalação e requisitos

> **Requisitos**
> - **Hytale:** 0.9.0 pré-release, a partir de **0.9.0-pre.2+** (o projeto tem como alvo Hytale 0.9.0 e Java 27).
> - **Java 27:** necessário apenas para compilar do código ou rodar as tasks Gradle.
> - **Python 3 + Pillow/numpy:** necessário apenas para regenerar assets/ícones (o mod em si não tem dependência extra em runtime).

### Instalar

1. Coloque o JAR do RuneCore na pasta `Mods` do Hytale.
2. Inicie o Hytale e entre em um mundo.
3. Crie um grimório temático ou sua primeira runa na Workbench e siga o [Guia do jogador](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#guia-do-jogador-do-primeiro-feitiço-ao-altar).

> **Nota:** Feche o jogo antes de compilar do código
> A task `deploy` usa cópia atômica, mas compilar com o jogo fechado continua sendo mais seguro: o Hytale monitora a pasta `Mods` e pode recarregar o mod enquanto um JAR está sendo substituído.

### Configuração de build e ferramentas

Configure os caminhos locais antes de compilar:

### `local.properties`
```properties
hytale.assets.path=/caminho/para/Hytale/install/pre-release/package/game/latest/Assets.zip
hytale.mods.dest=/caminho/para/Hytale/UserData/Mods/
# Opcional: usa a API do servidor instalado em vez de libs/HytaleServer.jar
hytale.server.jar=/caminho/para/Hytale/install/pre-release/package/game/latest/Server/HytaleServer.jar
```

O projeto usa **Hytale 0.9.0** (pré-release; a partir de **0.9.0-pre.2+**) e o toolchain **Java 27** do Gradle. Evite fixar `org.gradle.java.home` em um caminho específico da máquina; instale o JDK 27 e o Gradle o selecionará. Se o Gradle não detectar o JDK 27 automaticamente, informe o caminho:
`./gradlew build deploy -Porg.gradle.java.installations.paths=/caminho/para/jdk27`.

### Comandos de Build
- **Build + Deploy (recomendado):** `./gradlew build deploy`
- **Compilar Jar:** `./gradlew jar`
- **Testes:** `./gradlew test`
- **Assets de grimório:** `python3 scripts/generate_grimoires.py` (use `--global-mode uncraftable|craftable|delete` para mudar a política do item legado)
- **Verificar assets de grimório:** `python3 scripts/generate_grimoires.py --check`
- **Versão da Engine:** `./gradlew hytaleVersion`
- **Extrair Schemas:** `./gradlew generateSchemas`
- **Validar Assets:** `./gradlew validateAssets`
- **Validar Prefabs:** `./gradlew validatePrefabs`

Para testar outra instalação, sobrescreva o JAR do servidor:
`./gradlew -Phytale.server.jar=/caminho/para/Server/HytaleServer.jar test jar`

---

## Guia do jogador: do primeiro feitiço ao altar

O caminho mais curto entre “instalei o RuneCore” e uma preparação arcana completa. Não precisa seguir os passos em ordem, mas é assim que as peças se conectam.

### 1. Colete essências elementais

Criaturas derrotadas têm **25%** de chance-base de dropar essências elementais. Cada elemento tem suas criaturas de origem e seu ícone — veja a [tabela de loot](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções) completa.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="48" alt="Essência do Fogo">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="48" alt="Essência da Água">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="48" alt="Essência da Terra">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="48" alt="Essência do Vento">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="48" alt="Essência do Gelo">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="48" alt="Essência do Trovão">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="48" alt="Essência da Vida">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="48" alt="Essência das Sombras">
</p>

> **Essências só de crafting:** **Essência do Tempo** (`Ingredient_Time_Essence`) é craftada na `Workbench` (`Workbench_Crafting`) com 1 Éter + 1 Mente + 1 Cristal. **Essência de Ácido** (`Ingredient_Acid_Essence`) é craftada lá com 1 Veneno + 1 Água. As duas usam só essências dropadas e mantêm acessíveis as runas e augments de Tempo.

### 2. Prepare suas primeiras poções

Poções são craftadas na **Mesa de Alquimia** com um Frasco de Vidro (`Potion_Empty`) + uma essência elemental + um material secundário (tempo-base de crafting: 4 segundos). Todas as receitas estão em [Receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#poções-na-mesa-de-alquimia).

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Speed.png" height="48" alt="Poção de Velocidade">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Regeneration.png" height="48" alt="Poção de Regeneração">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Poison.png" height="48" alt="Poção de Veneno">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Strength.png" height="48" alt="Poção de Força">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Fire_Resistance.png" height="48" alt="Poção de Resistência ao Fogo">
</p>

### 3. Escolha um grimório temático

Cada um dos nove grimórios temáticos é craftado na Workbench em 3 segundos com 2 essências primárias + 1 Essência da Mente + 1 essência secundária. Juntos cobrem os 25 feitiços sem duplicatas. Escolha a fantasia que combina com você e abra a página dela em [Os 25 feitiços](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#os-25-feitiços).

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" height="48" alt="Grimório de Fogo">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" height="48" alt="Grimório de Gelo">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" height="48" alt="Grimório do Trovão">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" height="48" alt="Grimório de Veneno">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" height="48" alt="Grimório do Vento">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" height="48" alt="Grimório da Terra">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" height="48" alt="Grimório da Vida">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" height="48" alt="Grimório do Vazio">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.png" height="48" alt="Grimório das Sombras">
</p>

### 4. Monte uma linha de runas

Encaixe uma **runa de núcleo** e até **duas runas de suporte** na Bancada de Habilidades (`Bench_Abilities`) e use `Ability2`/`Ability3` segurando uma arma. Runas passivas funcionam em slots de suporte ou guardadas na `RuneBag`, até `maxPassiveRunes` (padrão 8) em `runecore-config.json`.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="48" alt="Runa Ember">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="48" alt="Runa Venom">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="48" alt="Runa Frost">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png" height="48" alt="Runa Ward">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png" height="48" alt="Runa Empower">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png" height="48" alt="Runa Passiva Arcane">
</p>

> **Primeira vez?** Comece com `Ember` (fogo) ou `Frost` (gelo) e adicione `Empower` para +35% de dano em habilidades com `Damage`. A cobertura completa está em [46 runas](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#46-runas-modele-seu-feitiço).

### 5. Conjure os 25 feitiços

Clique com o botão direito segurando um grimório para conjurar o feitiço selecionado. Use `/grimoire list` para abrir o seletor visual ou `/switchspell` para alternar. Cada feitiço do seletor abaixo usa o ícone existente da runa correspondente, além de custo e recarga.

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="48" alt="Runa Ember">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="48" alt="Runa Venom">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="48" alt="Runa Frost">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" height="48" alt="Runa Vital">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" height="48" alt="Runa Tempest">
</p>

### 6. Aprimore um Cajado Arcano

Craft o **Cajado Arcano** standalone na Workbench (3 Mente + 2 Cristal + 2 Cobalt Bar), depois abra a **Bancada de Encantamento** (`OpenItemizationBench`) para adicionar afixos, sortear novamente valores, subir ranks ou avançar de tier. Cajados novos recebem afixos sorteados ao serem craftados, do Tier I ao Tier III.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png" height="48" alt="Cajado Arcano">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Enchanting_Bench.png" height="48" alt="Bancada de Encantamento">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_AddAffix.png" height="48" alt="Augment: Adicionar Afixo">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollAffix.png" height="48" alt="Augment: Trocar Afixo">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeTier.png" height="48" alt="Augment: Subir Tier">
</p>

### 7. Desperte o Altar Rúnico

Craft quatro **Artefatos** para poderes de clique direito, coloque um **Altar Rúnico** (2 Metal + 2 Cristal + 2 Terra, Workbench, 4s) e leve **Runas de Mundo** ao altar para grandes rituais elementais. Ofereça um Artefato ao altar para renovar a recarga dele.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_EmberHeart.png" height="48" alt="Coração de Brasa">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_FrostSigil.png" height="48" alt="Sigilo de Gelo">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_GaleFeather.png" height="48" alt="Pena de Vendaval">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_VoidEye.png" height="48" alt="Olho do Vazio">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Ember.png" height="48" alt="Runa de Mundo da Brasa">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_RuneAltar.png" height="48" alt="Altar Rúnico">
</p>

---

## Mesas, bancadas e o Altar Rúnico

| Estação | Tipo / acesso | O que faz / receitas |
| :--- | :--- | :--- |
| **Mesa de Alquimia** (`Alchemy Bench`) | Nativa do Hytale | Cria as poções de [Essências, loot e receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções) (frasco + essência + material secundário; 4s base). |
| **Bancada de Trabalho** (`Workbench` / `Workbench_Crafting`) | Nativa do Hytale | 9 grimórios temáticos (3s), 46 runas (2s), Cajado Arcano (3s), 5 augments (2s), 4 artefatos + 4 runas de mundo (2s), Bancada de Encantamento (4s) e Altar Rúnico (4s); sem conhecimento. |
| **Bancada de Habilidades** (`Bench_Abilities`) | Nativa do Hytale | Encaixe de runas de núcleo/suporte; passivas também ficam ativas na `RuneBag` até `maxPassiveRunes`. |
| **Bancada de Encantamento** (`RuneCore_Enchanting_Bench`) | Craftável na `Workbench` (4s): 2 Metal + 2 Cristal + 2 Mente | Bloco próprio (`Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel` + textura + ícone) que abre a interface nativa de Itemization (`OpenItemizationBench`) para afixos, augments e upgrades de tier. |
| **Altar Rúnico** (`RuneCore_RuneAltar`) | Craftável na `Workbench` (4s): 2 Metal + 2 Cristal + 2 Terra | Bloco próprio (`Blocks/RuneAltar.blockymodel` + textura + ícone): consome Runas de Mundo em rituais (4s de recarga por altar) ou renova a recarga de um Artefato. |

Os ícones de RuneAlchemy e magia no mundo estão nas galerias acima (`icons/runealchemy/` e `icons/worldmagic/`). Os modelos da Bancada de Encantamento e do Altar Rúnico usam atlas procedurais por face 512×512 em proporções de bancadas nativas (~64×52×34 e ~70×67×41,25 unidades efetivas com `CustomModelScale: 0.5`), com volumes sólidos sem faces coplanares no altar e retângulos UV top-left sem espelhamento, mantendo o hitbox `Bench_Alchemy` e as interações. Os modelos/texturas próprios ficam em `Common/Items/Itemization/`, `Common/Items/World/`, `Common/Items/Grimoires/`, `Common/Items/Runes/`, `Common/VFX/Projectiles/` e `Common/Blocks/` (além dos configs/modelos de projétil em `Server/Models/Projectiles/RuneCore/`).

---

## Os 25 feitiços

Os 25 feitiços são divididos em nove grimórios temáticos: os quatro feitiços originais (`fireball`, `toxic_bolt`, `frost_bolt`, `mend`), treze feitiços da expansão e oito de fantasia trazem projéteis, campos persistentes, cones, invocações e teleporte. Cada feitiço do seletor abaixo reutiliza o PNG usado no jogo para a runa correspondente, ao lado do ícone do grimório temático. Nenhuma arte nova de feitiço é gerada.

### Seletor de feitiços

| Ícone | Feitiço | Grimório | Custo | Recarga | Efeito |
| :---: | :--- | :--- | :--- | :---: | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" alt="Fireball" height="44"> | **Fireball** `fireball` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fogo** | 20 mana + 1 Fogo | 2,0s | Lança um projétil fireball cabeça de dragão (modelo próprio, som de lançamento, explosão de chamas): dano de fogo 15 + queimadura (5s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" alt="Toxic Bolt" height="44"> | **Toxic Bolt** `toxic_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" alt="Poison Grimoire" height="28"> **Veneno** | 15 mana + 1 Veneno | 1,5s | Lança um dardo tóxico de ferrão de vespa (modelo amarelo/roxo próprio, silvo/impacto): dano 6 + `Poison_T1` real (7s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" alt="Frost Bolt" height="44"> | **Frost Bolt** `frost_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 18 mana + 1 Gelo | 1,75s | Lança um projétil cometa de neve azul (modelo 3D próprio, núcleo com floco de neve e cauda de cristais de gelo): dano de gelo 8 + congelamento (1,5s) + frio (4s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" alt="Mend" height="44"> | **Mend** `mend` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 20 mana + 1 Vida | 3,0s | Autocentrado: cura instantânea + regeneração. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" alt="Entangling Roots" height="44"> | **Entangling Roots** `entangling_roots` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 18 mana + 1 Terra | 3,0s | Prende o alvo no lugar por 5s com trava real de movimento a até **32m** e VFX de trança de raízes ancorada no chão (rangido e fibras estalando). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" alt="Toxic Spores" height="44"> | **Toxic Spores** `toxic_spores` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" alt="Poison Grimoire" height="28"> **Veneno** | 18 mana + 1 Veneno | 2,25s | Praga de esporos (DoT) por 8s com nuvem fúngica âmbar/verde pulsante e estalos nos ticks de dano. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" alt="Lightning Shock" height="44"> | **Lightning Shock** `lightning_shock` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" alt="Lightning Grimoire" height="28"> **Trovão** | 20 mana + 1 Trovão | 2,5s | Dano elétrico instantâneo + atordoamento elétrico (3s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" alt="Ice Lance" height="44"> | **Ice Lance** `ice_lance` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 18 mana + 1 Gelo | 2,25s | Lança uma lança de gelo facetada longa (modelo 3D cristalino próprio com aletas de gelo): dano de gelo 10 + congelamento (3s) + frio (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" alt="Wind Blade" height="44"> | **Wind Blade** `wind_blade` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" alt="Wind Grimoire" height="28"> **Vento** | 15 mana + 1 Vento | 1,5s | Lança uma meia-lua cortante turquesa em camadas (modelo 3D próprio com gume brilhante): dano de vento 8 + empurrão + lentidão (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" alt="Corruption Orb" height="44"> | **Corruption Orb** `corruption_orb` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" alt="Void Grimoire" height="28"> **Vazio** | 22 mana + 1 Vazio | 2,75s | Lança um orbe olho do vazio (modelo 3D próprio em obsidiana com pupila magenta luminosa): dano 6 + corrupção real (DoT de 8s) com ecos violetas periódicos. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" alt="Healing Aura" height="44"> | **Healing Aura** `healing_aura` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 25 mana + 1 Vida | 3,5s | Autocentrado: cura instantânea + aura de cura verde/dourada respirante (10s) com anéis pulsantes e sino suave. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" alt="Vulnerable Mark" height="44"> | **Vulnerable Mark** `vulnerable_mark` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.png" alt="Shadow Grimoire" height="28"> **Sombras** | 16 mana + 1 Sombra | 3,0s | Marca o alvo: mais dano físico e elemental recebido (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" alt="Healing Totem" height="44"> | **Healing Totem** `healing_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 25 mana + 1 Vida | 5,0s | Implanta um campo de totem de cura persistente do servidor por 10s: cura aliados próximos a cada pulso com santuário turquesa/dourado e sons de sino. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" alt="Slowness Totem" height="44"> | **Slowness Totem** `slowness_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 20 mana + 1 Terra | 4,5s | Implanta um campo de totem de lentidão persistente do servidor por 10s: desacelera inimigos em 5m com névoa espectral roxa baixa e bolhas abafadas. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" alt="Chain Lightning" height="44"> | **Chain Lightning** `chain_lightning` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" alt="Lightning Grimoire" height="28"> **Trovão** | 24 mana + 2 Trovão | 4,0s | Choque no alvo + salto para até 2 inimigos próximos (5m) com dano, atordoamento e arcos horizontais azul-violeta (sempre conjurador→alvo primário) com estalos distintos por salto; aliados são ignorados. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" alt="Frost Nova" height="44"> | **Frost Nova** `frost_nova` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 22 mana + 1 Gelo | 3,5s | Autocentrado: nova de 5m com dano de gelo 6 + congelamento (2s) + lentidão (5s), filtrada só para inimigos (aliados são ignorados). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" alt="Purify" height="44"> | **Purify** `purify` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 20 mana + 1 Vida | 4,0s | Autocentrado: cinzas escuras se desfazendo num anel claro, limpa efeitos negativos, cura 4 e aplica regeneração (5s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" alt="Tornado" height="44"> | **Tornado** `tornado` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" alt="Wind Grimoire" height="28"> **Vento** | 28 mana + 2 Vento | 5,0s | Tornado ancorado no mundo (5,5m) por 5s: puxão/dano inicial e depois puxão, dano e fraqueza periódicos; ignora aliados. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" alt="Blizzard" height="44"> | **Blizzard** `blizzard` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Gelo** | 30 mana + 2 Gelo | 5,5s | Nevasca de 6,5m por 6s: dano de gelo, lentidão e pulsos de congelamento periódicos só em inimigos. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" alt="Thorns" height="44"> | **Thorns** `thorns` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 20 mana + 1 Terra | 4,5s | Aura de espinhos autocentrada por 10s: resistência, dano/raiz periódicos em inimigos a 4m e pequena cura no conjurador. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" alt="Vine Prison" height="44"> | **Vine Prison** `vine_prison` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Terra** | 24 mana + 2 Terra | 4,5s | Prende o alvo e inimigos próximos num campo de vinhas de 4,5m por 4s com dano inicial e periódico. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" alt="Fire Trap" height="44"> | **Fire Trap** `fire_trap` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fogo** | 22 mana + 1 Fogo | 4,0s | Coloca uma armadilha armada por 8s na posição do alvo; o primeiro inimigo a 2,4m dispara explosão de 4,5m com dano alto e queimadura (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" alt="Flamethrower" height="44"> | **Flamethrower** `flamethrower` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fogo** | 24 mana + 1 Fogo | 4,5s | Canal autocentrado de 3s: varre um cone de 8,5m a cada 0,2s com partículas de fogo, dano e queimadura curta em inimigos. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" alt="Summon" height="44"> | **Summon** `summon` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Vida** | 30 mana + 1 Vida | 10,0s | Autocentrado: alterna 2 familiares nativos distintos por conjuração, começando por `Spirit_Root` + `Wraith` e cobrindo `Wolf_White`, `Kweebec_Razorleaf`, `Golem_Crystal_Thunder`, `Skeleton` e `Zombie` (atitude amigável definida para o conjurador). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" alt="Void Portal" height="44"> | **Void Portal** `void_portal` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" alt="Void Grimoire" height="28"> **Vazio** | 26 mana + 1 Vazio | 6,0s | Autocentrado: abre VFX de portal e teleporta o conjurador ~9m na direção da mira com queda lenta (3s). |

### Nove grimórios temáticos

Os nove grimórios temáticos craftáveis (o legado `RuneCore_Grimoire` mantém a arte vanilla roxa):

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" height="48" alt="Grimório de Fogo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" height="48" alt="Grimório de Gelo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" height="48" alt="Grimório do Trovão"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" height="48" alt="Grimório de Veneno"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" height="48" alt="Grimório do Vento"> |
| **Fogo** | **Gelo** | **Trovão** | **Veneno** | **Vento** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" height="48" alt="Grimório da Terra"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" height="48" alt="Grimório da Vida"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" height="48" alt="Grimório do Vazio"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.png" height="48" alt="Grimório das Sombras"> | |
| **Terra** | **Vida** | **Vazio** | **Sombras** | |

Os PNGs da galeria ficam em `icons/grimoires/` (cópias dos ícones em `Common/Icons/Items/RuneCore/Grimoires/`), as texturas 64×64 em `Common/Items/Grimoires/` e os emblemas vetoriais em `icons/grimoires/*.svg`; uma folha de contato combinada é gerada em `icons/gallery/gallery_grimoires.png`.

Fontes vetoriais: [Fogo](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.svg) · [Gelo](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.svg) · [Trovão](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.svg) · [Veneno](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.svg) · [Vento](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.svg) · [Terra](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.svg) · [Vida](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.svg) · [Vazio](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.svg) · [Sombras](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.svg).

O RuneCore traz **nove grimórios temáticos** craftáveis na `Workbench` (3s, sem conhecimento) com a interação nativa `RuneCore_CastGrimoire` e o mesmo fluxo de seleção persistente, seletor visual e `/grimoire demo` do grimório legado. Cada um dos 25 feitiços pertence a exatamente um grimório temático (listas disjuntas; nenhum feitiço é perdido), e cada receita usa **2× essência do elemento principal + 1× Essência da Mente + 1× essência secundária temática** (4 essências no total, coerente com o custo do legado):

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

O **grimório universal legado (`RuneCore_Grimoire`, 2 Mente + 1 Luz + 1 Sombra)** é mantido para saves existentes e continua registrado como `runecore_grimoire` com todos os 25 feitiços. Por padrão, `scripts/generate_grimoires.py --global-mode uncraftable` mantém o JSON do item mas remove sua `Recipe`, então itens já salvos continuam funcionando enquanto novos jogadores craftam os temáticos. `--global-mode craftable` restaura a receita antiga; `--global-mode delete` remove completamente o JSON do item legado (destrutivo: saves existentes com ele perderão o item — faça backup e avise os jogadores antes).

### Comandos, seleção e demo admin

Segure e clique com o botão direito para conjurar; use `/switchspell` para alternar entre os feitiços registrados desse grimório (todos os 25 no grimório legado), ou use o comando pesquisável `/grimoire` para escolher um. `/grimoire list` abre o seletor visual nativo por padrão, destaca o feitiço ativo e salva a escolha no mesmo `PlayerDataComponent` persistente; `/grimoire list --text [filtro]` (alias `--chat`) mantém a lista textual no chat, e `/grimoire list --text --query=frost` / `/grimoire list frost --text` filtra essa lista. `/grimoire select` sem id abre o seletor, enquanto `/grimoire select chain_lightning`, `/grimoire select --query=fireball`, `/grimoire 7`, `/grimoire search gelo`, `/grimoire current`, `/grimoire next|prev|previous` e o atalho direto continuam funcionando com autocompletar por id de feitiço. Cada seleção informa o feitiço ativo, a posição e o custo/recarga no idioma do jogador. Um jogador novo começa **sem feitiço selecionado**: conjurar antes de escolher mostra uma mensagem localizada indicando `/grimoire list` e `/grimoire select` em vez de conjurar `fireball` ou falhar por essências ausentes; os requisitos de essência continuam sendo cobrados após selecionar, com nome localizado do item e quantidades. `/grimoire next` e `/switchspell` iniciam no primeiro feitiço, `/grimoire prev` inicia no último, e seleções explícitas (incluindo o slot 1) persistem; índice legado `0` continua sem seleção, enquanto índices legados não zero são preservados. Cada conjuração valida mana, essências, alvo (quando necessário) e cooldown; o feedback de conjuração carrega `localizedMessage` (`CastResult.toMessage()`) com fallback em texto simples. **Demo de teste admin:** segurando um grimório, um admin (grupo `hytale:Admin`, dono do singleplayer ou permissão `runecore.grimoire.demo`) pode usar `/grimoire demo` para percorrer a lista do grimório em mãos na ordem (os 25 no grimório legado), 1s cada, como override temporário que nunca altera a seleção salva. Um banner localizado claro na HUD e mensagens no chat nomeiam o feitiço atual do demo; clique com o botão direito com o grimório conjura manualmente pela rotina normal de alvo/mira e pelo `CommandBuffer` da interação, sem custo de mana/essência e sem cooldown. `/grimoire demo stop` encerra o ciclo. O demo nunca auto-dispara: cada passo de 1s permite no máximo 4 conjurações manuais, só existe um ciclo ativo por jogador, e projéteis/invocações criados pelo demo são rastreados e removidos ao parar, concluir ou sair. Snapshots pré-demo também restauram o modelo do jogador/alvos, removem efeitos e buffs de tick adicionados durante o demo, reparam mudanças indevidas de visibilidade, cancelam teleportes pendentes do demo e mantêm uma guarda leve de modelo a cada tick para que a troca rápida de 1s não deixe o personagem invisível ou sem modelo; cooldowns normais e seleções salvas de grimório ficam intactos.

### Notas técnicas, comandos e geradores

- **Gerador de grimórios temáticos:** `scripts/generate_grimoires.py` copia e recolore o ícone global e a textura 64×64 do grimório para nove ícones/texturas temáticos distintos além de emblemas SVG (`icons/grimoires/`), grava JSONs de itens craftáveis em `Server/Item/Items/Custom/Grimoires/`, regenera `GrimoireThemes.java` (listas de feitiços legada + nove temas) e atualiza nomes/descrições EN/PT em `server.lang`. É determinístico/idempotente: edite `THEMES` e rode `python3 scripts/generate_grimoires.py`; verifique em CI com `python3 scripts/generate_grimoires.py --check`. `--global-mode uncraftable|craftable|delete` controla o item legado `RuneCore_Grimoire`. A arte-base está versionada em `scripts/assets/grimoires/` e pode ser sobrescrita com `--source-icon`/`--source-texture`. **Gerador de assets de projétil:** `scripts/generate_projectile_assets.py` gera deterministicamente os seis projéteis 3D `.blockymodel`, seus atlas UV por face 512×512 (1 pixel de atlas por pixel de modelo), previews 192×192 (`icons/projectiles/`) e a folha de contato `icons/gallery/gallery_projectiles.png`; verifique divergências com `python3 scripts/generate_projectile_assets.py --check`. Os modelos são autorados em unidades 4× e renderizados na escala nativa 0.25 via `UseModelScale`, com hitbox e escala das partículas compensadas em 4×; a frente é `-Z`, `SpawnOffset` é `(0, -0.2, -0.5)` e `SpawnRotationOffset` é zero.
- **Comando de demo admin:** `/grimoire demo [stop]` é restrito a admins e apenas a itens grimório. Reutiliza o fluxo normal de conjuração do grimório (incluindo o `CommandBuffer` da interação nativa para projéteis), mantém o feedback localizado EN/PT na HUD/chat e aplica limites/limpeza próprios do demo em vez de cooldowns normais. Ao parar/concluir/sair/reiniciar rápido, restaura o modelo do jogador/alvos e remove efeitos/buffs de tick adicionados durante o demo (inclusive VFX de modelo/visibilidade), cancela teleportes pendentes do demo e mantém seleções salvas de grimório intactas; `void_portal` viaja na horizontal para que olhar para baixo não enterre o personagem. Veja a seção do Grimório acima e os documentos de API para detalhes.
- **Apresentação por feitiço:** os VFX/áudio aprovados ficam centralizados em `SpellArt` (conjurações e ticks de efeito), `FantasySpellEffects`, `TotemEffects`, `CoreEffects` e nos configs/modelos de projétil, sem mudar dano, custos, recargas ou alvos. Pistas visuais incluem fireball cabeça de dragão, dardo de vespa, cometa de neve, pulso do coração no `mend`, trança de raízes no chão, nuvem fúngica pulsante, relâmpago vertical azul-branco com trovão, lança de gelo facetada, meia-lua turquesa, olho do vazio, círculo de cura respirante, selo vermelho rachado, santuário turquesa, pântano espectral roxo, arcos azul-violeta, coroa de cristais radial, cinzas do `purify`, funil de detritos, frente branca de nevasca, manto de espinhos, gaiola de trepadeiras, brasa da armadilha, cone de fornalha, dois selos/notas na invocação e rasgo de eclipse na origem/destino do `void_portal`. Variantes de runa reutilizam a arte do feitiço correspondente.
- **Mapeamento de status da HUD:** os slots usam ícones nativos/equivalentes existentes do Hytale em `StatusEffects.ui`, nunca nomes puros de feitiços. `HudStatusResolver` mapeia `RuneCore_FrostNova`/`Freeze`/`Ability_Frost_Freeze` para **Frozen** nativo, `Ability_Frost_Slow`/`Slow` para Slowness, `Flame_Staff_Burn` para Burn, `Hazard_Electric_Stun` para Electrified, `RuneCore_HealingAura` para Regeneration, `RuneCore_SporeBlight`/`RuneCore_Corruption` para Poison, e oculta marcadores internos (`RuneCore_Purify`, `RuneCore_Mark`, `RuneCore_Windstrike`, Root) e efeitos desconhecidos em vez de mostrar nomes de fallback. Ícones são deduplicados, efeitos desconhecidos não enviam seletores ausentes, efeitos persistidos são resolvidos via `EffectControllerComponent` após reload, e feedback de demo/cast fica no banner/chat separado.
- Os 8 feitiços de fantasia são campos/cones/invocações/teleporte persistentes na thread do mundo em `FantasySpellEffects`. Campos ticam via `ActiveBuff`/`EffectTickSystem` em posições capturadas, respeitam o multiplicador nativo de `Duration` e o metadado `AoeScale`, e usam o filtro de aliados de `SpellArea`. `flamethrower`, `thorns`, `summon` e `void_portal` são autocentrados; os demais novos feitiços exigem alvo.
- `healing_totem` e `slowness_totem` são campos persistentes de `TotemEffects` no tick system do conjurador (pulsos, filtro aliado/inimigo, limpeza no despawn) em vez de depender da cadeia nativa de projétil deployable.
- `summon` usa `NPCPlugin.spawnNPC` com rotação de `SummonRoster` cobrindo `Spirit_Root` (espírito), `Wraith`/`Skeleton`/`Zombie` (mortos-vivos) e papéis de fera/natureza/elemental; vincula a posse por `NPCOwner.setOwner` e define `Attitude.FRIENDLY` no `WorldSupport` da invocação. `void_portal` usa o componente `Teleport` do Hytale para jogadores com fallback de transform direto para outras entidades; o deslocamento é achatado na horizontal (olhar para baixo/cima não teleporta para baixo da terra/vazio) e um teleporte já pendente não é empilhado por conjurações rápidas do demo.
- Projéteis usam os configs próprios em `Server/ProjectileConfigs/RuneCore/`: `RuneCore_Fireball`, `RuneCore_Toxic_Bolt`, `RuneCore_Frost_Bolt`, `RuneCore_Ice_Lance`, `RuneCore_Wind_Blade` e `RuneCore_Corruption_Orb`, com modelos/texturas próprios em `Common/VFX/Projectiles/` e `Server/Models/Projectiles/RuneCore/`, além de partículas nativas de trilha/impacto e sons de lançamento/impacto. Os seis modelos são assets 3D multi-caixa com atlas UV por face, gerados em unidades 4× e renderizados na escala nativa 0.25 (`UseModelScale`), cabem nos hitboxes preservados, apontam para `-Z` e usam `SpawnOffset` frontal explícito `(0, -0.2, -0.5)` com `SpawnRotationOffset` zero; `ProjectileAssetContractTest` protege atlas, bounds, paletas, offsets e payloads de gameplay. `RuneCore_Corruption` e `RuneCore_SporeBlight` são assets de efeito custom dedicados (os antigos overrides `Poison.json`/`Burn.json` foram removidos); a aplicação de status por projétil usa a interação nativa segura com controller.
- O `RuneCore_Grimoire` legado e todos os grimórios temáticos usam a interação nativa `RuneCore_CastGrimoire` (`Root_RuneCore_Grimoire_Cast`), que fornece o `CommandBuffer` necessário ao `ProjectileModule.spawnProjectile`. Outros livros/grimórios continuam usando o `MagicListener`, e feitiços de projétil têm fallback de efeito direto quando conjurados fora de uma interação.
- Feitiços de projétil podem ser disparados sem alvo na mira (aponte para o chão/ar). Feitiços autocentrados usam o conjurador; os demais exigem um alvo válido dentro do alcance.
- `purify` remove status negativos nativos e do RuneCore (veneno, queimadura, raízes, congelamento, atordoamento, lentidão, fraqueza, vulnerabilidade, corrupção, marca, sangramento, cegueira etc.) e cancela os buffs internos correspondentes.

### Projéteis de feitiço (modelos 3D)

Previews renderizados por software dos seis projéteis 3D próprios (`icons/projectiles/`, folha de contato em `icons/gallery/gallery_projectiles.png`). Os modelos são gerados em unidades 4× com atlas UV por face 512×512 (1 pixel de atlas por pixel de modelo) e renderizados em escala nativa 0.25 via `UseModelScale`, mantendo tamanho no mundo, hitboxes e escala das partículas; o eixo de frente é `-Z` com `SpawnOffset` `(0, -0.2, -0.5)` e `SpawnRotationOffset` zero.

| | | | | | |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Fireball.png" height="72" alt="Fireball — dragon-head flame projectile"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Toxic_Bolt.png" height="72" alt="Toxic Bolt — yellow/purple wasp-stinger dart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Frost_Bolt.png" height="72" alt="Frost Bolt — blue snow comet"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Ice_Lance.png" height="72" alt="Ice Lance — long faceted ice lance"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Wind_Blade.png" height="72" alt="Wind Blade — turquoise cutting crescent"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Corruption_Orb.png" height="72" alt="Corruption Orb — void eye with magenta pupil"> |
| **Fireball** | **Toxic Bolt** | **Frost Bolt** | **Ice Lance** | **Wind Blade** | **Corruption Orb** |

---

## 46 runas: modele seu feitiço

O RuneCore usa o sistema nativo de `Ability` do Hytale. As **46 runas atuais** (27 de núcleo, 11 de suporte e 8 passivas) têm **ícones vetoriais próprios** em `icons/runes/*.svg` (exportados como PNGs 64×64 organizados em `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` e `Common/Icons/Items/RuneCore/Passives/`) e usam as formas dos modelos nativos `Rune_Ability.blockymodel` e `Rune_Modifier.blockymodel` com texturas próprias em `Common/Items/Runes/Rune_Textures/RuneCore_*.png`. Os atlas 3D são gerados por `scripts/generate_rune_textures.py` (`--check` verifica drift) nos layouts UV nativos reais — `Rune_Ability` 64×64 com socket em `(32,0)` + overlay de brilho em `(4,38)`, e `Rune_Modifier` 96×32 com socket em `(32,0)` + overlay em `(58,0)` — preservando os ícones SVG/PNG. A galeria de ícones está logo abaixo e a tabela de referência cobre todas as 46 runas. Todos os itens RuneCore declaram um contrato de animação nativo: runas, augments, artefatos e runas de mundo usam `Item`, o Cajado Arcano usa `Staff`, grimórios usam `Spellbook` com o `DroppedItemAnimation` nativo, Bancada de Encantamento e Altar Rúnico usam `Block`, e o template de poção arremessável usa `Item` explicitamente para a animação de arremesso.

### Ícones de runa e arte-fonte

As 46 runas atuais têm ícones vetoriais próprios em `icons/runes/*.svg` (PNGs 64×64 organizados em `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` e `Common/Icons/Items/RuneCore/Passives/`) e texturas próprias em `Common/Items/Runes/Rune_Textures/`. São 27 runas de núcleo, 11 de suporte e 8 passivas; cada nome na galeria linka para o SVG original.

**Runas de núcleo (27):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="48" alt="Ember (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="48" alt="Venom (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" height="48" alt="Vital (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="48" alt="Frost (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png" height="48" alt="Storm (Núcleo)"> |
| [**Ember (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ember.svg) | [**Venom (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venom.svg) | [**Vital (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vital.svg) | [**Frost (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frost.svg) | [**Storm (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Storm.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png" height="48" alt="Ward (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" height="48" alt="Tempest (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" height="48" alt="Glacier (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" height="48" alt="Bramble (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" height="48" alt="Vine (Núcleo)"> |
| [**Ward (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ward.svg) | [**Tempest (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Tempest.svg) | [**Glacier (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Glacier.svg) | [**Bramble (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Bramble.svg) | [**Vine (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vine.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" height="48" alt="Cinder (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" height="48" alt="Inferno (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" height="48" alt="Beast (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" height="48" alt="Rift (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" height="48" alt="Roots (Núcleo)"> |
| [**Cinder (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cinder.svg) | [**Inferno (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Inferno.svg) | [**Beast (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Beast.svg) | [**Rift (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Rift.svg) | [**Roots (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Roots.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" height="48" alt="Spores (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" height="48" alt="Shock (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" height="48" alt="Lance (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" height="48" alt="Zephyr (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" height="48" alt="Corruption (Núcleo)"> |
| [**Spores (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Spores.svg) | [**Shock (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Shock.svg) | [**Lance (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Lance.svg) | [**Zephyr (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Zephyr.svg) | [**Corruption (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Corruption.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" height="48" alt="Aura (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" height="48" alt="Hex (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" height="48" alt="Sanctuary (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" height="48" alt="Mire (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" height="48" alt="Arc (Núcleo)"> |
| [**Aura (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Aura.svg) | [**Hex (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Hex.svg) | [**Sanctuary (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Sanctuary.svg) | [**Mire (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Mire.svg) | [**Arc (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Arc.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" height="48" alt="Nova (Núcleo)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" height="48" alt="Cleanse (Núcleo)"> |  |  |  |
| [**Nova (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Nova.svg) | [**Cleanse (Núcleo)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cleanse.svg) |  |  |  |

**Runas de suporte (11):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png" height="48" alt="Empower (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png" height="48" alt="Efficiency (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png" height="48" alt="Kindling (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png" height="48" alt="Extended (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png" height="48" alt="Frostbite (Suporte)"> |
| [**Empower (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Empower.svg) | [**Efficiency (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Efficiency.svg) | [**Kindling (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Kindling.svg) | [**Extended (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Extended.svg) | [**Frostbite (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frostbite.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png" height="48" alt="Overload (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png" height="48" alt="Accelerate (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png" height="48" alt="Cascade (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png" height="48" alt="Venomous (Suporte)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png" height="48" alt="Searing (Suporte)"> |
| [**Overload (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Overload.svg) | [**Accelerate (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Accelerate.svg) | [**Cascade (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cascade.svg) | [**Venomous (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venomous.svg) | [**Searing (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Searing.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png" height="48" alt="Channeling (Suporte)"> |  |  |  |  |
| [**Channeling (Suporte)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Channeling.svg) |  |  |  |  |

**Runas passivas (8):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png" height="48" alt="Arcane (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png" height="48" alt="Guardian (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png" height="48" alt="Battle (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png" height="48" alt="Aegis (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png" height="48" alt="Piercing (Passiva)"> |
| [**Arcane (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Arcane.svg) | [**Guardian (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Guardian.svg) | [**Battle (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Battle.svg) | [**Aegis (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Aegis.svg) | [**Piercing (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Piercing.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png" height="48" alt="Bulwark (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png" height="48" alt="Sorcery (Passiva)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png" height="48" alt="Executioner (Passiva)"> |  |  |
| [**Bulwark (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Bulwark.svg) | [**Sorcery (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Sorcery.svg) | [**Executioner (Passiva)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Executioner.svg) |  |  |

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

**Cobertura de feitiços por runas de núcleo:** as 6 runas de núcleo originais cobrem o conjunto elemental original, as 8 runas de fantasia (`Tempest`, `Glacier`, `Bramble`, `Vine`, `Cinder`, `Inferno`, `Beast`, `Rift`) conjuram os 8 feitiços de fantasia, e as 13 runas da expansão anterior (`Roots`, `Spores`, `Shock`, `Lance`, `Zephyr`, `Corruption`, `Aura`, `Hex`, `Sanctuary`, `Mire`, `Arc`, `Nova`, `Cleanse`) conjuram os 13 feitiços `rune_entangling_roots`, `rune_toxic_spores`, `rune_lightning_shock`, `rune_ice_lance`, `rune_wind_blade`, `rune_corruption_orb`, `rune_healing_aura`, `rune_vulnerable_mark`, `rune_healing_totem`, `rune_slowness_totem`, `rune_chain_lightning`, `rune_frost_nova` e `rune_purify` pelos payloads reais (incluindo projéteis e totens nativos).

**Como usar:** runas de núcleo são encaixadas na bancada de habilidades (`Bench_Abilities`) e usadas com `Ability2`/`Ability3` segurando uma arma; mana e cooldown são pagos pelo sistema nativo. Cada linha aceita 1 núcleo + até 2 suportes; suportes iguais empilham. Runas passivas ficam ativas nos slots de suporte ou guardadas na `RuneBag`, até `maxPassiveRunes` em `runecore-config.json` (padrão: 8 passivas únicas; `0` desliga); passivas nos slots têm prioridade sobre as da mochila.

Para testes, o comando nativo `/abilities give` entrega as runas de habilidade disponíveis. Testes de contrato (`RuneFunctionalityContractTest`, `PassiveRuneAssetsTest`) verificam todas as 27 conjurações de núcleo (root `Root_RuneCore_*` existente, feitiço de payload registrado e bindings `Damage`/`Duration`/`AoeScale`), todos os 11 requisitos de suporte contra keywords de núcleo e seus modificadores/OnHit, e todos os 8 ids de runas passivas em `AbilitySlots`/`RuneBag`. A `Bench_Abilities` nativa fornece as linhas de encaixe `Ability2`/`Ability3`; a Bancada de Encantamento usa `BenchBlock` + `OpenItemizationBench`, e novos cajados são rolados pelo `ItemRoller` nativo via `RuneAlchemyCraftingListener`. O arquivo de configuração fica no diretório de dados do plugin (`runecore-config.json`); reinicie o servidor após alterar `maxPassiveRunes`.

---

## RuneAlchemy e Encantamento

Craft o Cajado Arcano standalone, abra a interface nativa de Itemization na Bancada de Encantamento e modele sua build com afixos, augments e tiers. A referência completa de receitas, afixos e faixas de valores também está em [docs/RUNEALCHEMY-PTBR.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY-PTBR.md).

Ícones do equipamento encantável restante (Cajado Arcano), 5 augments e da Bancada de Encantamento. Os arquivos da galeria ficam em `icons/runealchemy/` (cópias dos PNGs reais em `Common/Icons/Items/RuneCore/RuneAlchemy/`).

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png" height="48" alt="Cajado Arcano"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_AddAffix.png" height="48" alt="Augment: Adicionar Afixo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollAffix.png" height="48" alt="Augment: Trocar Afixo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollValues.png" height="48" alt="Augment: Sortear Valores"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeRank.png" height="48" alt="Augment: Subir Rank"> |
| **Cajado Arcano** | **Augment: Adicionar Afixo** | **Augment: Trocar Afixo** | **Augment: Sortear Valores** | **Augment: Subir Rank** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeTier.png" height="48" alt="Augment: Subir Tier"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Enchanting_Bench.png" height="48" alt="Bancada de Encantamento"> |  |  |  |
| **Augment: Subir Tier** | **Bancada de Encantamento** |  |  |  |

> **Requer Hytale 0.9.0 (pré-release; a partir de 0.9.0-pre.2+) e Java 27.** Tabelas completas de receitas, afixos e faixas de valores em [docs/RUNEALCHEMY-PTBR.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY-PTBR.md).

O RuneCore usa o sistema nativo de **Itemization** do Hytale (`Server/Itemization/` e `Server/Item/Items/Custom/Itemization/`).

### Equipamentos encantáveis
| Item | ID do item | Receita (`Workbench`, 3s) |
| :--- | :--- | :--- |
| **Cajado Arcano** | `RuneCore_Weapon_Arcane_Staff` | 3 Mente + 2 Cristal + 2 Cobalt Bar |

O Cajado Arcano é o equipamento encantável restante do RuneCore e usa modelo/textura próprios em `Common/Items/Itemization/` e ícone editável em `Common/Icons/Items/RuneCore/RuneAlchemy/` (galeria em `icons/runealchemy/`). O modelo é gerado em proporções nativas de cajado (~139 unidades, raiz `R-Attachment` com sockets de origem) com atlas procedural por face 256×256 de retângulos UV top-left sem espelhamento por `scripts/generate_arcane_staff_assets.py` (`--check`). As 8 armaduras Arcanas/Ígneas e os dois gear sets foram removidos; o cajado é standalone e não recebe bônus de conjunto. Ele começa no **RuneCore Tier I** e sobe até o **Tier III**. Ao fabricar um Cajado Arcano novo, os slots são fotografados em `CraftRecipeEvent.Post`, o diff identifica o slot onde a saída apareceu depois de `giveOutput` e o `ItemRoller` nativo aplica o `RollProfile` `RuneCore_Roll_Arcane_T1/T2/T3` correspondente (1 afixo sorteado no T1; perfis T2/T3 sorteiam 2–5 afixos), com feedback localizado (`RuneAlchemyRolls` + `RuneAlchemyCraftingListener`). Equipamentos pré-existentes não itemizados nunca são selecionados. Os perfis `RuneCore_Roll_Ember_T1/T2/T3` permanecem definidos para compatibilidade, mas nenhum item atual os utiliza.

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

- `RuneCore_Pool_Arcane`: Arcane, Elemental, Warding, Spellward, Focus, Vitality (usado pelo Cajado Arcano).
- `RuneCore_Pool_Ember`: Ember, Elemental, Flameward, Warding, Spellward, Vitality, Focus (pool de compatibilidade; nenhum item atual o utiliza).

### Gear sets
Os dois gear sets (`RuneCore_Set_Arcane` e `RuneCore_Set_Ember`) foram removidos junto com as armaduras. O Cajado Arcano é standalone e não possui bônus de conjunto.

### Augments
| Item | Ação nativa | Receita (`Workbench`) |
| :--- | :--- | :--- |
| `RuneCore_Augment_AddAffix` | `AddAffix` — adiciona afixo aleatório do pool | 2 Mente + 1 Cristal + 1 Caos |
| `RuneCore_Augment_RerollAffix` | `RerollAffix` — troca afixo por outro da mesma categoria | 2 Caos + 1 Tempo + 1 Cristal |
| `RuneCore_Augment_RerollValues` | `RerollAffixValues` — sorteia novamente os valores | 2 Tempo + 1 Cristal + 1 Éter |
| `RuneCore_Augment_UpgradeRank` | `UpgradeAffixRank` — sobe o afixo para o próximo rank | 2 Éter + 1 Mente + 1 Cristal |
| `RuneCore_Augment_UpgradeTier` | `UpgradeItemTier` — avança para o próximo tier | 2 Metal + 1 Éter + 1 Cristal |

Cada augment é craftável na `Workbench` em 2s, sem conhecimento. Os cinco usam o modelo próprio compartilhado de relicário de cristal facetado `Common/Items/Itemization/RuneCore_Augment.blockymodel` (coleira/base douradas, autorado em unidades nativas de item na mão com raiz `R-Attachment`, base apoiada no pivô da mão, `Scale` 1.0 e retângulos UV top-left sem espelhamento; o atlas mantém densidade 4×) com cinco texturas procedurais distintas de atlas UV por face 256×256 e ícones correspondentes (galeria em `icons/runealchemy/`): Adicionar Afixo (azul/mais), Trocar Afixo (ametista/setas de troca), Sortear Valores (esmeralda/porcentagem), Subir Rank (brasa/chevrons de rank) e Subir Tier (violeta/estrela). São gerados deterministicamente por `scripts/generate_itemization_assets.py`; `--check` valida drift.

### Bancada de Encantamento
`RuneCore_Enchanting_Bench` é craftável na `Workbench` em 4s (2 Metal + 2 Cristal + 2 Mente), usa blockymodel próprio de bancada arcana, textura procedural 512×512 de atlas UV por face e ícone correspondente (`Common/Blocks/Itemization/RuneCore_Enchanting_Bench*`, galeria em `icons/runealchemy/`; base de madeira escura/ferro, pano roxo com runas, orbe de cristal brilhante, velas, tomos e sigilo no painel traseiro, com `CustomModelScale` 0.5) e declara explicitamente `Bench` + `BlockEntity.Components.BenchBlock` + `Interactions.Use` com `OpenItemizationBench`. Os visuais são gerados por `scripts/generate_itemization_assets.py` (`--check` valida drift). Ao usar, a bancada abre a interface nativa de Itemization; o Hytale valida slots, rank compatível com o tier, custo e materiais.

---

## Magia no mundo: artefatos, runas de mundo e o Altar Rúnico

Quatro artefatos portáteis, quatro oferendas de altar e um Altar Rúnico colocável transformam as essências coletadas em rituais de escala mundial.

Ícones dos 4 artefatos, 4 runas de mundo e do Altar Rúnico. Os arquivos da galeria ficam em `icons/worldmagic/` (cópias dos PNGs reais em `Common/Icons/Items/RuneCore/WorldMagic/`).

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_EmberHeart.png" height="48" alt="Coração de Brasa"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_FrostSigil.png" height="48" alt="Sigilo de Gelo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_GaleFeather.png" height="48" alt="Pena de Vendaval"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_VoidEye.png" height="48" alt="Olho do Vazio"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Ember.png" height="48" alt="Runa de Mundo da Brasa"> |
| **Coração de Brasa** | **Sigilo de Gelo** | **Pena de Vendaval** | **Olho do Vazio** | **Runa de Mundo da Brasa** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Frost.png" height="48" alt="Runa de Mundo do Gelo"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Storm.png" height="48" alt="Runa de Mundo da Tempestade"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Void.png" height="48" alt="Runa de Mundo do Vazio"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_RuneAltar.png" height="48" alt="Altar Rúnico"> |  |
| **Runa de Mundo do Gelo** | **Runa de Mundo da Tempestade** | **Runa de Mundo do Vazio** | **Altar Rúnico** |  |

A magia no mundo adiciona quatro **Artefatos** de uso com clique direito, quatro **Runas de Mundo** e o **Altar Rúnico (`RuneCore_RuneAltar`)** colocável. Artefatos são itens ativos portáteis com recarga por jogador; runas de mundo são oferendas consumidas em um altar para grandes rituais elementais; o altar também renova a recarga de um artefato quando ele é oferecido.

### Artefatos (clique direito, uso genérico de item)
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

**Como usar:** fabrique e coloque `RuneCore_RuneAltar` (2 Metal + 2 Cristal + 2 Terra, `Workbench`, 4s), depois use o bloco segurando uma Runa de Mundo para consumir uma runa e disparar seu ritual (recarga de 4s por altar, feedback localizado). Clicar com o botão direito em uma Runa de Mundo fora do altar apenas lembra o jogador de levá-la a um Altar Rúnico. Segurar um Artefato e usar o altar renova a recarga dele (`RuneCoreAltarInteraction` → `WorldMagicService.useAltar`); todos os acertos hostis dos rituais usam o filtro de aliados de `SpellArea`. O altar usa o modelo/textura próprios `Common/Blocks/RuneAltar.blockymodel`/`RuneAltar_texture.png` e um ícone gerado. Os artefatos e as runas de mundo usam modelos procedurais próprios e texturas por item em `Common/Items/World/`, gravados em unidades nativas de item na mão (raiz `R-Attachment`, pivô apoiado na base, `Scale` 1.0) com retângulos UV top-left sem espelhamento; o modelo do Altar Rúnico usa volumes sólidos embutidos sem faces coplanares (70×67×41,25 unidades efetivas, `CustomModelScale: 0.5`, preservando o hitbox `Bench_Alchemy` e as interações). O modelo, a textura e os nove ícones do altar são gerados por `scripts/generate_artifact_assets.py`. Todos os nove ícones ficam em `Common/Icons/Items/RuneCore/WorldMagic/` e na galeria `icons/worldmagic/`.

---

## Essências, loot e receitas de poções

As essências são o fio condutor do mod inteiro: criaturas dropam, a Workbench transforma em grimórios temáticos, runas, augments e magia do mundo, e a Mesa de Alquimia prepara 25 poções.

### Essências elementais

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Death_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Light_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Mind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Blood_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Chaos_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Aether_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Void_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Time_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Metal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Crystal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Poison_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Acid_Essence.png" height="48"> |

Criaturas possuem chance de dropar essências ao serem derrotadas por jogadores (taxa base: **25%**).

| Ícone | Essência | Mobs Origem |
| :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="32"> | **Fogo** | Emberwulf, Dragão de Fogo, Criaturas de Magma/Chama |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="32"> | **Terra** | Trork, Golem de Terra, Bisão, Tartaruga, Toupeira |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="32"> | **Vento** | Pássaros (Falcão, Coruja, Corvo, etc.), Feran Windwalker |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="32"> | **Água** | Peixes (Tubarão, Piranha, etc.), Caranguejo, Sapo, Baleia |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="32"> | **Gelo** | Urso Polar, Dragão de Gelo, Yeti, Esqueleto de Gelo |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="32"> | **Trovão** | Golem de Trovão, Espírito do Trovão, Faísca Viva |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Light_Essence.png" height="32"> | **Luz** | Espírito de Raiz, Kweebec de Natal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="32"> | **Sombras** | Cavaleiro das Sombras, Wraith, Skrill |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="32"> | **Vida** | Animais (Vaca, Porco, Ovelha, Cervo), Kweebec |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Death_Essence.png" height="32"> | **Morte** | Esqueleto, Zumbi, Ghoul |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Mind_Essence.png" height="32"> | **Mente** | Slothian, Feiticeiro Outlander |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Blood_Essence.png" height="32"> | **Sangue** | Morcego, Mosquito |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Chaos_Essence.png" height="32"> | **Caos** | Berserker Outlander, Chefe Trork |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Aether_Essence.png" height="32"> | **Éter** | Espírito de Brasa |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Void_Essence.png" height="32"> | **Vazio** | Criaturas corrompidas pelo Vazio |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Metal_Essence.png" height="32"> | **Metal** | Golem de Aço, Tanque, Torreta |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Crystal_Essence.png" height="32"> | **Cristal** | Golem de Cristal, Scarak |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Poison_Essence.png" height="32"> | **Veneno** | Cobra, Aranha, Escorpião |

**Essências apenas de crafting:** a **Essência do Tempo** (`Ingredient_Time_Essence`) é fabricada na `Workbench` (`Workbench_Crafting`) com 1 Essência do Éter + 1 Essência da Mente + 1 Essência de Cristal; a **Essência de Ácido** (`Ingredient_Acid_Essence`) é fabricada lá com 1 Essência de Veneno + 1 Essência de Água. As duas receitas usam apenas essências obtidas por drop e mantêm acessíveis as runas e augments de Tempo.

### Poções na Mesa de Alquimia

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Mining_Fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Jump_Boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_High_Jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slow_Falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Health.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Damage.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Blindness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Night_Vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Water_Breathing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Fire_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Strength.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Weakness.png" height="48"> | | | | |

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

*Nota: Efeitos avançados exigem 2 essências.*

---

## Combate, atributos e efeitos de status

O RuneCore adiciona um pipeline de dano RPG e efeitos de status persistentes sobre o combate nativo do Hytale. Use estas referências para montar personagem ou testar interações com `/rune effect`.

### Sistema de atributos de combate

O RuneCore implementa um pipeline de dano no estilo RPG sobre o cálculo nativo de combate.

Atributos podem ser registrados. Jogadores mantêm blocos persistentes de atributos, enquanto criaturas utilizam mapeamento estático por registry.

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

### Fórmula de Dano

```text
defesaEfetiva = max(0, defesa - penetração)
danoReduzido = danoBase × 100 / (100 + defesaEfetiva)
danoFinal = (fisicoReduzido + magicoReduzido) × (1 - reducaoDano%) + danoVerdadeiro
```

Hits trafegam pelo `DamagePipeline`, permitindo que outros mods insiram etapas no cálculo (ex: dano crítico, roubo de vida).

### Dano de Criaturas (PvE)

Criaturas utilizam perfis do `CreatureCombatRegistry`. Criaturas não registradas utilizam fallback por `DamageCause`.

| Perfil de Dano | Fórmula | Exemplos |
|----------------|---------|----------|
| **Physical** | Reduzido por Armadura; pode usar Armor Pen | Trork, Skeleton Fighter, Wolf, Bear |
| **Magic** | Reduzido por Res. Mágica; pode usar Magic Pen | Skeleton Mage, Wraith, Necromancer |
| **Hybrid** | Proporção físico/mágico calculada separadamente | Dragão de Fogo, Golem Crystal Flame |
| **True** | Ignora armadura e resistências (absorvido por escudo) | — |

#### Defesa das Criaturas por Família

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

### Integração com Equipamentos

Armaduras aplicam atributos enquanto equipadas (escalonado por slot: Peitoral 100%, Calças 85%, Capacete 70%, Luvas 50%). Armas aplicam atributos ofensivos no momento do hit.

#### Escalonamento de Armaduras por Tier

| Tier | Materiais | Armadura (Peitoral) | Res. Mágica (Peitoral) |
|------|-----------|:-------------------:|:----------------------:|
| 1 | Tecido, Madeira | 4–8 | 10–20 |
| 2 | Couro Leve, Cobre | 10–14 | 8–10 |
| 3 | Couro Pesado, Bronze, Ferro | 18–25 | 5–8 |
| 4 | Aço, Cobalto | 30–35 | 5–7 |
| 5 | Mithril, Thorium | 42–45 | 12–14 |
| 6 | Adamantita, Onyxium, Prisma | 50–58 | 18–22 |

#### Dano de Armas por Tier (Exemplo Físico)

| Material | Espada | Espada Longa | Machado | Machado de Guerra | Adaga |
|----------|:------:|:------------:|:-------:|:-----------------:|:-----:|
| Madeira | 6–8 | 12 | 10 | 14 | 6 |
| Cobre | 14 | 20 | 16 | 22 | 10 |
| Ferro | 22 | 30 | 24 | 32 | 18 |
| Aço | 28 | — | — | 34 | — |
| Mithril | 38 | 50 | 40 | 52 | 30 |
| Adamantita | 50 | 65 | 52 | 68 | 40 |

### Comandos de Administração

```text
/combatstats view
/combatstats set <atributo> <valor>
/combatstats add <atributo> <valor>
/combatstats reset [all|modifiers|<atributo>]
```

Identificadores suportados: `armor`, `magicresist` (`mr`), `reduction` (`dr`), `physdmg` (`phys`), `magdmg` (`mag`), `truedmg` (`true`), `armorpen` (`apen`), `magicpen` (`mpen`), `shield`.

### Efeitos de status e testes

> **Mecânicas nativas de status:** Haste e Fadiga de Mineração escalam o dano real ao bloco por golpe (`×1,5` / `×0,3`); Força e Fraqueza alteram o dano físico/projétil causado (`+20%` / `-20%`); Resistência concede `20%` de resistência nativa a dano físico, projétil, elemental e ambiental. Esses efeitos não alteram mais vida/stamina máximas, velocidade de caminhada ou velocidade de ataque/animação. Reaplicar renova o efeito (`Overwrite`), e `cancelBuff` agora executa o callback de limpeza. Veja [comportamento dos efeitos e checklist de teste](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/STATUS_EFFECTS-PTBR.md).

Comando de teste in-game:

```text
/rune effect <id>
```

| Ícone | Status | ID do Efeito | Visual Nativo | Descrição |
| :---: | :---: | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="32"> | [x] | `speed` | Speed | Aumenta velocidade de movimento. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="32"> | [x] | `slowness` | Slowness | Reduz velocidade de movimento. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="32"> | [ ] | `haste` | Haste | Dano de mineração por golpe +50%; ataque inalterado. Teste em jogo pendente. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="32"> | [ ] | `mining_fatigue`| Mining_Fatigue | Dano de mineração por golpe -70%; ataque inalterado. Teste em jogo pendente. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="32"> | [x] | `jump_boost` | Jump_Boost | Aumenta a altura do pulo. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="32"> | [x] | `high_jump` | High_Jump | Aumenta significativamente a altura do pulo. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="32"> | [x] | `slow_falling` | Slow_Falling | Reduz a velocidade de queda. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="32"> | [x] | `levitation` | Levitation | Faz a entidade flutuar para cima. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="32"> | [x] | `regeneration` | Regeneration | Recupera 1 HP a cada 50 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="32"> | [x] | `poison` | Poison | Causa 1 HP de dano a cada 25 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="32"> | [x] | `decay` | Decay | Causa 1 HP de dano a cada 40 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="32"> | [x] | `darkness` | Darkness | Reduz o alcance/brilho da visão. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="32"> | [x] | `electrified` | Electrified | Dano elétrico periódico e partículas visuais. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="32"> | [x] | `burn` | Burn | Causa 1 HP de dano a cada 20 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="32"> | [x] | `nausea` | Nausea | Aplica efeito de rotação na câmera. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="32"> | [x] | `bleeding` | Bleeding | Causa 1 HP de dano a cada 20 ticks + partículas de sangue. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="32"> | [x] | `frozen` | Frozen | Impede movimento durante a duração. |
| | [x] | `instant_health`| (nenhum) | Cura instantânea (`4.0 * power`). |
| | [x] | `instant_damage`| InstantDamage | Dano instantâneo (`6.0 * power`). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="32"> | [x] | `invisibility` | Invisibility | Oculta o modelo visual da entidade. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="32"> | [x] | `blindness` | Blindness | Restringe a visão na câmera. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="32"> | [x] | `night_vision` | NightVision | Aplica luz visual de visão noturna. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="32"> | [x] | `fire_resistance`| FireResistance | Previne dano por fogo. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="32"> | [ ] | `strength` | Strength | Dano físico/projétil causado +20%; não altera vida máxima. Teste em jogo pendente. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="32"> | [ ] | `weakness` | Weakness | Dano físico/projétil causado -20%; não altera vida máxima. Teste em jogo pendente. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="32"> | [ ] | `resistance` | Resistance | Resistência nativa de 20% a dano físico/projétil/elemental/ambiental; não altera vida máxima. Teste em jogo pendente. |

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/water_breathing.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="48"> | | | | |

Os ícones de efeitos de status existem em 128×128 (mostrados abaixo) e 32×32 em `icons/128x/` e `icons/32x/`.

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_effects.png" width="408" alt="Galeria de ícones de efeitos de status">
</p>

### Demonstração dos efeitos no jogo

<details>
<summary><strong>Abrir a galeria compacta de screenshots in-game (30 imagens, 19 efeitos)</strong></summary>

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
<p>Ilumina ambientes escuros ajustando dinamicamente os níveis de luz ambiente; pelas limitações atuais da API do Hytale Server, componentes de luz dinâmica afetam a iluminação global ao redor da entidade alvo em vez de aplicar um shader de pós-processamento por cliente.</p>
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

### Exemplo de uso da API

```java
RuneCore core = RuneCore.get();
RuneEffect poison = core.getEffect("poison");

if (poison != null) {
    CastContext ctx = new CastContext(playerRef, targetEntityRef, world, 1.0);
    poison.execute(ctx);
}
```

---

## Por dentro: API, ferramentas e build

### Arquitetura

O RuneCore é dividido em três módulos principais:

* **RuneCore (Núcleo):** Gerencia essências, mana, atributos de combate e progressão do jogador. Expõe a API base.
* **RuneMagic:** Feitiços, runas (efeitos passivos), artefatos e grimórios.
* **RuneAlchemy:** Sistema de criação de poções, reagentes e encantamento de itens.

### Guia do desenvolvedor e pontos de entrada

Principais classes para integração com a API:

| Ponto de Entrada | Uso |
| :--- | :--- |
| `RuneAttributes` | Leitura/escrita de atributos, registro de itens e criaturas |
| `AttributeRegistry` + `RuneAttribute` | Declaração de atributos customizados |
| `DamagePipeline` + `DamageStage` | Etapas customizadas no cálculo de dano |
| `RuneCore` | Acesso a elementos, feitiços e efeitos de status |
| `RuneCoreItemManager` | Registro de itens clicáveis/interativos |
| `Spell` (`projectile(...)`) | Definição de feitiços, custos e feitiços de projétil |
| `CoreSpells` / `CoreEffects` | Conteúdo padrão: 25 feitiços, efeitos nativos/próprios, campos/cones/invocações de fantasia e lançadores de projétil |
| `RuneCoreCastSpellInteraction` | Interação `RuneCore_CastSpell` das runas de Ability |
| `RuneCoreGrimoireCastInteraction` | Interação `RuneCore_CastGrimoire` do grimório (projéteis e fallback) |

Consulte o [**API_USAGE-PTBR.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/API_USAGE-PTBR.md) para exemplos de integração e [**docs/API_REFERENCE.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/API_REFERENCE.md) para a referência completa.

---

## Identidade visual e galeria

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png" alt="Banner do RuneCore" width="100%">
</p>

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="Logo do RuneCore" height="150">
  &nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo-construction.png" alt="Logo do RuneCore em camadas" height="150">
  &nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo-comparison.png" alt="Comparação do logo RuneCore" height="150">
</p>

**Árvore de ícones de item:** todos os 145 ícones locais de itens do RuneCore ficam em `Common/Icons/Items/RuneCore/`: `Essences/` (20), `Potions/Drinkable/` (26), `Potions/Throwable/` (26), `Potions/Base/` (2 templates-base), `Runes/Core/` (27), `Runes/Support/` (11), `Passives/` (8), `Grimoires/` (9), `RuneAlchemy/` (7) e `WorldMagic/` (9). Os JSONs de itens referenciam `Icons/Items/RuneCore/<Categoria>/<arquivo>.png`; o RuneCore não envia mais ícones em `Common/Icons/ItemsGenerated/`. Refs nativas/overrides sem arquivo local permanecem nos caminhos nativos válidos `Icons/ItemsGenerated/...`: `Food_Egg_DarkGreen/LightBlue/White`, `Ingredient_Life_Essence_Concentrated`, `Ingredient_Voidheart`, `Weapon_Spellbook_Grimoire_Purple` e `Weapon_Staff_Thorium` (8 refs de itens). Os geradores leem/gravam os caminhos organizados, preservam os PNGs de ícones editáveis existentes e mantêm sincronizadas as cópias externas das galerias em `icons/`; os ícones dos grimórios temáticos continuam sendo gerados em `Grimoires/`. O validador nativo de `Item.Icon` do Hytale só permite as raízes `Icons/ItemsGenerated/` e `Icons/Items/`, então a árvore organizada fica aninhada na raiz válida `Icons/Items/` como `Common/Icons/Items/RuneCore/` (e nunca em `Icons/ItemsGenerated/`). `ItemIconMigrationContractTest` protege as contagens por categoria, a ausência da pasta local legada e todas as referências de ícone dos itens.

### Folhas de contato da galeria

| Essências (20) | Poções (26) | Grimórios (9) |
| :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_essences.png" height="120" alt="Galeria de essências"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_potions.png" height="120" alt="Galeria de poções"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_grimoires.png" height="120" alt="Galeria de grimórios"> |
| **Projéteis 3D (6)** | **RuneAlchemy (7)** | **Magia no mundo (9)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_projectiles.png" height="120" alt="Galeria de projéteis"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Enchanting_Bench.png" height="64" alt="Ícone RuneAlchemy"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_RuneAltar.png" height="64" alt="Ícone de magia no mundo"> |

*Todos os ícones e prévias acima ficam em `icons/`; os ícones de itens são preservados como PNGs editáveis em `Common/Icons/Items/RuneCore/` e as cópias de galeria continuam idênticas byte a byte.*

---

## Licença

Licenciado sob a [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
Ícones localizados no diretório `/icons` seguem os mesmos termos de licença.

- **Atribuição (BY):** Você deve dar o crédito apropriado ao autor original.
- **Não Comercial (NC):** Você não pode usar o material para fins comerciais.
- **Obras derivadas:** Quem modificar pode escolher outra licença para o derivado, desde que respeite as condições acima.

Para mais detalhes, veja o arquivo [LICENSE](https://github.com/cookieukw/RuneCore/blob/main/LICENSE) ou visite o site da [Creative Commons](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
