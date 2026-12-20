# 🛠️ Guia de Uso da API RuneCore

Bem-vindo ao guia de desenvolvimento do RuneCore! Este documento explica como usar o motor RuneCore para criar seu próprio conteúdo mágico para o Hytale.

---

## 1. Primeiros Passos

O RuneCore é um motor baseado em **Entity-Component-System (ECS)**. Para usá-lo, geralmente você precisa registrar seus sistemas no ponto de entrada (onEnable) do seu plugin Hytale.

```java
public class MyMagicPlugin extends BasePlugin {
    @Override
    public void onEnable(EventRegistry eventRegistry) {
        // Registrar os sistemas do RuneCore
        eventRegistry.registerGlobal(EffectTimerListener.class);
        eventRegistry.registerGlobal(CastListener.class);
    }
}
```

---

## 2. Registrando Essências

As essências são o "combustível" para seus feitiços. Cada essência está ligada a um dos 20 elementos.

```java
// Criar uma Essência de Fogo nível 1
Essence fireEssence = new Essence("essence_fire", RuneElement.FIRE, 1);
RuneCore.get().registerEssence(fireEssence);
```

---

## 3. Criando Efeitos de Status Personalizados

O RuneCore possui um sistema robusto de **ActiveBuff**. Você pode criar efeitos que executam lógica ao longo do tempo (ticking), possuem intervalos personalizados e se auto-limpam automaticamente.

### Exemplo: Um Efeito de Regeneração
```java
RuneEffect regen = new RuneEffect("regeneration", 400) // Duração de 400 ticks
    .withAsset("runecore:Regeneration")
    .withBuff(ctx -> {
        // Gerar um ID único para este buff do jogador
        String uid = ctx.source.getUuid().toString();
        
        return ActiveBuff.builder(uid, "regeneration", 400)
            .interval(50) // Executa a cada 50ms (aproximadamente a cada 1 tick)
            .onTick(ref -> EffectHelper.addHealth(ref, 1.0f)) // Cura em cada tick
            .build();
    });

RuneCore.get().registerEffect(regen);
```

### Exemplo: Um Aumento de Velocidade
```java
RuneEffect speedBuff = new RuneEffect("speed", 1200)
    .withBuff(ctx -> {
        String uid = ctx.source.getUuid().toString();
        
        // Use EffectHelper para aplicar a mudança de status imediatamente
        EffectHelper.applySpeed(ctx.source.getReference(), 0.15f);
        
        return ActiveBuff.builder(uid, "speed", 1200)
            .onExpire(ref -> EffectHelper.revertSpeed(ref)) // Reverter quando acabar
            .build();
    });
```

---

## 4. Usando o EffectHelper

O `EffectHelper` fornece métodos padronizados para modificar os atributos das entidades e sincronizá-los com o servidor Hytale.

*   **Vida:** `addHealth(ref, amount)`, `subtractHealth(ref, amount)`
*   **Movimento:** `applySpeed(ref, amount)`, `applySlowness(ref, amount)`, `revertSpeed(ref)`
*   **Mineração:** `StatusEffectHelper.applyHaste(ref)`, `revertHaste(ref)`. Haste altera o dano ao bloco por golpe, não a velocidade da animação de ataque. Veja [comportamento dos efeitos](docs/STATUS_EFFECTS-PTBR.md).

---

## 5. Conjurando Feitiços (Spells)

Você pode agrupar vários efeitos em um único `Spell` e conjurá-lo usando um `CastContext`.
O caster paga mana e essências, feitiços podem ter cooldown e alvo próprio (`selfTarget()`).

```java
// Definir o feitiço
Spell fireBlast = new Spell("fire_blast", ctx -> ctx.target != null)
    .addCost("mana", 20)
    .addEssenceRequirement(RuneElement.FIRE, 1)
    .cooldown(40)                 // 2 segundos (40 ticks)
    .addEffect("burn", 100)       // duração opcional do efeito
    .addEffect("instant_damage");

RuneCore.get().registerSpell(fireBlast);

// Escolher o alvo antes de conjurar
Ref<EntityStore> target = SpellTargeting.resolve(
        playerEntityRef, event.getTargetEntityRef(), SpellTargeting.DEFAULT_RANGE, store, false);

if (target != null) {
    CastContext ctx = new CastContext(playerRef, target, world, 1.0);
    CastResult result = RuneCore.get().castSpellResult("fire_blast", ctx);
    if (!result.success()) {
        playerRef.sendMessage(result.toMessage());
    }
}
```

