# Fase 2 • Triturador mecânico

## Regra e operação

Um bruto válido gera dois pós em 40 ticks com 20 FE por tick, total de 800 FE sem melhorias. Cada pó vanilla processado na fornalha rende um lingote. A alimentação de FE entra pela traseira. Um funil acima fornece o bruto e um funil abaixo recolhe o produto. O triturador não usa fluidos nem catalisador.

O painel oculta as posições reservadas ao quartzo e ao catalisador, mantendo os índices do inventário e dos pacotes. A linha de energia mostra o saldo e a capacidade. A indicação entre entrada e melhorias mostra a proporção base ou o volume do lote em andamento.

## Testes reproduzíveis

Execute `.\gradlew.bat --no-daemon clean build runGameTestServer` com Java 17. O conjunto CrusherChecks usa a estrutura vazia do Forge.

| Cenário | Condição de aceite |
|---|---|
| crusherHoppers | Dois funis vanilla em ticks do mundo. Um ferro bruto entra, o lingote é recusado e dois pós chegam ao funil de baixo. |
| crusherFurnaces | Ferro, cobre e ouro gastam 20 FE em cada um dos 40 ticks chamados pelo teste. Três fornalhas vanilla queimam carvão e fundem os seis pós em seis lingotes nos ticks do mundo. |
| crusherBlocked | Oito entradas indevidas são recusadas. Com apenas uma vaga o lote não começa. Se o espaço diminuir durante o trabalho, o lote concluído espera sem cobrar novamente. Após restaurar o NBT a saída ocupa duas pilhas. |
| crusherMenu | Um jogador simulado transfere cobre com NBT pelo painel. Com 399 FE a máquina pausa após 19 ticks e conserva 19 FE. A reserva impede a retirada. Após restaurar o NBT e adicionar 401 FE, o jogador recebe dois pós. |

O teste anterior crusher permanece na suíte. A restauração NBT exercita serialização em memória. A persistência em reinício completo e os testes em redes externas permanecem no roteiro. O teste de menu usa a lógica do servidor e não mede legibilidade em escalas diferentes.
