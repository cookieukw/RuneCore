# RuneAlchemy — Encantamento e Itemization

> **Requisito:** Hytale **0.9.0** (pré-release; a partir de **0.9.0-pre.2+**) e Java 27.
> O RuneCore usa o sistema nativo de **Itemization** do Hytale: tiers de item, categorias e slots de afixo, pools, gear sets, 9 equipamentos, 5 augments e a Bancada de Encantamento.

Os assets ficam em `Server/Itemization/` (definições) e os itens em `Server/Item/Items/Custom/Itemization/`.

---

## 1. Equipamentos encantáveis

As peças usam os modelos nativos do Hytale como `Parent` apenas para herdar atributos/comportamento; os visuais são modelos, texturas e ícones próprios do RuneCore.

### Conjunto Arcano (`RuneCore_Set_Arcane`)
Visuais próprios: `Common/Items/Itemization/RuneCore_Armor_Arcane_*` (blockymodels + texturas) e ícones próprios.

| Item | Arquivo | Receita (`Workbench`) |
| :--- | :--- | :--- |
| Capuz Arcano | `RuneCore_Armor_Arcane_Head` | 2 Mente + 1 Cristal + 3 Bolt of Silk |
| Manto Arcano | `RuneCore_Armor_Arcane_Chest` | 3 Mente + 2 Cristal + 6 Bolt of Silk |
| Luvas Arcanas | `RuneCore_Armor_Arcane_Hands` | 2 Mente + 1 Cristal + 2 Bolt of Silk |
| Calças Arcanas | `RuneCore_Armor_Arcane_Legs` | 3 Mente + 1 Cristal + 4 Bolt of Silk |

### Conjunto Ígneo (`RuneCore_Set_Ember`)
Visuais próprios: `Common/Items/Itemization/RuneCore_Armor_Ember_*` (blockymodels + texturas) e ícones próprios.

| Item | Arquivo | Receita (`Workbench`) |
| :--- | :--- | :--- |
| Capuz Ígneo | `RuneCore_Armor_Ember_Head` | 2 Fogo + 1 Cristal + 3 Bolt of Cindercloth |
| Manto Ígneo | `RuneCore_Armor_Ember_Chest` | 3 Fogo + 2 Cristal + 6 Bolt of Cindercloth |
| Luvas Ígneas | `RuneCore_Armor_Ember_Hands` | 2 Fogo + 1 Cristal + 2 Bolt of Cindercloth |
| Calças Ígneas | `RuneCore_Armor_Ember_Legs` | 3 Fogo + 1 Cristal + 4 Bolt of Cindercloth |

### Cajado Arcano
`RuneCore_Weapon_Arcane_Staff` — usa o modelo próprio `Common/Items/Itemization/RuneCore_Arcane_Staff.blockymodel`, com textura e ícone próprios.
Receita: 3 Mente + 2 Cristal + 2 Cobalt Bar. Pode receber afixos do pool Arcano, mas não conta para gear set (apenas armaduras contam).

Todos os equipamentos acima começam no **RuneCore Tier I** e podem subir até o **Tier III** usando o augment de upgrade de tier mais os materiais da tabela.

### Roll profiles de criação
Equipamentos RuneCore recém-fabricados são sorteados automaticamente pelo `ItemRoller` nativo do Hytale usando um `RollProfile` em `Server/Itemization/RollProfiles/`:

| Perfil | Tier alvo | Afixos aleatórios sorteados |
| :--- | :--- | :--- |
| `RuneCore_Roll_Arcane_T1` / `RuneCore_Roll_Ember_T1` | I | 1 |
| `RuneCore_Roll_Arcane_T2` / `RuneCore_Roll_Ember_T2` | II | 2 (60%) ou 3 (40%) |
| `RuneCore_Roll_Arcane_T3` / `RuneCore_Roll_Ember_T3` | III | 3 (40%), 4 (40%) ou 5 (20%) |

`RuneAlchemyRolls.profileIdFor(itemId, tierId)` resolve a família Arcano/Ígneo e o tier. `RuneAlchemyCraftingListener` é um sistema ECS em `CraftRecipeEvent.Post` (que dispara antes de `giveOutput`): ele tira um snapshot dos slots dos contêineres do jogador e conclui na fila de tarefas do mundo depois que a saída fabricada é colocada no inventário. Só slots onde a saída principal da receita apareceu de novo (antes vazios ou com outro item id) são sorteados com `ItemRoller.roll`; itens pré-existentes não itemizados em outros slots — ou um slot que já tinha o mesmo item id — nunca são selecionados, e pilhas com metadados de `Itemization` são ignoradas. O resultado é informado no idioma do jogador. Teste qualquer perfil diretamente com o comando nativo `/itemization give <item> <rollProfile>`.

---

## 2. Tiers de item