Regras aplicadas automaticamente por `castSpellResult`:

- **Mana:** lê o stat nativo de mana e falha se não houver saldo suficiente.
- **Essências:** procura os itens registrados no elemento em hotbar, storage, backpack e utility;
  só consome depois que todas as validações passam.
- **Cooldown:** por jogador e por magia; `castSpell(...)` continua existindo e devolve `boolean`.
- **Duração:** `addEffect(id, ticks)` define um override; suportes nativos com `Duration` podem
  multiplicar esse valor via `ctx.metadata["durationMultiplier"]`.
- **Alvo:** `SpellTargeting` usa o alvo solicitado ou faz raycast na direção em que o jogador olha;
  magias ofensivas não caem no próprio caster por acidente. Use `.selfTarget()` para buffs/curas.

---

## 6. Atributos de Combate

Atributos de combate (armadura, penetração, dano, ...) são **dados registráveis**, não uma lista
fixa. O RuneCore traz oito deles; seu mod pode adicionar o próprio e fazê-lo participar do combate.

### Lendo e escrevendo

`RuneAttributes` é o ponto de entrada. Todo método é null-safe e devolve `Optional` em vez de
lançar exceção durante um evento de dano.

```java
// built-ins
RuneAttributes.of(playerUuid).ifPresent(attrs -> {
    float armadura = attrs.get(CoreAttributes.ARMOR);
    attrs.setBase(CoreAttributes.MAGIC_RESIST, 25f);
});

// a partir de um ref de entidade ou de um PlayerRef
RuneAttributes.of(entityRef).ifPresent(attrs -> ...);
```

### Valor base vs modificadores

Um atributo resolvido é `base + soma(modificadores)`, limitado aos bounds declarados. Os
modificadores têm nome, então podem ser removidos com precisão — é assim que equipamento aplica
e desfaz os bônus dele.

```java
attrs.setBase(CoreAttributes.ARMOR, 10f);
attrs.addModifier("meumod:bencao", CoreAttributes.ARMOR, 5f);   // resolve em 15
attrs.removeModifier("meumod:bencao");                          // volta pra 10
```

Registrar o mesmo id de modificador de novo **substitui** em vez de empilhar, então reaplicar a
cada troca de equipamento é seguro.

### Declarando o seu atributo

```java
public static final RuneAttribute ROUBO_DE_VIDA =
        AttributeRegistry.register(RuneAttribute.fraction("meumod:lifesteal", 1f));

// positive() → 0..∞, fraction(max) → 0..max
```

Ids têm namespace e são normalizados para minúsculo. Registrar um id que outro mod já pegou
lança `IllegalStateException` — substituir em silêncio corromperia a matemática de dano dele.

---

## 7. Pipeline de Dano

O RuneCore não tem como saber o que o seu atributo *significa*, então o comportamento é
contribuído, não inferido: registre o atributo e depois registre uma etapa que o leia.

```java
DamagePipeline.register("meumod:critico", DamagePipeline.AFTER_MITIGATION, (ctx, dano) ->
        ThreadLocalRandom.current().nextFloat() < ctx.attacker().get(CHANCE_CRITICO)
                ? dano * 2f
                : dano);
```

### Prioridades

| Âncora | Quando roda |
| :--- | :--- |
| `BEFORE_MITIGATION` | antes de armadura/resistência — mudanças planas no valor de entrada |
| `MITIGATION` | onde acontece a matemática de armadura/resistência/escudo do RuneCore |
| `AFTER_MITIGATION` | efeitos multiplicativos, como crítico |
| `FINAL` | última palavra sobre o número |

Menor roda antes; qualquer `int` serve se você precisar ficar entre duas âncoras.

### O que vale saber

- **Em PvP, etapas de `BEFORE_MITIGATION` são ignoradas.** Esse caminho deriva o dano dos
  atributos e da arma do atacante em vez de escalar o número do engine, então não há o que uma
  etapa anterior modifique. Etapas em `AFTER_MITIGATION` ou depois sempre valem.
- **Etapa que lança exceção é logada e pulada**, nunca aborta o hit — uma etapa quebrada não
  pode deixar jogador invulnerável.
- As etapas rodam na thread que levantou o evento de dano. Mantenha-as baratas e sem bloqueio.
- Registrar o mesmo id duas vezes substitui a etapa, então recarregar seu conteúdo não empilha.

---

## 8. Registrando Itens e Criaturas

