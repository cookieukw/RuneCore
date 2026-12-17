# RuneCore

Motor e framework extensível de sistemas de magia para mods de Hytale.

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png" alt="Banner do RuneCore" width="100%">
</p>


> **Status do Projeto: Em Desenvolvimento**
>
> - **Em Progresso:** Poções e receitas para novos efeitos de status.
> - **Funcional:** Comandos base, gerenciamento de status, drop de essências, combate, grimório, runas nativas (núcleo/suporte/passivas), configuração de passivas e **RuneAlchemy/Itemization** (equipamentos, afixos, gear sets e augments).
> - **API:** Fase de testes.
> - **Visuais:** Logo própria, ícones de essência, ícones vetoriais das runas e texturas 3D próprias para os modelos de runa.
> - **Requisitos:** Hytale **0.9.0-pre.2+** (pre-release) e Java 27.
> - **Próximos Passos:** Runas de mundo/altares, artefatos e balanceamento geral.

---

## 1. Visão Geral

O RuneCore expande a base nativa do Hytale em um motor modular para interações elementais, efeitos de status, atributos customizados de RPG e receitas de alquimia. O mod oferece tanto mecânicas diretas quanto uma API extensível para integração de outros mods.


<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="Logo do RuneCore" height="180">
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo-construction.png" alt="Logo do RuneCore em camadas" height="180">
</p>

## 2. Galeria Visual

### Essências Elementais
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Death_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Light_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Mind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Blood_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Chaos_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Aether_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Void_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Time_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Metal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Crystal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Poison_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Acid_Essence.png" height="48"> |

### Poções
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Mining_Fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Jump_Boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_High_Jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slow_Falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Health.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Damage.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Blindness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Night_Vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Water_Breathing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Fire_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Strength.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Weakness.png" height="48"> | | | | |

### Runas
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Ember.png" height="48" alt="Ember"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Venom.png" height="48" alt="Venom"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Vital.png" height="48" alt="Vital"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Frost.png" height="48" alt="Frost"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Storm.png" height="48" alt="Storm"> |
| **Ember** (Núcleo) | **Venom** (Núcleo) | **Vital** (Núcleo) | **Frost** (Núcleo) | **Storm** (Núcleo) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Ward.png" height="48" alt="Ward"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Empower.png" height="48" alt="Empower"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Efficiency.png" height="48" alt="Efficiency"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Kindling.png" height="48" alt="Kindling"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Extended.png" height="48" alt="Extended"> |
| **Ward** (Núcleo) | **Empower** (Suporte) | **Efficiency** (Suporte) | **Kindling** (Suporte) | **Extended** (Suporte) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Frostbite.png" height="48" alt="Frostbite"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Overload.png" height="48" alt="Overload"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Accelerate.png" height="48" alt="Accelerate"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Arcane.png" height="48" alt="Arcane"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Guardian.png" height="48" alt="Guardian"> |
| **Frostbite** (Suporte) | **Overload** (Suporte) | **Accelerate** (Suporte) | **Arcane** (Passiva) | **Guardian** (Passiva) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Battle.png" height="48" alt="Battle"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Aegis.png" height="48" alt="Aegis"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Piercing.png" height="48" alt="Piercing"> |
| **Battle** (Passiva) | **Aegis** (Passiva) | **Piercing** (Passiva) |

### Efeitos de Status
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/water_breathing.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="48"> | | | | |

### Demonstração dos Efeitos no Jogo

#### Bleeding (Sangramento)
Causa dano contínuo ao longo do tempo e aplica um filtro de sangue na tela do jogador.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/bleeding.png" alt="Efeito Bleeding" width="100%">

---

#### Burn (Queimadura)
Incendeia o alvo, causando dano de fogo e efeito visual de chamas.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/burn.png" alt="Efeito Burn" width="100%">

---

#### Decay (Decomposição)
Corrói a vida da entidade ao longo do tempo com partículas necróticas.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/decay.png" alt="Efeito Decay" width="100%">

---

#### Fire Resistance (Resistência ao Fogo)
Concede imunidade a dano de fogo e protege a entidade em ambientes de lava.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/fire_resistance.png" alt="Efeito Fire Resistance" width="100%">

---

#### Frozen (Congelamento)
Envolve o alvo em gelo, travando o movimento físico e rotação da entidade.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/frozen.png" alt="Efeito Frozen" width="100%">

