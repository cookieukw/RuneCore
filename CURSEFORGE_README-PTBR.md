# RuneCore

![RuneCore](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png)

Colete essências elementais de criaturas e use-as para criar poções, grimórios e runas. O RuneCore expande a magia de Hytale com nove grimórios temáticos, 25 feitiços, 46 runas equipáveis, um Cajado Arcano aprimorável e rituais no Altar de Runas.

## Comece por aqui

1. Derrote criaturas para coletar essências elementais. Algumas, como Tempo e Ácido, são obtidas por fabricação.
2. Prepare poções na Mesa de Alquimia e fabrique grimórios e runas na bancada.
3. Escolha um feitiço com `G`. Para desbloquear todas as magias de um grimório permanentemente, absorva-o pelo seletor ou com clique direito enquanto o segura. Isso consome o livro.
4. Pressione `R` com qualquer essência ou um grimório na mão principal. Também dá para conjurar com clique direito segurando uma essência. A essência equipada não precisa combinar com a magia, mas você ainda precisa de mana e das essências exigidas pela receita da conjuração.

Projéteis podem ser lançados no ar. Feitiços direcionados precisam de um alvo válido, e magias pessoais afetam quem conjura.

## Nove grimórios temáticos

Cada grimório leva 3 segundos para ser fabricado na Bancada de Trabalho. A tabela mostra quais feitiços cada livro ensina e quais essências você precisa para fabricá-lo.

| Grimório | O que faz | Feitiços | Receita |
| :--- | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" width="56" alt="Fire"><br>**O Último Fôlego do Dragão** (Fogo) | Queime inimigos, monte armadilhas de fogo e canalize chamas. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/fireball.png" width="32" alt="Fireball"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/fire_trap.png" width="32" alt="Fire Trap"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/flamethrower.png" width="32" alt="Flamethrower"> | 2 Fogo + 1 Mente + 1 Caos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" width="56" alt="Ice"><br>**O Inverno de Vidro** (Gelo) | Ataque com projéteis de gelo, explosões congelantes e nevascas. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/frost_bolt.png" width="32" alt="Frost Bolt"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/ice_lance.png" width="32" alt="Ice Lance"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/frost_nova.png" width="32" alt="Frost Nova"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/blizzard.png" width="32" alt="Blizzard"> | 2 Gelo + 1 Mente + 1 Água |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" width="56" alt="Lightning"><br>**O Céu Partido** (Trovão) | Eletrocute um alvo ou encadeie raios entre inimigos. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/lightning_shock.png" width="32" alt="Lightning Shock"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/chain_lightning.png" width="32" alt="Chain Lightning"> | 2 Trovão + 1 Mente + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" width="56" alt="Poison"><br>**A Colmeia Pútrida** (Veneno) | Envenene inimigos com projéteis e esporos tóxicos. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/toxic_bolt.png" width="32" alt="Toxic Bolt"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/toxic_spores.png" width="32" alt="Toxic Spores"> | 2 Veneno + 1 Mente + 1 Morte |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" width="56" alt="Wind"><br>**Rosa dos Vendavais** (Vento) | Lance lâminas de vento e invoque um tornado. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/wind_blade.png" width="32" alt="Wind Blade"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/tornado.png" width="32" alt="Tornado"> | 2 Vento + 1 Mente + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" width="56" alt="Earth"><br>**A Raiz que Não Cede** (Terra) | Controle o terreno com raízes, espinhos, cipós e totens de lentidão. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/entangling_roots.png" width="32" alt="Entangling Roots"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/slowness_totem.png" width="32" alt="Slowness Totem"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/thorns.png" width="32" alt="Thorns"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/vine_prison.png" width="32" alt="Vine Prison"> | 2 Terra + 1 Mente + 1 Vida |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" width="56" alt="Life"><br>**O Livro do Último Pulso** (Vida) | Cure, purifique e invoque aliados. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/mend.png" width="32" alt="Mend"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/healing_aura.png" width="32" alt="Healing Aura"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/healing_totem.png" width="32" alt="Healing Totem"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/purify.png" width="32" alt="Purify"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/summon.png" width="32" alt="Summon"> | 2 Vida + 1 Mente + 1 Luz |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" width="56" alt="Void"><br>**Do Outro Lado do Olho** (Vazio) | Espalhe corrupção e abra um portal do vazio. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/corruption_orb.png" width="32" alt="Corruption Orb"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/void_portal.png" width="32" alt="Void Portal"> | 2 Vazio + 1 Mente + 1 Sombra |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Shadow.png" width="56" alt="Shadow"><br>**A Sentença sem Lâmina** (Sombra) | Marque inimigos para deixá-los mais vulneráveis. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/vulnerable_mark.png" width="32" alt="Vulnerable Mark"> | 2 Sombra + 1 Mente + 1 Vazio |

O **Primeiro Códice** (`RuneCore_Grimoire`) continua funcionando em mundos existentes e contém os 25 feitiços. Por padrão, ele não tem receita.

## Runas: núcleo, suporte e passivas

