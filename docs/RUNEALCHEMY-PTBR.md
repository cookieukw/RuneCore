# RuneAlchemy — Encantamento e Itemization

> **Requisito:** Hytale **0.9.0** (pré-release; a partir de **0.9.0-pre.2+**) e Java 27.
> O RuneCore usa o sistema nativo de **Itemization** do Hytale: tiers de item, categorias e slots de afixo, pools de afixo, o Cajado Arcano encantável, 5 augments e a Bancada de Encantamento.

Os assets ficam em `Server/Itemization/` (definições) e os itens em `Server/Item/Items/Custom/Itemization/`.

---

## 1. Equipamentos encantáveis

### Cajado Arcano
`RuneCore_Weapon_Arcane_Staff` é o equipamento encantável restante do RuneCore. Usa o modelo próprio `Common/Items/Itemization/RuneCore_Arcane_Staff.blockymodel`, com textura e ícone próprios. O modelo do cajado é gerado em proporções nativas (~139 unidades de altura, raiz `R-Attachment` com sockets `Origin_Projectile`/`Origin_Item`), em atlas procedural por face 256×256 com retângulos UV top-left sem espelhamento e ícone diagonal 64×64, por `scripts/generate_arcane_staff_assets.py` (`--check` valida divergências).
Receita: 3 Mente + 2 Cristal + 2 Cobalt Bar. Pode receber afixos do pool Arcano e é standalone: as 8 armaduras Arcanas/Ígneas e os dois gear sets foram removidos, portanto não há bônus de conjunto.

O Cajado Arcano começa no **RuneCore Tier I** e pode subir até o **Tier III** usando o augment de upgrade de tier mais os materiais da tabela.

### Roll profiles de criação
Equipamentos RuneCore recém-fabricados são sorteados automaticamente pelo `ItemRoller` nativo do Hytale usando um `RollProfile` em `Server/Itemization/RollProfiles/`:

| Perfil | Tier alvo | Afixos aleatórios sorteados |
| :--- | :--- | :--- |
| `RuneCore_Roll_Arcane_T1` | I | 1 |
| `RuneCore_Roll_Arcane_T2` | II | 2 (60%) ou 3 (40%) |
| `RuneCore_Roll_Arcane_T3` | III | 3 (40%), 4 (40%) ou 5 (20%) |

`RuneAlchemyRolls.profileIdFor(itemId, tierId)` resolve a família Arcano e o tier para o cajado. Os perfis `RuneCore_Roll_Ember_T1/T2/T3` permanecem definidos para compatibilidade, mas nenhum item atual os utiliza. `RuneAlchemyCraftingListener` é um sistema ECS em `CraftRecipeEvent.Post` (que dispara antes de `giveOutput`): ele tira um snapshot dos slots dos contêineres do jogador e conclui na fila de tarefas do mundo depois que a saída fabricada é colocada no inventário. Só slots onde a saída principal da receita apareceu de novo (antes vazios ou com outro item id) são sorteados com `ItemRoller.roll`; itens pré-existentes não itemizados em outros slots — ou um slot que já tinha o mesmo item id — nunca são selecionados, e pilhas com metadados de `Itemization` são ignoradas. O resultado é informado no idioma do jogador. Teste qualquer perfil diretamente com o comando nativo `/itemization give <item> <rollProfile>`.

---

## 2. Tiers de item

| Tier | Slots Ofensivos | Slots Defensivos | Slots Utilitários | Custo de upgrade | Durabilidade extra |
| :--- | :---: | :---: | :---: | :--- | :---: |
| `RuneCore_Tier_I` | 1 | 1 | 1 | — | — |
| `RuneCore_Tier_II` | 2 | 2 | 1 | Cajado Arcano: 4 Mente (mais 1 augment `UpgradeItemTier`) | +50 |
| `RuneCore_Tier_III` | 2 | 2 | 2 | Cajado Arcano: 6 Mente + 3 Cristal (mais 1 augment `UpgradeItemTier`) | +100 |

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
- `RuneCore_Pool_Arcane`: Arcane, Elemental, Warding, Spellward, Focus, Vitality (usado pelo Cajado Arcano).
- `RuneCore_Pool_Ember`: Ember, Elemental, Flameward, Warding, Spellward, Vitality, Focus (pool de compatibilidade; nenhum item atual o utiliza).

