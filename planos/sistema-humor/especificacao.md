# Sistema de Humor — Especificação

Resultado do `/grill-me` sobre `planos/humor.md`, `planos/personalidade.md` e `planos/itens.md`. Este arquivo é a fonte de verdade das decisões tomadas; `tasks.md` quebra a implementação em passos e `backlog.md` guarda o que foi deliberadamente adiado.

## Escopo e vínculo com o jogador

- O mod é **single-player** (um único dono por companion, não um mapa por UUID).
- O companion será "ativado" por um player após completar tarefas in-game (mecânica ainda não especificada — fora de escopo aqui).
- A partir da ativação, o companion salva o `UUID` do dono em NBT. `CompanionEntity.getOwner()` deve passar a usar esse UUID salvo, em vez do comportamento atual ("jogador mais próximo dentro de 32 blocos").

## Os 13 marcadores

Doze eixos voláteis, escala única **0–100**, cada um com um **baseline de repouso** próprio (ex.: Afeto/Confiança descansam perto de 50 = neutro; Raiva/Medo/Tédio descansam perto de 0):

`Afeto`, `Confiança`, `Irritação`, `Raiva`, `Medo`, `Tristeza`, `Felicidade`, `Ansiedade`, `Tédio`, `Curiosidade`, `Frustração`, `Ressentimento`

Mais um 13º marcador, **Relação**, qualitativamente diferente dos outros 12:
- Movimento bem mais lento (inércia alta — "20 maçãs não viram melhor amigo").
- Só é alterada por **eventos marcantes** registrados no LOG de memórias (nunca diretamente por uma resposta de chat isolada ou por decaimento de tick).

## Decaimento

- Por **tick** do Minecraft (não por dia in-game).
- **Linear**, com taxa configurável por eixo (ex.: `Irritação: -2/min`, `Ressentimento: -0.1/min`).
- Sem decaimento extra/boost no nascer do sol.
- Aproxima o valor do seu baseline de repouso, nunca ultrapassando.

## Integração com o OpenRouter (via dupla)

- **Leitura**: o prompt de sistema mandado ao OpenRouter injeta o estado atual dos 13 marcadores + a personalidade do Jester (`personalidade.md`), para a IA ajustar o tom da fala.
- **Escrita**: a resposta da IA vem em JSON estruturado:

```json
{
  "fala": "texto que a IA realmente diz (só fala, sem ações/asteriscos)",
  "deltas": {
    "afeto": 2,
    "confianca": 0,
    "irritacao": -1,
    "raiva": 0,
    "tristeza": 0,
    "felicidade": 3,
    "frustracao": 0,
    "ressentimento": 0
  }
}
```

- A IA só pode escrever diretamente em **8 dos 12 eixos** ("sociais"): `Afeto`, `Confiança`, `Irritação`, `Frustração`, `Ressentimento`, `Felicidade`, `Raiva`, `Tristeza`.
- Os outros 4 (`Medo`, `Ansiedade`, `Tédio`, `Curiosidade`) são **só por trigger de jogo** — a IA não vê o estado do mundo o suficiente para justificá-los.
- Cada delta é **clampado entre -5 e +5** antes de aplicar, independente do que a IA mandar.
- **Fallback**: se o JSON vier malformado, usa o texto bruto da resposta como fala e **ignora os deltas** dessa resposta (sem crash, sem retry).
- Modelo sugerido pelo usuário para roleplay: DeepSeek V4 Flash (ou variante Free) — ajuste isolado em `Config.java` (`openrouterModel`), não faz parte do escopo do sistema de humor em si.

## Memórias (LOG)

Eventos marcantes que alimentam a Relação e continuam influenciando o comportamento por um tempo (peso decai; eventos muito fortes são ~permanentes).

Gatilhos v1:
1. **Presente dado** (ver seção Presentes)
2. **Proteção** (companion toma dano lutando perto do player / player mata mob que atacava o companion)
3. **Player ataca o companion** (dano causado pelo player nele)
4. **Abandono** (player fica muito longe/desconectado por X tempo enquanto o companion "esperava")
5. **Convivência prolongada** (X minutos seguidos com o player por perto)

Cada memória guarda: tipo, timestamp, peso inicial, taxa de decaimento do peso (varia por tipo, ex.: irritação passa rápido, ressentimento quase não passa).

## Presentes

- Interação: **right-click no companion segurando um item** → item é consumido, dispara o evento de memória "presente dado".
- Tabela de itens e pesos: `planos/itens.md`.
- As emoções da tabela original (Diversão, Excitação, Ego, Nojo, Desconfiança, Neutralidade) foram **mapeadas para os 12 eixos existentes** — não viram eixos novos:
  - Diversão → Felicidade
  - Excitação → Felicidade + Curiosidade
  - Ego → Confiança
  - Nojo → Irritação
  - Desconfiança → Ressentimento (ou delta negativo em Confiança)
  - Neutralidade → sem efeito
- Aplicação de cada presente:
  - **Peso do item** (-5 a +5) → peso da memória criada no LOG + pequeno delta direto em **Relação**, proporcional ao peso.
  - **Emoção afetada** da tabela → delta no eixo específico dos 12 marcadores (já mapeado).

## Comportamento observável (v1)

Só **ganchos simples**, um limiar por eixo (não a tabela completa de 4 níveis — essa foi para `backlog.md`):

| Emoção | Gatilho | Comportamento (novo `Goal`) |
|---|---|---|
| Medo | alto | mantém distância de mobs perigosos |
| Felicidade | alta | aproxima-se do player espontaneamente |
| Tédio | alto | vaga sem objetivo quando o player está longe |
| Curiosidade | alta | investiga itens/estruturas próximas |

Os outros 7 eixos (Confiança, Irritação, Raiva, Tristeza, Ansiedade, Frustração, Ressentimento) não têm gancho de comportamento em v1 — só existem como dado que afeta o tom do chat.

## Debug

- Comando `/companion mood` (ou `/companion status`), OP-only, imprime os 13 valores + memórias ativas em texto puro no chat. Só para teste, não faz parte da experiência "real" do jogo (o design evita mostrar números ao jogador comum).

## Configuração

Adicionar ao `Config.java` (novo grupo de opções):
- Taxa de decaimento por eixo (13 valores).
- Thresholds dos 4 `Goal`s de comportamento.
- Clamp de delta da IA por resposta (padrão ±5).

## Estado atual do código (referência, levantado antes do grill)

- `CompanionEntity` (`src/main/java/com/aikostar/companion/entity/CompanionEntity.java`) extends `PathfinderMob`, sem NBT customizado, sem conceito real de dono.
- Chat via `/companion say` → `OpenRouterClient` (`src/main/java/com/aikostar/companion/ai/OpenRouterClient.java`), resposta hoje é texto livre.
- Goals existentes: `FollowOwnerGoal`, `PickupItemGoal` (`entity/goal/`), nenhum reage a humor.
- `Config.java`: só `followRange` + credenciais OpenRouter.
- Sem GUI, sem sistema de diálogo com escolhas, sem sons registrados (`ModSounds` vazio), só animações `idle`/`walk`.