---

#### Glowing (Brilho)
Emite luz dinâmica ao redor de entidades e jogadores em ambientes escuros.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/glowing_entity.png" alt="Efeito Glowing" width="100%">

---

#### High Jump (Pulo Alto)
Aumenta a velocidade vertical, impulsionando o pulo de jogadores e entidades.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/high_jump.png" alt="Efeito High Jump" width="100%">

---

#### Vida Normal
Status padrão da barra de vida do jogador na HUD.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/full_health.png" alt="Vida Normal" width="100%">

---

#### Instant Damage (Dano Instantâneo)
Subtrai pontos de vida imediatamente ao impacto da poção ou feitiço.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_damage.png" alt="Efeito Instant Damage" width="100%">

---

#### Instant Health (Vida Instantânea)
Restaura pontos de vida imediatamente, recuperando a vida do jogador.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_health.png" alt="Efeito Instant Health" width="100%">

---

#### Blindness (Cegueira)
Escurece completamente a visão do jogador e a HUD, simulando perda de visão.
<br>
**Visão Normal:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/normal_vision.png" alt="Visão Normal" width="100%">
<br><br>
**Visão sob Cegueira:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/blindness.png" alt="Visão sob Cegueira" width="100%">

---

#### Levitation (Levitação)
Eleva a entidade no ar com física antigravidade, seguida de queda ao expirar.
<br>
**Subindo/Flutuando:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_rising.png" alt="Levitação Subindo" width="100%">
<br><br>
**Caindo após o efeito:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_falling.png" alt="Levitação Caindo" width="100%">

---

#### Nausea (Náusea)
Provoca oscilação contínua de câmera e desorientação de tela no jogador.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_1.png" alt="Nausea Estágio 1" width="100%">
<br><br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_2.png" alt="Nausea Estágio 2" width="100%">
<br><br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_3.png" alt="Nausea Estágio 3" width="100%">

---

#### Night Vision (Visão Noturna)
Ilumina o ambiente noturno aplicando iluminação dinâmica ao redor do alvo.

> **Nota sobre Limitação da API:**
> Devido às limitações atuais da API do Hytale Server, os componentes de luz dinâmica alteram a iluminação global do mundo ao redor da entidade, e não um shader visual exclusivo de pós-processamento por cliente.

<br>
**Ambiente Noturno (Sem Efeito):**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_darkness.png" alt="Escuridão Noturna" width="100%">
<br><br>
**Visão Noturna Ativa:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_vision.png" alt="Visão Noturna Ativa" width="100%">

---

#### Poison (Veneno)
Causa dano venenoso contínuo ao longo do tempo, mantendo o indicador de vida verde até o término.
<br>
**Veneno Ativo:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_active.png" alt="Veneno Ativo" width="100%">
<br><br>
**Após o Término do Efeito:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_ended.png" alt="Término do Veneno" width="100%">

---

#### Regeneration (Regeneração)
Recupera pontos de vida continuamente ao longo do tempo.
<br>
**Regeneração Ativa:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration.png" alt="Regeneração Ativa" width="100%">
<br><br>
**Recuperação Concluída:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration_ended.png" alt="Recuperação Concluída" width="100%">

---

#### Resistance (Resistência)
Reduz o dano recebido de ataques físicos e mágicos.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/resistance.png" alt="Efeito Resistance" width="100%">

---

#### Speed (Velocidade)
Aumenta a velocidade de movimento horizontal, permitindo corrida e locomoção rápida.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_1.png" alt="Speed Estágio 1" width="100%">
<br><br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_2.png" alt="Speed Estágio 2" width="100%">

---

## 3. Arquitetura

O RuneCore é dividido em três módulos principais:

* **RuneCore (Núcleo):** Gerencia essências, mana, atributos de combate e progressão do jogador. Expõe a API base.
* **RuneMagic:** Feitiços, runas (efeitos passivos), artefatos e grimórios.
* **RuneAlchemy:** Sistema de criação de poções, reagentes e encantamento de itens.

---

## 4. Tabelas de Loot & Drop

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

---

## 5. Recursos Principais