Os valores são sorteados a partir de `AffixRankValueRanges`, em passos de `ValueStep` (`0.01` para percentuais, `1` para vida/mana).

---

## 4. Gear sets

Os dois gear sets (`RuneCore_Set_Arcane` e `RuneCore_Set_Ember`) foram removidos junto com as 8 armaduras. O Cajado Arcano é standalone e não há bônus de conjunto.

---

## 5. Itens de augment

Craftáveis na `Workbench`; empilham até 25 unidades. Usam o modelo próprio `Common/Items/Itemization/RuneCore_Augment.blockymodel` de relicário de cristal facetado (coleira/base douradas, autorado em unidades nativas de item na mão com raiz `R-Attachment`, base apoiada no pivô da mão, `Scale` 1.0 e retângulos UV top-left sem espelhamento; o atlas mantém densidade 4×) com cinco atlas procedurais distintos de UV por face 256×256 e ícones correspondentes (um por família de augment), mantendo `Ingredient_Rune_Shard` como pai para compatibilidade de receita/comportamento. Gerados por `scripts/generate_itemization_assets.py` (`--check` valida drift).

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
- Usa o modelo próprio `Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel`, textura procedural 512×512 de UV por face (`CustomModelScale` 0.5) e ícone correspondente: bancada de madeira escura/ferro com pano roxo bordado com runas, orbe de cristal brilhante, velas, tomos e sigilo arcano no painel traseiro (o `Parent` `Bench_Arcane` é mantido apenas para registro de comportamento do item). Os visuais são gerados por `scripts/generate_itemization_assets.py` (`--check` valida drift).
- A interação `Use` executa `OpenItemizationBench`, abrindo a interface nativa de Itemization do Hytale.

Fluxo:
1. Craft e coloque a `RuneCore_Enchanting_Bench` no mundo.
2. Clique com o botão de uso para abrir a bancada.
3. Coloque o equipamento RuneCore no slot e o item de augment desejado.
4. Para `UpgradeItemTier`, tenha também os materiais de upgrade no inventário.
5. Aplique. O Hytale valida slots, rank compatível com o tier, custo e materiais.

O modelo da Bancada de Encantamento é gerado em atlas procedural por face 512×512 nas proporções de bancadas nativas (~64×52×34 unidades efetivas com `CustomModelScale: 0.5`), mantendo o hitbox `Bench_Alchemy` e a interação `OpenItemizationBench` (`scripts/generate_itemization_assets.py --check`).

## 7. Notas de qualidade e compatibilidade

- O `RuneCore_Pool_Arcane` tem afixos suficientes em cada categoria para preencher todos os slots do Tier III (2 Ofensivo, 2 Defensivo, 2 Utilitário).
- A `RuneCore_Enchanting_Bench` declara explicitamente `Bench`, `BlockEntity.Components.BenchBlock` e `Interactions.Use` com `OpenItemizationBench`, exigidos pela API nativa.
- O Cajado Arcano é o único item de equipamento RuneCore; usa `RuneCore_Pool_Arcane` e não pertence a gear set.
- O cálculo usa os assets nativos de `Itemization` (`ItemRoller`, `ItemizationBenchWindow`), portanto os valores de rank, compatibilidade de tier, custos e consumo de materiais são validados pelo Hytale.

> **Compatibilidade:** este sistema depende do Hytale 0.9.0 (pré-release; a partir de 0.9.0-pre.2+). No release 0.8.x os assets de Itemization não são carregados pelo servidor; use a branch/tag compatível com release apenas se precisar rodar sem pre-release.