```java
// arma: contribui enquanto empunhada, no momento do hit
RuneAttributes.registerItem("MeuMod_Lamina",
        ItemCombatData.builder().physicalDamage(30f).armorPenetration(5f).build());

// armadura: contribui enquanto equipada
RuneAttributes.registerItem("MeuMod_Peitoral",
        ItemCombatData.builder().armor(20f).magicResist(8f).build());

// criatura: como ela causa dano, e como ela recebe
RuneAttributes.registerCreature("MeuBoss",
        CreatureCombatData.magic(20f).withDefense(35f, 40f, 0.1f));
```

A chave da criatura é o nome do arquivo do modelo, sem caminho e sem namespace — exatamente o
que o interceptor de dano parseia em runtime. Criatura não registrada é deixada totalmente em paz.

Os dois métodos devolvem `false` quando o registry ainda não subiu, então dá para logar ou tentar
de novo em vez de adivinhar.

---

## 9. Gerenciador de Itens Interativos (ItemManager)

O RuneCore fornece uma API genérica e unificada para você adicionar itens clicáveis (interativos) no seu mod, sem precisar escrever codecs repetitivos ou criar centenas de arquivos `RootInteractions` em JSON.

### Como usar no Hytale:
Basta criar o JSON do seu item (`Items/MeuItem.json`) e referenciar a interação genérica do RuneCore:
```json
{
  "DisplayName": "Livro Mágico",
  "Model": "Items/Consumables/Potions/ItemMagicBook.blockymodel",
  "MaxStackSize": 1,
  "Interactions": {
    "Secondary": "RuneCore_GenericItemUse"
  }
}
```

### Como registrar no código:
No `onEnable()` ou `init()` do seu plugin/mod, chame o `RuneCoreItemManager`:
```java
RuneCoreItemManager.register("MeuItem", (player, playerRef) -> {
    playerRef.sendMessage(Message.raw("Você clicou no meu item customizado!"));
    // Aqui você pode abrir UIs, gastar o item do inventário, etc.
});
```
O gerenciador detecta qual item está na mão do jogador (lendo o sulfixo da ID) e executa o bloco de código correspondente automaticamente!

---

## 10. Runas Nativas e Grimório

O RuneCore usa o sistema nativo de `Ability` do Hytale. Cada runa é um item normal com bloco
`Ability`; o RuneCore só registra a interação que executa o efeito da runa de núcleo.

### Registrando um grimório

```java
RuneCore.get().registerGrimoire("meu_grimorio", List.of("fire_blast", "shield"));
```

O `MagicListener` já incluso trata clique direito pressionado em itens cujo id contenha
`grimoire` ou `spellbook` (itens desconhecidos usam a lista padrão `runecore_grimoire`) e alterna
o índice ativo com `/switchspell`. Os itens craftáveis nativos do RuneCore são nove grimórios
temáticos (`RuneCore_Grimoire_Fire`, `_Ice`, `_Lightning`, `_Poison`, `_Wind`, `_Earth`, `_Life`,
`_Void`, `_Shadow`), cada um craftado na `Workbench` com 2 essências do elemento + 1 Essência da
Mente + 1 essência secundária temática e registrado a um subconjunto disjunto que cobre todos os
25 feitiços: Fogo (`fireball`, `fire_trap`, `flamethrower`), Gelo (`frost_bolt`, `ice_lance`,
`frost_nova`, `blizzard`), Trovão (`lightning_shock`, `chain_lightning`), Veneno (`toxic_bolt`,
`toxic_spores`), Vento (`wind_blade`, `tornado`), Terra (`entangling_roots`, `slowness_totem`,
`thorns`, `vine_prison`), Vida (`mend`, `healing_aura`, `healing_totem`, `purify`, `summon`),
Vazio (`corruption_orb`, `void_portal`) e Sombras (`vulnerable_mark`). Todos usam a interação
nativa `RuneCore_CastGrimoire` (`Root_RuneCore_Grimoire_Cast`), que fornece o `CommandBuffer`
para `Spell.projectile(...)`; o ID legado `RuneCore_Grimoire` continua registrado com os 25
feitiços para saves existentes, mas sua receita é removida por padrão
(`python3 scripts/generate_grimoires.py --global-mode uncraftable`). O gerador também escreve
`GrimoireThemes.java`, ícones/texturas/SVGs/itens e chaves EN/PT em `server.lang` de forma
idempotente; use `--global-mode craftable` para restaurar 2 Mente + 1 Luz + 1 Sombra ou `delete`
para remover deliberadamente o JSON legado (destrutivo para saves existentes). Outros grimórios
continuam usando `MagicListener` como fallback.

