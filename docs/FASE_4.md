# Fase 4 • Química

## Instalação

Com as faces padrão, forneça FE pela traseira, insumos sólidos pelo topo e fluidos pela esquerda, olhando de frente para cada máquina. A direita do misturador entrega solução por tubo ou balde vazio. Conecte essa saída à esquerda do refinador ou do extrator. A base dessas duas máquinas fornece pó. Não encadeie o pó de uma na entrada da outra. Cada máquina recebe o minério bruto diretamente.

| Máquina | Insumos por operação | Saída | Ticks | FE/t | FE |
|---|---|---|---:|---:|---:|
| Misturador | 1 redstone, 1 quartzo do Nether, 1.000 mB de água | 1.000 mB de solução | 40 | 25 | 1.000 |
| Refinador | 1 bruto e 100 mB de solução | 4 pós | 20 | 100 | 2.000 |
| Extrator | 1 bruto, 250 mB de solução e 1 uso de catalisador | 5 pós | 10 | 250 | 2.500 |

Os custos da tabela são individuais e sem melhorias. Com um balde de solução, dez brutos no refinador rendem 40 pós por 21.000 FE incluindo a mistura. No extrator, quatro brutos rendem 20 pós por 11.000 FE incluindo a mistura. Não entram transporte nem fundição.

O misturador tem dois tanques independentes de 64.000 mB. O refinador armazena 32.000 mB e o extrator 64.000 mB. A face de manutenção (32) permite recuperar fluido de entrada sem lote em andamento. A função 16 é exclusiva da saída do misturador. No refinador e extrator, máscaras antigas perdem apenas esse bit. Uma face que tinha somente 16 passa a ficar desativada.

## Testes reproduzíveis

Com JDK 17 execute `.\gradlew.bat --no-daemon clean build runGameTestServer`. ChemistryChecks usa blocos do servidor Forge e chama os ticks de processamento diretamente. As medições verificam o custo por tick lógico e não representam um benchmark.

| Cenário | Critério |
|---|---|
| chemicalPipeline | Misturar, simular e transferir 1.000 mB via FluidUtil, recusar água no refinador e produzir 40 pós de cobre. |
| chemicalBuckets | Recusar mistura sem redstone ou quartzo, trocar baldes com jogador simulado e extrair 20 pós de ferro com quatro usos. |
| chemicalCapacity | Recusar fluido incompatível, tanque cheio e apenas 999 mB livres. Restaurar NBT no meio da operação e preencher exatamente o tanque. |
| chemicalCatalyst | Rejeitar indestrutibilidade e processar 253 brutos individualmente. Oferecer 16 brutos com líquido suficiente, restaurar o lote parcial em memória e consumir os três usos finais. Confirmar 1.280 pós, 640.000 FE de extração e 13 brutos restantes. |

O teste de transferência usa a API do Forge sem instalar um mod externo. A persistência por reinício integral, a integração com redes específicas e a revisão visual em várias escalas continuam pendentes.
