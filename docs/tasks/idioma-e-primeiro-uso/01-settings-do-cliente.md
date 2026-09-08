# 01 — settings.json do cliente

**Depende de:** nada. É pré-requisito de quase tudo.

## Objetivo

Um novo arquivo `.minecraft/companion/settings.json`, ao lado do `credentials.json`, que
guarda o que é preferência do jogador e não segredo: o idioma do Jester, se a IA está
ligada e se a tela de boas-vindas já foi vista. Nada aqui é lido em nenhum outro lugar
ainda — só existe e é lido/gravado.

## Origem

Espelha `CredentialsFile` ([client/config/CredentialsFile.java](../../../src/main/java/com/aikostar/companion/client/config/CredentialsFile.java))
quase campo a campo: mesma pasta, mesmo padrão de cache em memória, mesma tolerância
total a arquivo ausente/corrompido. A separação em dois arquivos é deliberada — o
`credentials.json` existe fora de `config/` justamente porque é um segredo, e misturar
o idioma nele quebraria a única razão de ele estar separado (o jogador poder mostrar sua
config sem vazar a key).

## O que fazer

**`credentials/CompanionSettings.java`** (mesmo pacote de `CompanionCredentials`, sem
tipo de `net.minecraft.client` — mesma razão: o valor cruza para o servidor):

```java
public record CompanionSettings(String language, boolean aiEnabled, boolean welcomeSeen) {
    public static final String DEFAULT_LANGUAGE = "en_us";
    public static final CompanionSettings DEFAULT =
            new CompanionSettings(DEFAULT_LANGUAGE, true, false);
}
```

- `language`: código curto — `en_us` ou `pt_br`. Qualquer outro valor lido do disco cai
  em `DEFAULT_LANGUAGE` (é o jogador editando o arquivo à mão; nunca deixar a UI num
  estado sem uma das duas opções marcada).
- `aiEnabled`: `true` por padrão — instalação nova sem key não deve silenciosamente virar
  "modo sem IA"; é a tela de boas-vindas (task 08) que decide isso explicitamente.
- `welcomeSeen`: `false` até a tela salvar pela primeira vez.

**`client/config/SettingsFile.java`**, no molde exato de `CredentialsFile`:

- `load()` / `save(CompanionSettings)` com o mesmo cache estático e a mesma política de
  nunca derrubar o cliente — arquivo ausente, ilegível ou com JSON quebrado tudo resolve
  em `CompanionSettings.DEFAULT` mais um aviso no log, nunca uma exceção.
- Caminho: `Minecraft.getInstance().gameDirectory.toPath().resolve("companion").resolve("settings.json")`
  — mesma pasta do `credentials.json`, arquivo irmão.
- Campos no JSON: `"language"`, `"aiEnabled"`, `"welcomeSeen"`.

## Critério de aceite (QA)

1. O mod compila.
2. Primeira abertura do jogo (pasta `companion/` ainda sem `settings.json`):
   `SettingsFile.load()` não lança nada e devolve os valores padrão.
3. Chamar `SettingsFile.save(...)` cria `.minecraft/companion/settings.json` com os três
   campos, e uma segunda chamada a `load()` (sem reiniciar o jogo) devolve o que acabou de
   ser salvo.
4. Editar o arquivo à mão para um JSON inválido e reabrir o jogo: nenhum crash, e
   `load()` volta a devolver os valores padrão.
5. Editar `"language"` para um valor qualquer fora de `en_us`/`pt_br` e reabrir: `load()`
   devolve `en_us`, não o valor inválido.