- **20 Elementos:** Divididos em níveis Básico, Avançado, Instável e Químico.
- **API Modular:** Registro direto de essências, feitiços e efeitos de status.
- **Efeitos de Status Persistentes:** Sistema de ticks de buff/debuff com lógica integrada ao mundo.
- **Gerenciamento de Recursos:** Rastreamento de mana, stamina e atributos customizados.

Para detalhes mecânicos de cada elemento, veja [**ELEMENTS-PTBR.md**](docs/ELEMENTS-PTBR.md).

---

## 6. Receitas de Poções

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

## 7. Atributos de Combate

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

---

## 8. Efeitos de Status & Testes

Comando de teste in-game:

```text
/rune effect <id>
```

| Ícone | Status | ID do Efeito | Visual Nativo | Descrição |
| :---: | :---: | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="32"> | [x] | `speed` | Speed | Aumenta velocidade de movimento. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="32"> | [x] | `slowness` | Slowness | Reduz velocidade de movimento. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="32"> | [ ] | `haste` | Haste | Modificador de velocidade de ataque/mineração (+50%). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="32"> | [ ] | `mining_fatigue`| Mining_Fatigue | Redução de velocidade de ataque/mineração (-70%). |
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

### Exemplo de Uso na API

```java
RuneCore core = RuneCore.get();
RuneEffect poison = core.getEffect("poison");

if (poison != null) {
    CastContext ctx = new CastContext(playerRef, targetEntityRef, world, 1.0);
    poison.execute(ctx);
}
```

---

## 8.1 Runas e Grimório

O RuneCore usa o sistema nativo de `Ability` do Hytale. As runas têm **ícones vetoriais próprios** em `icons/runes/*.svg` (exportados como PNG 64×64 em `Common/Icons/ItemsGenerated/`) e usam as formas dos modelos nativos `Rune_Ability.blockymodel` e `Rune_Modifier.blockymodel` com texturas próprias em `Common/Items/Runes/Rune_Textures/RuneCore_*.png`.

O **Grimório (`RuneCore_Grimoire`)** é craftável na `Workbench` (2 Mente + 1 Luz + 1 Sombra). Segure e clique com o botão direito para conjurar; use `/switchspell` para alternar entre os feitiços registrados. Feitiços validam mana, essências, alvo e cooldown. Feitiços atuais:

- `fireball`: 20 mana + 1 Fogo, cooldown 2s; lança um projétil Fireball — dano de fogo + queimadura.
- `toxic_bolt`: 15 mana + 1 Veneno, cooldown 1,5s; lança um projétil tóxico — dano de veneno + veneno persistente.
- `frost_bolt`: 18 mana + 1 Gelo, cooldown 1,75s; lança uma Ice Ball — dano de gelo + lentidão + congelamento breve.
- `mend`: 20 mana + 1 Vida, cooldown 3s; cura instantânea + regeneração no conjurador.
- `entangling_roots`: 18 mana + 1 Terra, cooldown 3s; prende o alvo com raízes no lugar (5s, VFX nativo de raízes).
- `toxic_spores`: 18 mana + 1 Veneno, cooldown 2,25s; praga venenosa persistente (8s).
- `lightning_shock`: 20 mana + 1 Trovão, cooldown 2,5s; dano elétrico instantâneo + atordoamento elétrico (3s).
- `ice_lance`: 18 mana + 1 Gelo, cooldown 2,25s; lança um projétil Ice Bolt — dano de gelo + congelamento (3s) + frio persistente (6s).
- `wind_blade`: 15 mana + 1 Vento, cooldown 1,5s; lança um projétil Wind Strike — dano de vento + empurrão + lentidão (6s).
- `corruption_orb`: 22 mana + 1 Vazio, cooldown 2,75s; lança um orbe de corrupção — dano de corrupção + veneno ao longo do tempo (8s).
- `healing_aura`: 25 mana + 1 Vida, cooldown 3,5s; cura instantânea + aura de cura no conjurador (10s).
- `vulnerable_mark`: 16 mana + 1 Sombra, cooldown 3s; marca o alvo para receber mais dano físico e elemental (6s).
- `healing_totem`: 25 mana + 1 Vida, cooldown 5s; arremessa um totem de cura nativo que cura aliados próximos por 10s.
- `slowness_totem`: 20 mana + 1 Terra, cooldown 4,5s; arremessa um totem de lentidão nativo que desacelera inimigos em uma área de 5m por 10s.
- `chain_lightning`: 24 mana + 2 Trovão, cooldown 4s; choca o alvo e salta para até 2 inimigos próximos (5m).
- `frost_nova`: 22 mana + 1 Gelo, cooldown 3,5s; nova de 5m ao redor do conjurador — dano de gelo + congelamento (2s) + lentidão (5s) nos inimigos próximos.
- `purify`: 20 mana + 1 Vida, cooldown 4s; remove efeitos negativos do conjurador, cura instantaneamente e aplica regeneração (5s).