| Tier | Slots Ofensivos | Slots Defensivos | Slots Utilitários | Custo de upgrade | Durabilidade extra |
| :--- | :---: | :---: | :---: | :--- | :---: |
| `RuneCore_Tier_I` | 1 | 1 | 1 | — | — |
| `RuneCore_Tier_II` | 2 | 2 | 1 | Arcano: 4 Mente; Ígneo: 4 Fogo (mais 1 augment `UpgradeItemTier`) | +50 |
| `RuneCore_Tier_III` | 2 | 2 | 2 | Arcano: 6 Mente + 3 Cristal; Ígneo: 6 Fogo + 3 Cristal (mais 1 augment `UpgradeItemTier`) | +100 |

O cajado Arcano segue o mesmo caminho de Tier II/III do pool Arcano.

---

## 3. Categorias, afixos e pools

Categorias de afixo: `RuneCore_Category_Offense`, `RuneCore_Category_Defense` e `RuneCore_Category_Utility`.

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

Pools:
- `RuneCore_Pool_Arcane`: Arcane, Elemental, Warding, Spellward, Focus, Vitality.
- `RuneCore_Pool_Ember`: Ember, Elemental, Flameward, Warding, Spellward, Vitality, Focus.

Os valores são sorteados a partir de `AffixRankValueRanges`, em passos de `ValueStep` (`0.01` para percentuais, `1` para vida/mana).

---

## 4. Gear sets

| Conjunto | Bônus com 2 peças | Bônus com 4 peças |
| :--- | :--- | :--- |
| `RuneCore_Set_Arcane` — Arcane Attire | +20 Mana | +20 Vida e +30 Mana |
| `RuneCore_Set_Ember` — Ember Attire | +15 Vida | +25 Vida e +15 Mana |

Bônus de gear set contam apenas peças de armadura equipadas (cajado e item de utilidade ativo não contam).

---

## 5. Itens de augment

Craftáveis na `Workbench`; empilham até 25 unidades. Usam o modelo próprio `Common/Items/Itemization/RuneCore_Augment.blockymodel` com cinco texturas e ícones próprios (um por família de augment), mantendo `Ingredient_Rune_Shard` como pai para compatibilidade de receita/comportamento.

| Item | Ação nativa | Receita (`Workbench`) |
| :--- | :--- | :--- |
| `RuneCore_Augment_AddAffix` | `AddAffix` — adiciona um afixo aleatório do pool às categorias com slot livre | 2 Mente + 1 Cristal + 1 Caos |
| `RuneCore_Augment_RerollAffix` | `RerollAffix` — troca um afixo aleatório por outro da mesma categoria | 2 Caos + 1 Tempo + 1 Cristal |
| `RuneCore_Augment_RerollValues` | `RerollAffixValues` — sorteia novamente os valores dos afixos | 2 Tempo + 1 Cristal + 1 Éter |
| `RuneCore_Augment_UpgradeRank` | `UpgradeAffixRank` — sobe um afixo aleatório para o próximo rank | 2 Éter + 1 Mente + 1 Cristal |
| `RuneCore_Augment_UpgradeTier` | `UpgradeItemTier` — avança o item para o próximo tier da sua trilha | 2 Metal + 1 Éter + 1 Cristal |

O `UpgradeItemTier` consome também os materiais definidos em `Itemization.ItemTierUpgrades` do item.

---

## 6. Bancada de Encantamento

`RuneCore_Enchanting_Bench` é uma bancada craftável na `Workbench`:
- Receita: 2 Metal + 2 Cristal + 2 Mente.
- Usa o modelo próprio `Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel`, textura e ícone próprios (o `Parent` `Bench_Arcane` é mantido apenas para registro de comportamento do item).
- A interação `Use` executa `OpenItemizationBench`, abrindo a interface nativa de Itemization do Hytale.

Fluxo:
1. Craft e coloque a `RuneCore_Enchanting_Bench` no mundo.
2. Clique com o botão de uso para abrir a bancada.
3. Coloque o equipamento RuneCore no slot e o item de augment desejado.
4. Para `UpgradeItemTier`, tenha também os materiais de upgrade no inventário.
5. Aplique. O Hytale valida slots, rank compatível com o tier, custo e materiais.

## 7. Notas de qualidade e compatibilidade

- Os dois pools têm afixos suficientes em cada categoria para preencher todos os slots do Tier III (2 Ofensivo, 2 Defensivo, 2 Utilitário).
- A `RuneCore_Enchanting_Bench` declara explicitamente `Bench`, `BlockEntity.Components.BenchBlock` e `Interactions.Use` com `OpenItemizationBench`, exigidos pela API nativa.
- Todos os itens de equipamento pertencem a `RuneCore_Set_Arcane`, `RuneCore_Set_Ember` ou ao Cajado Arcano; o cajado não conta para bônus de conjunto.
- O cálculo usa os assets nativos de `Itemization` (`ItemRoller`, `ItemizationBenchWindow`), portanto os valores de rank, compatibilidade de tier, custos e consumo de materiais são validados pelo Hytale.

> **Compatibilidade:** este sistema depende do Hytale 0.9.0 (pré-release; a partir de 0.9.0-pre.2+). No release 0.8.x os assets de Itemization não são carregados pelo servidor; use a branch/tag compatível com release apenas se precisar rodar sem pre-release.
