# Fase 6 • Dados e apresentação

## Personalizar sem recompilar

No diretório do mundo, crie datapacks/minha_fundicao/pack.mcmeta com o conteúdo abaixo.

```json
{"pack":{"pack_format":15,"description":"Receitas da minha fundição"}}
```

Para substituir o triturador de ferro, salve a receita abaixo em datapacks/minha_fundicao/data/arcanemetallurgy/recipes/refining/crusher/iron.json. Manter o caminho substitui a receita de fábrica. Um ID diferente cria outra receita e pode provocar colisão.

```json
{
  "type":"arcanemetallurgy:refining",
  "tier":"crusher",
  "input":{"tag":"forge:raw_materials/iron"},
  "result":{"item":"arcanemetallurgy:iron_dust","count":2},
  "ingot":"minecraft:iron_ingot",
  "ticks":40,
  "energy":800
}
```

Ative o pacote e execute `/reload` com permissão de administrador. O servidor consulta o índice renovado no próximo lote. O lote já reservado conserva insumos, resultado, quantidades, duração e FE, inclusive ao restaurar o NBT. Saves anteriores sem Rules usam as constantes originais.

Os níveis crusher, separator, refiner e extractor processam uma unidade de material bruto por operação. Para o separador use `"fluid":{"id":"minecraft:water","amount":250}`. Refinador e extrator usam arcanemetallurgy:solution com 100 e 250 mB por padrão. O extrator exige um uso de catalisador. Todos os campos numéricos opcionais herdam o nível. Energy indica FE por operação antes das melhorias. A saída é limitada a cinco pós, e o pico a plena velocidade deve caber na taxa de entrada.

### Mistura

Substitua data/arcanemetallurgy/recipes/mixing/solution.json do pacote com o mesmo formato da receita distribuída.

```json
{
  "type":"arcanemetallurgy:mixing",
  "tier":"mixer",
  "input":{"item":"minecraft:redstone","count":1},
  "second":{"item":"minecraft:quartz","count":1},
  "fluid":{"id":"minecraft:water","amount":1000},
  "result":{"fluid":"arcanemetallurgy:solution","amount":1000},
  "ticks":40,
  "energy":1000
}
```

Os ingredientes devem ser distintos e ter de 1 a 64 unidades por operação. A primeira entrada identifica a receita. Não reutilize o mesmo item primário em duas misturas. Os volumes devem caber em um tanque de 64.000 mB.

## Configuração do servidor

No arquivo serverconfig/arcanemetallurgy-server.toml do mundo, cada nível possui ticks, energy, output e fluid. O valor -1 herda o datapack. Output representa unidades de pó ou mB de solução, fluid representa mB de entrada. A ordem é padrão do nível, receita, configuração do servidor. O servidor valida a configuração e registra incompatibilidades. Use o console para conferir diagnósticos. Teste alterações em uma cópia do mundo antes de distribuir.

## Metais e colisões

O pacote inclui 16 famílias de refino. Ferro, cobre e ouro usam lingotes vanilla. Os demais metais alquímicos usam o pó e o lingote próprios quando houver bruto compatível. Os perfis adicionais usam IDs condicionais de Thermal (níquel), Mekanism (ósmio e urânio) e Create (zinco). São exemplos condicionais, sem garantia de que determinada versão desses mods publique a combinação de itens e fundição. Se faltar o pó ou o lingote, as condições forge:item_exists omitem o perfil. Sem a tag de bruto preenchida, nenhuma entrada é indexada.

A chave é nível e item de entrada. IDs ordinários concorrentes desativam essa chave e geram aviso com os IDs. Para perfis alternativos do mesmo metal, declare ingot e priority inteiro em todos os concorrentes. Vence o maior priority e, em empate, o primeiro ID em ordem alfabética. O par é verificado contra fundição 1:1. As entradas rejeitam blocos e tags Forge de pós, lingotes, pepitas, gemas, blocos armazenáveis e minérios. O autor de um modpack continua responsável por testar ciclos em receitas de terceiros.

## JEI e apresentação

O plugin registra uma categoria por máquina. Os slots mostram os insumos, o fluido, o catalisador quando aplicável e a saída. A primeira linha indica os valores por operação, 8/8 indica o tempo e custo unitário com velocidade e eficiência máximas, e I–IV indica o limite de paralelismo. O indicador -1 se refere ao desgaste do catalisador. Os valores exibidos pelo JEI são calculados ao registrar as categorias. Após alterações ao vivo, reconecte para atualizar uma lista desatualizada.

JEI 15.20.0.106 é usado na compilação e permanece opcional na instalação. Para executar com ele, acrescente `-PwithJei` ao comando do Gradle. A resolução normal usa o Maven de BlameJared. Para reproduzir sem rede, forneça um espelho Maven com `"-PjeiRepo=caminho/do/espelho"` e mantenha em cache as dependências do Forge.

## Reprodução da validação

Com o JDK 17 e o wrapper, execute na raiz do projeto em PowerShell.

```powershell
.\gradlew.bat --no-daemon clean build runGameTestServer
.\gradlew.bat --no-daemon -PfoundationSmoke -PcheckPanels runServer runClient
.\gradlew.bat --no-daemon -PfoundationSmoke -PcheckPanels -PwithJei runClient
```

Use o servidor isolado conforme docs/FASE_1.md. O ensaio do servidor recarrega os recursos e exige outro índice com a receita de ferro. O ensaio visual cria um novo mundo em run-smoke/panels e abre as cinco máquinas em três escalas. Use resolução de 1440 × 1000 e configure lang:pt_br ou lang:en_us no options.txt desse diretório. As capturas ficam em screenshots. Verifique os marcadores AM_RELOAD_OK, AM_PANELS_OK e, com o JEI, AM_JEI. Os auxiliares de teste de inicialização são excluídos do JAR.
