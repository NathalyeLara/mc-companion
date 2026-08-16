### 🧠 A ideia central

Em vez de:

> `player fez X → companion fica feliz`

teríamos algo mais parecido com:

> **histórico do player + personalidade do companion + situação atual → estado emocional → comportamento**

Por exemplo:

* Player passa vários dias levando o companion para explorar → ele começa a **confiar mais**.
* Player ignora quando ele tenta interagir → pode ficar **frustrado**.
* Player dá comida quando ele está com fome → **gratidão**.
* Player constantemente escolhe respostas que ele considera grosseiras → **ressentimento**.
* Player protege ele durante uma situação perigosa → **confiança aumenta bastante**.
* Player passa muito tempo longe → pode sentir **saudade**, dependendo da personalidade.

E o mais legal: **nem toda emoção precisa ser explicitamente mostrada.**

---

# 🌱 Eu separaria em 4 sistemas

### 1. Relação

Uma variável de longo prazo.

`-100 ←──────── 0 ────────→ +100`

Pode representar algo como:

* -100: hostilidade
* -50: antipatia
* 0: neutro
* +25: simpatia
* +50: amizade
* +75: confiança
* +100: vínculo profundo

Essa variável muda **devagar**.

Então o player não consegue simplesmente dar 20 maçãs e transformar o companion em melhor amigo. 💀

---

### 2. Humor

Esse seria mais volátil.

Por exemplo:

`😡 Irritado`
`😒 Incomodado`
`😐 Neutro`
`🙂 Contente`
`😄 Feliz`

O humor pode mudar várias vezes durante o jogo.

Imagine:

> Companion está feliz.

Player dá um tapa nele sem querer.

> Feliz → irritado.

Depois o player pede desculpas.

> Irritado → desconfiado.

Depois passam um dia inteiro explorando juntos.

> Desconfiado → confortável.

A **relação** não necessariamente mudou muito, mas o **humor** sim.

---

### 3. Memórias

Essa é a parte que eu acho que deixaria seu mod MUITO interessante.

O companion poderia guardar eventos importantes.

Não literalmente uma memória infinita de tudo que aconteceu, mas alguns **eventos marcantes**.

Por exemplo:

```text
MEMÓRIAS

+ Player me protegeu de um creeper
+ Player me deu comida quando estava com fome
+ Exploramos uma caverna juntos

- Player me deixou sozinho durante a noite
- Player me atacou
```

E essas memórias poderiam ter um **peso**.

Uma memória positiva forte poderia continuar influenciando o comportamento dias depois.

---

### 4. Personalidade

A personalidade do Companion estará datada em personalidade.md.


# 🎭 E eu criaria emoções compostas

Em vez de simplesmente:

`happy = true`

Você poderia ter estados como:

### Felicidade

Surge de:

* receber atenção
* conseguir algo
* explorar
* receber presentes
* passar tempo com o player

### Confiança

Surge de:

* ser protegido
* receber ajuda
* decisões coerentes
* convivência

### Medo

Surge de:

* mobs
* lugares perigosos
* pouca vida
* situações específicas

### Irritação

Surge de:

* ser ignorado
* ataques
* decisões que não gosta
* player fazendo algo repetidamente

### Tristeza

Surge de:

* abandono
* perda de algo importante
* rejeição
* determinadas situações

### Curiosidade

Surge de:

* lugares novos
* itens desconhecidos
* estruturas
* acontecimentos incomuns

### Vergonha/constrangimento


Por exemplo:

> Player encara o companion depois que ele acabou de fazer alguma coisa idiota.

Companion:

> "Não fala nada."

😭

---

# 🗣️ E as escolhas entram aqui

Imagine que o companion fala:

> "Você quer mesmo entrar nessa fortaleza?"

E aparecem:

**[1] "Sim. Confia em mim."**
**[2] "Se estiver com medo, pode ficar."**
**[3] "Não enche."**

Cada resposta altera coisas diferentes.

### 1

`confiança +2`
`humor +1`

### 2

`confiança +1`
`medo -1`

### 3

`relação -2`
`irritação +5`

Mas você pode ir além.

Se o player **sempre** escolhe respostas agressivas, o companion começa a perceber um padrão.

Depois de algum tempo:

> "Você sempre fala assim comigo."

Aí já não é simplesmente uma resposta isolada.

É **histórico de convivência**.

---

# 👀 E nem precisa mostrar números

Na verdade, eu evitaria completamente algo tipo:

> **Amizade: 73/100**

Porque mata um pouco a magia.

Eu deixaria o player **descobrir o estado emocional através do comportamento**.

Por exemplo:

### Alta confiança

Companion:

* fica mais próximo
* inicia conversas
* faz piadas
* ajuda espontaneamente
* comenta acontecimentos

### Baixa confiança

* mantém distância
* responde curto
* evita determinadas conversas
* hesita antes de seguir o player
* pode questionar decisões

Então o player começa a pensar:

> "Hm... ele tá diferente."

E percebe que **foi ele mesmo que causou aquilo**.

Isso é MUITO mais interessante.

---

## 🌙 E tem uma mecânica que eu acho perfeita para Minecraft

**O tempo.**

Faça algumas emoções diminuírem naturalmente.

Por exemplo:

`irritação → diminui com o tempo`

mas:

`ressentimento → diminui MUITO lentamente`

e:

`memória importante → permanece`

Assim, se o player fizer uma besteira uma vez, não fica condenado para sempre.

Mas se ele **repetidamente** fizer a mesma coisa...

Aí o companion começa a criar um padrão.

E isso abre espaço para uma coisa:

> **O companion não reage apenas ao que o player acabou de fazer. Ele reage ao que aprendeu sobre o player.**

Aí sim você deixa de ter simplesmente um "NPC com diálogos" e começa a ter um **personagem que desenvolve uma relação com quem está jogando**. 🥹

E considerando que você está fazendo esse companion em **NeoForge 1.20.1 + GeckoLib**, dá para pensar nessa arquitetura de um jeito bem organizado: `Relationship`, `Mood`, `Memories`, `Personality` e `Dialogue` como sistemas separados, mas que conversam entre si. Isso evitaria transformar a entidade num monstrinho de `if/else` impossível de manter depois.
