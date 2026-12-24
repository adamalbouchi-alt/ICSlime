# ICSlime

A 2D grid-based puzzle-adventure game written in Java, built as the second mini-project of EPFL's **CS-107 – Introduction to Programming** course (Fall 2026), by **Selim Hachich** and **Adam Albouchi**.

A storm has separated two inseparable slimes. You play one of them and must cross five levels to reach your soulmate in the Paradise: change size by collecting coloured fragments, push blocks, break stones, throw projectiles, solve puzzles and fight waves of monsters.

## Features

- **Size-changing player**: the slime spans several grid cells. Green fragments set its width, blue fragments its height and red fragments its health. It grows only when the surrounding cells are free.
- **Interactions with the world**: hold a direction for 0.5 s to break a stone, push a row of blocks (pushing strength depends on the slime's fragments) or switch a lever. Thrown fragments travel straight ahead and become collectable again when they stop.
- **Combat**: each slime type has its own attack range and status effect. Monsters run on a state machine (idle, chase, attack, flee, dying), suffer effects (stun, burn, fear, slow), show a health bar and drop coins whose value depends on their strength.
- **Levels**: grids are either built from images or **procedurally generated** from geometric shapes (diamond, square, island), with neighbour-aware tile rendering. Terrain and objects can be loaded from **JSON** configuration files.
- **Puzzles**: pressure plates, levers and monster waves are logic signals, combined with `And`, `Not`, `MultipleAnd` and persistent gates to open teleporters. A teleporter only lets the slime through if its whole body fits inside.
- **Game flow**: story dialogues, pause menu, game-over and victory screens, and a full reset.

## Architecture highlights

- Abstract class hierarchies for characters (`ICSlimeCharacter` → `FragmentedCharacter` → `ICSlimePlayer`, `Monster`), obstacles, collectibles and non-playable characters.
- A **double-dispatch** interaction system: one handler interface with empty default methods, plus one private inner handler per interactor. No runtime type checks.
- Grid generation behind an interface (`GenerationMode`), so a new generator can be added without touching the areas.
- Puzzles expressed only by combining logic signals, with no puzzle-specific classes.

Detailed documentation (in French): [`icslime/src/README.md`](icslime/src/README.md) for the controls and walkthrough, [`icslime/src/CONCEPTION.md`](icslime/src/CONCEPTION.md) for design choices.

## Running the game

Requirements: **JDK 21** or newer.

1. Open the project root in IntelliJ IDEA (or any IDE with Maven support) as a Maven project.
2. Run the `main` method of `ch.epfl.cs107.Play` in the `icslime` module.

The game starts in the `DarkAnteroom` area.

## Controls (AZERTY)

| Key | Action |
|---|---|
| `Z` `Q` `S` `D` | Move |
| Hold a direction (0.5 s) | Break a stone, push a block, switch a lever |
| `J` | Attack |
| `R` / `G` / `B` | Throw a red / green / blue fragment |
| `Enter` / `Esc` | Next dialogue line / skip the dialogue |
| `P` | Pause |
| `E` | Restart the game |
| `T` / `M` | Cheats: next slime type / spawn a monster (DiamondLand only) |

## Project structure

```
icslime/       the game: actors, areas, handlers, resources (sprites, JSON, dialogues)
game-engine/   2D game engine provided by the course
tutos/         course tutorials
```

## Credits

The game engine, most sprites and the project specification were provided by the CS-107 teaching team at EPFL. The game logic, architecture and extensions were written by Selim Hachich and Adam Albouchi.
