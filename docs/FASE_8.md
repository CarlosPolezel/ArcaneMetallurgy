# Fase 8 • Metais e estações

Use `/metal` para listar os identificadores e `/metal gold` para consultar o ouro. O comando lê o recurso atual do servidor, inclusive após recarga do datapack. A descrição preserva o idioma da fonte. Valores nulos ou em branco não aparecem. Os nomes de campo do arquivo identificam as propriedades.

A conferência de Página3, A2:J13, comparou cada célula com o respectivo valor JSON, inclusive espaços, quebras de linha e nulos. Os 120 valores coincidiram. As colunas A a J correspondem a metal, astro, divindade, quimica, simbolismo, nachtritter, sustentacao, cor, pureza e elemento. A ordem de pureza da fonte é ouro, platina, prata, cobre, estanho, tungstênio, bismuto, alumínio, titânio, ferro, mercúrio e chumbo. Pureza não altera o rendimento industrial.

## Como fabricar uma relíquia

Funda o pó em uma fornalha. Use o lingote no purificador, o purificado na câmara e o ativado no altar. Clique com o botão direito segurando o insumo. Cada uso em sobrevivência consome um item e devolve um produto. O lingote deve pertencer a uma única tag forge:ingots do catálogo. Itens com duas associações são recusados para impedir conversão acidental entre metais. As estações não processam itens de espectadores.

| Estação | Topo | Centro | Base |
|---|---|---|---|
| Purificador | basic | Caldeirão | frame |
| Câmara | advanced | Bloco de ametista | frame |
| Altar | elite | Mesa de encantamentos | frame |

Use uma coluna da bancada por estação. Mantive o custo da alpha. A progressão dos circuitos e dos blocos centrais já exige investimento crescente, e o rendimento 1:1 preserva o custo do metal. Não acrescentei gasto de FE, tempo ou reagente sem previsão na fonte. O teste começa com pós disponíveis e não comprova geração natural dos minérios adicionais.

## Verificações

MetalChecks lê os doze recursos e verifica nomes e purezas distintos, receitas presentes, rejeição de entradas incorretas e transformações. Quatro grupos de três fornalhas processam os doze pós. Um jogador simulado do Forge em sobrevivência usa cada estação no mundo de teste. O teste exige uma só saída e o consumo da entrada. Execute clean build runGameTestServer e repita o [protocolo de entrega](FASE_7.md).

[Resultados das 21 janelas](bench8/summary.csv) e [dados por tick](bench8/am-samples.csv). Os cenários ficaram em 20,00 TPS médios. Com 1.000 ativos a mediana foi de 1,74 ms e o p95 de 2,61 ms. Houve picos de 385,79 ms com 500 ativos e 218,16 ms com 1.000. A causa não foi isolada. Os percentis não excluem travamentos pontuais.
