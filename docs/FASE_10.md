# Fase 10 • Arqueu

## Uso no jogo

A reserva azul no canto superior esquerdo indica Arqueu atual e máximo. F1, tela de depuração, menus e modo espectador ocultam o indicador. Consulte `/arqueu` para ver o custo, os segundos restantes de recarga e o número de doses. Equipe uma relíquia com `/relic 1`, `/relic 2` ou `/relic 3`. Use os comandos abaixo com os menus fechados. As regras de custo estão na [tabela da fase 9](FASE_9.md).

- `/arqueu gold` consome um ouro ativado da mão principal. Com dez doses, a capacidade sobe de 100 para 150 e a diferença enche por regeneração. Só vale sem a marca das trevas.
- `/arqueu silver` consome uma prata ativada da mão principal. Com dez doses, concede Força I enquanto o jogador tiver a marca das trevas. Operadores podem usar `/tag Nome add am_dark` ou `/tag Nome remove am_dark`. A adaptação dos dois metais permanece após retirar a relíquia. O requisito de equipar vale para a dose.
- `/arqueu iron` acelera uma vez a flecha própria visível em voo mais próxima em uma área de até 32 blocos por eixo. Para facilitar, deixe o comando no histórico antes de atirar. A mudança de velocidade também afeta o dano calculado pelo jogo.
- `/arqueu tin` estabiliza uma fonte de água exposta a até seis blocos como gelo fosco. Exige permissão de construção e espaço livre. O derretimento segue as regras do Minecraft, inclusive iluminação e gelo vizinho.
- `/arqueu mercury` usa um mercúrio ativado na mão sobre bloco de ferro. A preparação da superfície e a passagem ocorrem no mesmo uso. Olhe para o topo de outro piso sólido a até 24 blocos com dois blocos de ar acima. O servidor confere a posição de chegada antes da cobrança. A travessia é instantânea na mesma dimensão, com um segundo de Resistência V na chegada. O custo é individual. Não há transporte coletivo.

## Arquitetura e limites

O servidor mantém pontos, doses e prazos absolutos em ticks de jogo no composto Arqueu do jogador. A reserva começa em 100 e regenera um ponto a cada 20 ticks de jogador vivo. A recarga acompanha o relógio do mundo mesmo com o jogador desconectado. A regeneração exige presença. Não existe leitura nem conversão de FE. A única mensagem de rede do canal arcanemetallurgy:arqueu é enviada pelo servidor ao dono da reserva com UUID, saldo e máximo. O cliente descarta outro UUID, limpa a barra na saída e não altera o saldo. Instale a mesma versão no servidor e nos clientes.

Os valores são escolhas de balanceamento delegadas para a alpha. Não há habilidades novas para os sete campos sem definição. As integrações de terceiros continuam sujeitas aos contratos do roteiro. Proteção territorial de outros mods e latência externa exigem testes específicos.

## Verificações de aceite

Execute o build limpo e runGameTestServer, os ensaios de [entrega](FASE_7.md) e [ciclo de vida](FASE_9.md). ArqueuChecks simula jogadores distintos e confere regeneração, limite das doses, restrição de natureza, recargas, reserva extra, Força, impulso único, rejeição por saldo insuficiente, gelo e preservação do custo quando o teletransporte falha. O ensaio de cliente exige AM_TRAVEL_OK e AM_HUD_OK além dos marcadores de ciclo de vida. O servidor integrado confirmou 70 pontos após viajar e 24/150 após reconectar com um saldo de teste de 23 e dez doses de ouro. A barra rejeitou o UUID de outro jogador. Não houve dois clientes remotos simultâneos.

![HUD do Arqueu após a reconexão](arqueu.png)

[Resumo das 21 janelas](bench10/summary.csv) e [50.413 amostras](bench10/am-samples.csv). O servidor manteve média de 20,00 TPS nos sete cenários. Com 1.000 trituradores ativos, a mediana foi de 1,84 ms, o p95 de 2,77 ms e o máximo de 22,58 ms. O controle teve mediana de 1,20 ms e p95 de 1,48 ms. O protocolo da fase 7 usa um mundo local sem jogadores e não mede renderização nem o custo de muitos usuários lançando poderes.