Feitiços em área e em cadeia consultam `CombatRelations.isAlly(casterRef, targetRef, store)` antes
de aplicar efeitos hostis: jogadores são aliados entre si, NPCs com dono (`NPCOwner`) do conjurador
e membros do mesmo `EntityGroup` são aliados, e NPCs com `Attitude.FRIENDLY`/`REVERED` em relação ao
conjurador são ignorados. `SpellArea` fornece consultas ordenadas de inimigos/aliados em esfera e
`SpellVisuals` cria partículas de mundo, anéis e arcos curvos de `Lightning` entre alvos de
`chain_lightning`. A apresentação aprovada fica em `SpellArt` (conjurações/ticks), `FantasySpellEffects`,
`TotemEffects`, `CoreEffects` e nos configs/modelos próprios de projétil; totens são campos
persistentes de `TotemEffects`, `entangling_roots` trava movimento até 32m, e `StatusEffects.ui` dá
a HUD usa `HudStatusResolver` para mapear ids de efeitos nativos/internos para ícones existentes de `StatusEffects.ui` (por exemplo `RuneCore_FrostNova`/`Freeze`/`Ability_Frost_Freeze` -> Frozen nativo) e suprimir marcadores internos/desconhecidos com nome puro; efeitos salvos resolvem via `EffectControllerComponent` após reload e ícones duplicados são deduplicados, enquanto feedback de demo/cast fica no banner/chat separado.

A seleção de feitiços do grimório pode ser feita por comando, mantendo o fluxo antigo:

- Um jogador novo começa sem feitiço selecionado; conjurar antes de escolher mostra uma mensagem localizada indicando `/grimoire list` e `/grimoire select` (interação nativa e fallback `MagicListener`).
- `/switchspell` avança para o próximo feitiço; sem seleção, começa no primeiro feitiço (mantido por compatibilidade).
- `/grimoire list` abre o seletor visual nativo (feitiço ativo destacado, seleção salva no `PlayerDataComponent`); `/grimoire list --text [filtro]` ou `--chat` mostra a lista no chat com marcador de ativo (se houver), mana e recarga; filtros funcionam como `/grimoire list --text --query=frost` ou `/grimoire list frost --text`.
- `/grimoire search <busca>` filtra por fragmentos normalizados (`frost nova`, `frost-nova` e `frost_nova` funcionam).
- `/grimoire select` sem id abre o seletor visual; `/grimoire select <feitiço|índice>`, `/grimoire select --query=<id>` (ou `/grimoire <feitiço|índice>`) seleciona por id exato, fragmento único ou índice 1-based e informa a posição ativa. Os argumentos `select`/`query` têm autocompletar com sugestões de ids.
- `/grimoire current` mostra a seleção explícita ou o aviso de nenhuma seleção; `/grimoire next` inicia no primeiro feitiço e `/grimoire prev` no último quando nada está selecionado. Seleções explícitas persistem, incluindo o primeiro slot; índice legado `0` continua sem seleção, enquanto índices legados não zero são preservados.
- Os argumentos aceitam consulta posicional (`/grimoire search gelo`, `/grimoire select chain_lightning`) e `--query=...` nomeado, toleram `:` final nos tokens de ação e usam feedback localizado EN/PT (incluindo nome/quantidades da essência ausente via `CastResult.localizedMessage` e `CastResult.toMessage()`).
- Demo de teste admin: segurando um grimório, `/grimoire demo` (exige `hytale:Admin`, dono do singleplayer ou permissão `runecore.grimoire.demo`) percorre os 25 feitiços do grimório na ordem, 1s cada, como override temporário rotulado na HUD/chat. O clique direito conjura manualmente o feitiço atual do demo pela mira/alvo normal e pelo CommandBuffer da interação, sem mana/essência nem cooldown; a seleção persistida e as entradas de cooldown normais nunca são modificadas. `/grimoire demo stop` encerra. Não há auto-cast: no máximo 4 conjurações manuais por passo de 1s e um ciclo ativo por jogador. A limpeza ao parar/concluir/sair/reiniciar rápido remove projéteis/invocações, efeitos nativos e buffs de tick adicionados pelo demo, restaura snapshots de modelo e visibilidade do jogador/alvos, cancela teleportes pendentes do demo e executa guarda de modelo por tick; `void_portal` viaja na horizontal para não enterrar o personagem.

