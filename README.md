# ItemSwapper for NeoForge (Unofficial)

Port independente do [ItemSwapper de tr7zw](https://github.com/tr7zw/ItemSwapper/tree/3732caa3dc1922fa2318d5bc9ab4ecb0fff081e5), baseado na versão Fabric [0.10.1 para 1.21.1](https://modrinth.com/mod/itemswapper/version/YjWfYbvE). Não é um lançamento oficial do projeto original.

**Minecraft Java 1.21.1 · Java 21 · NeoForge 21.1.268.** Não precisa de Fabric API, Sinytra Connector ou um segundo mod. As bibliotecas NeoForge TRender e TRansition já estão no JAR.

## Como experimentar

1. No perfil NeoForge 1.21.1, copie apenas `itemswapper-neoforge-0.10.1-port.1+mc1.21.1.jar` de `build/libs/` para `mods/`. Não copie o arquivo `-sources.jar`. Evite instalar duas versões de ItemSwapper.
2. Em sobrevivência, selecione tábuas de carvalho e deixe escadas de carvalho no **inventário principal**, fora da barra rápida. Por padrão, as outras posições da barra são ignoradas.
3. Segure **R**, mova o mouse até a opção de escadas e solte **R**. As pilhas devem trocar de lugar. A roda mostra variantes disponíveis; o clique do meio navega entre grupos relacionados quando houver. Há listas com rolagem para outros grupos e inventário com a mão vazia.
4. Para mudar as opções, use a tela de configuração do mod ou edite `config/itemswapper.json` com o jogo fechado. A tecla fica nos controles do Minecraft.

### Onde cada recurso funciona

- **Só no cliente:** a troca comum usa os cliques nativos do inventário. Em servidor sem a extensão, pode aparecer um pedido de confirmação por endereço. Respeite as regras do servidor.
- **Servidor e cliente com o port:** os canais NeoForge opcionais permitem trocar com as caixas de shulker do próprio inventário e completar pilhas compatíveis. Instale o mesmo JAR nos dois lados. O servidor valida o jogador, os slots e o conteúdo das pilhas; uma caixa não pode entrar em outra. Em partida local, o servidor integrado carrega o mesmo mod.
- **Política do servidor:** `disableShulkers` desliga as operações nas caixas. `serverPreventModUsage` avisa os clientes compatíveis de que o uso está desativado e nega as operações especiais. Não bloqueia os cliques normais de inventário do próprio Minecraft.
- **Outros servidores 1.21.1:** a troca e a reposição com shulkers funcionam também com o ItemSwapper Fabric 0.10.1 no servidor ou com ItemSwapperPlugin 0.2.1 no Paper. Para usar **Limpar slot** com o inventário cheio e guardar numa shulker em servidor dedicado, instale o port NeoForge dos dois lados.
- **Integrações opcionais:** Controlify e MidnightControls no NeoForge; escolha de blocos de esquemas via Forgematica (equivalente ao Litematica); integração com Vivecraft. Combinações com Shift, Ctrl e Alt usam o sistema nativo do NeoForge em vez de depender do Amecs. A validação usou clientes reais em solo e no multiplayer; entradas de controle e VR foram simuladas.

## Desenvolvimento

Use o branch `port/neoforge-1.21.1`. O wrapper Gradle 9.2.1 baixa as dependências na primeira execução.

```sh
./gradlew build                 # JAR de jogo, fontes e teste JUnit
./gradlew runGameTestServer    # GameTests nativos, mundo de testes em runs/gametest
./gradlew runClient            # cliente de desenvolvimento em runs/client
./gradlew runServer            # servidor de desenvolvimento em runs/server
```

Aceite a [EULA do Minecraft](https://aka.ms/MinecraftEULA) no diretório da respectiva instância apenas se concordar. Os perfis de teste não fazem parte do Git. No Windows, use `gradlew.bat` no lugar de `./gradlew`.

A inicialização comum e os canais ficam em `ItemSwapperNeoForge`; as teclas, os recursos e as telas, em `ItemSwapperMod`. A lógica compartilhada e os recursos do projeto original permanecem em `src/main` e `XTVersionless`. Consulte a [documentação de pacotes](https://github.com/tr7zw/ItemSwapper/blob/3732caa3dc1922fa2318d5bc9ab4ecb0fff081e5/docs/1.%20Resource%20Pack%20Overview.md) para editar grupos. Os GameTests ficam em `src/gametest`; o JAR para jogar não inclui suas classes nem sua estrutura.

## Autoria e licença

Código original de tr7zw e colaboradores. Conceito de Xisumavoid, design de LizardOfOz, texturas de Stridey, logotipo de DnatorGames e contribuição de Ratty ao pacote de recursos. Consulte o [README original](https://github.com/tr7zw/ItemSwapper/blob/3732caa3dc1922fa2318d5bc9ab4ecb0fff081e5/README.md) como referência histórica; suas instruções para Fabric não se aplicam ao port.

[LGPL-3.0-only](LICENSE) conforme a licença upstream e o Modrinth. O campo de licença de um metadado antigo do Fabric diverge. Consulte [NOTICE.md](NOTICE.md) antes de distribuir, mantenha os créditos e disponibilize as fontes correspondentes e os scripts de compilação.
