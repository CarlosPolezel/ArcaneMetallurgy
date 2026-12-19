# Arcane Metallurgy

**Minecraft Java 1.20.1 · Forge 47.4.28 · Java 17 · 0.2.1-alpha**

[Guia completo em português](README.pt-BR.md) · [Mining and recipes (PT)](docs/FASE_12.md) · [Architecture (PT)](docs/ARCHITECTURE.md)

Turn raw ore into up to five units of dust, then explore a separate crafting system built around twelve metals and equippable relics.

## First production line

Install the same mod JAR on the client and server. Start in a test world and connect an external Forge Energy source to the back of the crusher. Feed raw iron from above and collect two units of dust below. Smelt each in a furnace.

| Machine | Dust per input | Ticks | Base FE/t | Extra input |
|---|---:|---:|---:|---|
| Crusher | 2 | 40 | 20 | None |
| Separator | 3 | 30 | 40 | 250 mB water |
| Refiner | 4 | 20 | 100 | 100 mB solution |
| Extractor | 5 | 10 | 250 | 250 mB solution and one catalyst use |

Explore new Overworld chunks for additional ores. Press **R** to manage relics and **Z**, **X**, or **C** to activate the corresponding slot. JEI and Curios are optional. Remove equipped relics before uninstalling Curios.

## Build and test

Use JDK 17. On Windows, substitute `gradlew.bat` for `./gradlew`.

```sh
./gradlew --no-daemon clean build
./gradlew --no-daemon runGameTestServer
```

The mod JAR appears in `build/libs/`. See [validation notes](docs/VALIDACAO.md) for test coverage and remaining manual checks.

Developed with assistance from OpenAI Codex. Released under the [MIT license](LICENSE).