- **Runas de núcleo (27)** concedem habilidades ativas de arma. Encaixe uma runa de núcleo em uma linha na **Bancada de Habilidades**, segure uma arma e conjure com `Ability2` ou `Ability3` (reatribuíveis em Controles).
- **Runas de suporte (11)** modificam uma habilidade de núcleo compatível: dano, custo de mana, recarga, área, duração, efeitos elementais e mais. Até duas de suporte cabem em uma linha com uma runa de núcleo, e suportes duplicados se acumulam. Exigem palavras-chave compatíveis (por exemplo `Damage`, `Aoe`, `Duration`).
- **Runas passivas (8)** concedem bônus fixos de combate enquanto encaixadas em um slot de suporte ou carregadas na **Bolsa de Runas** (até 8 passivas distintas por padrão, configurável em `runecore-config.json`). Passivas encaixadas têm prioridade sobre as da bolsa; duplicatas não acumulam.
- Todas as 46 runas são fabricadas na **Bancada de Trabalho**; receitas e efeitos estão na [Referência completa das runas](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#referência-completa-das-runas-46).

## Artefatos, Runas de Mundo e o Altar Rúnico

- **Artefatos (4):** clique com o botão direito para ativar o poder de cada artefato (nova, proteção, salto ou pulso do vazio); cada um tem sua própria recarga por jogador.
- **Runas de Mundo (4):** coloque um **Altar Rúnico** e interaja com ele segurando uma Runa de Mundo para realizar um ritual ao redor do altar (dano/cura, congelamento, corrente de tempestade ou puxão do vazio). Cada ritual consome uma Runa de Mundo e deixa o altar em recarga curta.
- **Renove artefatos:** use o altar segurando um Artefato para zerar a recarga dele sem gastar uma Runa de Mundo.
- Receitas e efeitos completos estão em [Magia no mundo](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#magia-no-mundo-artefatos-runas-de-mundo-e-o-altar-rúnico).

### Galeria de runas

<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Aegis.svg" width="32" alt="Aegis"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Arcane.svg" width="32" alt="Arcane"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Battle.svg" width="32" alt="Battle"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Bulwark.svg" width="32" alt="Bulwark"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Executioner.svg" width="32" alt="Executioner"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Guardian.svg" width="32" alt="Guardian"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Piercing.svg" width="32" alt="Piercing"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Sorcery.svg" width="32" alt="Sorcery"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Accelerate.svg" width="32" alt="Accelerate"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Arc.svg" width="32" alt="Arc"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Aura.svg" width="32" alt="Aura"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Beast.svg" width="32" alt="Beast"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Bramble.svg" width="32" alt="Bramble"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cascade.svg" width="32" alt="Cascade"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Channeling.svg" width="32" alt="Channeling"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cinder.svg" width="32" alt="Cinder"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cleanse.svg" width="32" alt="Cleanse"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Corruption.svg" width="32" alt="Corruption"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Efficiency.svg" width="32" alt="Efficiency"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ember.svg" width="32" alt="Ember"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Empower.svg" width="32" alt="Empower"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Extended.svg" width="32" alt="Extended"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frost.svg" width="32" alt="Frost"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frostbite.svg" width="32" alt="Frostbite"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Glacier.svg" width="32" alt="Glacier"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Hex.svg" width="32" alt="Hex"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Inferno.svg" width="32" alt="Inferno"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Kindling.svg" width="32" alt="Kindling"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Lance.svg" width="32" alt="Lance"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Mire.svg" width="32" alt="Mire"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Nova.svg" width="32" alt="Nova"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Overload.svg" width="32" alt="Overload"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Rift.svg" width="32" alt="Rift"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Roots.svg" width="32" alt="Roots"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Sanctuary.svg" width="32" alt="Sanctuary"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Searing.svg" width="32" alt="Searing"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Shock.svg" width="32" alt="Shock"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Spores.svg" width="32" alt="Spores"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Storm.svg" width="32" alt="Storm"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Tempest.svg" width="32" alt="Tempest"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venom.svg" width="32" alt="Venom"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venomous.svg" width="32" alt="Venomous"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vine.svg" width="32" alt="Vine"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vital.svg" width="32" alt="Vital"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ward.svg" width="32" alt="Ward"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Zephyr.svg" width="32" alt="Zephyr">

## Mesas, bancadas e o Altar Rúnico

| Estação | Tipo / acesso | O que faz / receitas |
| :--- | :--- | :--- |
| **Mesa de Alquimia** (`Alchemy Bench`) | Nativa do Hytale | Cria as poções de [Essências, loot e receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções) (frasco + essência + material secundário; 4s base). |
| **Bancada de Trabalho** (`Workbench` / `Workbench_Crafting`) | Nativa do Hytale | 9 grimórios temáticos (3s), 46 runas (2s), Cajado Arcano (3s), 5 augments (2s), 4 artefatos + 4 runas de mundo (2s), Bancada de Encantamento (4s) e Altar Rúnico (4s); sem conhecimento. |
| **Bancada de Habilidades** | Estação nativa do Hytale | Encaixa runas de núcleo, suporte e passivas. |
| **Bancada de Encantamento** | Bancada de Trabalho (4s): 2 Metal + 2 Cristal + 2 Mente | Aplica augments e aprimora o Cajado Arcano. |
| **Altar Rúnico** | Bancada de Trabalho (4s): 2 Metal + 2 Cristal + 2 Terra | Consome Runas de Mundo em rituais ou encerra a recarga de um Artefato. |

## Cajado Arcano e RuneAlchemy

Fabrique o Cajado Arcano na bancada e use aprimoramentos na Mesa de Encantamento para adicionar ou trocar bônus e evoluir o Cajado até o tier III. A Mesa de Alquimia também oferece poções de cura, combate, movimento e utilidade.

### Artefatos

| Artefato | Recarga | Efeito | Receita (`Workbench`) |
| :--- | :---: | :--- | :--- |
| Coração de Brasa | 8s | Nova de brasas de 6m: 10 de dano de fogo + queimadura (5s) em inimigos, +2 de vida em aliados próximos | 2 Fogo + 1 Sangue + 1 Cristal |
| Sigilo de Gelo | 10s | Barreira de gelo de 5,5m: +5 de vida e resistência (6s) em aliados; 4 de dano + lentidão (4s) em inimigos | 2 Gelo + 1 Mente + 1 Cristal |
| Pena de Vendaval | 7s | Passo de vento de 10m na direção da mira com queda lenta (3s) e VFX de vento | 2 Vento + 1 Éter + 1 Cristal |
| Olho do Vazio | 11s | Pulso do vazio de 7m: 6 de dano + `RuneCore_Corruption` (6s) + `RuneCore_Mark` (6s) em inimigos | 2 Vazio + 1 Sombra + 1 Cristal |

### Runas de Mundo e rituais do altar

| Runa de Mundo | Ritual do altar (8m / corrente de tempestade 10m) | Receita (`Workbench`) |
| :--- | :--- | :--- |
| Runa de Mundo da Brasa | 14 de dano + queimadura (6s) em inimigos; aliados curam 4 + regeneração (5s) | 2 Fogo + 1 Caos + 1 Cristal |
| Runa de Mundo do Gelo | 8 de dano + congelamento (2,5s) + lentidão (6s) em inimigos; aliados curam 4 + resistência (6s) | 2 Gelo + 1 Éter + 1 Cristal |
| Runa de Mundo da Tempestade | Arcos em até 4 inimigos a 10m: 8 de dano + atordoamento elétrico (2,5s); aliados ganham força (5s) | 2 Trovão + 1 Vento + 1 Cristal |
| Runa de Mundo do Vazio | Puxa e atinge até 14 inimigos: 8 de dano + corrupção (6s); aliados ganham queda lenta (4s) | 2 Vazio + 1 Sombra + 1 Cristal |

Interaja com o altar colocado no mundo enquanto segura uma Runa de Mundo. Cada ritual consome uma runa e deixa o altar em recarga por 4 segundos. Para encerrar a recarga de um Artefato, interaja com o altar segurando o Artefato.

## Poções na Mesa de Alquimia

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

![Poções do RuneCore](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_potions.png)

## HUD e inventário experimentais

O HUD mostra bússola, barras de vida e mana, recarga do feitiço, efeitos ativos e hotbar em losangos. No criativo, ele ganha uma paleta dourada.

O inventário do RuneCore tem espaço para equipamentos, fabricação de bolso, mochila e bolsa de runas, com arrastar e soltar e painel de detalhes dos itens. Abra com `I` ou `/rcinv`. `Tab` ainda abre o inventário do jogo base. Use `/rcui mod` ou `/rcui base` para alternar a interface.

![HUD do RuneCore](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/hud.png)

![Inventário experimental](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory.png)

### Mais capturas do jogo

![RuneCore no jogo 1](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-03-02.png)

![RuneCore no jogo 2](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-43-23.png)

![RuneCore no jogo 3](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-43-27.png)

![RuneCore no jogo 4](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-43-34.png)

## Controles essenciais

| Tecla ou comando | Ação |
| --- | --- |
| `G` | Abrir o seletor de feitiços |
| `[` / `]` | Alternar a magia selecionada |
| `R` | Conjurar com uma essência ou um grimório na mão |
| `I` | Abrir o inventário do RuneCore |
| `Ability2` / `Ability3` | Usar habilidades de runa da arma |

## Instalação

Requer **Hytale 0.9.0 prévia (0.9.0-pre.2 ou posterior)**. Coloque o JAR do RuneCore na pasta `Mods` do Hytale, abra o jogo e entre em um mundo.

## Guias e créditos

- [Guia completo e capturas de tela](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md)
- [Manual do jogador](https://github.com/cookieukw/RuneCore/blob/main/RuneCore_Manual-PTBR.md)
- [English](https://github.com/cookieukw/RuneCore/blob/main/README.md)

O HUD e o inventário experimentais foram inspirados no [conceito de interface para Hytale de DJ Ostrander no ArtStation](https://www.artstation.com/artwork/obK2dO). A interface é uma adaptação e não reutiliza recursos do conceito original.

Licença: [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/).
