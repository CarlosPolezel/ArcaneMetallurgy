# Fase 9 • Relíquias

Use `/relic` para ver os três espaços. Com uma relíquia na mão principal, use `/relic 1`, `/relic 2` ou `/relic 3` para equipar ou trocar. Com a mão vazia o item volta para ela. Feche outros menus e solte o item do cursor antes de trocar. Cada espaço contém uma relíquia. Duas cópias não multiplicam um poder. A troca recusa índice inválido, pilha adulterada, conteúdo ilegível, espectador e personagem morto.

O servidor persiste os itens no composto Forge PlayerPersisted, dentro de arcanemetallurgy. Não há migração para Curios. A relíquia é conservada na morte mesmo sem keepInventory. A morte não cria um segundo item no inventário.

## Parâmetros escolhidos por delegação em 19/12/2026

A ativação depende do sistema independente da fase 10. Para manter o custo mensurável sem interferir na indústria, a proposta usa 100 pontos de Arqueu por jogador, recuperação de um ponto por segundo e recargas em ticks de servidor. O jogador pode ser marcado como criatura das trevas com a tag de entidade am_dark. O padrão é sem essa marca. A identificação é administrativa porque o projeto ainda não tem raças.

| Relíquia | Condição e efeito | Custo | Recarga |
|---|---|---|---|
| Ouro | Fora das trevas, completar dez doses de ouro ativado concede reserva espiritual adicional de 50 pontos | 1 metal por dose | 60 s por dose |
| Prata | Nas trevas, completar dez doses de prata ativada sustenta Força I | 1 metal por dose | 60 s por dose |
| Ferro | Intensifica a velocidade de uma flecha própria em voo em 50%, uma vez por flecha | 15 | 5 s |
| Estanho | Estabiliza água exposta como gelo temporário em superfície autorizada | 20 | 8 s |
| Mercúrio | Um viajante por uso, a partir de superfície preparada com metal ativado, até piso visível e livre na mesma dimensão, com proteção breve | 30 e 1 metal por viajante | 15 s |

As dez doses espaçadas representam exposição continuada sem benefício imediato. A reserva de ouro e a adaptação de prata são passivas após o tratamento, condicionadas à natureza do personagem. O custo dos demais poderes permite três a seis usos com a reserva inicial. O limite de uma pessoa por travessia mantém o gasto proporcional e não transporta terceiros sem consentimento. A planilha permanece intacta. Cobre, titânio, chumbo, alumínio, bismuto, platina e tungstênio continuam como equipamentos sem poder definido.

## Reprodução

Execute `./gradlew --no-daemon -PfoundationSmoke -PcheckLife runClient`. No Windows use gradlew.bat. O ensaio cria um mundo de sobrevivência em run-smoke/life, equipa ouro, prata e ferro com nomes próprios e confere os três itens após morte e renascimento, ida ao Nether e retorno, desconexão e reabertura no servidor integrado. Os marcadores são AM_DEATH_OK, AM_DIMENSION_OK e AM_RECONNECT_OK. Não cobre conexões remotas com autenticação externa.

[Resumo de desempenho](bench9/summary.csv) e [amostras](bench9/am-samples.csv). Com 1.000 ativos, média de 20,00 TPS, mediana de 1,85 ms e p95 de 2,60 ms.
