# Manual da API RuneCore

Bem-vindo à documentação do **RuneCore**. Este manual detalha a arquitetura, classes e fluxos de uso do sistema de magia RuneCore.

## 1. Visão Geral do Sistema

O RuneCore foi projetado como um **motor de magia orientado a dados**. Em vez de codificar a lógica de magia diretamente em itens ou blocos, você define:

1.  **Recursos** (o que as magias custam)
2.  **Essências** (os tipos de magia disponíveis)
3.  **Efeitos** (o que a magia _faz_)
4.  **Magias** (como os efeitos são combinados e acionados)

O sistema principal (`RuneCore.java`) atua como um registro e um motor de execução que processa essas definições.

---

## 2. Referência da API (Classe por Classe)

### 2.1. Enum: `RuneElement`

**Arquivo:** `api/RuneElement.java`

Define os tipos elementais disponíveis no jogo. É dividido em categorias conceituais:

- **Básicos:** `FIRE`, `EARTH`, `WATER`, etc.
- **Avançados:** `LIGHT`, `SHADOW`, `LIFE`, etc.
- **Instáveis:** `CHAOS`, `AETHER`, `VOID`, `TIME`, etc.
- **Científicos:** `METAL`, `CRYSTAL`, `POISON`, `ACID`, etc.

**Uso:** utilizado principalmente para categorizar a `Essence` e definir requisitos de magia.

### 2.2. Classe: `Essence`

**Arquivo:** `api/Essence.java`

Representa uma substância mágica específica. Um elemento (como Fogo) pode ter múltiplas essências (ex: "Essência de Fogo Fraca", "Essência de Fogo Concentrada").

- `id`: Identificador único string (ex: `"essence_fire_weak"`).
- `element`: O `RuneElement` ao qual pertence.
- `tier`: Nível de poder (1, 2, 3...).
- `stability`: Modificador para taxas de falha (padrão 1.0).

### 2.3. Classe: `GameResource`

**Arquivo:** `api/GameResource.java`

Representa um atributo consumível necessário para conjurar magias.

- `id`: Identificador único (ex: `"mana"`, `"stamina"`).
- `max`: O limite máximo para este recurso.
- `regenRate`: Quão rápido ele regenera passivamente.
- `overflowPenalty`: O que acontece se você tiver demais (ex: `"burnout"`).

### 2.4. Classe: `RuneEffect`

**Arquivo:** `api/RuneEffect.java`

Esta é a **unidade de lógica** do sistema. Uma magia é composta por um ou mais efeitos.

- `id`: Identificador (ex: `"damage_fire"`).
- `action`: Uma lambda `IEffectAction` que contém o código a ser executado.
- `isInstant`: Se verdadeiro, acontece imediatamente. Se falso, pode ser um efeito de status (DoT).
- **Duração:** `effectiveDurationTicks(ctx)` usa `defaultDurationTicks`, mas respeita
  `ctx.metadata["durationOverrideTicks"]` (definido por `Spell.addEffect(id, ticks)`) e
  `ctx.metadata["durationMultiplier"]` (aplicado por runas de suporte nativas como `Extended`).

**Método Crucial:** `execute(CastContext ctx)` aciona o efeito.

### 2.5. Classe: `Spell`

**Arquivo:** `api/Spell.java`

O **Projeto** para uma habilidade mágica. Ele conecta custos, cooldown e efeitos.

- **Custos:** Pode exigir `GameResource` (Mana) e/ou itens de `Essence`.
- **Condições:** Um predicado (verificação lógica) que deve ser verdadeiro para conjurar (ex: "Deve ter um alvo").
- **Efeitos:** Uma lista de IDs de `RuneEffect` para acionar quando conjurado, com duração opcional por efeito.
- **Cooldown:** `cooldown(ticks)` define o tempo de recarga por jogador/magia.
- **Alvo:** `selfTarget()` marca a magia como aplicada no próprio conjurador.
- **Projétil:** `projectile(configId)` marca o feitiço como projétil; no grimório nativo, o
  `CommandBuffer` da interação é passado via `ctx.metadata["commandBuffer"]` e o config é lançado
  por `ProjectileModule.spawnProjectile`. Sem `CommandBuffer`, o efeito pode cair no fallback direto.
- **Getter:** `getProjectileConfigId()` retorna o config de projétil (ou `null`).

