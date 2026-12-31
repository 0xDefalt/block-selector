# Defalt's Block Selector

[![Fabric](https://img.shields.io/badge/Fabric-mod_loader-796b5d)](https://github.com/topics/fabric)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.4-5b8731)](https://github.com/topics/minecraft)
[![Mod](https://img.shields.io/badge/Mod-client--side-b4befe)](https://github.com/topics/mod)

Java mod with primary purpose of customize the block selector.

## Download

Download Block Selector from [GitHub Releases](https://github.com/0xDefalt/block-selector/releases) or [Modrinth](https://modrinth.com/mod/defalts-block-selector/versions).

### Requirements

- Minecraft Java Edition and Java
- Fabric Loader
- Fabric API
- Mod Menu
- Pane

Place the mod and its dependencies in your client's `mods` folder.

## Features

- Client-side only
- In-game config screen via Mod Menu + Pane
- Primary and secondary outline colors in ARGB
- Adjustable outline thickness and glow
- Static, Rainbow, Gradient, Pulse and Breathing color modes
- Adjustable animation speed

## Configuration

Open `Mod Menu -> Defalt's Block Selector -> Configure`.

### Available settings

- `Primary (#AARRGGBB)`
- `Secondary (#AARRGGBB)`
- `Outline thickness`
- `Outline glow`
- `Color mode`
- `Cycles per second`

Enter colors with alpha first. Save applies your changes. Cancel or Escape discards them. Restore defaults resets the form.

The config file is at `config/defalt-block-selector.json`. Earlier outline configuration filenames are recognized on upgrade.

## Build from source

Use JDK 25 and run `./gradlew build` (`.\gradlew.bat build` on Windows).

## Credits

Developed by [Defalt](https://github.com/0xDefalt).

## License

[MIT](LICENSE).
