# AGENTS.md

Guia para agentes de IA que trabalham neste repositório.

## Visão geral

**companion** é um mod de Minecraft para **Java Edition** usando **NeoForge**, com animações feitas em
**GeckoLib**. O foco do mod é uma entidade companheira animada que acompanha o jogador.

O repositório ainda está vazio: o primeiro passo é gerar o projeto a partir do MDK
(`NeoForged/MDK`, branch **`1.20.1-legacy`**) antes de escrever qualquer código.

## Stack

| Item | Versão alvo |
|---|---|
| Minecraft | 1.20.1 |
| Compila contra | **MinecraftForge 47.1.3** (ver nota abaixo) |
| Roda em | NeoForge 47.1.99 (instância CurseForge `CompanionMob`) |
| GeckoLib | **4.7** — artefato `software.bernie.geckolib:geckolib-forge-1.20.1` |
| Java | **17** (Mojang envia 17 no 1.20.1 — não use 21) |
| Build | Gradle Wrapper + **ModDevGradle Legacy** (`net.neoforged.moddev.legacyforge` 2.0.91) |
| Autor / package | aikostar — `com.aikostar.companion` |

### Forge vs NeoForge neste projeto

O plugin `net.neoforged.moddev.legacyforge` **só suporta MinecraftForge** — não existe opção para
apontar para a NeoForge no 1.20.1. Então o ambiente de desenvolvimento compila contra
**MinecraftForge 47.1.3**, e o jar resultante roda na instância **NeoForge 47.1.99** sem adaptação,
porque a NeoForge 1.20.1 é um fork da Forge 47 com o mesmo mod id (`forge`) e a mesma API.

Consequência prática: **não coloque uma versão da NeoForge em `forge_version`.** Números como
`47.1.99` existem só na NeoForge e o build falha com
`Could not find net.minecraftforge:forge:1.20.1-47.1.99`. Use versões de
https://files.minecraftforge.net/.

### Particularidades críticas do 1.20.1

O NeoForge 1.20.1 é um fork do Forge 47 **anterior** à grande renomeação. Quase todo tutorial ou
exemplo de NeoForge na internet é de 1.20.2+ e **não se aplica aqui**:

- Os packages ainda são **`net.minecraftforge.*`**, não `net.neoforged.*`.
- O metadata fica em `META-INF/**mods.toml**`, não `neoforge.mods.toml`.
- Não existe artefato `geckolib-neoforge-1.20.1`; use o `geckolib-forge-1.20.1`, que roda no
  NeoForge 1.20.1 normalmente.
- Dependências de mods são declaradas com `modImplementation` / `modCompileOnly` / `modLocalRuntime`
  (ModDevGradle faz o remap), **não** com o antigo `fg.deobf(...)` do ForgeGradle.
- O repositório maven da GeckoLib é `https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/`.

Se o usuário pedir outra versão do Minecraft, confirme antes de trocar: NeoForge, GeckoLib, o plugin
Gradle e os nomes de package mudam juntos, e uma combinação errada não compila.

## Comandos

Sempre use o wrapper. Este ambiente é Windows (PowerShell).

```powershell
.\gradlew.bat build          # compila e empacota o jar em build/libs
.\gradlew.bat runClient      # sobe o cliente com o mod carregado
.\gradlew.bat runServer      # sobe o servidor dedicado (valide side-safety aqui)
.\gradlew.bat runData        # roda os data generators
```

A primeira execução baixa e descompila o Minecraft — pode levar vários minutos. Não trate demora como
travamento nem cancele o build por isso.

### Instalar na instância do CurseForge

O usuário testa numa instância real, não só no `runClient`:

```powershell
.\gradlew.bat build
Copy-Item build\libs\companion-0.1.0.jar "C:\Users\AikoStar\curseforge\minecraft\Instances\CompanionMob\mods" -Force
```

