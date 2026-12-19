# 0.2.1-alpha • fase 12

Build limpo, 47 GameTests, 6.480 combinações, 18 grades, 106 itens, 26 blocos, 188 PNG e 207 chaves por idioma. O servidor encontrou os nove metais e as 18 variantes em 169 chunks novos. O cliente inicial excedeu o prazo ao abrir uma estação recém-colocada. Após transmitir o índice da etapa, os clientes com e sem Curios confirmaram as três fabricações de prata em sobrevivência e a relíquia no inventário. Reinício, descarregamento, recarga e os dois idiomas passaram. JEI registrou 12 receitas em cada nível de refino. Sem medição longa por não haver mudança no processamento por tick. [Detalhes](FASE_12.md).

# 0.2.0-alpha • fase 11

Build limpo em 50 s. Passaram 45 GameTests, 6.480 combinações, 18 grades, 79 itens, 48 modelos de forma, oito blocos, 161 PNG e 164 chaves por idioma. A bateria de servidor confirmou persistência e recarga. No primeiro cliente Curios foi necessário mapear os nomes internos do Minecraft em desenvolvimento. Após essa correção, o cliente integrado passou com e sem Curios. O ensaio inclui migração de ouro, morte, viagem ao Nether, reconexão, ativação por Z, abertura por R e pela aba, Shift e cliques com o cursor. A interface industrial foi testada em duas configurações de idioma e três escalas. Não houve teste com dois clientes remotos simultâneos. [Detalhes](FASE_11.md).

# 0.1.11-alpha • fase 10

Build limpo em 48 s e 43 GameTests aprovados. 6.480 combinações, 18 grades, 79 itens, oito blocos, 113 PNG e 127 chaves em cada idioma. Comprovados reinício do dedicado, descarregamento, recarga e 30 aberturas de painel em pt_br sem JEI e en_us com JEI. No cliente integrado, travessia, morte, dimensão, HUD e reconexão passaram. O jogador simulado do Forge ignora teletransporte. A falha inicial motivou a verificação de chegada antes da cobrança. As 21 janelas de desempenho foram repetidas. [Detalhes](FASE_10.md).

# 0.1.10-alpha • fase 9

40 GameTests. Build limpo, recarga, reinício, descarregamento e clientes pt_br e en_us aprovados. Corrigida a chamada de desconexão no auxiliar. LifeSmoke confirmou os três marcadores. 21 janelas concluídas. [Detalhes](FASE_9.md).

# 0.1.9-alpha • fase 8

39 GameTests e build limpo em 47 s. Reinício, descarregamento, recarga e clientes com e sem JEI repetidos. 120 campos conferidos. 21 janelas completas, com picos acima de 200 ms em produção. [Detalhes](FASE_8.md).

# 0.1.8-alpha • fase 7

Build limpo em 44 s, 33 GameTests, 6.480 combinações, 18 grades, 79 itens, oito blocos, 113 PNG e 126 chaves por idioma. Os primeiros três testes de recolocação apontaram para ar abaixo do alvo. Corrigido o contexto de colocação no teste. Reinício em outro processo, descarregamento e retomada confirmados. As 21 janelas passaram na verificação do CSV. Recarga no dedicado sem JEI e 15 painéis em cada execução pt_br sem JEI e en_us com JEI confirmados por marcadores. [Detalhes](FASE_7.md).

# 0.1.7-alpha • fase 6

Em 19/12/2026, o build limpo com GameTest terminou em 1 min 7 s. Passaram os 25 testes anteriores e três cenários de DataChecks. Foram conferidos os dois codecs em rede, rejeição de tempos inválidos, ambiguidade, prioridade, ausência de fundição válida, substituição administrativa, migração de lote antigo e mudança de receita durante a operação. Avisos de duplicidade e de fundição ausente foram provocados deliberadamente. Passaram 6.480 combinações, 18 grades e verificações de 79 modelos de item, oito blocos, 113 PNG e 126 chaves por idioma.

O servidor dedicado sem JEI confirmou a reconstrução do índice durante recarga real (AM_RELOAD_OK). A execução junto ao cliente pt_br sem JEI levou 2 min 59 s. O cliente en_us com JEI 15.20.0.106 terminou em 2 min 16 s e registrou três receitas em cada nível de refino e uma mistura. Os ensaios de desenvolvimento usaram cache local e espelho Maven verificado. O servidor e os dois clientes encerraram normalmente.

Foram revistas 30 capturas das cinco máquinas em 1440 × 1000 nas escalas 2, 3 e 4. O aviso de tutorial vanilla aparece sobre o canto da moldura na escala 4. As capturas mostram as máquinas paradas por redstone, não todos os estados possíveis. A validação do JEI cobre registro e inicialização, sem inspeção de cada página de receita. Perfis de terceiros não foram testados com os mods correspondentes. Persistem avisos de APIs depreciadas e autenticação do Realms sem impacto nos ensaios locais. Consulte [reprodução e limites](FASE_6.md).

SHA-256 do JAR

`f065f422fefd1b2461d8f801f6aa3a63a5d9415afc996397102edbe15039903e`

