# Fases e critérios de aceite

Cada fase deve repetir os testes funcionais anteriores. Desde 19/12/2026, repita a medição longa de TPS e MSPT somente quando houver alterações com possível impacto no desempenho das máquinas, como processamento por tick, automação, sincronização recorrente das máquinas ou consulta de receitas. As referências são as páginas indicadas do planejamento industrial e os registros A2 a J13 da aba Página3. O pedido fixa o namespace arcanemetallurgy. As propostas abaixo continuam sujeitas a revisão.

| Fase | Objetivo e requisitos | Implementação e evidência necessária para fechar |
|---|---|---|
| 0 ✅ | Progressão e custos, p. 1–2 | [Concluída](docs/FASE_0.md). MIT, conservação de estado e transferência de FE aprovadas. 18 grades verificadas. |
| 1 ✅ | Fundação, p. 8 | [Concluída](docs/FASE_1.md). Build limpo, registros, recursos, cliente e servidor dedicado verificados. |
| 2 ✅ | Triturador, p. 1, 4 e 6 | [Concluída](docs/FASE_2.md). Pausa, NBT, painel no servidor, fornalhas, saída cheia, funis e rejeição de entradas conferidos. |
| 3 ✅ | Separação, p. 3 e 5 | [Concluída](docs/FASE_3.md). Baldes, API Forge, 250 mB, 1.200 FE, 3 pós, NBT, simulações, cota e portas conferidos. |
| 4 ✅ | Química, p. 1 e 6 | [Concluída](docs/FASE_4.md). Mistura 1:1, refino 4×, extração 5×, tanque cheio e três usos finais verificados. |
| 5 ✅ | Melhorias e faces, p. 3–6 e 9 | [Concluída](docs/FASE_5.md). 6.480 casos, 80 pós, redstone, Shift, reservas, exportação e rejeição de ações inválidas no manipulador do servidor. |
| 6 ✅ | Dados e apresentação, p. 4 e 7 | [Concluída](docs/FASE_6.md). Receitas, recarga, configuração, ambiguidades, JEI opcional e interfaces em dois idiomas nas escalas 2 a 4. |
| 7 ✅ | Entrega, p. 9 | [Concluída](docs/FASE_7.md). Mineração, TNT, evolução, reinício e descarregamento sem duplicação. 21 janelas, 100 a 1.000 trituradores, TPS e MSPT. |
| 8 ✅ | Metais e estações | [Concluída](docs/FASE_8.md). 120 campos, custos revisados e doze cadeias em sobrevivência. |
| 9 ✅ | Relíquias | [Concluída](docs/FASE_9.md). Três espaços em morte, dimensão e reconexão. Parâmetros escolhidos por delegação. |
| 10 ✅ | Arqueu | [Concluída](docs/FASE_10.md). Reserva, regeneração, custos, habilidades, sincronização por jogador, HUD e reconexão sem FE. |
| 11 ✅ | Relíquias e oficina | [Concluída](docs/FASE_11.md). Aba, teclas, blocos e painéis, formas, qualidade, trio e integração opcional com Curios. |
| 12 ✅ | Mineração e fabricação | [Concluída](docs/FASE_12.md). Nove minérios novos e três estações com interface e uso rápido. |

## Contratos de integração

- JEI deve exibir rendimento, tempo, FE e reagentes por nível. Jade deve ler a telemetria sob demanda. Curios 5.14.1+1.20.1 usa os três espaços por migração de NBT quando instalado.
- Testar separadamente FE, itens e fluidos com Mekanism, Thermal Series e Immersive Engineering. Usar Pipez para simular vazão e respeitar as faces. Validar buses de importação e exportação do AE2 e interfaces do Refined Storage com reservas ativas.
- Verificar os pares de pó e lingote 1:1 e prioridade de perfis para estanho, prata, chumbo, níquel, ósmio, zinco, alumínio, urânio e platina. Os quatro metais industriais fora dos doze alquímicos ainda não têm perfil. Não declarar compatibilidade até medir com versões identificadas.

## Habilidades a preservar

O ouro promove uma reserva espiritual adicional de Arqueu puro após exposição prolongada em quem não é criatura das trevas. A prata potencializa o corpo das criaturas das trevas por produção compensatória prolongada. A travessia de mercúrio exige superfície preparada, visão do destino, proteção intermediária e quantidade proporcional aos viajantes, sem criar outra dimensão. O ferro intensifica fenômenos externos. O estanho dá forma física manipulável a fenômenos imateriais. As demais sete habilidades permanecem indefinidas. O catálogo mantém o texto integral e as associações originais.
