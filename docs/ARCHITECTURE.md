# Arquitetura da alpha

Industrial registra os contratos refining e mixing. Os dois codecs passam pelo mesmo validador em JSON e na rede. Settings mantém os campos do ForgeConfigSpec SERVER. Index constrói um mapa por RecipeManager, nível e item na primeira consulta. A atualização das tags e a alteração da configuração invalidam o cache. A seleção elimina perfis sem fundição compatível e rejeita colisões sem prioridade. A lista de receitas efetivas também alimenta JeiIntegration.

Machine.Plan conserva as regras de custo, a quantidade por insumo, os itens com NBT e o resultado. O preço calculado só muda no próximo plano. O campo Rules no NBT é opcional para saves anteriores. Panel sincroniza o rendimento da receita ativa pelo campo 20. DataChecks testa rede, colisões e substituição de receitas.

Na fase 5, Machine.allowedMask define os bits possíveis por tipo de máquina. Panel valida proprietário, menu ativo, estado do jogador, distância, mundo, entidade, permissão e domínio da ação. Os botões 0 a 2 controlam redstone, exportação e cancelamento. Os códigos 3 a 8 avançam as faces e 9 a 14 retrocedem. Client sincroniza os valores pelos campos existentes. Machine.push avança a rotação após uma transferência aceita. A persistência dos lotes mantém os valores de velocidade, eficiência e tamanho originais.

Na linha química, Machine.space simula o enchimento do tanque de saída para verificar volume e compatibilidade no planejamento e na conclusão. A entrada exige o fluido do tier antes da cobrança. A rotina usesInputTankOnly centraliza a seleção de portas para separador, refinador e extrator. O catalisador precisa aceitar dano e estar sem encantamentos. Panel mantém os índices e oculta posições sem função. ChemistryChecks cobre transferências, custos, lotes e NBT.

SeparatorChecks testa Power, Pipes e baldes com a cota agregada por gameTime. O separador usa o bit 8 para entrada de água e 32 para manutenção. O carregamento remove a função 16 das máscaras antigas do separador e invalida as portas em cache. O painel mantém os índices das dez posições do inventário e oculta os dois reagentes sólidos que o separador dispensa.

CrusherChecks cobre o circuito entre funis, triturador e coleta, a fundição, a reserva e o menu. Panel preserva a numeração de dez posições e desativa a exibição das posições 1 e 2 no triturador. Machine.start resolve o produto uma vez ao planejar o lote. A validação na conclusão continua independente para rejeitar um estado incoerente.

Arcane registra blocos, itens, fluidos, entidades, menu e o serializer de evolução. MachineBlock recebe interações e aciona Machine no servidor. Tier calcula custos e duração. Machine guarda inventário, tanques, FE, portas, configuração e lote. Panel valida interações e transmite números em pares de 16 bits. Client registra a tela no cliente.

Na mineração, a tabela de loot copia Machine para BlockEntityTag.Machine. O item tem limite de uma unidade. Machine.load restaura o composto versionado. Evolution combina a receita moldada com a verificação do estado. O resultado leva apenas versão e saldo energético quando há FE. Os custos industriais seguem os padrões de Tier, o datapack e a configuração de servidor.

LabSmoke e RestartSmoke rodam apenas com foundationSmoke e labMode no servidor dedicado de desenvolvimento. O JAR também exclui as classes Checks e a estrutura empty.

Metals lê os recursos metals no servidor sob demanda. MachineBlock recusa espectadores e colisões de tags antes de consumir o insumo.

LifeSmoke usa cliente integrado de sobrevivência em diretório separado para testar o ciclo de vida do jogador. Relics.slot lê itens persistidos e Relics.has identifica o equipamento.

Arqueu controla reserva e recargas no servidor. ArqueuHud desenha o último Meter dirigido ao jogador. Comandos e atalhos passam pela mesma validação de poder no servidor.

Equipment encaminha as três posições ao NBT ou a CurioBridge quando há um handler de três posições. RelicMenu usa a sincronização vanilla e grava alterações no servidor. Artifact controla qualidade, forma e ordem de pureza. RelicClient registra a aba e desenha recargas. RelicKeys.Action transmite somente o índice solicitado. O servidor valida personagem, menu e espaço, identifica o metal equipado e usa a mesma lógica dos comandos. O pacote Bar retorna tipos e prazos ao dono.

StationMenu tem três posições temporárias por jogador. O cliente recebe o índice da etapa. O servidor vincula a sessão à entidade de bloco e valida o menu antes de cada transação. StationScreen desenha uma prévia sem slot de retirada. StationMenu.convert e Artifact.preview são usados também pelo atalho direto. A geração usa o modificador Forge overworld_ores, com configured_feature e placed_feature por metal. Os minérios não criam entidades de bloco.

Relics implementa três posições persistentes por jogador. O catálogo é descritivo.

BalanceTest roda pela tarefa verifyBalance. gradle/progression.gradle confere a bancada sem iniciar o jogo. FactoryChecks usa o servidor GameTest do Forge. O servidor dedicado comum tem ciclo de inicialização próprio.

Na fase 1, verifyFoundation passou a conferir os arquivos durante check. O GameTest foundation consulta os registros dentro do Forge. O parâmetro -PfoundationSmoke acrescenta src/smoke/java à compilação de desenvolvimento e separa os diretórios de cliente e servidor. As classes auxiliares pedem encerramento pelo próprio Minecraft. O JAR exclui essas classes mesmo quando o parâmetro é usado.