# 0.1.6-alpha • fase 5

Em 18/12/2026, clean build runGameTestServer concluiu em 1 min 10 s com 25 GameTests aprovados, incluindo [cinco novos cenários](FASE_5.md). Passaram 6.480 casos e 18 receitas. Conferidos 79 modelos de item, oito blocos, 113 PNG e 126 chaves por idioma. A execução com -PfoundationSmoke runServer runClient terminou em 1 min 28 s. AM_DEDICATED_READY, salvamento de todas as dimensões, AM_CLIENT_TITLE_OK e encerramento normal confirmados. Ambas usaram --offline --no-daemon e -x downloadAssets. Persistem avisos de depreciação e falha de autorização do Realms sem efeito no teste local. Validação de ações inválidas no manipulador de menu, sem tráfego de rede multiplayer. Dicas visuais ainda requerem revisão em jogo.

SHA-256 do JAR

`50fbea8aa4acbe3f06be506253b4af210957c05ebb4683ae484503fc8d58fbcf`

# 0.1.5-alpha • fase 4

Em 18/12/2026, clean build runGameTestServer terminou em 1 min 8 s. Passaram os 16 casos anteriores e os [quatro cenários de química](FASE_4.md), 6.480 combinações e 18 receitas. Conferidos 79 modelos de item, oito blocos, 113 PNG e 112 chaves por idioma. A execução com -PfoundationSmoke runServer runClient terminou em 1 min 31 s com AM_DEDICATED_READY, salvamento de todas as dimensões, AM_CLIENT_TITLE_OK e encerramento normal. Ambas usaram --offline --no-daemon e -x downloadAssets com cache local. Houve avisos de APIs depreciadas e falha de autenticação do Realms sem impacto local. Os painéis ainda requerem inspeção em jogo.

SHA-256 do JAR

`2f7d2bfa1576ec7e32a452022f9af3a88e16f7c777d460f111748fb0c6e47f89`

# 0.1.4-alpha • fase 3

Em 18/12/2026, clean build runGameTestServer terminou em 1 min 14 s. Passaram os 12 casos anteriores e os [quatro cenários de separação](FASE_3.md), 6.480 combinações e 18 receitas. Conferidos 79 modelos de item, oito blocos, 113 PNG e 109 chaves por idioma. A execução com -PfoundationSmoke runServer runClient levou 1 min 33 s. O servidor registrou AM_DEDICATED_READY e salvou todas as dimensões. O cliente registrou AM_CLIENT_TITLE_OK e encerrou normalmente. O aviso de autenticação do Realms não afetou o teste local. Ambas as execuções usaram --offline --no-daemon e -x downloadAssets com cache local. Persistem avisos de APIs depreciadas.

SHA-256 do JAR

`d4f968e325294858c6625232ea44f5389866afcec9c820f1118f807e6a3099c3`

# 0.1.3-alpha • fase 2

Em 18/12/2026, clean build runGameTestServer terminou em 1 min 11 s. Passaram 12 GameTests, incluindo [quatro novos cenários](FASE_2.md), 6.480 combinações e 18 receitas. Conferidos 79 modelos de item, oito blocos, 113 PNG e 108 chaves por idioma. Repetida a inicialização isolada da fase 1 em 1 min 29 s com AM_DEDICATED_READY, salvamento de todas as dimensões, AM_CLIENT_TITLE_OK e encerramento normal. As duas execuções usaram --offline --no-daemon e -x downloadAssets com cache local. O cliente de desenvolvimento registrou falha de autorização do Realms sem afetar o teste local. A aparência do painel dentro do mundo ainda requer revisão. Persistem avisos de APIs depreciadas.

SHA-256 do JAR

`1f96e74374f92632bd83685587c0702667a375f6581f7982d1afec30378cc13d`

# 0.1.2-alpha • fase 1

Em 18/12/2026, o build limpo com GameTest terminou em 1 min 50 s. Passaram oito GameTests, 6.480 combinações e 18 receitas industriais. verifyFoundation verificou 79 modelos de item, oito blocos com oito variantes cada, 113 PNG e 106 chaves por idioma. O teste foundation confirmou o catálogo, os vínculos dos blocos, fluido, balde, menu e serializer de evolução. Os [testes de inicialização](FASE_1.md) passaram em cliente e servidor dedicado de desenvolvimento. Permanecem três avisos de APIs depreciadas e o aviso de incompatibilidade futura com Gradle 9. As limitações das versões anteriores abaixo são históricas.

SHA-256 do JAR

`7b24884610e7f1e6e12d08d2eba0688b9f6513a409d5d1313a969e824173f26a`

# 0.1.1-alpha • fase 0

Em 18/12/2026, `gradlew.bat --offline --no-daemon clean build runGameTestServer -x downloadAssets` terminou com sucesso em 1 min 42 s. Foram executadas 17 tarefas. Passaram 6.480 casos, 18 receitas e sete GameTests, incluindo [os dois novos cenários](FASE_0.md). O servidor GameTest salvou e encerrou normalmente. Houve avisos de depreciação e de mudança de versão no mundo de testes da alpha. Cliente e servidor dedicado comum não foram executados nesta rodada.

