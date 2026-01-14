# Command Rogue (CMDRogue) | Tech Demo

A work-in-progress roguelike RPG tech demo built in Java with a Spring Boot back-end and a web UI.  
This repo showcases game-state architecture, modular command handling, combat UI flows, and scalable helper-driven systems.

> Status: Tech Demo (portfolio-ready slice, not a full game release yet)

---

## Quick Start
1. Download and unzip the project (Google Drive): TODO-URL
2. In the folder containing `pom.xml`, run:

```bash
mvn spring-boot:run
```

3. Open `http://localhost:8080` in your web browser.

---

## Table of Contents
- [Demo](#demo)
- [What This Demo Includes](#what-this-demo-includes)
- [Tech Stack](#tech-stack)
- [Architecture Overview](#architecture-overview)
- [Getting Started](#getting-started)
- [Running the Demo](#running-the-demo)
- [How to Play](#how-to-play)
- [Project Structure](#project-structure)
- [Key Systems](#key-systems)
- [Development Notes](#development-notes)
- [What I Learned](#what-i-learned)
- [Future Work](#future-work)
- [Roadmap](#roadmap)
- [Troubleshooting](#troubleshooting)
- [License](#license)

---

## Demo

**Screenshots:**

![Exploring](./screenshots/exploring.png)
![Combat](./screenshots/combat.png)
![Trading](./screenshots/tradingScreen.png)

---

## What This Demo Includes

This tech demo focuses on a polished vertical slice of core gameplay loops:

- Exploration with directional movement and tile flavor text
- Combat flow with turn resolution
- Inventory management (use, equip/unequip, drop, pickup, craft, etc.)
- Target selection UI for combat actions
- MenuState-driven UI navigation and “Back” behavior
- Output logging (console-style narrative + system messages)
- Functional optional terminal running (run java src\main\java\com\ampr8\cmdrogue\game\core\CMDRogue.java in terminal)

---

**Intentionally out of scope (for now):**

- Full campaign content
- Balancing
- Final art/audio pipeline
- Full persistence

---

## Tech Stack

- **Java:** Java 21
- **Spring Boot:** 3.5.7
- **Templating/UI:** Thymeleaf + HTML/CSS + JavaScript
- **Build Tool:** Maven 3.9.11

---

## Architecture Overview

CMDRogue is designed around a clear separation of concerns:

- **Game Engine / Core Logic:** authoritative game state, movement, combat resolution
- **UI Helpers:** translate UI actions into engine commands and update UI state
- **GameState:** single source of truth for current menus, player state, and UI flags
- **Command Handling:** modular actions (exploration vs combat) gated by game/menu state

High-level flow:
1. UI sends an action (button click, menu selection).
2. Back-end resolves the action against `GameState`.
3. Engine returns output text and updates state.
4. UI re-renders with updated menus, buttons, and output.

---

## Getting Started

## Prerequisites
- Java: Java 21
- Maven: 3.9.11
- Optional: IDE like IntelliJ or VS Code

## Option A: Clone from GitHub

```bash
git clone https://github.com/Amperate/cmdrogueTechDemo
cd cmdrogue
```

## Option B: Download from Google Drive

1. Download the project ZIP from Google Drive: TODO-URL
2. Unzip it somewhere handy.

### Running the Demo
1. Open a terminal in the project folder (the one containing `pom.xml`), then run:

```bash
mvn spring-boot:run
```

2. Open http://localhost:8080 in your browser.

---

## How to Play

CMDRogue is primarily button-driven in the web UI. The core gameplay loop consists of exploring around the map, earning gold, picking up items and killing monsters along the way. Once the player rests in a safe tile for the night, the monsters spawn randomly around the map at a controlled interval relating to the days survived.

Core controls:
- Move (North / South / East / West)
- Explore actions: Search, Rest, Dig, Pick up, etc.
- Combat actions: Uppercut, Dodge, Use Item, Throw, Flee, etc.

Combat Flow (targeting):
1. Choose an attack action (Punch, Slash, Throw).
2. Choose a target from the list of enemies.
3. Turn resolves and output log updates.

When running the terminal back-end version, simply type 'help' in the command line to display a rudimentary list of commands.

## Project Structure

```text
src/
  main/
    java/
      com/ampr8/cmdrogue/game/
        engine/
          GameEngine.java           # core action routing
          GameState.java            # menu state, UI state, player references
          helpers/
            CombatUiHelper.java     # target selection, combat menu logic
            OutputHelper.java       # log formatting and output management
            ...                     # more helpers
        core/                       # back-end logic roots   
        enemies/                    # back-end combat logic and enemy declarations
        characters/                 # player and npc objects, methods, and related fields
        items/                      # items, inventory helpers
    resources/
      templates/
        game.html                   # main UI template
        title.html                  # title screen template
      static/
        css/
        js/
```

---

## Key Systems

- **MenuState stack navigation:** prevents UI dead-ends; consistent Back behavior
- **Combat target selection:** two-step action + target; resolves into one engine command
- **Output log:** deterministic logging, avoids view-layer side effects
- **State-driven UI flags:** UI reads computed booleans instead of calling engine logic during render

---

## Development Notes

Design Goals:
- Keep back-end authoritative (engine resolves truth)
- Keep UI thin (UI requests actions, back-end returns result)
- Favor modular helpers to prevent "god-method" growth
- Preserve testability by keeping rendering logic free of side effects

Code Style:
- Prefer small helpers over large multipurpose methods.
- Keep engine logic authoritative; UI triggers actions and renders state.
- Avoid side effects in view/template expressions (compute UI flags during state refresh).
- Use enums for game/menu states instead of stringly-typed flags.
- Favor clear naming over cleverness.

---

### What I Learned

This project taught me how to manage UI complexity with explicit state and how to keep a backend authoritative while still feeling responsive in the browser.

- Using enums to simplify state management and reduce bugs.
- Java back-end + web UI integration (Spring Boot, Thymeleaf, & JS).
- Keeping engine logic authoritative simplified the front-end and reduced edge cases.
- Combat targeting taught me how to model multi-step user actions cleanly.

---

### Future Work
- Godot Port: CommandRogue will be moved to Godot game engine for more fluid state transitions.
- Persistence: Add a save/load system (run state + player inventory + world flags).
- Progression: Tie leveling mechanics in with skills and magic system; unlockable commands and better stat growth for true rogue-like experience.
- Content Expansion: Add more enemy types with telegraphed behaviors, more tiles/zones, and richer NPC interactions.

---

### Roadmap

Long term features (future iteration):
- NPC quests and recruitment
- Skills and magic progression
- Expanded biomes/zones
- Run seeding and persistence
- Equipment stats and durability

---

### Troubleshooting

Port already in use
- Change port in application.properties or stop the other process

Template not showing / weird or stale UI
- Hard refresh browser
- Ensure static resources are loading (check devtools network tab)

Build errors
- Confirm Java version matches pom.xml
- Run:

```bash
mvn -v
java -version
```

---        
### License

Proprietary (All rights reserved)

---

### Credits/Acknowledgements

All of the music was written by me, Jeremy Alan Graham, in FL Studio.

This technical demo was developed with the help of an AI-assistant. Tensoon, your help is invaluable.

I'd like to thank my primary playtesters, my girlfriend and my brother, for helping find the earliest and weirdest of bugs.

---