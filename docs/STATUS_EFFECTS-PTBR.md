# Efeitos de status de combate e mineração — RuneCore 2.0.0

[English](STATUS_EFFECTS.md)

Alvo de compatibilidade: Hytale **0.9.0** pré-release, a partir de **0.9.0-pre.2+** (o manifesto
do mod declara `ServerVersion: ^0.9.0-pre.2`). Os modificadores nativos Percent de
`OutgoingDamage` e `DamageResistance` descritos aqui usam o formato de assets da pré-release 0.9
e são validados com o JAR de servidor e o schema de assets correspondentes.

## Comportamento

| Efeito | Mecânica | Duração padrão |
|---|---|---|
| `haste` | Dano ao bloco por golpe de mineração ×1,5 | 60s |
| `mining_fatigue` | Dano ao bloco por golpe de mineração ×0,3 | 60s |
| `strength` | Dano físico/projétil causado +20% | 60s |
| `weakness` | Dano físico/projétil causado -20% | 30s |
| `resistance` | Resistência nativa de 20% a dano físico/projétil/elemental/ambiental | 60s |

Esses efeitos não alteram Health/Stamina máximas nem a velocidade de caminhada. Não criam um
atributo de velocidade de ataque. Haste/Fadiga alteram o progresso de mineração por golpe, não
animações ou cooldowns; o número exato de golpes depende do bloco, da ferramenta e do dano por hit.

## Implementação e combinação

- `MiningEffectSystem` recebe `DamageBlockEvent` da entidade que causa dano ao bloco. Consulta os
  efeitos nativos ativos, com fallback de namespace `runecore:`, e escala somente dano positivo
  e finito. Não cancela/reativa eventos nem muda ferramentas, alvos ou regras de coleta.
- Com os dois efeitos de mineração ativos, o fator é `1,5 × 0,3 = 0,45`.
- Força/Fraqueza usam `OutgoingDamage` da engine. Os valores Percent se somam: +20% e -20% se
  anulam. Resistência usa Percent `0,2`, não 20 pontos fixos. Causas-pai cobrem suas filhas; dano
  True/que ignora resistências não é adicionado a esses mapas.
- O RuneCore calcula o dano-base de combate antes dos filtros nativos (`CombatDamageInterceptor`
  roda antes do grupo de filtros de dano da engine). Armaduras, outros efeitos e proteções do jogo
  continuam participando; os percentuais não garantem que toda perda final de HP seja exatamente o
  dano bruto multiplicado pelo fator do efeito.
- O mesmo id de efeito usa `Overwrite`: reaplicar renova o efeito, sem acumular cópias. A expiração
  nativa remove a mecânica. `cancelBuff` agora também executa o callback Java de reversão, uma vez
  por buff; `cancelBuffAndExpire` permanece como entrada de limpeza do demo admin.
- Para casts temporizados com limpeza do HUD, prefira `RuneCore.get().getEffect(id).execute(ctx)`.
  Os helpers `StatusEffectHelper.applyX` aplicam o efeito nativo pelas durações acima; quem
  gerencia o ciclo manualmente deve chamar `revertX` para sincronizar também o HUD customizado.

## Validação

O JAR final é validado com o asset validator do Hytale 0.9.0-pre.2. Os testes automatizados cobrem
matemática do evento de dano ao bloco, cancelamento, combinação, dano inválido, codec nativo dos
modificadores, JSON dos efeitos e limpeza de buff individual. Eles não substituem a validação com
um cliente real.

Checklist em jogo, ainda pendente no Hytale 0.9.0 pré-release:

1. Minerar blocos iguais com a mesma ferramenta, sem efeito / Haste / Fadiga / ambos.
2. Confirmar que vida/stamina máximas e velocidade de caminhada permanecem iguais.
3. Reaplicar cada efeito: a duração renova, mas o modificador não acumula.
4. Esperar expirar, remover o buff, morrer e reconectar; verificar mecânica e limpeza do HUD.
5. Conferir blocos protegidos/eventos cancelados, ferramenta errada e modo criativo.
6. Comparar golpes físicos/projéteis com Força/Fraqueza/ambos em PvP/PvE, incluindo armaduras e
   escudos. Testar Resistência separadamente contra dano físico, elemental e ambiental.
7. Manter outro jogador sem efeitos para conferir que ferramentas/animações não mudaram globalmente.
