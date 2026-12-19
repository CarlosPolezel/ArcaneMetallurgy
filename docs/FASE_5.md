# Fase 5 • Melhorias e automação

## Uso

Instale até oito melhorias de velocidade, oito de eficiência e uma de paralelo. Sem paralelo, o lote máximo é um. Os níveis I a IV permitem 2, 4, 8 ou 16 entradas, limitadas pelo estoque, fluido, catalisador e espaço de saída. O misturador multiplica a receita inteira. A troca das melhorias durante o processamento afeta o próximo lote. As entradas comprometidas ficam nos espaços originais. O bloqueio de retirada é conservador e inclui a pilha de entrada inteira.

O botão RS alterna entre ignorar, exigir sinal e exigir ausência de sinal. A pausa mantém o lote e interrompe a cobrança. Cancelar libera os insumos e descarta a energia já gasta. Auto começa desligado. Quando ligado, a máquina tenta entregar até uma pilha por espaço de produto a cada quatro ticks do mundo. Apenas a quantidade aceita sai da máquina. O próximo envio começa depois da última face que recebeu itens. A rotação reinicia ao recarregar a entidade.

## Configuração das faces

As seis posições representam base, topo, frente, traseira, esquerda e direita. Passe o cursor para ler as funções. Clique com o botão esquerdo para avançar e com o direito para voltar. O valor zero desativa a face para automação. Some 1 para entrada de itens, 2 para saída de itens, 4 para FE, 8 para entrada de fluido, 16 para saída de solução e 32 para drenagem de manutenção. Por exemplo, 5 recebe itens e FE.

| Máquina | Bits disponíveis | Combinações com a desativada |
|---|---|---:|
| Triturador | 1, 2, 4 | 8 |
| Separador, refinador e extrator | 1, 2, 4, 8, 32 | 32 |
| Misturador | 1, 4, 8, 16, 32 | 32 |

O carregamento conserva os bits compatíveis das configurações antigas. O misturador oferece fluido como produto, por isso uma máscara antiga de saída de itens perde o bit 2. Mudanças de face invalidam as referências de automação.

## Verificação

Execute `.\gradlew.bat --no-daemon clean build runGameTestServer` com JDK 17. A matriz BalanceTest cobre cinco máquinas, nove velocidades, nove eficiências e dezesseis tamanhos reais de lote. AutomationChecks complementa os testes existentes.

- upgradesAndReservation transfere melhorias e catalisador pelo menu, verifica sobras e impede retirada das reservas. O extrator 8/8/IV processa 16 brutos em dois ticks de 7.632 FE cada. Mesmo após retirar as melhorias e restaurar o NBT, entrega 64 + 16 pós. A unidade seguinte volta a custar 2.500 FE em dez ticks.
- signalPause alterna um bloco de redstone real e verifica o saldo e o progresso nos três modos.
- exportRemainder usa dois barris. O primeiro aceita três de dez pós. O segundo recebe os sete restantes quando a face é habilitada. Uma entrega posterior ocorre pelo tick automático.
- menuActions chama o manipulador de botões do servidor. Verifica ações inválidas, menu fechado, outro jogador, distância excessiva, bloco removido, ciclo de máscaras e invalidação de porta. O protocolo vanilla encaminha o botão ao menu ativo pelo identificador do contêiner. O teste não injeta pacotes pela rede.
- invalidUpgrade injeta nove melhorias de velocidade e verifica que a máquina aguarda sem cobrar FE e retoma após correção.

As verificações de menu são feitas no servidor. A legibilidade visual de tooltips, as redes externas, o multiplayer real e os ensaios de carga continuam no roteiro.