A lógica de busca fica em `GrimoireSelection` (`resolve`, `filter`, `suggest`) e pode ser reutilizada por UIs ou
outros comandos; as mensagens estão localizadas em `runecore.lang` (en-US e pt-BR).

### Runa de núcleo

Crie um `RootInteraction` no asset pack apontando para a interação do RuneCore:

```json
{
  "RequireNewClick": true,
  "Interactions": [
    { "Type": "RuneCore_CastSpell", "SpellId": "rune_ember" }
  ]
}
```

E referencie esse root no item de runa:

```json
"Ability": {
  "Slot": "Core",
  "Cooldown": 3.0,
  "Cost": 25,
  "CostType": "Mana",
  "AbilityKeywords": ["Damage", "Elemental", "Fire"],
  "Cast": "Root_RuneCore_Ember"
}
```

Na execução, `RuneCoreCastSpellInteraction`:

1. implementa `AbilityAttributeBinding` do Hytale e declara os campos de codec `DamageAttribute`
   (padrão `Damage`), `DurationAttribute` (padrão `Duration`) e `AoeScaleAttribute` (padrão
   `AoeScale`); as root interactions do RuneCore declaram os três explicitamente. Os mesmos nomes
   resolvidos são usados em runtime na leitura de `ImpactModifiers`, então a auditoria de keywords
   e os modificadores das runas de suporte apontam sempre para os mesmos atributos;
2. escolhe o alvo com `SpellTargeting` (auto para runas de buff, raycast para ofensivas); runas de
   núcleo de projétil podem disparar para o ar e recebem o `CommandBuffer` da interação;
3. lê `ImpactModifiers` para aplicar modificadores de dano/duração/área e efeitos `OnHit` das
   runas de suporte, encaminhando os metadados `Damage`, `Duration` e `AoeScale` ao contexto;
4. marca `ctx.metadata["nativeAbility"] = true` e chama `castSpellResult` sem cobrar mana,
   essências ou cooldown de novo — o Hytale já fez isso na cadeia de Ability.

Runas de suporte são apenas JSON: use `AttributeModifiers` (ex.: `"Damage"`, `"Cost"`,
`"Duration"`) e/ou `OnHitEffects` (ex.: `"Burn"`) com as keywords exigidas. Para integração via
Java, `RuneCore.get().registerSpell(spell)` + `registerEffect(effect)` continuam valendo.

### Modelos e ícones

- Modelos 3D: formas nativas `Items/Runes/Rune_Ability.blockymodel` (núcleo, atlas
  64×64) e `Items/Runes/Rune_Modifier.blockymodel` (suporte/passivas, atlas 96×32),
  com texturas de atlas próprias `Common/Items/Runes/Rune_Textures/RuneCore_*.png`
  pintadas nas regiões UV reais (ícone no socket + glyph de brilho no overlay).
  Regenere com `python3 scripts/generate_rune_textures.py`; `--check` valida drift.
- Ícones do RuneCore: SVG em `icons/runes/` e PNGs 64×64 organizados em
  `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` e `Common/Icons/Items/RuneCore/Passives/`.

---

## 11. Runas Passivas e Configuração

As runas passivas atuais usam o prefixo de id `RuneCore_Passive_` e são aplicadas pelo
`PassiveRuneSystem`. Elas podem ficar nos slots de suporte da bancada de habilidades ou na
`RuneBag`.

- O limite fica no arquivo `runecore-config.json`, no diretório de dados do plugin, criado
  automaticamente no primeiro início:
  ```json
  {
    "maxPassiveRunes": 8
  }
  ```
- Valor padrão: **8**. `0` desliga as passivas; o máximo aceito é **50**.
- Só contam passivas **únicas**: duas cópias do mesmo item não acumulam.
- Primeiro entram as passivas equipadas nos slots de suporte; o restante é preenchido pela
  `RuneBag`, até o limite.
- Alterou o limite? Reinicie o servidor; o sistema também recalcula ao entrar no mundo e a cada
  mudança em `AbilitySlots` ou `RuneBag`.

Passivas atuais:

| Item | Efeito |
| :--- | :--- |
| `RuneCore_Passive_Arcane` | +10 dano mágico |
| `RuneCore_Passive_Guardian` | +8 armadura e +4 resistência mágica |
| `RuneCore_Passive_Battle` | +6 dano físico |
| `RuneCore_Passive_Aegis` | +5% de redução de dano |
| `RuneCore_Passive_Piercing` | +8 de penetração de armadura |
| `RuneCore_Passive_Bulwark` | +4 armadura e +3% de redução de dano |
| `RuneCore_Passive_Sorcery` | +8 de penetração mágica |
| `RuneCore_Passive_Executioner` | +5 de dano verdadeiro |