SHA-256 do JAR 0.1.1-alpha

`dc33911dceff6cec687d13b201cb41cf919c9bd0225ca2263be444fd1e87b477`

# Validação da versão 0.1.0-alpha

Em 18/12/2026, Windows 11 x64, Temurin 17.0.21.1, Forge 47.4.28, ForgeGradle 6.0.54 e wrapper 8.8. O MDK foi conferido por SHA-1 e o JDK por SHA-256 conforme os distribuidores. O wrapper inclui o checksum da distribuição.

## Resultados reproduzíveis

- `gradlew.bat --no-daemon clean build runGameTestServer -x downloadAssets` concluiu em 65 segundos com os recursos já preparados. A primeira preparação do Forge falhou ao reutilizar serviços encerrados do Gradle. Use processos isolados conforme o README. Uma cópia limpa também compilou e executou a suíte inicial com três cenários antes da ampliação para cinco.
- `verifyBalance` executou 6.480 combinações. O teste compara o teto racional com BigDecimal, acumula cada débito e verifica o pico por máquina. Entram cinco máquinas, nove velocidades, nove eficiências e 16 lotes. Lotes parciais e capacidades têm verificações adicionais.
- Os cinco GameTests passaram no servidor de desenvolvimento do Forge. Cada um coloca um bloco e chama a lógica de tick diretamente. Verificam estados de jogo, sem medir a vazão em tempo real.
- Foram lidos 180 JSON e verificados 113 PNG de 16 × 16. Há 106 chaves correspondentes por idioma, 33 receitas, oito variantes de estado por bloco e doze registros de metais. As 18 grades industriais foram comparadas também sob espelhamento. O custo expandido do extrator inclui 17 ferros, 32 cobres, dez ouros, uma netherita, 15 diamantes, 17 redstones, dez quartzos, quatro vidros e dois pistões.

| GameTest | Evidência |
|---|---|
| crusher | FE simulada e real, cota agregada, pausa no tick 20, NBT em memória, retomada, dois pós e rejeição de pó na entrada |
| separator | Água simulada e real, redstone, três pós de cobre, bloqueio da porta após desativação |
| refiner | Cancelamento sem estorno, troca de velocidade, saída cheia até liberar espaço, quatro pós sem cobrança adicional |
| extractor | Lote de 16 em dois ticks, 64 + 16 pós, saldo de FE, lote parcial de três e desgaste final |
| mixer | Redstone, quartzo e 1.000 mB de água para 1.000 mB de solução com 1.000 FE |

## Projeções da linha 5× com oito melhorias de cada tipo e paralelo IV

| Brutos | Pós | Solução em mB | FE com mistura |
|---:|---:|---:|---:|
| 64 | 320 | 16.000 | 67.168 |
| 4.096 | 20.480 | 1.024.000 | 4.298.752 |
| 8.192 | 40.960 | 2.048.000 | 8.597.504 |

Excluem fundição, fabricação e transporte. A linha teórica exige 2.000 mB/t de solução. Um catalisador dura 1,6 segundo na vazão máxima. O consumo de diamantes exige revisão de balanceamento.

## Limites conhecidos

- O cálculo usa os valores fixos do PDF. O refino consulta tags e escolhe o pó do próprio mod. Ainda faltam os dois tipos customizados de receita industrial, perfis externos priorizados, cache de resolução no reload e substituições administrativas. O catálogo da planilha documenta as propriedades sem aplicar efeitos.
- O bloqueio é conservador e prende o espaço de entrada inteiro durante o lote. O plano salva tamanho, resultado, melhorias e progresso, recalculando o custo pelos padrões compilados. Não altere a versão durante um lote. Falta validar mudanças de tags e recuperação de dados inconsistentes entre versões.
- As faces oferecem combinações predefinidas. O painel usa pares de 16 bits para valores grandes. Faltam ajustes de acessibilidade, indicadores de custo e revisão em várias escalas. Não houve ensaio com JEI, Jade, Curios ou redes externas.
- Faltam validação de quebra e recolocação no mundo, explosões, migração de tier, persistência de relíquias após morte, servidor dedicado comum com EULA aceita pelo operador e medição de TPS e MSPT. O JAR foi reobfuscado pelo ForgeGradle. Os GameTests usam as classes de desenvolvimento.
- APIs antigas do Forge 47.x geraram avisos de depreciação. Não atualizar o Gradle para 9 sem testar. O trabalho se destina a um mundo descartável até a conclusão das verificações.

## Cliente e distribuição

O cliente de desenvolvimento em cópia isolada alcançou a tela de título após carregar os recursos e encerrou normalmente em 59 s de tarefa Gradle. Uma classe temporária observou a tela após a remoção da sobreposição de carregamento e chamou o encerramento normal. Essa classe não integra a distribuição. Não houve erros de recursos do namespace arcanemetallurgy no log. Houve aviso de shader do Minecraft. Nenhum mundo foi aberto nessa verificação.

SHA-256 do JAR da alpha

`4b2547a5f685e7237f3f4c1948708983844ac270828598527af4d12af5fdfdb6`
