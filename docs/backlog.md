# Backlog

Ideias decididas como "depois", com o que já se sabe sobre cada uma. Quando uma entrar em
rodada, vira pasta em `docs/tasks/`.

## Skins

Contexto: [docs/tasks/skins-do-jester/](tasks/skins-do-jester/README.md).

### Trocar as skins de teste antes do release

**Bloqueia release.** Os cinco presets da task 01 vieram de sites públicos sem licença
verificada — servem para teste local. Antes de publicar: substituir por skins próprias ou
autorizadas (com crédito em `CREDITS.md` e na descrição do mod). Mesmo layout de skin de
jogador 64×64; marcar slim quando for o caso.

### Tinta por regiões

Mudar a cor de partes específicas da skin (roupa, losangos, chapéu) na tela de
personalização, como uma aba nova.

- Tingir a textura inteira pinta rosto, olhos e dentes junto — precisa de **máscara**: um
  PNG em tons de cinza só com as partes tingíveis.
- Desenho: uma `GeoRenderLayer` que desenha a máscara por cima da skin multiplicada pela cor.
  ~50 linhas, não mexe nas animações.
- Cor salva na entidade e sincronizada, igual à skin.
- **Barato:** uma região, cores fixas (por exemplo as 16 de corante), "sem tinta" como
  padrão.
- **Onde complica:** seletor de cor livre (RGB/HSV) e várias regiões com cores diferentes
  (várias máscaras, várias cores para salvar).
- Em aberto: como funciona com skins enviadas, que não têm máscara.

### Skins desbloqueadas por amizade

Algumas skins abrem em níveis de amizade, dando peso de progresso ao visual. Encaixa por cima
do registro de presets sem refazer nada — os presets ganham um requisito, a tela mostra os
bloqueados.

### Figurinos desbloqueáveis por item

Itens de "figurino" achados em baú ou craftados que liberam visuais novos. Mais divertido e
mais trabalho (itens, receitas/loot, arte). Decidir junto com o de amizade se os dois
convivem.