| Ícone | Runa | Tipo | Efeito | Receita (`Workbench`) |
| :---: | :--- | :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Ember.png" height="32"> | **Ember** (`RuneCore_Rune_Ember`) | Núcleo | 25 mana, cooldown 3s; dano de fogo + queimadura (6s) | 2 Fogo + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Venom.png" height="32"> | **Venom** (`RuneCore_Rune_Venom`) | Núcleo | 25 mana, cooldown 4s; veneno + deterioração (8s) | 2 Veneno + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Vital.png" height="32"> | **Vital** (`RuneCore_Rune_Vital`) | Núcleo | 30 mana, cooldown 8s; cura instantânea + regeneração no conjurador | 2 Vida + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Frost.png" height="32"> | **Frost** (`RuneCore_Rune_Frost`) | Núcleo | 25 mana, cooldown 4s; dano de gelo + lentidão + congelamento breve | 2 Água + 1 Gelo |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Storm.png" height="32"> | **Storm** (`RuneCore_Rune_Storm`) | Núcleo | 30 mana, cooldown 4,5s; dano + fraqueza + clarão ofuscante | 2 Trovão + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Ward.png" height="32"> | **Ward** (`RuneCore_Rune_Ward`) | Núcleo | 30 mana, cooldown 10s; resistência + resistência ao fogo no conjurador | 2 Metal + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Empower.png" height="32"> | **Empower** (`RuneCore_Rune_Empower`) | Suporte | +35% de dano (requer keyword `Damage`) | 1 Mente + 1 Caos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Efficiency.png" height="32"> | **Efficiency** (`RuneCore_Rune_Efficiency`) | Suporte | -25% de custo de mana (requer `Damage`) | 1 Tempo + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Kindling.png" height="32"> | **Kindling** (`RuneCore_Rune_Kindling`) | Suporte | Aplica `Burn` em habilidades de Fogo (requer `Fire`) | 1 Fogo + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Extended.png" height="32"> | **Extended** (`RuneCore_Rune_Extended`) | Suporte | +50% de duração (requer `Duration`) | 1 Tempo + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Frostbite.png" height="32"> | **Frostbite** (`RuneCore_Rune_Frostbite`) | Suporte | Habilidades de Água também aplicam `Frozen` (requer `Water`) | 1 Água + 1 Gelo + 1 Mente |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Overload.png" height="32"> | **Overload** (`RuneCore_Rune_Overload`) | Suporte | +50% de dano e +35% de custo (requer `Elemental`) | 2 Caos + 1 Trovão |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Rune_Accelerate.png" height="32"> | **Accelerate** (`RuneCore_Rune_Accelerate`) | Suporte | -30% de cooldown (requer `Elemental`) | 1 Tempo + 1 Vento |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Arcane.png" height="32"> | **Arcane** (`RuneCore_Passive_Arcane`) | Passiva | +10 dano mágico | 2 Mente + 1 Éter |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Guardian.png" height="32"> | **Guardian** (`RuneCore_Passive_Guardian`) | Passiva | +8 armadura e +4 resistência mágica | 2 Terra + 1 Metal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Battle.png" height="32"> | **Battle** (`RuneCore_Passive_Battle`) | Passiva | +6 dano físico | 2 Sangue + 1 Terra |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Aegis.png" height="32"> | **Aegis** (`RuneCore_Passive_Aegis`) | Passiva | +5% de redução de dano | 2 Metal + 1 Cristal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/ItemsGenerated/RuneCore_Passive_Piercing.png" height="32"> | **Piercing** (`RuneCore_Passive_Piercing`) | Passiva | +8 penetração de armadura | 2 Cristal + 1 Sangue |

