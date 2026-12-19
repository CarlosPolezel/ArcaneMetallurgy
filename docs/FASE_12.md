# Fase 12 • Mineração e fabricação de relíquias

## Comece em sobrevivência

Os nove metais adicionais aparecem em regiões novas do mundo principal. Ferro, ouro e cobre continuam com a distribuição do Minecraft. Em um mapa existente, explore chunks ainda não gerados. Não é preciso apagar nem recriar o mundo. Não há substituição retroativa de blocos em áreas já exploradas.

Leve picareta de ferro ou superior. O minério de pedra e o de ardósia profunda soltam uma unidade bruta, com bônus de Fortuna. Toque Suave conserva o bloco. Cada bruto ou bloco dos novos metais produz um lingote na fornalha em 200 ticks ou no alto-forno em 100 ticks. Assim é possível chegar ao altar sem mod gerador de energia. Para multiplicar o rendimento, processe o bruto pela [linha industrial](../README.md) antes de fundir. As máquinas continuam exigindo FE e os reagentes de cada nível.

## Onde procurar

| Metal | Altura Y | Tentativas por chunk | Tamanho configurado do veio |
|---|---:|---:|---:|
| Estanho | −32 a 80 | 7 | 8 |
| Alumínio | −16 a 112 | 8 | 8 |
| Chumbo | −56 a 48 | 6 | 7 |
| Prata | −52 a 36 | 5 | 6 |
| Bismuto | −48 a 32 | 4 | 6 |
| Mercúrio | −60 a 8 | 4 | 5 |
| Titânio | −60 a 16 | 4 | 5 |
| Tungstênio | −60 a 8 | 3 | 5 |
| Platina | −60 a 0 | 3 | 4 |

As alturas indicam a faixa uniforme de origem. Um veio pode ultrapassar a faixa em alguns blocos. O algoritmo vanilla procura rochas substituíveis e não garante um número fixo de blocos por região. Os valores são decisões de balanceamento da alpha. Estanho e alumínio são acessíveis perto da superfície. Platina e tungstênio incentivam a exploração profunda. O balanceamento não altera a ordem de pureza da planilha. Pacotes com outros geradores podem ter oferta maior. Para desabilitar só esta geração, substitua o recurso data/arcanemetallurgy/forge/biome_modifier/overworld_ores.json por um modificador Forge do tipo `forge:none` em um datapack de maior prioridade antes de gerar terreno.

## Como usar os painéis

1. Clique com a mão principal vazia na estação. Deixe a outra mão livre para evitar o uso rápido de um insumo válido. O atalho anterior com o material na mão continua disponível.
2. Coloque o lingote no purificador. Shift + clique também transfere o insumo. Confira a prévia e clique em **Fabricar**. O resultado fica em **Saída**.
3. Transfira o metal purificado à câmara de ativação e repita o processo.
4. Insira o metal ativado no altar sem material extra e fabrique a relíquia. Para mudar a forma ou subir a qualidade, coloque a relíquia em **Base** e o material da [fase 11](FASE_11.md) em **Extra**. Clique em **Reforjar**.
5. Recolha a peça e pressione R para equipar. O painel devolve os itens ao fechar. Se o inventário estiver cheio, o jogo pode deixá-los no chão.

A prévia é ilustrativa e não pode ser retirada. Cada clique válido consome uma unidade de cada ingrediente necessário. A fabricação no painel usa os próprios ingredientes mesmo no criativo. O atalho direto mantém o comportamento prévio do criativo. A sessão é individual. Os materiais não ficam armazenados no bloco.

![Purificação](fase12/purifier.png)

![Ativação](fase12/activation.png)

![Altar](fase12/altar.png)

## Reprodução e limites

Use o wrapper com Java 17 e execute `clean build runGameTestServer`. Para o teste de terreno, prepare o dedicado isolado da fase 1 e execute `-PfoundationSmoke -PcheckOres runServer`. O comando cria um mundo novo com nome exclusivo, examina 169 chunks próximos ao spawn e exige ao menos uma ocorrência de cada metal em AM_ORES_OK. A primeira amostra encontrou as 18 variantes. Não se trata de uma garantia para toda semente. O script `node docs/ores.cjs` permite regenerar os recursos já incluídos no pacote.

O teste SurvivalChecks verifica minério, bruto, picareta, encantamentos, fornalha, alto-forno e os quatro níveis de refino. Também monta as doze cadeias de fabricação, verifica a prévia, bloqueia saída cheia e testa devolução de itens. O cliente de sobrevivência da fase 9 usa prata, clica no botão das três telas e espera AM_STATIONS_OK. Não foi realizada uma partida completa desde a coleta manual de recursos até a construção das estações.
