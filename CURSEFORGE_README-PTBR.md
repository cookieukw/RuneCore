# RuneCore

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="RuneCore" height="200">
</p>

_Leia em [inglês](https://github.com/cookieukw/RuneCore/blob/main/README.md) · [Manual do jogador](https://github.com/cookieukw/RuneCore/blob/main/RuneCore_Manual-PTBR.md)_

Derrote criaturas para coletar essências elementais e transforme o que encontrar em poções, grimórios e runas. O RuneCore adiciona nove grimórios com 25 feitiços, 46 runas equipáveis, um Cajado Arcano que você pode aprimorar e um Altar Rúnico para rituais.

**O RuneCore 2.0.0 está em desenvolvimento.**

## Por onde começar

1. [Instalação e requisitos](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#instalação-e-requisitos)
2. [Como o RuneCore funciona](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#como-o-runecore-funciona)
3. [HUD, inventário concept e controles](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#hud-inventário-concept-e-controles)
4. [Guia do jogador: do primeiro feitiço ao altar](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#guia-do-jogador-do-primeiro-feitiço-ao-altar)
5. [Os 25 feitiços](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#os-25-feitiços)
6. [46 runas: modele seu feitiço](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#46-runas-modele-seu-feitiço)
7. [RuneAlchemy e Encantamento](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#runealchemy-e-encantamento)
8. [Magia no mundo: artefatos, runas de mundo e o Altar Rúnico](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#magia-no-mundo-artefatos-runas-de-mundo-e-o-altar-rúnico)
9. [Essências, loot e receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções)
10. [Combate, atributos e efeitos de status](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#combate-atributos-e-efeitos-de-status)
11. [Por dentro: API, ferramentas e build](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#por-dentro-api-ferramentas-e-build)
12. [Identidade visual e galeria](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#identidade-visual-e-galeria)

## Instalação e requisitos

Requer **Hytale 0.9.0 pré-release (a partir da 0.9.0-pre.2)**.

1. Coloque o JAR do RuneCore na pasta `Mods` do Hytale.
2. Inicie o Hytale e entre em um mundo.
3. Colete essências e fabrique seu primeiro grimório ou sua primeira runa na Bancada de Trabalho.

---

## Como o RuneCore funciona

O RuneCore é uma expansão de magia elemental para Hytale. Cace criaturas para coletar **essências**, fabrique **poções, grimórios e runas** nas estações nativas, **absorva grimórios** para aprender feitiços permanentemente e conjure-os com uma tecla ou botão do mouse. As runas moldam as habilidades da sua arma, artefatos e Runas de Mundo adicionam magia em escala maior, e o Cajado Arcano evolui pelo encantamento de RuneAlchemy.

### O ciclo principal

1. **Cace essências elementais** — chance-base de 25% em criaturas do elemento correspondente.
2. **Fabrique nas estações** — a **Mesa de Alquimia** nativa prepara poções; a **Bancada de Trabalho** fabrica grimórios temáticos, as 46 runas, o Cajado Arcano, augments, artefatos, Runas de Mundo, a Bancada de Encantamento e o Altar Rúnico.
3. **Aprenda feitiços** — fabrique um grimório temático, segure-o e clique com o botão direito para absorvê-lo (ou pressione `G` e use **Absorver grimório**, ou `/grimoire absorb`). Absorver desbloqueia permanentemente todos os feitiços daquele grimório e consome o livro.
4. **Selecione e conjure** — escolha um feitiço com `G` ou `/grimoire select <feitiço>`; pressione `R` (ou clique direito com qualquer item que não seja grimório) para conjurar. Alterne os feitiços desbloqueados com `[` e `]`. Os custos aparecem em mana e essências elementais; leve as essências necessárias na mochila e tenha mana suficiente.
5. **Encaixe runas** — na **Bancada de Habilidades**, combine uma runa de núcleo com até duas de suporte por linha. Runas de núcleo concedem habilidades de arma (`Ability2` / `Ability3`); runas de suporte as modificam; runas passivas funcionam encaixadas ou na Bolsa de Runas.
6. **Fique mais forte** — encante o Cajado Arcano, equipe artefatos, realize rituais de Runas de Mundo no Altar Rúnico e prepare poções de utilidade para a próxima caçada.

### Grimórios e feitiços

- **Absorva para aprender:** com um grimório na mão, o clique direito absorve o livro e desbloqueia todos os seus feitiços. `G` abre o seletor do grimório segurado e mostra o botão **Absorver grimório**; `/grimoire absorb` faz o mesmo pelo chat.
- **Conjure a qualquer momento:** depois de aprender feitiços, você não precisa segurar um grimório. Selecione um com `G` (ou `/grimoire select`, `/grimoire next`, `/grimoire prev`, `/switchspell`, `[` / `]`) e conjure com `R` ou clique direito segurando qualquer item que não seja grimório ou de mãos vazias.
- **Nove grimórios temáticos** cobrem 25 feitiços; a primeira seleção nunca é automática, então escolha um feitiço antes de conjurar. O antigo **Primeiro Códice** (`RuneCore_Grimoire`) continua contendo os 25 feitiços em mundos antigos.
- **Página do seletor:** `G` abre o seletor de grimório no jogo; `/grimoire list` ou `/grimoire select` abrem a mesma página. `/grimoire list --text` imprime a lista no chat, `/grimoire search <texto>` filtra e `/grimoire current` mostra o feitiço ativo.
- **Custos dos feitiços:** cada conjuração consome mana (da barra de mana) mais a essência elemental mostrada na tabela de feitiços, e inicia a recarga. Feitiços de projétil podem ser mirados no ar; feitiços direcionados precisam de um inimigo válido; feitiços autocentrados afetam o conjurador.
- **Prévia de admin:** `/grimoire demo` (segurando um grimório) percorre os feitiços daquele grimório com conjurações grátis e sem recarga para prévias e capturas de tela; `/grimoire demo stop` encerra sem alterar a seleção salva.

### Runas: núcleo, suporte e passivas

- **Runas de núcleo (27)** concedem habilidades ativas de arma. Encaixe uma runa de núcleo em uma linha na **Bancada de Habilidades**, segure uma arma e conjure com `Ability2` ou `Ability3` (reatribuíveis em Controles).
- **Runas de suporte (11)** modificam uma habilidade de núcleo compatível: dano, custo de mana, recarga, área, duração, efeitos elementais e mais. Até duas de suporte cabem em uma linha com uma runa de núcleo, e suportes duplicados se acumulam. Exigem palavras-chave compatíveis (por exemplo `Damage`, `Aoe`, `Duration`).
- **Runas passivas (8)** concedem bônus fixos de combate enquanto encaixadas em um slot de suporte ou carregadas na **Bolsa de Runas** (até 8 passivas distintas por padrão, configurável em `runecore-config.json`). Passivas encaixadas têm prioridade sobre as da bolsa; duplicatas não acumulam.
- Todas as 46 runas são fabricadas na **Bancada de Trabalho**; receitas e efeitos estão na [Referência completa das runas](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#referência-completa-das-runas-46).

### Artefatos, Runas de Mundo e o Altar Rúnico

- **Artefatos (4):** clique com o botão direito para ativar o poder de cada artefato (nova, proteção, salto ou pulso do vazio); cada um tem sua própria recarga por jogador.
- **Runas de Mundo (4):** coloque um **Altar Rúnico** e interaja com ele segurando uma Runa de Mundo para realizar um ritual ao redor do altar (dano/cura, congelamento, corrente de tempestade ou puxão do vazio). Cada ritual consome uma Runa de Mundo e deixa o altar em recarga curta.
- **Renove artefatos:** use o altar segurando um Artefato para zerar a recarga dele sem gastar uma Runa de Mundo.
- Receitas e efeitos completos estão em [Magia no mundo](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#magia-no-mundo-artefatos-runas-de-mundo-e-o-altar-rúnico).

### Cajado Arcano, RuneAlchemy e Encantamento

O **Cajado Arcano** é o equipamento encantável. Fabrique-o na Bancada de Trabalho e use **augments** na **Bancada de Encantamento** para adicionar afixos, trocar tipos ou valores de afixos e melhorar grau e tier até o Tier III. Os rolls seguem `RuneCore_Pool_Arcane`; veja [RuneAlchemy e Encantamento](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#runealchemy-e-encantamento).

### Essências, poções e atributos de combate

- **20 essências elementais** caem de criaturas (25% base) e alimentam feitiços, runas, poções, grimórios e magia do mundo. Essências de Tempo e Ácido são fabricadas; veja [Essências, loot e receitas de poções](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-loot-e-receitas-de-poções).
- **Poções (26)** são preparadas na **Mesa de Alquimia** nativa e cobrem movimento, combate, cura e utilidade.
- **Atributos de combate** (armadura, resistência mágica, redução de dano, dano físico/mágico/verdadeiro, penetração, escudo) e **efeitos de status** (queimadura, veneno, congelamento, sangramento, regeneração etc.) sustentam os combates; veja [Combate, atributos e efeitos de status](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#combate-atributos-e-efeitos-de-status).

---

## HUD, inventário concept e controles

O RuneCore inclui uma interface opcional: uma HUD conceitual desenhada com `CustomUIHud` e uma página de inventário concept experimental. Na primeira entrada em um mundo, um popup pergunta se você quer **Usar UI do RuneCore** ou **Manter UI padrão do Hytale**. Fechar com `ESC` mantém a configuração atual e pergunta de novo na próxima vez; você pode trocar a qualquer momento com `/rcui base`, `/rcui mod` ou `/rcui status`.

### HUD customizada

- **Bússola** no topo central com pontos cardeais/intercardinais e marcadores do mapa em tempo real do `WorldMapTracker` do jogador (spawn, casa/respawn, morte, outros jogadores e pins), usando os ícones nativos do jogo dentro de uma janela de ±90°.
- **Barras de vida e mana** suavizadas a partir do `EntityStatMap` do jogador.
- **Medidor circular de habilidade/feitiço** à esquerda das barras: mostra o ícone do feitiço selecionado, o arco de recarga, ou a espada + energia de assinatura quando não há feitiço selecionado (ou a skin dourada no modo Criativo).
- **Hotbar em favo de 11 slots**: slots `1–9` nos losangos superiores/inferiores mais `Z` (utilitário) e `X` (ferramenta); o slot ativo fica destacado e a hotbar escurece após 15 s sem atividade enquanto vida/mana continuam visíveis.
- **Painel de efeitos de status** mostrando buffs/debuffs ativos com temporizadores; `/hudstatus` pré-visualiza com todos os slots preenchidos.
- **Skin criativa**: no modo Criativo a HUD muda para a variante dourada.

A HUD customizada é apenas visual; as teclas nativas continuam controlando movimento, slots da hotbar e menus. Os componentes nativos `Health`, `Mana`, `Compass`, `Abilities`, `Hotbar`, `InputBindings`, `Stamina` e `StatusIcons` ficam ocultos enquanto a HUD do RuneCore está ativa.

### Inventário concept

Abra com `I` ou `/rcinv` com a UI do RuneCore ativada. É um **experimento**: `TAB` continua abrindo o inventário comum do jogo; reatribua `RuneCore_OpenInventory` em Controles se preferir outra tecla.

- **Coluna esquerda:** prévia do personagem, armadura, slots de utilitário, hotbar e atributos de combate do RuneCore (vida, mana, vigor, armadura, resistência mágica, redução de dano, escudo, dano físico/mágico).
- **Centro:** grade de armazenamento e losangos da hotbar; todas as grades usam `ItemGrid` nativo com arrastar e soltar, além de clicar para selecionar/mover/trocar, clique direito para transferência rápida e duplo clique para transferir.
- **Abas:** **Fabricação de Bolso** (receitas de fieldcraft com lista de ingredientes e botões fabricar/x10/tudo), **Mochila** (desbloqueia com o upgrade de mochila), **Bolsa de Runas** (slots de runas passivas) e **Memórias** (bloqueada até o Templo Esquecido).
- **Painel direito:** informações do item em foco/selecionado com ícone, quantidade, qualidade e durabilidade.

### Controles e atalhos

| Entrada | Ação |
| :--- | :--- |
| **`R`** | Conjura o feitiço selecionado (`RuneCore_CastSpell`). |
| **Clique direito (item que não é grimório / mão vazia)** | Conjura o feitiço selecionado. |
| **Clique direito (segurando um grimório)** | Absorve o grimório e desbloqueia seus feitiços permanentemente. |
| **`G`** | Abre o seletor de grimório (`RuneCore_OpenGrimoire`); segurando um grimório também oferece **Absorver grimório**. |
| **`[` / `]`** | Seleciona o feitiço desbloqueado anterior / próximo (`RuneCore_PrevSpell` / `RuneCore_NextSpell`). |
| **`I`** | Abre/fecha o inventário concept do RuneCore (`RuneCore_OpenInventory`). |
| **`Ability2` / `Ability3`** | Conjura as habilidades de arma encaixadas a partir de runas de núcleo na Bancada de Habilidades. |
| **Clique direito com um Artefato** | Ativa o poder dele (recarga por jogador). |
| **Interagir com o Altar Rúnico segurando Runa de Mundo / Artefato** | Realiza o ritual da Runa de Mundo / renova a recarga do Artefato. |
| **`ESC`** | Fecha uma página do RuneCore (o popup de escolha de UI mantém o modo atual). |

Todos os atalhos do RuneCore aparecem em **Controles** do Hytale e podem ser reatribuídos. Comandos úteis no chat:

| Comando | Função |
| :--- | :--- |
| `/rcui base` · `/rcui mod` · `/rcui status` | Alterna/salva entre a UI padrão do Hytale e a UI do RuneCore, ou mostra o modo atual. |
| `/rcinv` | Abre/fecha o inventário concept (alias `/inventoryconcept`). |
| `/grimoire list` · `/grimoire select <feitiço>` | Abre o seletor visual ou seleciona um feitiço diretamente. |
| `/grimoire absorb` | Absorve o grimório segurado. |
| `/grimoire current` · `/grimoire next` · `/grimoire prev` | Mostra ou alterna o feitiço ativo. |
| `/grimoire search <texto>` · `/grimoire list --text` | Busca/filtra ou lista os feitiços no chat. |
| `/switchspell` | Passa para o próximo feitiço desbloqueado. |
| `/hudstatus` | Pré-visualiza o painel de efeitos de status da HUD. |
| `/grimoire demo` · `/grimoire demo stop` | Tour de conjuração grátis do grimório segurado, só para admins. |
| `/combatstats view` · `/combatstats set|add|reset ...` | Inspeciona ou ajusta atributos de combate (testes). |
| `/rune effect <id>` | Testa um efeito de status registrado. |

### Capturas de tela da UI

As imagens abaixo são slots reservados em `docs/assets/screenshots/ui/` (arquivos placeholder já no repositório). Substitua cada arquivo pelo seu print usando o mesmo nome; os arquivos Markdown atualizam sozinhos.

| | |
| :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/hud.png" width="100%" alt="HUD do RuneCore"><br>**HUD do RuneCore**<br>Visão no jogo: bússola + marcadores, barras de vida/mana, círculo de habilidade/feitiço, hotbar em favo e painel de status. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/ui-choice.png" width="100%" alt="Escolha de UI na primeira entrada"><br>**Escolha de UI na primeira entrada**<br>O popup de boas-vindas perguntando se você quer usar a UI do RuneCore ou manter a UI padrão do Hytale. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory.png" width="100%" alt="Inventário concept"><br>**Inventário concept**<br>Página principal: prévia do personagem, equipamentos, armazenamento, hotbar, atributos de combate e informações do item. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory-crafting.png" width="100%" alt="Inventário concept — Fabricação de Bolso"><br>**Inventário concept — Fabricação de Bolso**<br>Aba Fabricação de Bolso com lista de receitas, ingredientes e botões de fabricar. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory-runebag.png" width="100%" alt="Inventário concept — Bolsa de Runas"><br>**Inventário concept — Bolsa de Runas**<br>Aba Bolsa de Runas mostrando os slots de runas passivas. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/grimoire-selector.png" width="100%" alt="Seletor de grimório"><br>**Seletor de grimório**<br>Seletor de feitiços aberto com G (ou /grimoire list / select), incluindo o botão Absorver grimório. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/status-effects.png" width="100%" alt="Painel de efeitos de status da HUD"><br>**Painel de efeitos de status da HUD**<br>Painel de efeitos de status da HUD com buffs/debuffs ativos e temporizadores (ou a prévia /hudstatus). | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/creative-hud.png" width="100%" alt="HUD no modo criativo"><br>**HUD no modo criativo**<br>Skin dourada da HUD do RuneCore no modo criativo. |

---

## Guia do jogador: do primeiro feitiço ao altar

### 1. Colete essências elementais

Cace as criaturas que soltam o elemento de que você precisa. A chance-base de obter uma essência é de **25%**; consulte a [tabela de essências](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#essências-elementais) para saber onde conseguir cada uma e como fabricar Tempo e Ácido.

### 2. Prepare suas primeiras poções

Na **Mesa de Alquimia**, combine um Frasco de Vidro, essência elemental e um ingrediente secundário. Experimente [Velocidade ou Regeneração](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#poções-na-mesa-de-alquimia) antes da próxima caçada.

### 3. Escolha um grimório temático

Fabrique um [grimório temático](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#nove-grimórios-temáticos) na Bancada de Trabalho. Segure-o e clique com o botão direito para **absorvê-lo** — ou pressione `G` e clique em **Absorver grimório**, ou use `/grimoire absorb` — para desbloquear permanentemente todos os feitiços dele (o livro é consumido). Fogo oferece dano direto e uma armadilha; Gelo pode congelar inimigos; Vida permite curar e remover efeitos negativos.

### 4. Monte uma linha de runas

Na **Bancada de Habilidades**, encaixe uma runa de núcleo e até duas de suporte por linha. Segure uma arma e conjure com `Ability2` ou `Ability3`. Experimente Ember ou Frost com Empower para causar +35% de dano em uma habilidade com a palavra-chave `Damage`. Veja as [receitas e os efeitos das runas](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#referência-completa-das-runas-46).

### 5. Escolha e conjure um feitiço

Pressione `G` (ou use [`/grimoire list`](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md#spell-selector) / `/grimoire select`) para abrir o seletor e escolher um feitiço desbloqueado. Conjure com `R` ou clique direito com qualquer item que não seja grimório, e alterne com `[` / `]` ou `/switchspell`. Leve as essências exigidas e reserve mana para a conjuração.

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

Você começa sem nenhum feitiço selecionado. Fabrique um grimório temático e **absorva-o** — clique com o botão direito segurando-o, pressione `G` e clique em **Absorver grimório**, ou use `/grimoire absorb` — para desbloquear permanentemente todos os seus feitiços (o livro é consumido). Depois de absorver, pressione `G` (ou `/grimoire list` / `/grimoire select`) para abrir o seletor no jogo e escolher qualquer feitiço desbloqueado. A tabela abaixo cobre os 25 feitiços; conjurar consome mana e as essências elementais listadas. As capturas de tela dos feitiços no fim desta seção usam os arquivos reservados em `docs/assets/screenshots/spells/`.

Os 25 feitiços têm **animação própria de conjuração**: cada conjuração (R, clique direito ou demo) envia um gesto único de braços e mãos gerado em `Common/Characters/Animations/RuneCore/FirstPerson/<feitiço>_FPS.blockyanim` pelo conjunto `RuneCore_SpellFirstPerson` (pacote `PlayAnimation`; fallback de terceira pessoa no `Cast_Hurl_Charged` nativo). Os gestos começam e terminam na pose neutra para devolver a mão ao item em uso; o gatilho é `SpellFirstPersonAnimations` após o cast ser aceito.

| Ícone | Feitiço | Grimório | Custo | Recarga | Efeito |
| :---: | :--- | :--- | :--- | :---: | :--- |
| ![Fireball](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/fireball.png) | **Fireball** `fireball` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="O Último Fôlego do Dragão" height="28"> **Fogo** | 20 mana + 1 Fogo | 2,0s | Lança um projétil fireball cabeça de dragão (modelo próprio, som de lançamento, explosão de chamas): dano de fogo 15 + queimadura (5s). |
| ![Toxic Bolt](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/toxic_bolt.png) | **Toxic Bolt** `toxic_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" alt="A Colmeia Pútrida" height="28"> **Veneno** | 15 mana + 1 Veneno | 1,5s | Lança um dardo tóxico de ferrão de vespa (modelo amarelo/roxo próprio, silvo/impacto): dano 6 + `Poison_T1` real (7s). |
| ![Frost Bolt](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/frost_bolt.png) | **Frost Bolt** `frost_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="O Inverno de Vidro" height="28"> **Gelo** | 18 mana + 1 Gelo | 1,75s | Lança um projétil cometa de neve azul (modelo 3D próprio, núcleo com floco de neve e cauda de cristais de gelo): dano de gelo 8 + congelamento (1,5s) + frio (4s). |
| ![Mend](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/mend.png) | **Mend** `mend` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="O Livro do Último Pulso" height="28"> **Vida** | 20 mana + 1 Vida | 3,0s | Autocentrado: cura instantânea + regeneração. |
| ![Entangling Roots](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/entangling_roots.png) | **Entangling Roots** `entangling_roots` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="A Raiz que Não Cede" height="28"> **Terra** | 18 mana + 1 Terra | 3,0s | Prende o alvo no lugar por 5s com trava real de movimento a até **32m** e VFX de trança de raízes ancorada no chão (rangido e fibras estalando). |
| ![Toxic Spores](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/toxic_spores.png) | **Toxic Spores** `toxic_spores` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" alt="A Colmeia Pútrida" height="28"> **Veneno** | 18 mana + 1 Veneno | 2,25s | Praga de esporos (DoT) por 8s com nuvem fúngica âmbar/verde pulsante e estalos nos ticks de dano. |
| ![Lightning Shock](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/lightning_shock.png) | **Lightning Shock** `lightning_shock` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" alt="O Céu Partido" height="28"> **Trovão** | 20 mana + 1 Trovão | 2,5s | Dano elétrico instantâneo + atordoamento elétrico (3s). |
| ![Ice Lance](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/ice_lance.png) | **Ice Lance** `ice_lance` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="O Inverno de Vidro" height="28"> **Gelo** | 18 mana + 1 Gelo | 2,25s | Lança uma lança de gelo facetada longa (modelo 3D cristalino próprio com aletas de gelo): dano de gelo 10 + congelamento (3s) + frio (6s). |
| ![Wind Blade](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/wind_blade.png) | **Wind Blade** `wind_blade` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" alt="Rosa dos Vendavais" height="28"> **Vento** | 15 mana + 1 Vento | 1,5s | Lança uma meia-lua cortante turquesa em camadas (modelo 3D próprio com gume brilhante): dano de vento 8 + empurrão + lentidão (6s). |
| ![Corruption Orb](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/corruption_orb.png) | **Corruption Orb** `corruption_orb` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" alt="Do Outro Lado do Olho" height="28"> **Vazio** | 22 mana + 1 Vazio | 2,75s | Lança um orbe olho do vazio (modelo 3D próprio em obsidiana com pupila magenta luminosa): dano 6 + corrupção real (DoT de 8s) com ecos violetas periódicos. |
| ![Healing Aura](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/healing_aura.png) | **Healing Aura** `healing_aura` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="O Livro do Último Pulso" height="28"> **Vida** | 25 mana + 1 Vida | 3,5s | Autocentrado: cura instantânea + aura de cura verde/dourada respirante (10s) com anéis pulsantes e sino suave. |
| ![Vulnerable Mark](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/vulnerable_mark.png) | **Vulnerable Mark** `vulnerable_mark` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Shadow.png" alt="A Sentença sem Lâmina" height="28"> **Sombras** | 16 mana + 1 Sombra | 3,0s | Marca o alvo: mais dano físico e elemental recebido (6s). |
| ![Healing Totem](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/healing_totem.png) | **Healing Totem** `healing_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="O Livro do Último Pulso" height="28"> **Vida** | 25 mana + 1 Vida | 5,0s | Implanta um campo de totem de cura persistente do servidor por 10s: cura aliados próximos a cada pulso com santuário turquesa/dourado e sons de sino. |
| ![Slowness Totem](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/slowness_totem.png) | **Slowness Totem** `slowness_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="A Raiz que Não Cede" height="28"> **Terra** | 20 mana + 1 Terra | 4,5s | Implanta um campo de totem de lentidão persistente do servidor por 10s: desacelera inimigos em 5m com névoa espectral roxa baixa e bolhas abafadas. |
| ![Chain Lightning](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/chain_lightning.png) | **Chain Lightning** `chain_lightning` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" alt="O Céu Partido" height="28"> **Trovão** | 24 mana + 2 Trovão | 4,0s | Choque no alvo + salto para até 2 inimigos próximos (5m) com dano, atordoamento e arcos horizontais azul-violeta (sempre conjurador→alvo primário) com estalos distintos por salto; aliados são ignorados. |
| ![Frost Nova](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/frost_nova.png) | **Frost Nova** `frost_nova` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="O Inverno de Vidro" height="28"> **Gelo** | 22 mana + 1 Gelo | 3,5s | Autocentrado: nova de 5m com dano de gelo 6 + congelamento (2s) + lentidão (5s), filtrada só para inimigos (aliados são ignorados). |
| ![Purify](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/purify.png) | **Purify** `purify` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="O Livro do Último Pulso" height="28"> **Vida** | 20 mana + 1 Vida | 4,0s | Autocentrado: cinzas escuras se desfazendo num anel claro, limpa efeitos negativos, cura 4 e aplica regeneração (5s). |
| ![Tornado](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/tornado.png) | **Tornado** `tornado` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" alt="Rosa dos Vendavais" height="28"> **Vento** | 28 mana + 2 Vento | 5,0s | Tornado ancorado no mundo (5,5m) por 5s: puxão/dano inicial e depois puxão, dano e fraqueza periódicos; ignora aliados. |
| ![Blizzard](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/blizzard.png) | **Blizzard** `blizzard` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="O Inverno de Vidro" height="28"> **Gelo** | 30 mana + 2 Gelo | 5,5s | Nevasca de 6,5m por 6s: dano de gelo, lentidão e pulsos de congelamento periódicos só em inimigos. |
| ![Thorns](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/thorns.png) | **Thorns** `thorns` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="A Raiz que Não Cede" height="28"> **Terra** | 20 mana + 1 Terra | 4,5s | Aura de espinhos autocentrada por 10s: resistência, dano/raiz periódicos em inimigos a 4m e pequena cura no conjurador. |
| ![Vine Prison](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/vine_prison.png) | **Vine Prison** `vine_prison` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="A Raiz que Não Cede" height="28"> **Terra** | 24 mana + 2 Terra | 4,5s | Prende o alvo e inimigos próximos num campo de vinhas de 4,5m por 4s com dano inicial e periódico. |
| ![Fire Trap](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/fire_trap.png) | **Fire Trap** `fire_trap` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="O Último Fôlego do Dragão" height="28"> **Fogo** | 22 mana + 1 Fogo | 4,0s | Coloca uma armadilha armada por 8s na posição do alvo; o primeiro inimigo a 2,4m dispara explosão de 4,5m com dano alto e queimadura (6s). |
| ![Flamethrower](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/flamethrower.png) | **Flamethrower** `flamethrower` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="O Último Fôlego do Dragão" height="28"> **Fogo** | 24 mana + 1 Fogo | 4,5s | Canal autocentrado de 3s: varre um cone de 8,5m a cada 0,2s com partículas de fogo, dano e queimadura curta em inimigos. |
| ![Summon](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/summon.png) | **Summon** `summon` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="O Livro do Último Pulso" height="28"> **Vida** | 30 mana + 1 Vida | 10,0s | Autocentrado: alterna 2 invocações aliadas distintas por conjuração entre `RuneCore_Summon_Wolf`, `Risen_Knight`, `RuneCore_Summon_Kweebec` e `Risen_Gunner`. Elas herdam o `Template_Summoned_Ally` nativo: entram no bando do conjurador, seguem o dono, defendem contra quem atacar o dono e não atacam NPCs aliados. |
| ![Void Portal](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/void_portal.png) | **Void Portal** `void_portal` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" alt="Do Outro Lado do Olho" height="28"> **Vazio** | 26 mana + 1 Vazio | 6,0s | Autocentrado: abre VFX de portal e teleporta o conjurador ~9m na direção da mira com queda lenta (3s). |

### Vitrine dos feitiços (capturas no jogo)

Os slots reservados para os 25 feitiços ficam em `docs/assets/screenshots/spells/<spell-id>.png`. Estes cartões placeholder são substituídos pelas capturas reais usando o mesmo nome de arquivo.

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/fireball.png" width="100%" alt="Bola de Fogo"><br>**Bola de Fogo** `fireball` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/toxic_bolt.png" width="100%" alt="Dardo Tóxico"><br>**Dardo Tóxico** `toxic_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/frost_bolt.png" width="100%" alt="Dardo de Gelo"><br>**Dardo de Gelo** `frost_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/mend.png" width="100%" alt="Restaurar"><br>**Restaurar** `mend` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/entangling_roots.png" width="100%" alt="Raízes Prendedoras"><br>**Raízes Prendedoras** `entangling_roots` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/toxic_spores.png" width="100%" alt="Esporos Tóxicos"><br>**Esporos Tóxicos** `toxic_spores` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/lightning_shock.png" width="100%" alt="Choque Elétrico"><br>**Choque Elétrico** `lightning_shock` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/ice_lance.png" width="100%" alt="Lança de Gelo"><br>**Lança de Gelo** `ice_lance` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/wind_blade.png" width="100%" alt="Lâmina de Vento"><br>**Lâmina de Vento** `wind_blade` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/corruption_orb.png" width="100%" alt="Orbe da Corrupção"><br>**Orbe da Corrupção** `corruption_orb` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/healing_aura.png" width="100%" alt="Aura de Cura"><br>**Aura de Cura** `healing_aura` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/vulnerable_mark.png" width="100%" alt="Marca de Vulnerabilidade"><br>**Marca de Vulnerabilidade** `vulnerable_mark` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/healing_totem.png" width="100%" alt="Totem de Cura"><br>**Totem de Cura** `healing_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/slowness_totem.png" width="100%" alt="Totem de Lentidão"><br>**Totem de Lentidão** `slowness_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/chain_lightning.png" width="100%" alt="Relâmpago em Cadeia"><br>**Relâmpago em Cadeia** `chain_lightning` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/frost_nova.png" width="100%" alt="Nova de Gelo"><br>**Nova de Gelo** `frost_nova` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/purify.png" width="100%" alt="Purificar"><br>**Purificar** `purify` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/tornado.png" width="100%" alt="Tornado"><br>**Tornado** `tornado` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/blizzard.png" width="100%" alt="Nevasca"><br>**Nevasca** `blizzard` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/thorns.png" width="100%" alt="Espinhos"><br>**Espinhos** `thorns` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/vine_prison.png" width="100%" alt="Prisão de Vinhas"><br>**Prisão de Vinhas** `vine_prison` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/fire_trap.png" width="100%" alt="Armadilha de Fogo"><br>**Armadilha de Fogo** `fire_trap` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/flamethrower.png" width="100%" alt="Lança-Chamas"><br>**Lança-Chamas** `flamethrower` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/summon.png" width="100%" alt="Invocação"><br>**Invocação** `summon` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/void_portal.png" width="100%" alt="Portal do Vazio"><br>**Portal do Vazio** `void_portal` |

### Nove grimórios temáticos

Cada grimório leva 3 segundos para ser fabricado na Bancada de Trabalho. Escolha o feitiço na tabela acima e confira abaixo a receita do grimório correspondente.

| Grimório temático | ID do item | Feitiços (na ordem) | Receita (`Workbench`) |
| :--- | :--- | :--- | :--- |
| **O Último Fôlego do Dragão** (Fogo) | `RuneCore_Grimoire_Fire` | `fireball`, `fire_trap`, `flamethrower` | 2 Fogo + 1 Mente + 1 Caos |
| **O Inverno de Vidro** (Gelo) | `RuneCore_Grimoire_Ice` | `frost_bolt`, `ice_lance`, `frost_nova`, `blizzard` | 2 Gelo + 1 Mente + 1 Água |
| **O Céu Partido** (Trovão) | `RuneCore_Grimoire_Lightning` | `lightning_shock`, `chain_lightning` | 2 Trovão + 1 Mente + 1 Cristal |
| **A Colmeia Pútrida** (Veneno) | `RuneCore_Grimoire_Poison` | `toxic_bolt`, `toxic_spores` | 2 Veneno + 1 Mente + 1 Morte |
| **Rosa dos Vendavais** (Vento) | `RuneCore_Grimoire_Wind` | `wind_blade`, `tornado` | 2 Vento + 1 Mente + 1 Éter |
| **A Raiz que Não Cede** (Terra) | `RuneCore_Grimoire_Earth` | `entangling_roots`, `slowness_totem`, `thorns`, `vine_prison` | 2 Terra + 1 Mente + 1 Vida |
| **O Livro do Último Pulso** (Vida) | `RuneCore_Grimoire_Life` | `mend`, `healing_aura`, `healing_totem`, `purify`, `summon` | 2 Vida + 1 Mente + 1 Luz |
| **Do Outro Lado do Olho** (Vazio) | `RuneCore_Grimoire_Void` | `corruption_orb`, `void_portal` | 2 Vazio + 1 Mente + 1 Sombra |
| **A Sentença sem Lâmina** (Sombra) | `RuneCore_Grimoire_Shadow` | `vulnerable_mark` | 2 Sombra + 1 Mente + 1 Vazio |

O **Primeiro Códice** (`RuneCore_Grimoire`) continua funcionando em mundos existentes e contém os 25 feitiços. Por padrão, ele não tem receita.

### Conjuração e atalhos

- **Absorver um grimório:** clique com o botão direito segurando-o, use **Absorver grimório** no seletor (`G`) ou `/grimoire absorb`. Isso consome o livro e desbloqueia seus feitiços permanentemente.
- **Conjurar:** pressione `R` ou clique com o botão direito com qualquer item que não seja grimório (ou de mãos vazias). É preciso ter um feitiço selecionado.
- **Escolher um feitiço:** pressione `G` (ou `/grimoire list` / `/grimoire select`) para abrir o seletor visual; `/grimoire select fireball` seleciona direto por ID ou índice (1-based).
- **Alternar:** `[` / `]`, `/grimoire prev` / `/grimoire next` ou `/switchspell` alternam os feitiços desbloqueados; `/grimoire current` mostra o feitiço ativo.
- **Consultar pelo chat:** `/grimoire list --text`; `/grimoire search frost` filtra.
- **Alvos:** a maioria dos feitiços direcionados precisa de um inimigo ao alcance; projéteis podem ser disparados no ar, e feitiços autocentrados afetam o conjurador.
- **Custos:** conjurar gasta mana e as essências elementais listadas na tabela acima.
- **Prévia de admin:** `/grimoire demo` (segurando um grimório) percorre os feitiços do livro para prévias/capturas; as conjurações são grátis e ignoram recarga. `/grimoire demo stop` encerra.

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
| ![Ember (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png) | ![Venom (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png) | ![Vital (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png) | ![Frost (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png) | ![Storm (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png) |
| **Ember (Núcleo)** | **Venom (Núcleo)** | **Vital (Núcleo)** | **Frost (Núcleo)** | **Storm (Núcleo)** |
| ![Ward (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png) | ![Tempest (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png) | ![Glacier (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png) | ![Bramble (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png) | ![Vine (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png) |
| **Ward (Núcleo)** | **Tempest (Núcleo)** | **Glacier (Núcleo)** | **Bramble (Núcleo)** | **Vine (Núcleo)** |
| ![Cinder (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png) | ![Inferno (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png) | ![Beast (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png) | ![Rift (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png) | ![Roots (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png) |
| **Cinder (Núcleo)** | **Inferno (Núcleo)** | **Beast (Núcleo)** | **Rift (Núcleo)** | **Roots (Núcleo)** |
| ![Spores (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png) | ![Shock (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png) | ![Lance (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png) | ![Zephyr (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png) | ![Corruption (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png) |
| **Spores (Núcleo)** | **Shock (Núcleo)** | **Lance (Núcleo)** | **Zephyr (Núcleo)** | **Corruption (Núcleo)** |
| ![Aura (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png) | ![Hex (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png) | ![Sanctuary (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png) | ![Mire (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png) | ![Arc (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png) |
| **Aura (Núcleo)** | **Hex (Núcleo)** | **Sanctuary (Núcleo)** | **Mire (Núcleo)** | **Arc (Núcleo)** |
| ![Nova (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png) | ![Cleanse (Núcleo)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png) |  |  |  |
| **Nova (Núcleo)** | **Cleanse (Núcleo)** |  |  |  |

**Runas de suporte (11):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| ![Empower (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png) | ![Efficiency (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png) | ![Kindling (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png) | ![Extended (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png) | ![Frostbite (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png) |
| **Empower (Suporte)** | **Efficiency (Suporte)** | **Kindling (Suporte)** | **Extended (Suporte)** | **Frostbite (Suporte)** |
| ![Overload (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png) | ![Accelerate (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png) | ![Cascade (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png) | ![Venomous (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png) | ![Searing (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png) |
| **Overload (Suporte)** | **Accelerate (Suporte)** | **Cascade (Suporte)** | **Venomous (Suporte)** | **Searing (Suporte)** |
| ![Channeling (Suporte)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png) |  |  |  |  |
| **Channeling (Suporte)** |  |  |  |  |

**Runas passivas (8):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| ![Arcane (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png) | ![Guardian (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png) | ![Battle (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png) | ![Aegis (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png) | ![Piercing (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png) |
| **Arcane (Passiva)** | **Guardian (Passiva)** | **Battle (Passiva)** | **Aegis (Passiva)** | **Piercing (Passiva)** |
| ![Bulwark (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png) | ![Sorcery (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png) | ![Executioner (Passiva)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png) |  |  |
| **Bulwark (Passiva)** | **Sorcery (Passiva)** | **Executioner (Passiva)** |  |  |

### Referência completa das runas (46)

| Ícone | Runa | Tipo | Efeito | Receita (`Workbench`) |
| :---: | :--- | :---: | :--- | :--- |
| ![Ember](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png) | **Ember** (`RuneCore_Rune_Ember`) | Núcleo | 25 mana, cooldown 3s; dano de fogo + queimadura (6s) | 2 Fogo + 1 Cristal |
| ![Venom](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png) | **Venom** (`RuneCore_Rune_Venom`) | Núcleo | 25 mana, cooldown 4s; veneno + deterioração (8s) | 2 Veneno + 1 Cristal |
| ![Vital](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png) | **Vital** (`RuneCore_Rune_Vital`) | Núcleo | 30 mana, cooldown 8s; cura instantânea + regeneração no conjurador | 2 Vida + 1 Cristal |
| ![Frost](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png) | **Frost** (`RuneCore_Rune_Frost`) | Núcleo | 25 mana, cooldown 4s; dano de gelo + lentidão + congelamento breve | 2 Água + 1 Gelo |
| ![Storm](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png) | **Storm** (`RuneCore_Rune_Storm`) | Núcleo | 30 mana, cooldown 4,5s; dano + fraqueza + clarão ofuscante | 2 Trovão + 1 Cristal |
| ![Ward](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png) | **Ward** (`RuneCore_Rune_Ward`) | Núcleo | 30 mana, cooldown 10s; resistência + resistência ao fogo no conjurador | 2 Metal + 1 Éter |
| ![Empower](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png) | **Empower** (`RuneCore_Rune_Empower`) | Suporte | +35% de dano (requer keyword `Damage`) | 1 Mente + 1 Caos |
| ![Efficiency](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png) | **Efficiency** (`RuneCore_Rune_Efficiency`) | Suporte | -25% de custo de mana (requer `Damage`) | 1 Tempo + 1 Cristal |
| ![Kindling](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png) | **Kindling** (`RuneCore_Rune_Kindling`) | Suporte | Aplica `Burn` em habilidades de Fogo (requer `Fire`) | 1 Fogo + 1 Mente |
| ![Extended](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png) | **Extended** (`RuneCore_Rune_Extended`) | Suporte | +50% de duração (requer `Duration`) | 1 Tempo + 1 Éter |
| ![Frostbite](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png) | **Frostbite** (`RuneCore_Rune_Frostbite`) | Suporte | Habilidades de Água também aplicam `Frozen` (requer `Water`) | 1 Água + 1 Gelo + 1 Mente |
| ![Overload](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png) | **Overload** (`RuneCore_Rune_Overload`) | Suporte | +50% de dano e +35% de custo (requer `Elemental`) | 2 Caos + 1 Trovão |
| ![Accelerate](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png) | **Accelerate** (`RuneCore_Rune_Accelerate`) | Suporte | -30% de cooldown (requer `Elemental`) | 1 Tempo + 1 Vento |
| ![Arcane](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png) | **Arcane** (`RuneCore_Passive_Arcane`) | Passiva | +10 dano mágico | 2 Mente + 1 Éter |
| ![Guardian](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png) | **Guardian** (`RuneCore_Passive_Guardian`) | Passiva | +8 armadura e +4 resistência mágica | 2 Terra + 1 Metal |
| ![Battle](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png) | **Battle** (`RuneCore_Passive_Battle`) | Passiva | +6 dano físico | 2 Sangue + 1 Terra |
| ![Aegis](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png) | **Aegis** (`RuneCore_Passive_Aegis`) | Passiva | +5% de redução de dano | 2 Metal + 1 Cristal |
| ![Piercing](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png) | **Piercing** (`RuneCore_Passive_Piercing`) | Passiva | +8 penetração de armadura | 2 Cristal + 1 Sangue |
| ![Tempest](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png) | **Tempest** (`RuneCore_Rune_Tempest`) | Núcleo | 35 mana, cooldown 5s; conjura `rune_tornado` (campo de tornado) | 2 Vento + 1 Cristal |
| ![Glacier](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png) | **Glacier** (`RuneCore_Rune_Glacier`) | Núcleo | 35 mana, cooldown 6s; conjura `rune_blizzard` (campo de nevasca) | 2 Gelo + 1 Água |
| ![Bramble](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png) | **Bramble** (`RuneCore_Rune_Bramble`) | Núcleo | 28 mana, cooldown 4,5s; conjura `rune_thorns` (aura de espinhos) | 2 Terra + 1 Vida |
| ![Vine](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png) | **Vine** (`RuneCore_Rune_Vine`) | Núcleo | 30 mana, cooldown 4,5s; conjura `rune_vine_prison` (prisão de vinhas) | 2 Terra + 1 Veneno |
| ![Cinder](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png) | **Cinder** (`RuneCore_Rune_Cinder`) | Núcleo | 28 mana, cooldown 4s; conjura `rune_fire_trap` (armadilha de fogo) | 2 Fogo + 1 Terra |
| ![Inferno](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png) | **Inferno** (`RuneCore_Rune_Inferno`) | Núcleo | 30 mana, cooldown 4,5s; conjura `rune_flamethrower` (cone de fogo) | 2 Fogo + 1 Caos |
| ![Beast](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png) | **Beast** (`RuneCore_Rune_Beast`) | Núcleo | 35 mana, cooldown 10s; conjura `rune_summon` (duas invocações) | 2 Vida + 1 Sangue |
| ![Rift](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png) | **Rift** (`RuneCore_Rune_Rift`) | Núcleo | 32 mana, cooldown 6s; conjura `rune_void_portal` (teleporte com portal) | 2 Vazio + 1 Éter |
| ![Cascade](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png) | **Cascade** (`RuneCore_Rune_Cascade`) | Suporte | +25% de `AoeScale` (requer `Aoe`) | 1 Vento + 1 Mente |
| ![Venomous](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png) | **Venomous** (`RuneCore_Rune_Venomous`) | Suporte | Habilidades de Veneno também aplicam `Poison_T1` (requer `Poison`) | 1 Veneno + 1 Mente |
| ![Searing](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png) | **Searing** (`RuneCore_Rune_Searing`) | Suporte | Habilidades de Fogo também aplicam `Flame_Staff_Burn` (requer `Fire`) | 1 Fogo + 1 Mente |
| ![Channeling](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png) | **Channeling** (`RuneCore_Rune_Channeling`) | Suporte | -20% de custo de mana (requer `Duration`) | 1 Tempo + 1 Mente |
| ![Bulwark](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png) | **Bulwark** (`RuneCore_Passive_Bulwark`) | Passiva | +4 armadura e +3% de redução de dano | 2 Metal + 1 Terra |
| ![Sorcery](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png) | **Sorcery** (`RuneCore_Passive_Sorcery`) | Passiva | +8 penetração mágica | 2 Mente + 1 Cristal |
| ![Executioner](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png) | **Executioner** (`RuneCore_Passive_Executioner`) | Passiva | +5 de dano verdadeiro | 2 Sangue + 1 Cristal |
| ![Roots](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png) | **Roots** (`RuneCore_Rune_Roots`) | Núcleo | 24 mana, cooldown 4s; conjura `rune_entangling_roots` (raiz 5s) | 2 Terra + 1 Veneno |
| ![Spores](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png) | **Spores** (`RuneCore_Rune_Spores`) | Núcleo | 24 mana, cooldown 3s; conjura `rune_toxic_spores` (praga 8s) | 2 Veneno + 1 Mente |
| ![Shock](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png) | **Shock** (`RuneCore_Rune_Shock`) | Núcleo | 26 mana, cooldown 3,5s; conjura `rune_lightning_shock` (atordoamento 3s) | 2 Trovão + 1 Vento |
| ![Lance](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png) | **Lance** (`RuneCore_Rune_Lance`) | Núcleo | 24 mana, cooldown 3s; conjura `rune_ice_lance` (projétil) | 2 Gelo + 1 Metal |
| ![Zephyr](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png) | **Zephyr** (`RuneCore_Rune_Zephyr`) | Núcleo | 20 mana, cooldown 2s; conjura `rune_wind_blade` (projétil) | 2 Vento + 1 Cristal |
| ![Corruption](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png) | **Corruption** (`RuneCore_Rune_Corruption`) | Núcleo | 28 mana, cooldown 3,5s; conjura `rune_corruption_orb` (projétil) | 2 Vazio + 1 Sombra |
| ![Aura](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png) | **Aura** (`RuneCore_Rune_Aura`) | Núcleo | 30 mana, cooldown 4,5s; conjura `rune_healing_aura` (cura + aura 10s) | 2 Vida + 1 Cristal |
| ![Hex](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png) | **Hex** (`RuneCore_Rune_Hex`) | Núcleo | 22 mana, cooldown 4s; conjura `rune_vulnerable_mark` (marca 6s) | 2 Sombra + 1 Mente |
| ![Sanctuary](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png) | **Sanctuary** (`RuneCore_Rune_Sanctuary`) | Núcleo | 30 mana, cooldown 6s; conjura `rune_healing_totem` (totem nativo) | 2 Vida + 1 Terra |
| ![Mire](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png) | **Mire** (`RuneCore_Rune_Mire`) | Núcleo | 26 mana, cooldown 5,5s; conjura `rune_slowness_totem` (totem nativo) | 2 Terra + 1 Água |
| ![Arc](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png) | **Arc** (`RuneCore_Rune_Arc`) | Núcleo | 32 mana, cooldown 5s; conjura `rune_chain_lightning` (salto em cadeia) | 2 Trovão + 1 Caos |
| ![Nova](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png) | **Nova** (`RuneCore_Rune_Nova`) | Núcleo | 28 mana, cooldown 4,5s; conjura `rune_frost_nova` (nova de 5m) | 2 Gelo + 1 Água |
| ![Cleanse](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png) | **Cleanse** (`RuneCore_Rune_Cleanse`) | Núcleo | 24 mana, cooldown 5s; conjura `rune_purify` (limpeza + regen 5s) | 2 Vida + 1 Éter |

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

| **Feitiços (25)** | | |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_spells.png" height="120" alt="Galeria de feitiços"> | | |

---

## Conceito da UI e créditos de arte

A HUD e a interface de inventário do RuneCore foram baseadas no concept art de **DJ Ostrander**
([ArtStation — artwork obK2dO](https://www.artstation.com/artwork/obK2dO)). A UI **não é uma cópia 100%
idêntica**: seguimos os conceitos visuais e as dicas de direção de arte que o artista deixou nas
referências (paleta, formas chanfradas, barra de bússola, hotbar em favo e navegação lateral) e
adaptamos para o sistema de UI do Hytale.

**Todos os assets do RuneCore foram feitos do zero** — texturas, ícones, silhuetas, painéis e brilhos
são gerados proceduralmente ou desenhados/renderizados pelo projeto (veja
`scripts/generate_hud_concept_ui_assets.py` e `scripts/generate_inventory_concept.py`), **sem recorte,
vetorização/traço ou reutilização de pixels** da arte de referência ou de qualquer outra imagem. O
crédito pelo concept original e pelas notas de design é de DJ Ostrander (obra linkada acima).

---

## Licença

Licenciado sob a [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
Ícones localizados no diretório `/icons` seguem os mesmos termos de licença.

- **Atribuição (BY):** Você deve dar o crédito apropriado ao autor original.
- **Não Comercial (NC):** Você não pode usar o material para fins comerciais.
- **Obras derivadas:** Quem modificar pode escolher outra licença para o derivado, desde que respeite as condições acima.

Para mais detalhes, veja o arquivo [LICENSE](https://github.com/cookieukw/RuneCore/blob/main/LICENSE) ou visite o site da [Creative Commons](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