```java
Spell fireBlast = new Spell("fire_blast", ctx -> ctx.target != null)
    .addCost("mana", 20)
    .addEssenceRequirement(RuneElement.FIRE, 1)
    .cooldown(40)
    .addEffect("burn", 100)
    .addEffect("instant_damage");

Spell iceLance = new Spell("ice_lance", ctx -> true)
    .addCost("mana", 18)
    .addEssenceRequirement(RuneElement.ICE, 1)
    .cooldown(45)
    .projectile("RuneCore_Ice_Lance")
    .addEffect("launch_ice_lance");
```

### 2.6. Classe: `CastContext`

**Arquivo:** `api/CastContext.java`

Um objeto transitório passado durante uma única conjuração. Ele mantém o "Estado" do evento.

- `source`: O conjurador (`PlayerRef`).
- `target`: A vítima/alvo; normalmente um `Ref<EntityStore>`.
- `world`: O mundo do jogo.
- `power`: Um multiplicador para a força do efeito.
- `metadata`: Um mapa para compartilhar dados entre diferentes efeitos na mesma magia. Chaves
  usadas pelo motor: `durationOverrideTicks`, `durationMultiplier`, `nativeAbility`,
  `elementalCause`.

### 2.7. Record: `CastResult`

**Arquivo:** `api/CastResult.java`

Resultado de `RuneCore.castSpellResult(...)`: `success()` indica sucesso e `message()` traz o
motivo legível para exibir ao jogador (mana insuficiente, essência faltando, cooldown, sem alvo).
`castSpell(...)` continua existindo e retorna `castSpellResult(...).success()`.

### 2.8. Classe utilitária: `SpellTargeting`

**Arquivo:** `api/SpellTargeting.java`

`SpellTargeting.resolve(casterRef, requested, range, store, selfTargeted)` devolve o próprio
caster para magias `selfTarget()`, usa o alvo solicitado se for válido e diferente do caster, ou
faz raycast com `TargetUtil.getTargetEntity(...)`; se nada for encontrado retorna `null`. Magias
ofensivas nunca caem no caster por acidente.

---

## 3. Como Criar Magia (Passo a Passo)

### Passo 1: Inicialize o Núcleo

Obtenha a instância do motor.

```java
RuneCore core = RuneCore.get();
```

### Passo 2: Registre as Definições

Defina do que sua magia é feita.

```java
// Define Mana
core.registerResource(new GameResource("mana", 100, 1, "none"));

// Define Essência de Fogo
core.registerEssence(new Essence("fire_T1", RuneElement.FIRE, 1));
```

### Passo 3: Criar Lógica (Efeitos)

Defina o que acontece. **É aqui que você escreve o código real do jogo.**

```java
RuneEffect explosion = new RuneEffect("explosion", true, 0, (ctx) -> {
    // 1. Obter localização de ctx.target
    // 2. Spawnar partícula
    // 3. Causar dano
    System.out.println("BOOM! Poder: " + ctx.power);
});
core.registerEffect(explosion);
```

### Passo 4: Criar a Magia

Monte as peças.

```java
Spell fireball = new Spell("fireball", (ctx) -> ctx.target != null)
    .addCost("mana", 10)
    .addEssenceRequirement(RuneElement.FIRE, 1)
    .cooldown(40)
    .addEffect("explosion", 100);

core.registerSpell(fireball);
```

### Passo 5: Conjure!

Quando um jogador clica em uma varinha:

```java
CastContext ctx = new CastContext(player, target, world, 1.0);
CastResult result = core.castSpellResult("fireball", ctx);

if (!result.success()) {
    player.sendMessage(result.toMessage());
}
```

`castSpellResult` valida mana, essências, cooldown e condições; só depois desconta os recursos,
executa os efeitos e registra o cooldown. `core.castSpell(...)` continua disponível como atalho
booleano.

---

## 4. O Sistema de Eventos (Hooks)

O RuneCore possui um barramento de eventos que permite que mods externos (ou itens) modifiquem magias **enquanto estão sendo conjuradas**.

**Eventos Principais:**

1.  `spell:pre_cast`: Dispara depois das validações de condições/mana/essências/cooldown e antes dos efeitos. Use para modificar `ctx.power` ou adicionar metadata.
2.  `resource:consume`: Dispara quando mana/essências são retiradas.
3.  `effect:applied`: Dispara após cada efeito individual.
4.  `spell:post_cast`: Dispara quando a magia está totalmente finalizada.

**Exemplo: Um "Cajado de Fogo" que aumenta o dano**

