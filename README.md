> Leia em [Português](README.pt-BR.md)

# This Isn't Even My Final Form

Client-side Fabric mod for Minecraft 26.1.2 that automatically turns **Customizable Player Models (CPM)** toggle layers on and off depending on what is in your inventory.

I made this so I wouldn't have to open the CPM gesture wheel every time I pulled out a weapon or carried a specific item during roleplay.

## Screenshots

Default model with nothing in the configured slots:

![Default Model](.github/assets/Image1.png)

Setting up a rule to watch slot `17` or `H1` and enable the `Poção` layer when a `minecraft:potion` is detected:

![GUI Configuration](.github/assets/Image2%28Eng%29.png)

Putting the potion in slot `17`:

![Inventory Slot](.github/assets/Image3.png)

The layer turns on automatically in-game:

![Active CPM Layer](.github/assets/Image4.png)

## How it works

The mod checks your inventory every client tick and updates your CPM layers in real time. You can open the config screen in-game via keybind (or Mod Menu), and all rules are saved to `config/flab_rules.json`.

What you can set up per rule:
- Monitor the main hand, offhand, armor slots, hotbar (`H1` to `H9`), or internal inventory slots (`9` to `35`), requiring either all selected slots (`AND`) or at least one (`OR`).
- Restrict rules based on whether you are currently holding the item or not (useful for keeping a weapon model on your back until you select its hotbar slot).
- Turn one or multiple CPM layers on or off at the same time when a rule triggers.
- Set a priority number (`P:`) on each rule so higher-priority slots override lower-priority ones if they try to toggle the same layer.
- Filter items by ID, Custom Name, Lore, Item Model, Custom Model Data, or NBT (`Custom Data`) using Exact, Contains, Regex, Case-Insensitive Regex, or `!` inversion. You can also click **Capture** to copy the properties straight from an item already sitting in your selected slot.

## Requirements

- Minecraft 26.1.2
- Fabric Loader (`>=0.20.1`) and Fabric API
- Java 25+
- [Customizable Player Models (CPM)](https://modrinth.com/mod/custom-player-models)

## License

CC0-1.0