Se o jogo crashar no boot, o motivo está em
`Instances\CompanionMob\crash-reports\` (procure por `Failure message:`) e em `logs\latest.log`.

**A `geckolib_version` em `gradle.properties` precisa bater com o jar da GeckoLib naquela pasta.**
Se divergirem, o FML recusa o mod com `requires geckolib X or above / Currently, geckolib is Y`.
Ao mudar uma, mude a outra.

### Rede instável nesta máquina

Downloads grandes por HTTPS falham de forma intermitente com `javax.net.ssl.SSLException: Tag
mismatch!` / `SEC_E_DECRYPT_FAILURE` — algo (antivírus com inspeção TLS, proxy ou link instável)
corrompe o stream no meio. Não é corrupção do artefato: o SHA-256 do que chega a completar bate com o
oficial.

Como lidar:

- **Falha em dependência do Gradle**: simplesmente rode o build de novo. O que já baixou fica em
  cache, então cada tentativa avança. Costuma passar em 2–3 tentativas.
- **Falha no download do próprio Gradle** (`gradlew` não chega a rodar): baixe o zip com retomada e
  coloque no cache do wrapper:
  ```powershell
  curl.exe -L -C - -o gradle.zip https://services.gradle.org/distributions/gradle-8.14.5-bin.zip
  # repita o comando acima até sair com exit 0, depois copie para:
  # %USERPROFILE%\.gradle\wrapper\dists\gradle-8.14.5-bin\<hash>\gradle-8.14.5-bin.zip
  ```

## Estrutura esperada

```
src/main/java/com/aikostar/companion/
  Companion.java              # classe principal, @Mod(Companion.MOD_ID)
  registry/                   # DeferredRegister: ModEntities, ModItems, ModSounds, ModCreativeTabs
  entity/                     # entidades (implementam GeoEntity)
  entity/goal/                # AI goals customizados
  client/                     # SOMENTE código de cliente
  client/renderer/            # GeoEntityRenderer
  client/model/               # GeoModel
src/main/resources/
  META-INF/mods.toml
  assets/companion/
    geo/                      # modelos .geo.json (Blockbench → Bedrock Entity)
    animations/               # .animation.json
    textures/entity/
    lang/en_us.json, pt_br.json
  data/companion/
```

## Convenções

- **Mod ID**: `companion`. Use a constante `MOD_ID` na classe principal — nunca a string literal solta.
- **Registro**: sempre `DeferredRegister` / `RegistryObject`, agrupados por tipo em `registry/`.
  Nada de registro direto nos registries vanilla.
- **Eventos**: deixe explícito se o handler é do **mod bus** ou do **forge bus** — confundir os dois é
  a causa mais comum de eventos que "não disparam". No 1.20.1 o mod bus vem de
  `FMLJavaModLoadingContext.get().getModEventBus()` no construtor do `@Mod`.
- **Side-safety**: nada de `net.minecraft.client.*` fora de `client/`. Um `runServer` que crasha com
  `NoClassDefFoundError` é sempre isso.
- **Datagen**: prefira gerar recipes, loot tables, tags e models via `runData` em vez de escrever JSON
  na mão. Arquivos gerados vão em `src/generated/` e não devem ser editados manualmente.
- **Traduções**: nunca hardcode texto visível ao jogador. Use `Component.translatable` + entrada no
  `lang/`. Mantenha `en_us.json` e `pt_br.json` sincronizados.
- Idioma do código, nomes e comentários: **inglês**. Conversas com o usuário: **português**.

## GeckoLib

- Entidade implementa `GeoEntity`, expõe um `AnimatableInstanceCache` via
  `GeckoLibUtil.createInstanceCache(this)` e registra controllers em `registerControllers`.
- Renderer estende `GeoEntityRenderer<T>`; model estende `GeoModel<T>` e devolve os caminhos de
  `geo/`, `textures/` e `animations/`.
- **Não** chame `GeckoLib.initialize()` — isso é API da GeckoLib 3. Na 4.x a lib carrega como mod
  próprio e se inicializa sozinha; o construtor do `@Mod` não precisa de nada.
- Três nomes precisam bater exatamente: o nome da animação no `.animation.json`, a string passada para
  `RawAnimation.begin().thenLoop(...)` e o `ResourceLocation` do model. Erro aqui não quebra o build —
  só resulta em entidade em T-pose.
- Modelos exportados do Blockbench devem usar o formato **Bedrock Entity**.

## Ao trabalhar aqui

- Antes de afirmar que algo funciona, rode `.\gradlew.bat build`. Se a mudança afeta rendering ou
  animação, valide em `runClient` — compilar não prova que a animação toca.
- Não invente APIs do NeoForge/GeckoLib de memória, e desconfie de exemplos achados na internet: a
  maioria é de 1.20.2+ e usa packages que não existem aqui. Confira a assinatura real nas fontes
  descompiladas.
- Mudanças de versão do Minecraft, NeoForge ou GeckoLib exigem confirmação do usuário.
