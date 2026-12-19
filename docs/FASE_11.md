# Fase 11 • Relíquias e oficina

## Primeiro uso

Instale a versão 0.2.0-alpha no cliente e no servidor. Faça uma cópia de segurança do mundo antes de trocar versões ou adicionar Curios. Os IDs de itens e as receitas da fase 8 permanecem válidos. A versão do canal mudou porque há novas mensagens.

Em sobrevivência, use **E → Relíquias** ou **R**. Arraste a peça para uma das três molduras ou use Shift e clique. Para retirar, faça o caminho inverso. O botão Inventário volta à mochila. Use R ou Esc para fechar. No criativo, abra pelo R. Os comandos anteriores continuam disponíveis.

![Aba de relíquias](fase11/relics.png)

| Tecla padrão | Ação |
|---|---|
| R | Abrir ou fechar as relíquias |
| Z | Usar a primeira |
| X | Usar a segunda |
| C | Usar a terceira |

As quatro teclas ficam em Opções → Controles → Teclas → Arcane Metallurgy. Confira conflitos com outros mods. Não disparam enquanto o chat ou um menu estiver aberto. As teclas acionam os mesmos [cinco poderes e condições](FASE_10.md) dos comandos. Ouro e prata continuam exigindo o metal ativado na mão, inclusive quando acionados por tecla. Para o ferro, dispare uma flecha e pressione a tecla enquanto ela estiver no ar.

Abaixo da reserva, os campos seguem a ordem dos espaços. Verde indica poder sem recarga, laranja mostra segundos restantes e cinza indica posição vazia ou poder indefinido. A disponibilidade de alvo, material e saldo ainda é verificada no uso. Passe o cursor sobre o item para ver forma, qualidade, posição na ordem de pureza e habilidade. Os sete metais sem poder específico continuam sem habilidade inventada.

## Formas, qualidade e sinergia

Use o altar com a relíquia na mão principal e o material indicado na secundária. A peça é modificada no lugar. O altar consome uma unidade em sobrevivência, preservando metal, nome e qualidade. A forma nova substitui a anterior. Não há restituição do material inicial.

| Mão secundária | Resultado | Efeito |
|---|---|---|
| Pepita de ouro | Anel | Reduz o custo em dois pontos de Arqueu, até o mínimo de zero |
| Linha | Colar | Reduz a próxima recarga em cinco pontos percentuais |
| Lingote de cobre | Bracelete | Concede Resistência I por dois segundos após uso bem-sucedido |
| Espada de ferro íntegra, sem encantamento ou nome | Lâmina | Na mão principal soma 4 de dano mais a qualidade e altera a velocidade de ataque em −2,4 |
| Metal ativado correspondente | Aumenta a qualidade em um nível | Cada nível reduz a recarga em cinco pontos percentuais, até o nível 3 |

A ordem de pureza permanece a do catálogo. Não converti classificação simbólica em poder de combate. A evolução usa qualidade individual para que todos os metais possam atingir o mesmo limite. Três metais diferentes concedem mais cinco pontos percentuais de redução de recarga. Com qualidade 3, colar e trio, o limite é 25%. Por exemplo, uma recarga de 60 s passa para 45 s. Sem esses bônus valem os custos originais. Os bônus de forma iguais não se repetem. Cópias do mesmo metal compartilham o prazo de recarga e contam como uma espécie no trio. Para ataque corpo a corpo, empunhe a lâmina. Um item na mão não ocupa simultaneamente o espaço equipado.

![Inventário com aba](fase11/inventory.png)

## Curios opcional

A combinação testada é Curios Forge 5.14.1+1.20.1. Instale a mesma versão nos dois lados se desejar essa integração. O arquivo externo não acompanha o mod. O datapack define três posições arcane_relic com retenção na morte. Quando disponíveis, elas passam a ser o inventário utilizado pela aba e pelos comandos. Cada item antigo só é removido do NBT original após confirmação da gravação no espaço correspondente. Se a posição estiver ocupada, o item antigo permanece pendente. Não altere a quantidade dessas posições no datapack.

**Antes de remover o Curios, retire as três peças para o inventário normal e salve o mundo.** A migração automática ocorre no sentido do inventário interno para Curios. Não há recuperação automática de dados de um mod já removido.

## Oficina

![Blocos das máquinas e estações](fase11/workshop.png)

Os cinco equipamentos industriais têm molduras em relevo e faces próprias, incluindo a versão ativa. Os três postos alquímicos têm bases e colunas. A área física de colisão permanece cúbica para preservar a interação com mundos antigos. Os painéis usam a cor da máquina, barra de FE, porcentagem durante a operação, saídas verdes, melhorias violetas e cancelamento destacado. Passe o cursor sobre uma melhoria vazia para identificar o insumo e sobre cada face para consultar as funções e a máscara numérica. Um painel sem lote informa o próximo passo em vez de exibir duração zero. Os índices de automação, reservas, receitas e limites industriais não mudaram.

![Painel industrial](fase11/panel.png)

## Reprodução

Os recursos desenhados em pixel art já estão no pacote. Para regenerar os sprites e modelos use `node docs/art.cjs` na raiz. A compilação normal dispensa Node. O Gradle usa a API do Curios em compilação e só carrega o mod em desenvolvimento com -PwithCurios.

```powershell
.\gradlew.bat clean build runGameTestServer
.\gradlew.bat -PfoundationSmoke -PcheckLife runClient
.\gradlew.bat -PfoundationSmoke -PcheckLife -PwithCurios runClient
```

As verificações incluem AM_RACK_OK, AM_TAB_OK, AM_KEYS_OK, AM_RECONNECT_OK e AM_CURIOS_OK na execução com Curios. O teste do cliente simula o acionamento de teclas e cliques e consulta o inventário no servidor integrado. Repita também os [painéis](FASE_6.md) e os ensaios de persistência da [fase 7](FASE_7.md). O benchmark fica reservado às alterações com possível impacto no desempenho das máquinas.

Por orientação do responsável, o ensaio longo foi interrompido no cenário inicial e seus dados parciais não foram usados. O console não aceitava comandos. Apenas o processo do servidor descartável foi encerrado. Não houve alteração no processamento industrial por tick. As últimas medições completas são históricas, da fase 10, e não representam esta versão.
