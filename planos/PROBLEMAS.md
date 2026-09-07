Bugs reais
1. Martelo preso na mão e item da mão perdido (CompanionEntity)
holdingHammer e stashedItem (CompanionEntity.java:244-245) são campos comuns, não vão para o NBT — e DATA_ACTION_TICKS também não é persistido. Se o mundo salvar ou o chunk descarregar durante os ~20 ticks de um swing/hitkill, no reload o Jester volta com holdingHammer = false mas com o martelo na mão (o equipamento é salvo pelo super). A condição de CompanionEntity.java:517 nunca dispara, sheatheHammer() nunca roda: martelo permanente e o item que ele carregava sumiu. Janela pequena, mas o autosave é a cada 5 min e o efeito é permanente.

2. A tela de config apaga a key digitada num resize
init() faz keyBox.setValue(CredentialsFile.load().apiKey()) (CompanionConfigScreen.java:125). selectedModel e freeOnly são campos justamente para sobreviver ao re-init, mas o campo da key e a busca não são: redimensionar a janela ou apertar F11 depois de colar a key volta para o valor em disco sem aviso.

3. Testar reprova uma key que Salvar aceita
KeyCheck.run(this.keyBox.getValue()) recebe o valor cru; uma key colada com \n ou espaço no fim não entra no header HTTP, cai no catch (RuntimeException) e vira REJECTED — mas CompanionCredentials dá trim() e a mesma key salva e funciona. Basta passar .trim() no test().

4. Falha de escrita da credencial é engolida
CredentialsFile.save devolve boolean com javadoc "o caller decide o que dizer ao jogador", e o save() da tela ignora o retorno (CompanionConfigScreen.java:274). Com pasta somente-leitura a tela fecha normalmente, o cache em memória ainda faz a sessão funcionar, e a key some no próximo boot.

Pontas soltas já previstas (Fase 4 do plano)
Confirmei em planos/menu-ia/tasks/04-corte-do-common.md que isto é tarefa pendente, não esquecimento — listo só para fechar o mapa: a mensagem "set openrouterApiKey in config/companion-common.toml" (OpenRouterClient.java:100) aponta para um caminho que a tela substituiu; o fallback em resolve() e os dois campos do Config continuam de pé; o javadoc de resolve() ainda diz "the last task of this plan cuts it"; e não existe o aviso de login sem key.

Menores / robustez
Catálogo nunca é retentado: started em ModelCatalog e FreeModels não volta a false no fracasso. Quem abriu a tela offline fica com a lista embutida até reiniciar o jogo — started = false dentro de fail()/keepBaked() resolve (o load() só é chamado ao abrir a tela, não vira retry por frame).
Busca sem resultado deixa a lista um retângulo preto vazio; setMessage até documenta "an empty search", mas ninguém a chama nesse caso.
Servidor sem o mod: ClientForgeEvents.onLoggingIn manda o CredentialsPacket sem checar CHANNEL.isRemotePresent(connection).
Duplicação: isFree/isZero/contextLength/string e a lista de fallback existem quase idênticos em ModelCatalog e FreeModels; e DEFAULT_MODEL está escrito de novo no default do toml (Config.java:39).
Armadilha latente em chainFor: models.set(models.size() - 1, ROUTER) sobrescreveria o modelo escolhido pelo jogador se chain ficasse com um só item. Hoje é impossível (BAKED tem 8, o parse rejeita ≤1), mas nada no código impede.
Sobra de edição na animação: -(sin*40) + ((sin*10)*2) em companion.animation.json:1675 é literalmente -(sin*20).
allowRetrySoon incompleto: deliver() chama nos dois caminhos de falha, mas não no "o dono não está mais lá para ler" — 90s de cooldown gastos sem nenhuma linha dita. Decida se é intencional.
Reação abortada em silêncio: em CompanionSpeech.react, se buildReaction devolve null a mensagem do jogador já foi cancelada e o diálogo já foi fechado — ele vê o próprio eco e mais nada.
Ruído: CompanionEventLog.tick() é vazio e roda todo tick; javadocs ainda citam "Task 3/5/11".