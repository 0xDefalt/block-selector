# Defalt's Block Selector

[![Fabric](https://img.shields.io/badge/Fabric-mod_loader-796b5d)](https://github.com/topics/fabric)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.4-5b8731)](https://github.com/topics/minecraft)
[![Mod](https://img.shields.io/badge/Mod-client--side-b4befe)](https://github.com/topics/mod)

Java mod with primary purpose of customize the block selector.

## Download

Download the client mod from [GitHub Releases](https://github.com/0xDefalt/block-selector/releases).

### Requirements

- Minecraft Java Edition 26.4 and Java 25
- Fabric Loader 0.20.1 or newer
- Fabric API 0.169.4+26.4 or newer
- Mod Menu 22.0.0-rc.1 or newer and Pane 0.5.3 or newer, both for Minecraft 26.4

## Features

- Customize the outline of the block under your crosshair.
- Choose Static, Rainbow, Gradient, Pulse or Breathing.
- Adjust outline thickness, glow, animation speed and both ARGB colors.

## Configuration

Open **Mod Menu → Defalt's Block Selector → Configure**. Enter colors as `#AARRGGBB`, with alpha first. Save applies the draft. Cancel or Escape discards it. Restore defaults resets the draft for review.

Your settings are stored in `config/defalt-block-selector.json`. Earlier outline configuration filenames are recognized on upgrade.

## Build from source

Use JDK 25 and run `./gradlew build` (Windows: `.\gradlew.bat build`). The installable JAR is in `build/libs/`.

## License

[MIT](LICENSE).
