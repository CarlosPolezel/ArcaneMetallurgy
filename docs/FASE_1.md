# Fase 1 • Fundação

Objetivo de aceite conforme a página 8 do planejamento e o ROADMAP. Repetir a compilação limpa, verificar os registros e recursos da alpha e observar a inicialização e o encerramento normal dos dois processos. Nenhum custo ou regra industrial mudou.

## Reprodução

Use JDK 17 de 64 bits, wrapper 8.8, ForgeGradle 6.0.54, Forge 47.4.28 e mappings official 1.20.1. A distribuição Gradle tem SHA-256 fixado em gradle/wrapper/gradle-wrapper.properties.

1. Execute `.\gradlew.bat --no-daemon clean build runGameTestServer`. O build inclui verifyProgression, verifyBalance e verifyFoundation. Verifique o total de GameTests no log.
2. Para o teste dedicado, crie run-smoke/server e configure server.properties com server-ip=127.0.0.1, server-port=0, enable-query=false e enable-rcon=false, uma linha por propriedade. Use uma pasta separada de mundos pessoais. O operador deve aceitar a EULA do Minecraft para a sua própria instância. A autorização desta rodada foi exclusiva para a instância local. Nenhum aceite é distribuído.
3. Execute `.\gradlew.bat --no-daemon -PfoundationSmoke runServer runClient`. No primeiro uso, complete a tela de acessibilidade se necessário. Verifique AM_DEDICATED_READY após 40 ticks de servidor, salvamento dos mundos, AM_CLIENT_TITLE_OK após a tela de título estar livre de sobreposições e encerramento normal. Confirme também o sucesso do Gradle. O código de teste só entra na compilação com a propriedade indicada.
4. Para uso interativo, execute runClient ou runServer sem a propriedade. As execuções comuns usam run. Os testes de inicialização usam run-smoke/client e run-smoke/server.

Com os recursos já disponíveis em cache, a rodada local usou --offline e -x downloadAssets. O teste é feito no ambiente de desenvolvimento. A instalação do JAR em um modpack, a conexão multiplayer e a interface dentro de um mundo ficam fora deste aceite.

## Aceite em 18/12/2026

A versão 0.1.2-alpha passou nos três ciclos. O servidor dedicado registrou Done (23.326s), AM_DEDICATED_READY, Stopping server e All dimensions are saved. O cliente registrou AM_CLIENT_TITLE_OK e Stopping! às 22h05. As duas tarefas de inicialização terminaram com BUILD SUCCESSFUL em 1 min 57 s. O build limpo e os oito GameTests passaram em execução separada. A fase 2 permanece pendente.
