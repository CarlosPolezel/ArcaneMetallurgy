# Fase 7 • Entrega industrial

## Como reproduzir

Desde 19/12/2026, execute o comando de bench e a análise das 21 janelas apenas para alterações que possam afetar o desempenho das máquinas. A regra de execução condicional prevalece sobre as referências a este protocolo nas fases anteriores. Os ensaios de persistência save e restore continuam independentes.

Use o wrapper com JDK 17, Minecraft 1.20.1 e Forge 47.4.28. Execute na raiz do projeto. Siga [a preparação do servidor isolado](FASE_1.md), incluindo a decisão sobre a EULA e o endereço local. Reserve os mundos de teste am-lab-load e am-lab-restart para estes comandos. Eles modificam blocos e tickets de chunks e substituem o CSV local. Não reutilize um mapa de jogo.

```powershell
.\gradlew.bat --no-daemon clean build runGameTestServer
.\gradlew.bat --no-daemon -PfoundationSmoke "-PlabMode=save" runServer
.\gradlew.bat --no-daemon -PfoundationSmoke "-PlabMode=restore" runServer
# Somente quando a alteração puder afetar o desempenho das máquinas
.\gradlew.bat --no-daemon -PfoundationSmoke "-PlabMode=bench" runServer
```

Exija os marcadores AM_SAVE_ACTIVE, AM_RESTART_OK, AM_UNLOADED, AM_RESUME_OK e AM_BENCH_OK, sem AM_LAB_FAILED. O encerramento ordenado do servidor por si só não valida as asserções. Para analisar outra execução, copie analyze.py e o novo run-smoke/server/am-samples.csv para uma pasta separada e execute o script com Python 3.10 ou posterior. Ele grava summary.csv na mesma pasta.

## Protocolo de desempenho

Servidor dedicado local sem jogadores e sem JEI, Core i5-10400F, 12 processadores lógicos, Java 17.0.21.1, heap máximo de 4.261.412.864 bytes. Mesmo mundo e quatro chunks forçados junto ao spawn, em uma área de 32 × 32 a Y 290. Os cenários seguem a ordem da tabela. Antes de cada um, o servidor remove as máquinas anteriores. O controle usa a mesma instrumentação sem máquinas. Cada cenário aquece por pelo menos 60 s e mede três janelas consecutivas de pelo menos 120 s. O último tick pode ultrapassar o limite.

Os trituradores ociosos ficam vazios. Os ativos processam ferro bruto sincronizados, sem melhorias. A cada 40 ticks o ensaio confere saldo de FE, entrada e produto de cada bloco, repõe 800 FE e uma entrada e retira dois pós. As verificações e a reposição entram no custo observado. A carga não inclui redes externas de transporte, clientes ou renderização.

O [CSV bruto](bench7/am-samples.csv) registra o intervalo entre eventos de fim de tick pelo relógio monotônico e o trabalho do último tick completo em MinecraftServer.tickTimes, em nanossegundos. O [analisador](bench7/analyze.py) verifica duração e continuidade. O [resumo](bench7/summary.csv) inclui janelas individuais e agregados. TPS médio usa todos os ticks divididos pela duração. Para mediana e p95 de TPS usamos grupos consecutivos de 20 intervalos completos em cada janela, descartando sobras só desses percentis. O agendamento pode produzir valores momentâneos acima de 20. MSPT usa o tempo de trabalho de cada tick, sem a espera do limitador. O p95 é o valor no posto superior de 95% da série ordenada. O agregado reúne as amostras das três janelas.

| Cenário | Ticks medidos | TPS mediano | TPS p95 | MSPT mediano | MSPT p95 |
|---|---:|---:|---:|---:|---:|
| Mundo-base | 7.201 | 20,0006 | 20,0165 | 1,4059 | 2,0059 |
| 100 ociosos | 7.202 | 19,9992 | 20,0274 | 1,5029 | 3,3727 |
| 500 ociosos | 7.202 | 19,9970 | 20,2348 | 1,4505 | 2,1740 |
| 1.000 ociosos | 7.200 | 19,9997 | 20,0147 | 1,4875 | 2,0243 |
| 100 ativos | 7.202 | 19,9999 | 20,0235 | 1,3434 | 1,8508 |
| 500 ativos | 7.202 | 19,9998 | 20,0236 | 1,6025 | 2,0087 |
| 1.000 ativos | 7.201 | 19,9981 | 20,0301 | 1,9647 | 2,6808 |

Foram 50.410 ticks medidos com 2.209 chunks carregados. A média de cada cenário ficou em 20,00 TPS. Com 1.000 ativos houve 420.000 pós incluindo aquecimento. A diferença de medianas frente ao controle foi de 0,559 ms. Houve um pico de 63,84 ms com 100 ociosos. A variação entre cenários não permite inferir uma curva linear ou garantir o mesmo desempenho em modpacks. A correção de leitura de inventário esparso foi compilada após a medição e não participa do ciclo de produção dos trituradores novos.

## Integridade e volume

IntegrityChecks usa um jogador Forge em sobrevivência no mundo GameTest. A mineração do extrator no quarto tick preserva o lote no único item, que é recolocado e termina uma vez. Uma explosão de TNT com força 4 sob as regras padrão destrói o triturador. O teste exige um item, nenhum recurso avulso e dois pós após a retomada. Outras explosões podem perder o item pela regra vanilla de sobrevivência. A evolução usa blocos minerados, a grade de fabricação e o consumo pelo ResultSlot nas três transições, com 37.500 FE. Uma leitura parcial de NBT agora limpa o inventário anterior.

No dedicado, um extrator pausado no quarto tick com 1.500 FE, um ouro bruto e 500 mB voltou em outro processo. O servidor liberou o chunk (256, 256), confirmou sua ausência e esperou 40 ticks antes de recarregar. O lote terminou com cinco pós, zero FE, 250 mB e um uso de catalisador.

| Ouro bruto | Pós | Solução consumida (mB) | FE das duas máquinas | Ticks por máquina |
|---:|---:|---:|---:|---:|
| 64 | 320 | 16.000 | 67.168 | 8 |
| 4.096 | 20.480 | 1.024.000 | 4.298.752 | 512 |
| 8.192 | 40.960 | 2.048.000 | 8.597.504 | 1.024 |

O teste chama ticks lógicos em sequência, primeiro misturando e depois extraindo em grupos de 64 brutos, com oito melhorias de cada tipo e paralelo IV. A cada grupo são 16 redstones, 16 quartzos, 16.000 mB de água e 64 usos de catalisador. A reposição é direta. O tempo informado é o trabalho de cada máquina separadamente, sem transporte nem espera de servidor.
