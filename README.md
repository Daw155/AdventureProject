# Mansion Adventure

Welcome, adventurer! Your task is to explore a mysterious mansions filled with various rooms, treasures, and... danger. To win the game, you must stash 10 treasures (gold, diamond, or sword). Good luck!

## Items
Each room you enter can contain the following items:
- Chest: An item that has a 66.66% chance of giving you a treasure or a 33.33% chance of being a mimic and attacking you when opened. Mimics will kill you instantly unless you block their attack with a hammer or a sword. 
- Stick: One of two items required to craft a hammer.
- Rock: One of two items required to craft a hammer.
- Hammer: Allows you to block one mimic attack before breaking.
- Sword: Same as the hammer, but stashable! Choose what you want to do with this item wisely!
- Gold: Stashable treasure!
- Diamond: Stashable treasure!

## Commands
- `go <directon>`: Move your character in the `<direction>` direction
- `inventory`: Outputs everything in your inventory
- `treasure`: Outputs the player's treasure count (win condition)
- `look`: Outputs the long description and contents of the current room
- `examine <item>`: Outputs the description of the `<item>`, if it is in your inventory
- `take <item>`: Puts an `<item>` in your inventory, if it's in the current room and not already in your inventory
- `drop <item>`: Removes the `<item>` from your inventory, if it's in your inventory and not already in the current room
- `stash <item>`: Removes the `<item>` from your inventory and increments the player's treasure count (win condition), if the item is stashable and in your inventory
- `open <item>`: Opens the `<item>` if the item is able to be opened. Currently, you can only open chests.
- `craft/make <item>`: Removes the crafting materials from your inventory, if you have them, and gives you the crafted `<item>` in your inventory. Currently, you can only craft a hammer.
- `quit/leave`: Ends the game.

## AI Disclaimer
The rooms in this game were generated in Claude Code. For detailed logs, please check the `docs/ClaudeAdventureProjectLogs.pdf` file.

## Running it
```
clojure -M:run
```

## Working at a REPL

In VS Code with Calva, jack in (`Ctrl+Alt+C Ctrl+Alt+J`, project type
**deps.edn**, no aliases) and evaluate forms with `Alt+Enter`.

From a terminal:

```clojure
$ clojure -M -r
user=> (require 'adventure.core :reload)
user=> (in-ns 'adventure.core)
adventure.core=> (go init-state :north)
```