**Como usar:** runas de núcleo são encaixadas na bancada de habilidades (`Bench_Abilities`) e usadas com `Ability2`/`Ability3` segurando uma arma; mana e cooldown são pagos pelo sistema nativo. Cada linha aceita 1 núcleo + até 2 suportes; suportes iguais empilham. Runas passivas ficam ativas nos slots de suporte ou guardadas na `RuneBag`, até `maxPassiveRunes` em `runecore-config.json` (padrão: 8 passivas únicas; `0` desliga); passivas nos slots têm prioridade sobre as da mochila.

Para testes, o comando nativo `/abilities give` entrega as runas de habilidade disponíveis. O arquivo de configuração fica no diretório de dados do plugin (`runecore-config.json`); reinicie o servidor após alterar `maxPassiveRunes`.

---

## 8.2 RuneAlchemy e Encantamento

> **Requer Hytale 0.9.0-pre.2+ (pre-release) e Java 27.** Tabelas completas de receitas, afixos e faixas de valores em [docs/RUNEALCHEMY-PTBR.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY-PTBR.md).

O RuneCore usa o sistema nativo de **Itemization** do Hytale:

- **Bancada de Encantamento** (`RuneCore_Enchanting_Bench`): craftável na `Workbench` (2 Metal + 2 Cristal + 2 Mente); o uso abre a interface nativa de Itemization.
- **Equipamentos:** Conjunto Arcano (capuz, manto, luvas e calças — base de seda), Conjunto Ígneo (base de cindercloth) e Cajado Arcano (modelo de cajado nativo). Começam no Tier I e evoluem até o Tier III.
- **Tiers e afixos:** 3 categorias (Ofensivo, Defensivo, Utilitário), 3 tiers com slots crescentes, 8 afixos (dano Elemental/Fogo, Mana máxima, Vida máxima, resistência Física/Fogo/Elemental) em 3 ranks.
- **Gear sets:** Arcane Attire (2 peças: +20 Mana; 4 peças: +20 Vida e +30 Mana) e Ember Attire (2 peças: +15 Vida; 4 peças: +25 Vida e +15 Mana).
- **Augments:** `RuneCore_Augment_AddAffix`, `_RerollAffix`, `_RerollValues`, `_UpgradeRank` e `_UpgradeTier`, craftáveis na `Workbench` e aplicados na bancada. O upgrade de tier também consome os materiais da trilha do item.

---

## 9. Configuração de Build & Ferramentas

Configure os caminhos locais antes de compilar:

### `local.properties`
```properties
hytale.assets.path=/caminho/para/Hytale/Assets.zip
hytale.mods.dest=/caminho/para/Hytale/Mods/
```

### `gradle.properties`
```properties
org.gradle.java.home=/caminho/para/Hytale/jdk-27
```

### Comandos de Build
- **Compilar Jar:** `./gradlew jar`
- **Versão da Engine:** `./gradlew hytaleVersion`
- **Extrair Schemas:** `./gradlew generateSchemas`
- **Validar Assets:** `./gradlew validateAssets`
- **Validar Prefabs:** `./gradlew validatePrefabs`

---

## 10. Guia do Desenvolvedor & Pontos de Entrada

Principais classes para integração com a API:

| Ponto de Entrada | Uso |
| :--- | :--- |
| `RuneAttributes` | Leitura/escrita de atributos, registro de itens e criaturas |
| `AttributeRegistry` + `RuneAttribute` | Declaração de atributos customizados |
| `DamagePipeline` + `DamageStage` | Etapas customizadas no cálculo de dano |
| `RuneCore` | Acesso a elementos, feitiços e efeitos de status |
| `RuneCoreItemManager` | Registro de itens clicáveis/interativos |

Consulte o [**API_USAGE-PTBR.md**](API_USAGE-PTBR.md) para exemplos de integração.

---

## 11. Licença

Licenciado sob a [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
Ícones localizados no diretório `/icons` seguem os mesmos termos de licença.
nes em pixel art** (localizados no diretório `/icons`), está licenciado sob a **Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)**.

- **Atribuição (BY):** Você deve dar o crédito apropriado ao autor original.
- **Não Comercial (NC):** Você não pode usar o material para fins comerciais.
- **Obras derivadas:** Quem modificar pode escolher outra licença para o derivado, desde que respeite as condições acima.

Para mais detalhes, veja o arquivo [LICENSE](LICENSE) ou visite o site da [Creative Commons](https://creativecommons.org/licenses/by-nc/4.0/deed.pt_BR).