A onda de cobertura da expansão anterior adiciona 13 runas de núcleo (`RuneCore_Rune_Roots`, `_Spores`, `_Shock`, `_Lance`, `_Zephyr`, `_Corruption`, `_Aura`, `_Hex`, `_Sanctuary`, `_Mire`, `_Arc`, `_Nova`, `_Cleanse`) ligadas aos 13 feitiços do grimório `rune_entangling_roots`, `rune_toxic_spores`, `rune_lightning_shock`, `rune_ice_lance`, `rune_wind_blade`, `rune_corruption_orb`, `rune_healing_aura`, `rune_vulnerable_mark`, `rune_healing_totem`, `rune_slowness_totem`, `rune_chain_lightning`, `rune_frost_nova` e `rune_purify`; runas de núcleo de projétil agora recebem o `CommandBuffer` da interação e podem disparar para o ar. `summon` alterna dois nativos distintos de `SummonRoster`, incluindo `Spirit_Root` e mortos-vivos (`Wraith`, `Skeleton`, `Zombie`) junto de familiares de fera/natureza/elemental.

A expansão de fantasia também adiciona 8 runas de núcleo (`RuneCore_Rune_Tempest`, `_Glacier`, `_Bramble`, `_Vine`, `_Cinder`, `_Inferno`, `_Beast`, `_Rift`) ligadas a `rune_tornado`, `rune_blizzard`, `rune_thorns`, `rune_vine_prison`, `rune_fire_trap`, `rune_flamethrower`, `rune_summon` e `rune_void_portal`, mais 4 runas de suporte (`_Cascade` escala `AoeScale`, `_Venomous` aplica `Poison_T1`, `_Searing` aplica `Flame_Staff_Burn`, `_Channeling` reduz custo de `Duration`). `RuneCoreCastSpellInteraction` agora encaminha `AoeScale` de `ImpactModifiers` em `ctx.metadata["aoeScale"]`, lido pelos efeitos persistentes de área.

---

## 12. API de Magia no Mundo

`com.cookie.runecore.world` expõe a camada de magia no mundo:

- `WorldMagicItems` — mapeamento puro de enums/ids para `Artifact` (`EmberHeart`, `FrostSigil`, `GaleFeather`, `VoidEye`) e `WorldRune` (`Ember`, `Frost`, `Storm`, `Void`), mais `isReady(now, readyAt)` / `remainingSeconds(now, readyAt)`.
- `WorldMagicService` — `init()` registra os sufixos dos itens de artefato e runa de mundo no `RuneCoreItemManager`. Cliques direitos em artefatos usam `RuneCore_GenericItemUse` → handler do artefato (recarga por jogador, efeitos de área/suporte/blink/vazio, mensagens localizadas). `useAltar(playerRef, entityRef, world, store, blockPos, heldItem)` devolve um `AltarResult` (`ACTIVATED`, `RECHARGED`, `INFO`, `ON_COOLDOWN`) e executa o ritual do altar ou recarrega o artefato; `rechargeArtifact(uuid, artifact)` limpa a recarga.
- `RuneCoreAltarInteraction` — registrado como codec da interação de bloco `RuneCore_UseAltar`; delega para `WorldMagicService.useAltar` e consome uma runa de mundo em mão via `InteractionContext.getHeldItemContainer()`/`getHeldItemSlot()` quando o resultado é `ACTIVATED`.

Toda magia hostil no mundo usa `SpellArea.enemiesInSphere` (filtro de aliados de `CombatRelations`) e `SpellVisuals` para anéis/arcos/partículas; os textos de feedback ficam em `runecore.world.*` nos dois arquivos `runecore.lang`. `RuneCore_RuneAltar` é um item de bloco craftável na Workbench usando o `Common/Blocks/RuneAltar.blockymodel`/textura próprios e a interação `Use` `RuneCore_UseAltar`.

---

## 🔮 Dicas de Especialista

1.  **IDs Únicos:** Sempre use `playerRef.getUuid().toString()` como UID para buffs para garantir que eles sejam removidos corretamente quando o jogador desconectar.
2.  **Reversão de Status:** Se você modificar um atributo (como velocidade), sempre especifique um callback `onExpire` no seu `ActiveBuff` para revertê-lo.
3.  **Verificar Contexto:** Sempre verifique se `ctx.source` ou `ctx.target` é nulo antes de aplicar efeitos.