```java
core.on("spell:pre_cast", (ctx) -> {
    // Verificar se o jogador está segurando o cajado de fogo
    // if (player.holds("fire_staff")) {
        ctx.power *= 1.5; // 50% mais dano
        System.out.println("O cajado impulsionou a magia!");
    // }
});
```

---

## 5. Runas Nativas, Grimório e Passivas

### Grimório

```java
RuneCore.get().registerGrimoire("meu_grimorio", List.of("fireball", "toxic_bolt"));
```

O RuneCore traz nove grimórios temáticos registrados por `GrimoireThemes` gerado (`RuneCore_Grimoire_Fire`, `_Ice`, `_Lightning`, `_Poison`, `_Wind`, `_Earth`, `_Life`, `_Void`, `_Shadow`). Cada um é craftado na `Workbench` com 2 essências do elemento principal + 1 Essência da Mente + 1 essência secundária temática, usa a mesma interação `RuneCore_CastGrimoire` e possui um subconjunto disjunto que cobre todos os 25 feitiços; veja os nomes e as receitas na [tabela de grimórios](README-PTBR.md#nove-grimórios-temáticos). O **Primeiro Códice** (`RuneCore_Grimoire`) continua registrado com os 25 feitiços para saves existentes, mas sua receita é removida por padrão (`scripts/generate_grimoires.py --global-mode uncraftable`; `--global-mode craftable` restaura 2 Mente + 1 Luz + 1 Sombra, e `--global-mode delete` remove completamente o JSON legado, sendo destrutivo para saves existentes). O gerador é determinístico: rode `python3 scripts/generate_grimoires.py` ou verifique com `--check`.

Itens com `grimoire`/`spellbook` no id usam o `MagicListener` para conjurar com clique direito;
itens não registrados caem na lista padrão `runecore_grimoire` (`fireball`, `toxic_bolt`,
`frost_bolt`, `mend`, `entangling_roots`, `toxic_spores`, `lightning_shock`, `ice_lance`,
`wind_blade`, `corruption_orb`, `healing_aura`, `vulnerable_mark`, `healing_totem`,
`slowness_totem`, `chain_lightning`, `frost_nova`, `purify`, `tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon`, `void_portal`). Um jogador novo não tem feitiço selecionado, então conjurar mostra a mensagem indicando `/grimoire list` e `/grimoire select`; `/grimoire next` e `/switchspell` iniciam no primeiro feitiço, `/grimoire prev` inicia no último, e seleções explícitas persistem em `PlayerDataComponent` (`hasActiveSpell` + `ExplicitSpellSelection`). Índice legado `0` continua sem seleção, enquanto índices legados não zero são preservados. O comando `/grimoire` adiciona `list`, `search`, `select`, `current`, `next`, `prev`/`previous`, atalho direto e o ciclo de teste `demo [stop]` exclusivo para admins. `/grimoire list` abre o seletor visual nativo por padrão (`--text`/`--chat` mantém a lista no chat, filtrável com texto posicional ou `--query=<id>`), e `/grimoire select` sem id abre o mesmo seletor; `select <id>`/`--query=<id>` continua resolvendo ids exatos, fragmentos únicos ou índices 1-based (`GrimoireSelection`), com autocompletar e feedback localizado EN/PT. A seleção pela UI grava no mesmo `PlayerDataComponent` persistente e destaca o feitiço ativo. Falhas de conjuração usam chaves de tradução (incluindo nome localizado da essência e quantidades) expostas por `CastResult.localizedMessage`/`toMessage()`. `healing_totem`/`slowness_totem` implantam campos persistentes de `TotemEffects` com pulsos e limpeza no despawn, `entangling_roots` tem trava real de movimento a 32m, `toxic_spores`/`corruption_orb` aplicam DoT real, `chain_lightning` sempre desenha conjurador→alvo primário e arcos de salto, `HudStatusResolver` mapeia efeitos nativos/internos para ícones reais de `StatusEffects.ui` (`RuneCore_FrostNova`/`Freeze`/`Ability_Frost_Freeze` -> Frozen), suprime marcadores internos/desconhecidos com nome puro, deduplica slots e mantém efeitos salvos seguros após reload via `EffectControllerComponent`, sem seletores ausentes. Os VFX/áudio aprovados ficam em `SpellArt`, `FantasySpellEffects`, `TotemEffects`, `CoreEffects` e modelos/configs próprios de projétil. `/grimoire demo` (admin: grupo `hytale:Admin`, dono do singleplayer ou permissão `runecore.grimoire.demo`) exige um grimório em mãos e percorre a lista do grimório na ordem (os 25 no legado), 1s por feitiço, como override temporário rotulado na HUD/chat; cliques direitos manuais usam a mira/alvo normal e o fluxo de CommandBuffer com conjurações de demo grátis e sem cooldown (máximo 4 por passo do feitiço, sem auto-spam). `/grimoire demo stop` encerra; seleção salva e cooldowns normais nunca mudam. Ao parar/concluir/sair/reiniciar rápido o demo restaura snapshots de modelo, efeitos, buffs de tick, visibilidade e teleporte pendente do jogador/alvos (mais guarda de modelo por tick), limpa projéteis/invocações e `void_portal` usa deslocamento horizontal seguro sem empilhar teleportes pendentes. O `RuneCore_Grimoire` e todos os grimórios temáticos usam a interação
nativa `RuneCore_CastGrimoire` (`Root_RuneCore_Grimoire_Cast`), que fornece o `CommandBuffer`
para os projéteis; `MagicListener` ignora esses itens e continua atendendo outros grimórios.

### Runas de Ability nativas

Runas de núcleo são itens Hytale com `Ability.Slot = "Core"` e `Ability.Cast` apontando para um
root interaction com `Type: "RuneCore_CastSpell"` e um campo `SpellId`. O
`RuneCoreCastSpellInteraction` resolve o alvo via `SpellTargeting`, lê modificadores das runas de
suporte via `ImpactModifiers` (`Damage`, `Duration`, `OnHitEffects`, `ConvertElement`) e executa a
magia com `ctx.metadata["nativeAbility"] = true` para não cobrar mana/cooldown duas vezes.

Runas de suporte são JSON puro (`Slot: "Support"`, keywords, `AttributeModifiers`,
`OnHitEffects`, `ConvertElement`). Cada linha da bancada aceita 1 núcleo + 2 suportes; suportes
iguais empilham.

### Runas passivas

Itens `RuneCore_Passive_*` (ex.: `RuneCore_Passive_Arcane`, `_Guardian`, `_Battle`, `_Aegis`,
`_Piercing`) são aplicados pelo `PassiveRuneSystem` quando estão nos slots de suporte ou na
`RuneBag`. O limite fica em
`runecore-config.json`, no diretório de dados do plugin:

```json
{
  "maxPassiveRunes": 8
}
```

Padrão `8`; `0` desliga; máximo `50`. Só contam passivas únicas; slots de suporte têm prioridade
sobre a mochila. Reinicie o servidor após alterar o valor.

Modelos 3D usam as formas nativas `Rune_Ability.blockymodel` / `Rune_Modifier.blockymodel` com texturas de atlas UV próprias `Common/Items/Runes/Rune_Textures/RuneCore_*.png` geradas por `scripts/generate_rune_textures.py` (`--check` valida drift); os
ícones ficam em `icons/runes/*.svg` e as árvores organizadas `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` + `Common/Icons/Items/RuneCore/Passives/`. Veja a tabela
completa de runas e receitas no README (seção 8.1) e exemplos em `API_USAGE-PTBR.md`.


## 6. Magia no Mundo, Roll Profiles do RuneAlchemy e Comando do Grimório

- **Grimórios temáticos:** nove itens craftáveis na Workbench (`RuneCore_Grimoire_Fire/Ice/Lightning/Poison/Wind/Earth/Life/Void/Shadow`) particionam os 25 feitiços sem duplicatas; receitas seguem 2 essências do elemento + 1 Mente + 1 secundária. `scripts/generate_grimoires.py` gera deterministicamente PNG/SVG/JSON, registros em `GrimoireThemes.java` e chaves EN/PT em `server.lang` (`--check` valida drift; `--global-mode uncraftable|craftable|delete` controla o legado `RuneCore_Grimoire`).
- **Seleção direta do grimório:** `/grimoire list` abre um seletor visual nativo e `/grimoire list --text|--chat [filtro]` imprime a lista no chat; `/grimoire select` sem id abre o seletor, enquanto `select <id>`, `--query=<id>` e `/grimoire list|search|select|current|next|prev|previous` continuam resolvendo ids exatos, fragmentos normalizados ou índices 1-based com autocompletar e feedback localizado; `/switchspell` continua alternando. Seleção e feedback compartilham o `PlayerDataComponent` persistente e chaves de tradução (paridade EN/PT), e `CastResult.toMessage()` devolve mensagens localizadas com fallback simples.
- **Demo admin:** `/grimoire demo [stop]` executa um ciclo temporário de 1s por feitiço sobre os 25 feitiços do grimório em mãos. Um banner localizado na HUD e o chat nomeiam o feitiço atual; o clique direito manual conjura pela mira/alvo normal e pelo CommandBuffer da interação sem mana/essência nem cooldown, limitado a um ciclo ativo por jogador, 4 conjurações por passo e limpeza rastreada de projéteis/invocações ao parar/concluir/sair. A seleção persistida e o mapa de cooldowns normais não são tocados.
- **Apresentação e estabilidade:** os 25 feitiços têm VFX/áudio aprovados por feitiço (`SpellArt`, `FantasySpellEffects`, `TotemEffects`, `CoreEffects`, configs/modelos de projétil). Sons em loop são evitados nos cues one-shot; totens são campos persistentes, raízes têm trava real de movimento com alcance 32m, esporos/corrupção são DoTs reais, chain lightning desenha conjurador→primário e arcos de salto, e a HUD mapeia status para ícones existentes de `StatusEffects.ui` via `HudStatusResolver`, suprime nomes puros de feitiços internos/desconhecidos, deduplica ícones e resolve efeitos persistidos após reload sem crashes de seletor ausente.
- **Feitiços de fantasia:** oito novos feitiços vivem em `CoreSpells` e `FantasySpellEffects` (`tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon`, `void_portal`), com campos persistentes em `ActiveBuff`, cones, invocações nativas (`NPCPlugin.spawnNPC` + `NPCOwner.setOwner`) e blink com `Teleport`. Consultas de área usam o filtro de aliados de `SpellArea`/`CombatRelations` e arcos/anéis de `SpellVisuals`.
- **Runas expandidas:** 8 runas de núcleo de fantasia, 13 runas de núcleo dos feitiços anteriores (`Roots`, `Spores`, `Shock`, `Lance`, `Zephyr`, `Corruption`, `Aura`, `Hex`, `Sanctuary`, `Mire`, `Arc`, `Nova`, `Cleanse`), 4 de suporte (`Cascade` AoeScale, `Venomous`, `Searing`, `Channeling`) e 3 passivas (`Bulwark`, `Sorcery`, `Executioner`) mapeiam os payloads do grimório; `RuneCoreCastSpellInteraction` implementa `AbilityAttributeBinding` e encaminha `Damage`, `Duration` e `AoeScale` (com campos de codec correspondentes). `summon` alterna familiares de `SummonRoster`, incluindo `Spirit_Root`, `Wraith`, `Skeleton` e `Zombie`.
- **Rolls de criação e visuais do RuneAlchemy:** `RuneAlchemyRolls` + `RuneAlchemyCraftingListener` fotografam os slots em `CraftRecipeEvent.Post`, fazem o diff do slot onde a saída apareceu depois de `giveOutput`, aplicam `ItemRoller.roll` nativo com perfis `RuneCore_Roll_Arcane_T1..T3` (os perfis `Ember` permanecem definidos para compatibilidade) somente nessa saída nova e informam o resultado; itens pré-existentes não itemizados não são tocados. O Cajado Arcano é o equipamento encantável restante (as 8 armaduras e os dois gear sets foram removidos; o cajado é standalone). Cajado, augments e bancada usam blockymodels, texturas e ícones próprios em `Common/Items/Itemization` e `Common/Blocks/Itemization`; os visuais de augments e bancada são gerados por `scripts/generate_itemization_assets.py` (`--check` valida drift); modelos de item na mão são autorados em unidades nativas (`R-Attachment`, pivô apoiado na base, `Scale` 1.0) com retângulos UV top-left sem espelhamento.
- **Magia no mundo:** `WorldMagicService` e `RuneCoreAltarInteraction` (`RuneCore_UseAltar`) alimentam quatro artefatos de clique direito (`RuneCore_Artifact_*`), quatro runas de mundo oferecidas no altar (`RuneCore_WorldRune_*`) e o bloco craftável/colocável `RuneCore_RuneAltar`; `WorldMagicItems` guarda os helpers puros de id/recarga e todas as chaves de feedback ficam em `runecore.world.*` no `runecore.lang` (en-US/pt-BR). Artefatos e runas de mundo são gravados em unidades nativas de item na mão (`R-Attachment`, pivô apoiado na base, `Scale` 1.0) com UVs top-left sem espelhamento; o Altar Rúnico usa volumes sólidos embutidos sem faces coplanares preservando seu footprint `Bench_Alchemy`.
