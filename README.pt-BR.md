# Arcane Metallurgy • 0.2.1-alpha

[Onde minerar e como fabricar relíquias](docs/FASE_12.md)

[Relíquias, atalhos e oficina](docs/FASE_11.md)

Pressione R para abrir as relíquias ou clique na aba do inventário de sobrevivência. Z, X e C ativam os espaços 1, 2 e 3. Teclas configuráveis em Controles. Curios é opcional. Retire as peças antes de desinstalá-lo. Esta versão usa o canal de rede v2 e exige a atualização do cliente e do servidor.

[Arqueu e poderes das cinco relíquias](docs/FASE_10.md)

[Equipamento e parâmetros de relíquias](docs/FASE_9.md)

[Metais, estações e comando /metal](docs/FASE_8.md)

[Desempenho e integridade da produção](docs/FASE_7.md)

Mod experimental de Minecraft Java 1.20.1 para Forge 47.4.28 e Java 17. Use um mundo de testes. Consulte [validação](docs/VALIDACAO.md) e [fases](ROADMAP.md) antes de instalar em um servidor.

## Primeira linha de produção

Os valores abaixo são os padrões. Consulte [datapacks, configuração de servidor e JEI](docs/FASE_6.md) para personalizar cada nível. JEI é opcional e não está incluído no JAR.

1. Copie o JAR em `mods` no cliente e no servidor. Instale uma fonte externa de Forge Energy compatível com o seu modpack. O mod não gera FE. A aba Arcane Metallurgy contém os blocos e itens de teste.
2. Coloque o triturador, conecte energia na traseira e insira ferro bruto pelo topo ou no primeiro espaço do painel. Após 40 ticks com 20 FE/t, recolha dois pós pela base ou no painel. Funda cada pó na fornalha por 200 ticks.
3. Para evoluir, pause com redstone, termine ou cancele o lote, remova itens e melhorias e drene o tanque pela face configurada em 32. Mine o bloco. A bancada exige a máquina anterior vazia e transfere a FE.
4. O separador usa água. Para os dois níveis seguintes, faça solução no misturador com redstone, quartzo do Nether e água. Abasteça a face de entrada com balde ou tubulação. Retire a solução pela saída com um balde vazio ou tubo. O balde de solução destina-se a tanques.
5. O extrator exige um catalisador no terceiro espaço. Cada bruto consome um dos 256 usos, mesmo em lotes parciais.

| Máquina | Produto por entrada | Ticks | FE/t base | Reagente |
|---|---|---:|---:|---|
| Triturador | 2 pós | 40 | 20 | nenhum |
| Separador | 3 pós | 30 | 40 | 250 mB de água |
| Refinador | 4 pós | 20 | 100 | 100 mB de solução |
| Extrator | 5 pós | 10 | 250 | 250 mB de solução e um uso |
| Misturador | 1.000 mB de solução | 40 | 25 | 1 redstone, 1 quartzo e 1.000 mB de água |

## Painel

Na [linha química](docs/FASE_4.md), os insumos padrão são redstone e quartzo. A barra azul mostra água e a verde mostra solução. O misturador entrega pela direita e o refinador e o extrator recebem pela esquerda. O painel do extrator indica os usos restantes do catalisador.

No [separador centrífugo](docs/FASE_3.md), use a face esquerda para abastecer com água. Cada balde permite quatro operações básicas. A barra azul indica o nível do tanque. A face direita começa desativada. Configure a função 32 para recuperar água quando não houver lote reservado.

No [triturador](docs/FASE_2.md), a seta entre a entrada e as melhorias indica quantos brutos viram quantos pós. Não há posições de quartzo ou catalisador visíveis. A máquina espera se não houver espaço para a produção completa. Para automatizar, aponte um funil para o topo e coloque outro sob a máquina.

O painel geral organiza entrada, auxiliar (quartzo), catalisador, velocidade, eficiência e paralelo. Os quatro espaços seguintes recebem os produtos. Use Shift + clique para transferir pilhas. Instale até oito melhorias de cada um dos dois primeiros tipos e um paralelo I a IV para lotes de 2, 4, 8 ou 16. A troca afeta o próximo lote. Cancelar perde a FE indicada e libera os recursos reservados.

Os botões inferiores controlam redstone, exportação de itens e cancelamento. Na última faixa, leia base, topo, frente, traseira, esquerda e direita na ordem da tela, olhando para a frente da máquina. Passe o cursor para ver as funções. Clique com o botão esquerdo para avançar ou com o direito para voltar. O número é a soma das funções. Consulte [melhorias e automação](docs/FASE_5.md).

| Valor | Função |
|---:|---|
| 0 | Desativada para automação |
| 1 | Receber itens |
| 2 | Entregar produtos |
| 4 | Receber FE |
| 8 | Receber fluido |
| 16 | Entregar solução do misturador |
| 32 | Drenar entrada livre para manutenção |

## Alquimia experimental

As receitas são verticais. Use circuito, núcleo e estrutura básica, de cima para baixo. O purificador usa circuito básico e caldeirão, a câmara usa avançado e bloco de ametista e o altar usa elite e mesa de encantamentos. Clique com o botão direito segurando o lingote, depois o metal purificado e por fim o metal ativado. Cada etapa troca uma unidade. Consulte o catálogo com `/metal`.

Use `/relic` para consultar os três espaços. Com uma relíquia na mão principal, `/relic 1`, `/relic 2` ou `/relic 3` troca o equipamento. Com a mão vazia, o comando recupera a peça. Os espaços usam dados persistentes do jogador. As três peças permanecem equipadas na morte. Use `/arqueu` para consultar os custos e as recargas. Ouro, prata, ferro, estanho e mercúrio têm poderes na alpha.

Ferro, ouro e cobre usam a geração vanilla. Os outros nove metais aparecem em chunks novos do mundo principal. Use picareta de ferro ou superior. Funda o bruto ou use o refino industrial. Clique com a mão vazia nas estações para abrir o painel de fabricação. [Alturas e instruções](docs/FASE_12.md).

## Desenvolvimento

Consulte [Fundação](docs/FASE_1.md) para os testes isolados de inicialização. A versão do manifesto é preenchida por processResources a partir de build.gradle. Execute o projeto pelo Gradle para carregar os recursos processados.

Abra esta pasta no IntelliJ IDEA como projeto Gradle. Selecione JDK 17 para o projeto e a JVM do Gradle. O primeiro build precisa de internet. O wrapper fixa Gradle 8.8 com SHA-256 e o projeto usa ForgeGradle 6.0.54.

```powershell
.\gradlew.bat --version
.\gradlew.bat --no-daemon tasks --all
.\gradlew.bat --no-daemon clean build
.\gradlew.bat --no-daemon runGameTestServer
.\gradlew.bat --no-daemon runClient
.\gradlew.bat --no-daemon runServer
```

O JAR reobfuscado sai em `build/libs`. Use uma instância de desenvolvimento separada. O servidor comum requer a decisão do responsável sobre a EULA. O mod usa a [licença MIT](LICENSE). Consulte o [aceite da fase 0](docs/FASE_0.md).
