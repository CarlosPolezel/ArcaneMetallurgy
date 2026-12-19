# Fase 3 • Separador centrífugo

## Operação

Sem melhorias, cada minério bruto rende três pós. São 30 ticks de processamento a 40 FE/t, total de 1.200 FE. Cada operação consome 250 mB de água na conclusão. O tanque de 16.000 mB atende 64 operações. A reserva de 120.000 FE recebe até 16.000 FE por tick somando todas as entradas reais. Consultas de simulação não consomem a cota.

Olhando para a frente da máquina, coloque o funil de entrada em cima, retire o pó pela base, conecte energia atrás e água à esquerda. Um balde de água fornece 1.000 mB se couber inteiro. A face de manutenção (32) permite recuperar água com balde vazio ou drenar resíduos por tubo. O tanque de entrada permanece bloqueado para retirada durante o lote. Para esvaziar a máquina antes da evolução, pause por redstone, termine ou cancele o lote e use a manutenção.

O painel mostra saldo de FE, nível de água e relação entre entrada e saída. As posições internas de quartzo e catalisador ficam ocultas. A máscara 16 representa saída de solução exclusiva do misturador. Ao carregar um separador antigo, o código remove apenas esse bit das máscaras válidas. Assim, 16 vira 0, 31 vira 15 e 63 vira 47. A face direita padrão fica desativada até receber uma função.

## Evidência de aceite

Execute `.\gradlew.bat --no-daemon clean build runGameTestServer` com Java 17. O cenário separator anterior continua cobrindo cobre, redstone e desativação de entrada. SeparatorChecks acrescenta os seguintes testes.

| Teste | Verificação |
|---|---|
| separatorBuckets | Jogador simulado, recusa pela face errada, abastecimento, recuperação por manutenção e recusa sem perda quando só cabem 999 mB. |
| separatorPipe | FluidUtil do Forge entre um tanque externo e o separador. Rejeita lava, simula sem alterar, aceita 16.000 de 17.000 mB, invalida a porta e carrega a configuração antiga. |
| separatorPower | Simulações, entradas reais de 7.500, 6.000 e 2.500 FE por duas faces e acesso sem lado. Recusa excedente e extração, respeita porta desligada e renova a cota em outro tick do mundo. |
| separatorResume | Com 249 mB não há cobrança. Após abastecimento, pausa na metade do lote, salva e restaura o NBT, bloqueia drenagem e termina com três pós de ouro e 1.000 mB livres dos 1.250 iniciais. |

A transferência exercita a API padronizada do Forge. A validação de tubos de mods específicos, a persistência em reinício integral e a revisão visual em diferentes escalas permanecem no roteiro.
