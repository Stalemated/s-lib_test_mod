# S-Lib Test Mod

The test mod for [S-Lib](https://github.com/Stalemated/s-lib). Its configs and screens use the whole S-Lib config API, and it adds item tooltips built on `TargetMatcherFactory` and a client mixin that only applies when YACL is loaded (`ConditionalMixinPlugin`).
Built on [Stalemated's Stonecutter template](https://github.com/Stalemated/template-mod).

## Versions

| Loader       | 1.20.1 | 1.21.1 | 1.21.3 | 26.3 | 26.4 |
|:-------------|:------:|:------:|:------:|:----:|:----:|
| **Fabric**   |   ✅   |   ✅   |   ✅   |  ✅  |  ✅  |
| **Forge**    |   ✅   |   ❌   |   ❌   |  ❌  |  ❌  |
| **NeoForge** |   ❌   |   ✅   |   ✅   |  ✅  |  ✅  |

---

## Requirements

- JDK 25 to run Gradle.
- Nothing else for S-Lib: it comes from the Modrinth maven, because `gradle.properties` sets `slibLocal=false`. To try a development build of S-Lib, publish it with `./gradlew publishToMavenLocal` in the S-Lib repository, set `deps.slib` to its version and set `slibLocal=true`.

## Running

```bash
./gradlew :1.21.1-neoforge:runClient
```

```bash
./gradlew :1.21.1-neoforge:runServer
```

```bash
./gradlew build
```

- Each node runs in `run/<node>`. The client and the server of a node share that folder, so they also share the config files in `run/<node>/config/s-lib_test_mod/`: `config.json5` (synced) and `config_local.json5` (local).
- `build` builds every node and runs the JUnit tests on each one. `TestModConfigScreenTest` builds both screens and checks the lang file, and `TestModConfigLoadTest` loads config files with bad elements, a key written in other case, values their type cannot read and `null` inside a list of rules.
- `-PnoYacl` starts a run without YACL, Mod Menu, and the Forge parsers:

```bash
./gradlew :1.20.1-forge:runClient -PnoYacl
```

- The sources in git are written for `1.20.1-fabric`. To work on another node, run `./gradlew "Set active project to <node>"`, and `./gradlew "Reset active project"` before committing.

### Dedicated server

1. Run `./gradlew :<node>:runServer` once. It stops after writing `run/<node>/eula.txt` and `run/<node>/server.properties`.
2. Set `eula=true` in `eula.txt` and `online-mode=false` in `server.properties`. Development clients have no Mojang account, so the server has to accept offline players.
3. Run `runServer` again, start `runClient` for the same node, and join `localhost`.

## Tabs

The config screen is "S-Lib Test Mod Config".

| Tab                       | Builder call                                                     | What it shows                                                                                                                                                                                                                                                                                                                                                                            |
|---------------------------|------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Synced Config             | `category(synced, "synced", ...)`                                | A label that reads `Client pack: loaded` when the test client pack is on, then groups made with `include` (primitives, adapters), `configureOption` (Player Profile UUID is disabled), `listOption`, `listElement` (First Status Indicator edits `statusIndicators[0]`, First Shape edits `shapes[0]`), `mapPairsOption`, `dropdown` (Client Preferences), `nestedMap` and `nestedList`. |
| Visual Settings           | `group("overlay_gate", ...)` and `nested("visualSettings")`      | Test Boolean Toggle again, the same option as in the Synced Config tab, then a nested object whose options use `@EnabledIf`: Enable HUD Overlay needs Test Boolean Toggle, and HUD Scale needs Enable HUD Overlay.                                                                                                                                                                       |
| Enchantment Allowed Lists | `nestedMapLists("enchantmentRules", ...)`                        | One "Allowed with <enchantment>" list per enchantment of the game, then the keys of `enchantmentRules`. In 1.21.1, 1.21.3, 26.3 and 26.4 the enchantments come from the world, so outside a world only the map keys are shown.                                                                                                                                                           |
| Custom Tooltips           | `group("tooltip_tools", ...)` and `nestedList("tooltipEntries")` | The Edit First Entry and Add Entry buttons, which open the Tooltip Entry screen (`editListElement`/`addListElement` with `livePreview` and `onRender`), and the tooltip entries, with S-Lib's own Add Entry under the list title and Remove Entry in each entry.                                                                                                                         |
| Item Rules                | `nestedListScreens("itemRules", ...)`                            | Test Integer again, the same option as in the Synced Config tab, then one button per rule of `itemRules`. Each button opens the rule in its own screen, where Glow Strength needs Glow (`@EnabledIf`) and Delete Entry deletes it.                                                                                                                                                       |
| Hand-made                 | `category(HandMadeCategory::create)`                             | A YACL category built by hand, with two item dropdowns made with `ItemOrTagControllerBuilder`: Item Or Tag suggests tags, Item Only does not. Its values live in memory and reset when the game restarts.                                                                                                                                                                                |
| Local Config              | `autoGenerate`                                                   | The local config, which never syncs.                                                                                                                                                                                                                                                                                                                                                     |
| Inherited Config          | `category(inherited, "inherited", ...)` with `autoGenerate`      | A local config whose class extends another one: the options of the parent class come first.                                                                                                                                                                                                                                                                                              |

## Manual test checklist

Each test names its nodes, the steps, and the expected result. "Log" is the game output in the terminal of the run.

### 1. Loading and the server mixin

- **Nodes:** all 10, plus `runServer` on `26.3-neoforge`.
- **Steps:** start the client and open a singleplayer world. Start the dedicated server of `26.3-neoforge`.
- **Expected:** no crash, and the log has `s_lib_test_mod sees the level loading` when the world loads. The dedicated server starts without errors about client classes (tooltips, screens, the title screen mixin). At startup the log has neither `Synced config changed` nor `Local config changed`: each one only shows up after a change to that config is saved.

### 2. Config button

- **Nodes:** all 10.
- **Steps:** open Mod Menu (Fabric) or the Mods list (Forge, NeoForge) from the title screen and open the config of S-Lib Test Mod.
- **Expected:** "S-Lib Test Mod Config" opens with the eight tabs of the table above. On `1.21.1-fabric` and `1.21.1-neoforge`, scrolling the screen with the mouse wheel leaves no `Legacy list scrolled` line in the log. On `26.3-neoforge` the log has `YACL is loaded, so the conditional mixin applied` when the title screen opens, and the config screen opens without errors: S-Lib's YACL mixins and this mod's conditional mixin both depend on `isModLoadedAtLaunch`.

### 3. Without YACL

- **Nodes:** `1.20.1-fabric` and `1.20.1-forge`.
- **Steps:**
  - Start the client with `-PnoYacl`.
  - Start it again without the flag.
- **Expected:**
  - With `-PnoYacl` the game reaches the title screen with no crash: registering the config screen without YACL does not close it. The log never has `YACL is loaded, so the conditional mixin applied`. On Forge the Config button of the Mods list stays greyed out for the mod. Fabric runs also lose Mod Menu with the flag, so there is no button to check.
  - Without the flag the log has `YACL is loaded, so the conditional mixin applied` each time the title screen opens.

### 4. Sliders and @Format

- **Nodes:** `1.20.1-fabric` and `26.3-neoforge`.
- **Steps:** in Synced Config, group "1. Primitives & Numeric Constraints", drag Slider (Step 0.05), Slider (Step 0.002) and Percentage.
- **Expected:** Slider (Step 0.05) moves in steps of 0.05 from 0 to 1, Slider (Step 0.002) in steps of 0.002 from 0 to 0.1, and their values show no float noise (0.55, not 0.55000001). Percentage shows `75%` and moves in steps of 1.

### 5. @EnabledIf

- **Nodes:** `1.20.1-fabric`.
- **Steps and expected:**
  - Turn off Test Boolean Toggle in Synced Config without saving and open Visual Settings. Enable HUD Overlay and HUD Scale are greyed out.
  - Turn Test Boolean Toggle back on and turn off Enable HUD Overlay. HUD Scale is greyed out. Turn Enable HUD Overlay on again and Test Boolean Toggle off: HUD Scale stays greyed out, even though Enable HUD Overlay is on.
  - Test Enum Option starts at Option B, so Test Double is greyed out. Pick Option A or Option C: Test Double is available at once. Option B greys it out again.
  - With Test Boolean Toggle and Enable HUD Overlay on, change HUD Scale, then turn off Enable HUD Overlay before saving. HUD Scale goes back to its saved value. Save and reopen the screen: HUD Scale has the old value, and turning Enable HUD Overlay on does not bring the edit back.
  - Turn Test Boolean Toggle off and save. Open Visual Settings: its first group, Overlay Gate, shows Test Boolean Toggle again. Turn it on there: Enable HUD Overlay becomes available at once. Turn Enable HUD Overlay on: HUD Scale becomes available. Open Synced Config: its Test Boolean Toggle shows on as well, and Save Changes is lit. Check it on `1.20.1-fabric` and `26.3-fabric`.

### 6. Item dropdown

- **Nodes:** `1.20.1-fabric` and `26.3-fabric`, plus `1.21.1-fabric` and `26.3-neoforge` for the click checks.
- **Steps:** use Favorite Weapon (group "2. Built-in Type Adapters"), Item Blacklist (Synced Config) and Target (Tooltip Entry screen) with the mouse and with Tab.
- **Expected:**
  - Without focus, an item shows its name and icon. `#minecraft:logs` in Item Blacklist shows in gold with no icon.
  - On `26.3-fabric`, opened from the title screen before entering any world, items show their name without an icon. Enter a world and reopen the screen: the icons are there.
  - A click opens the suggestion list and selects the text. Tab only selects the text; typing or Enter opens the list.
  - In the list, Up, Down, and Tab move, and Enter picks the highlighted entry. A click outside the list closes it and applies the typed text, not the highlighted entry.
  - Favorite Weapon suggests items only, no `#` tags.
  - Click checks on `26.3-fabric`, `26.3-neoforge` and `1.21.1-fabric`. The three nodes behave the same. Start each check with no field focused and Favorite Weapon showing Netherite Sword, and press Undo when done:
    - Click the text of Favorite Weapon once: the list opens and the whole text is selected. Type `diamond_sw`: every letter goes in and the list narrows to Diamond Sword.
    - With the list still open, click the text again: the list stays open, the selection goes away, and the caret lands under the mouse, not to its left. Click two more times at other places in the text: each click only moves the caret, and the list stays open. Type `x`: it goes in at the caret.
    - Click the text of Favorite Weapon, type `minecraft:light_blue_stained_glass_pane`, press Home, then click a letter near the middle of the text: the caret lands next to that letter.
    - On `1.20.1-fabric`, `1.21.1-fabric` and `26.3-fabric`, with that long id in Favorite Weapon, its text and its underline start where those of Sound Effect ID start, and never cover the option name. Set Favorite Weapon back to Netherite Sword: its name and icon do not reach the option name either, with or without the mouse over the row.
    - With the list open, move the mouse over the text without clicking: the highlighted entry of the list does not change. Press Enter: the highlighted item is picked.
    - Press Tab until Favorite Weapon is selected and type `d`: the list opens and `d` goes in.
    - Press Enter to close the list, then click the text once: the list opens with the whole text selected, as with the first click. Type `d`: the text becomes `d`, and Favorite Weapon does not switch to Netherite Sword.
    - Click the text four times, then type `a` and press Backspace: both go in, without pressing an arrow key first.
    - Change Test Text String to any other text, click its text, then click its reset button: it shows `Hello World!` again.
    - In Item Blacklist, click the text of `minecraft:tnt` once: the list opens and the text is selected. Type `sto`: every letter goes in and the list narrows. Enter picks the highlighted item.
    - Click the text of `minecraft:lava_bucket` twice: the list stays open and the caret moves. Type `x`: it goes in. Backspace deletes it.
    - Click Client Preferences: its list opens. Click its text again: the list closes. Click it once more: the list opens again. Click an entry: it is picked and the list closes.
    - Click Client Preferences and pick an entry. Click it again and press Down, then Enter: the next entry is picked.
    - Open the list of Favorite Weapon and change the size of the game window: the list closes and the config screen fills the whole window. Do the same with the list of Client Preferences and with the color picker of Primary Color.
    - Click the text of Favorite Weapon, type `minecraft:bow` and change the size of the game window: the list closes, Favorite Weapon shows Bow, and Save Changes lights up. Press Undo. Click the text of Test Text String, type any text and change the size of the window without leaving the field: the text stays, the caret leaves the field, and Save Changes lights up. Press Undo. Click the text again, type `minecraft:bow`, move the mouse to another row of the option list, and turn the mouse wheel until Favorite Weapon starts to leave the list at the top or the bottom: the suggestion list closes. Scroll back: Favorite Weapon shows Bow and Save Changes is lit. Press Undo.
    - Click the text of Favorite Weapon, type `minecraft:stick` and press Escape: the list closes, the field still reads `minecraft:stick`, and Favorite Weapon does not switch to the suggestion that was highlighted. The button still reads Done, because Escape does not apply the text. Press Done without clicking anything else: the screen stays open and `favoriteWeapon` in `config.json5` is `minecraft:stick`.
    - Click the text again, type `minecraft:apple` and click an empty part of the screen outside the list: the list closes, the caret leaves the field, Favorite Weapon shows Apple with its icon, and Save Changes lights up. Press Save Changes: `favoriteWeapon` is `minecraft:apple`, the typed text, not the highlighted suggestion.
    - Right-click and middle-click the text of Favorite Weapon: the list does not open and no text is selected. Open the list with a left click and right-click a suggestion: nothing is picked. Enter and a left click on a suggestion still pick it. With the list open, right-click and middle-click the text of Favorite Weapon: the list stays open and the caret does not move.
    - Repeat the last three checks on `1.20.1-fabric`.

### 7. Adapters

- **Nodes:** `1.20.1-fabric`.
- **Steps and expected** (group "2. Built-in Type Adapters"):
  - Translucent Accent Color shows `#80FF69B4`. Typing `#40FF0000` applies a red with alpha 64. Text that is not a color turns red and is not applied.
  - Primary Color shows `#4682B4`.
  - Click the text of Primary Color: the caret shows where you clicked, and typing changes the color. Chat Highlight TextColor works the same way, and a click on the color square still opens the color picker.
  - Change Primary Color and press its reset button: it goes back to `#4682B4`.
  - In Color Palette and in Status Indicators, the remove button of an entry removes it.
  - Repeat the three checks above on `1.21.1-fabric` and `26.3-fabric`.
  - Type `#FFFF69B4` in Translucent Accent Color, open its color picker and drag fast across it while holding the mouse button: the color square stays right next to the text and does not jump left. Check it on `1.20.1-fabric`, `1.21.1-fabric` and `26.3-fabric`.
  - Typing with the color picker open, on `26.3-fabric`, `26.3-neoforge` and `1.21.1-fabric`: click the color square of Primary Color, press End, press Backspace twice, and type `11`. Both characters go in, the text ends in `11`, and the picker shows the new color. Close the picker with a click outside it, open it again from the square, and type once more: the characters still go in. Repeat with the first entry of Color Palette, the first entry of Status Indicators, and the first entry of Gradient Accent Colors in the Tooltip Entry screen (Custom Tooltips, Edit First Entry). Press Undo when done.
  - Player Profile UUID is greyed out.
  - Spawn Offset shows `0.0,1.5,0.0`. Type `1,2,3` and save: `config.json5` has `spawnOffset` with `x` 1, `y` 2, and `z` 3. Type `abc`: the value is not applied, and the log has `A Vector3f must be written as x,y,z, got 'abc'`.
  - Type `1E120,0,0` in Spawn Offset and save: nothing crashes, Spawn Offset shows its saved value again, and the log has `Invalid value for config option 'spawnOffset'`.

### 8. List element

- **Nodes:** `1.20.1-fabric`.
- **Steps and expected:**
  - In Synced Config, group "List Elements", change First Status Indicator to `gold`, and save. After reopening the screen, the first entry of Status Indicators has the same color, and so does the first `statusIndicators` entry in `config.json5`.
  - Change the first entry of Status Indicators and save. First Status Indicator follows it.
  - Change First Status Indicator and press its reset button: it goes back to `#55FF55`.
  - Shapes lists Round and Square, and First Shape shows Round: their enum has constants with a class body, and `@SharedEnumNames` gives both options the same names. Change First Shape to Square and save: the first `shapes` entry in `config.json5` is `SQUARE`, and the first entry of Shapes follows it. Check it on `1.20.1-fabric` and `26.3-neoforge`.

### 9. Enchantment Allowed Lists

- **Nodes:** `1.20.1-fabric`, `1.21.1-fabric` and `26.3-fabric` in a world; `1.21.1-neoforge` and `26.3-neoforge` from the title screen.
- **Steps:** open the tab inside a world (Mods button of the pause menu), and on the other nodes from the title screen.
- **Expected:** inside a world there is one "Allowed with <id>" list for each enchantment of the game, each one once. From the title screen in 1.21.1, 1.21.3, 26.3 and 26.4, the tab opens with no error and shows only `minecraft:mending` and `minecraft:sharpness`. In 1.20.1 it shows every enchantment from the title screen too. In `1.20.1-fabric`, press `+` on "Allowed with minecraft:mending": the new row is empty. Type `othermod:future_enchantment` in it. Press `+` again and type `Test test`: the capital T and the space do not go in, so the row reads `esttest`. Copy `mine craft:air` from anywhere and paste it into that row: nothing goes in. Press `+` once more, leave the row empty, and save. `allowed` of `minecraft:mending` in `config.json5` has `othermod:future_enchantment` and `minecraft:esttest`, without `minecraft:`, and after the save the empty row is gone. A `minecraft:` that an earlier run left in `config.json5` shows as `minecraft:`. On `26.3-fabric`, click the text of the first row of "Allowed with minecraft:mending", then click it again: typing a letter and Backspace both work, without pressing an arrow key first. Click it a third time: they still work.

### 10. Tooltip Entry screen

- **Nodes:** `1.20.1-fabric` and `1.21.1-neoforge`, plus `1.20.1-forge` and `26.3-fabric` where a step says so.
- **Steps and expected:**
  - Start with the `config.json5` of the earlier runs. If its `allowed` and `restricted` lists only hold ids, it loads without `Using defaults for invalid values in config.json5`. If an earlier run saved text that is not an id there, such as `test test: id test`, that log line names it by its path, such as `enchantmentRules.minecraft:mending.allowed[1]`, and only that id is dropped: the other ids of the list stay.
  - In Custom Tooltips, Edit First Entry opens "Tooltip Entry" with Comment / Label "Custom Legendary Item Tooltip". Each change logs `Previewing tooltip entry '<comment>'`. Save: the change is in `config.json5`, and back on the main screen the first entry shows it right away, without reopening the config screen.
  - In Custom Tooltips, Tooltip Text Lines of the first entry shows `Legendary Blade, Forged in dragon breath`, which is two lines, and its description says that commas separate the lines and double quotes keep a comma inside a line. Change it to `"Legendary Blade, Forged in dragon breath"` and save: that entry's `text` in `config.json5` has the single line `Legendary Blade, Forged in dragon breath`, and the field shows `"Legendary Blade, Forged in dragon breath"` again. Then type `"Legendary Blade` without the closing quote and save: the line does not change and the log shows `Ignoring list text`. Gradient Accent Colors of the same entry still separates its colors with plain commas.
  - In Synced Config, under "5. Unrestricted Enchanting Rules (@Nest Map)", open `minecraft:mending`: Allowed Enchantments shows `minecraft:infinity`, and its description says to separate the entries with commas. Change it to `minecraft:infinity, test test: id test, othermod:future_enchantment` and save: `allowed` of `minecraft:mending` in `config.json5` has `minecraft:infinity` and `othermod:future_enchantment`, the field shows `minecraft:infinity, othermod:future_enchantment`, and the log has `Ignoring invalid id 'test test: id test'`.
  - Add Entry opens a new default entry. Save it and go back: Custom Tooltips shows a third entry right away and the tab stays on Custom Tooltips. The entry is in `tooltipEntries` in `config.json5`.
  - Change Test Integer in Synced Config without saving. Open Edit First Entry, change Comment / Label, and save there. Go back: the main screen still shows the changed Test Integer and Save is lit. Save it. Both changes are in `config.json5`: the main screen only writes the options that changed in it, so it does not undo the entry.
  - On `26.3-fabric` and `1.20.1-fabric`, change Test Integer in Synced Config and open Visual Settings without saving: Save Changes, Cancel and Undo are on there too. Press Undo there: Test Integer goes back, and Visual Settings shows Done and Reset. Change Test Integer again, open Local Config and press Save Changes: the change is saved and the screen stays open. Done then closes it.
  - Open Edit First Entry, change Comment / Label, and save there. Back on the main screen, edit the second entry inline in Custom Tooltips and save. Both changes are in `config.json5`: the main screen only writes the entries it changed. Do the same with Add Entry: the added entry stays.
  - In Custom Tooltips, change Comment / Label of the second entry inline to `Renamed inline`. While you type, its title keeps the old comment. Save: the title becomes `#2: Renamed inline` right away and the tab stays on Custom Tooltips.
  - On `1.20.1-fabric`, in Enchantment Allowed Lists, add `minecraft:mending` to Allowed with minecraft:unbreaking and save. Without reopening the config screen, Enchantment Rules in Synced Config has a `minecraft:unbreaking` entry.
  - In Custom Tooltips, press Remove Entry at the end of the second entry. It disappears, the next entry is renumbered, the tab stays on Custom Tooltips, and Save is lit. Press Undo: the entry is back. Remove it again and press Cancel: `config.json5` still has it. Open the screen, remove it again, and save: it is gone from `config.json5`.
  - In Synced Config, under "5. Unrestricted Enchanting Rules (@Nest Map)", open the `minecraft:mending` entry, and scroll down until Test Integer is out of sight. Change Restricted Enchantments of `minecraft:mending` to `minecraft:unbreaking, minecraft:looting` and save: after the save the screen keeps the scroll, without sliding down from the top first, and the same groups are open. Type `minecraft:looting` in New Entry Key and press Add Entry: the scroll and the open groups stay, and the `minecraft:looting` entry shows up collapsed. Press Undo: they still stay. Press Remove Entry at the end of `minecraft:mending`: they stay again. Press Cancel.
  - On `1.20.1-fabric`, scroll Synced Config to the very bottom, change the last option and save: after the save the list is still at the very bottom.
  - In Synced Config, press Remove Entry at the end of `minecraft:sharpness` in Enchantment Rules and save: `enchantmentRules` in `config.json5` no longer has that key.
  - In Synced Config, under "5. Unrestricted Enchanting Rules (@Nest Map)", type `minecraft:fortune` in New Entry Key: Save stays off while you type. Press Add Entry below it. A `minecraft:fortune` entry appears first, since the map is sorted, the tab stays on Synced Config and Save is lit. Its Allowed Enchantments shows `minecraft:infinity, minecraft:mending`, and Restricted Enchantments shows `minecraft:unbreaking`. Press Undo: the entry is gone. Add it again and save: `enchantmentRules` in `config.json5` has `minecraft:fortune`, and Enchantment Allowed Lists shows "Allowed with minecraft:fortune".
  - Press Add Entry with New Entry Key empty, then with `minecraft:mending`. Nothing is added, and the log has `Key of a new 'enchantmentRules' entry must not be blank, got ''` and `Key of a new 'enchantmentRules' entry must not be in the map already, got 'minecraft:mending'`.
  - Type `MINECRAFT:MENDING` in New Entry Key and press Add Entry. Nothing is added, and the log has `Key of a new 'enchantmentRules' entry must not differ only by case from 'minecraft:mending', got 'MINECRAFT:MENDING'`.
  - In Custom Tooltips, press the Add Entry under "6. Custom Tooltip Entries (@Nest List)", not the one in Tooltip Entry Tools. A collapsed `Custom Legendary Item Tooltip` entry appears at the end, numbered one after the last entry, the tab stays on Custom Tooltips and Save is lit. Press Undo: it is gone. Add it again and save: `tooltipEntries` in `config.json5` has one more entry, with the comment `Custom Legendary Item Tooltip`.
  - Repeat the three Add Entry checks above on `1.20.1-forge` and `26.3-fabric`.
  - Use the Add Entry in Tooltip Entry Tools and save there, go back and press Undo: the added entry stays, since it was saved in its own screen.
  - Repeat the Add Entry and Remove Entry checks on `1.20.1-forge` and `26.3-fabric`.
  - In Custom Tooltips, press the Add Entry under "6. Custom Tooltip Entries (@Nest List)", open the new entry, move Background Box Opacity to another value and press the reset button of that field: it goes back to 240, the default of a new entry. Press Undo.
  - Keep a copy of `config.json5`. With nothing pending, press Remove Entry on the second entry, press the Add Entry under the list title twice, and save. Then press Reset: Custom Tooltips shows the two default entries again (`Custom Legendary Item Tooltip` and `Datapack tag test`), the tab stays on Custom Tooltips and Save Changes is lit. Enchantment Rules in Synced Config shows its two default keys, and Enchantment Allowed Lists follows them. If test 16 changed Item Or Tag or Item Only in Hand-made, a category built by hand, they show `minecraft:diamond` and `minecraft:stick` again. Press Undo: the saved entries are back. Press Reset again and save: `tooltipEntries` in `config.json5` has the two default entries. Reset also puts every other option back to its default, so put the copy of `config.json5` back afterward.
  - Remove every entry with Remove Entry and save. Custom Tooltips shows "No entries", and Edit First Entry is greyed out right away, without reopening the config screen. The Add Entry under "6. Custom Tooltip Entries (@Nest List)" is still there above "No entries"; press it and `#1: Custom Legendary Item Tooltip` appears. Delete `config.json5` afterward to get the default entries back for the next test.

### 11. Tooltips

- **Nodes:** `1.20.1-fabric`, `1.20.1-forge`, `1.21.1-neoforge` and `26.3-fabric`.
- **Steps and expected:**
  - Hover a diamond sword. Below the vanilla lines it shows "Legendary Blade" in bold gold and "Forged in dragon breath" in gold.
  - In the first entry, set Tooltip Position to TOP, turn on Italic Font and change Border Accent Color, then save. The lines move right under the item name, turn italic, and take the new color, with no restart.
  - Set Target of the first entry to `minecraft:diamond_*` and save. The log has `Skipping tooltip entry '<comment>': 'minecraft:diamond_*' is not a valid target`, and the game keeps running. Set it back to `minecraft:diamond_sword`.
  - Create a world with cheats on, then the data pack `run/<node>/saves/<world>/datapacks/tooltip_test/`:
     - `pack.mcmeta`: `{"pack": {"description": "Tooltip test", "pack_format": 15}}` in 1.20.1, `"pack_format": 48` in 1.21.1, and `{"pack": {"description": "Tooltip test", "min_format": 121, "max_format": 121}}` in 26.3, and the same with 129 in place of 121 in 26.4.
     - The tag: `data/s_lib_test_mod/tags/items/tooltip_targets.json` in 1.20.1, `data/s_lib_test_mod/tags/item/tooltip_targets.json` from 1.21 on, with `{"values": ["minecraft:stick"]}`.
  - Run `/reload`. A stick shows "Tagged by a datapack", from the entry with target `regex:#s_lib_test_mod:tooltip_.*`.
  - Change the tag to `minecraft:apple` and run `/reload`. The apple shows the line and the stick no longer does.

### 12. Sync with a dedicated server

- **Nodes:** `1.21.1-neoforge` or `26.3-neoforge`, set up as in [Dedicated server](#dedicated-server). Run the `op` and `deop` steps on both, since each one hooks a different `PlayerList` method.
- **Steps and expected:**
  - Start the client first and note Test Integer. Then set `testInt` to 42 in `run/<node>/config/s-lib_test_mod/config.json5` and start the server. The client does not read the file again, so the two sides hold different values.
  - Join the server. Synced Config shows Test Integer 42. If every option that the server controls (the ones greyed out without OP) was at its default before joining, the client log has a single `Synced config changed` line on join, with `testInt 42`. Otherwise it has two: the first with the default values, which the client uses until the server config arrives, and the second with `testInt 42`. Leave: it shows the old value again, and the file still has 42.
  - Without OP, the Synced Config options are greyed out, and their description ends with "Warning: This server does not let you edit this." Client Preferences, Server Informed Int, Local Client Toggle, Local Double, and the Custom Tooltips entries stay editable.
  - On join, the server log has `<player> sent clientPreferences 'high_performance' and serverInformedInt 100`. Change Server Informed Int and save: the line comes again with the new value.
  - Still without OP and with nothing pending, press Reset: Test Integer keeps 42 and stays greyed out, and Server Informed Int goes back to 100. Save: the client log has `Synced config changed: testInt 42`, and the server log has `<player> sent clientPreferences 'high_performance' and serverInformedInt 100`. Leave the screen and open it again: Test Integer still shows 42.
  - Close the screen and run `op <player>` in the server console. Open the screen again without leaving the server: the Synced Config options are editable, and the client log has no new `Synced config changed` line, since no value changed. Change Test Integer and save: the server writes the new value to `config.json5`, and the client log has one `Synced config changed` line with the new value.
  - Close the screen, run `deop <player>`, and open it again: the Synced Config options are greyed out with the warning again.
  - With the screen open and nothing pending, open and close any dropdown or color picker on it, then run `op <player>`: the screen reloads at once and the Synced Config options become editable. The tab, the scroll and the open groups stay as they were. Lists that were closed while greyed out, such as Color Palette, now show open, as when the screen is opened with OP.
  - With the screen open, change Test Integer and Local Client Toggle without saving, then run `deop <player>`: the screen reloads, Test Integer shows the server value again and is greyed out, and Local Client Toggle keeps its pending change, with Save lit.
  - Start a second client with another player name and join the same server, and open Synced Config on it. From the first client, with OP, change Test Integer and save: the second screen shows the new value at once, whether that player has OP or not.
  - In a singleplayer world opened to LAN (Esc, Open to LAN), the host can edit every Synced Config option, with no warning.
  - On `26.3-fabric` and `1.21.1-fabric`, open a world to LAN with commands allowed, join it from a second client with another player name, and open Synced Config on both. Change Test Integer on the second client and save: the host's screen shows the new value within a moment, without leaving the screen. Any pending change on the host stays pending.
  - On `26.3-fabric` or `26.3-neoforge`, in a singleplayer world with Allow Cheats on: Esc, World Options..., set Multiplayer to LAN and press Apply Changes. Join it from a second client with another player name and open Synced Config there: its options are greyed out with the warning. On the host, open World Options..., turn Command Access on and press Apply Changes: the guest's screen reloads at once and its Synced Config options become editable. Turn Command Access off and apply: they are greyed out with the warning again. Turn Allow Cheats off and apply: the guest's options stay greyed out, and the host's log has no error.
  - On `1.21.1-neoforge`, join the dedicated server with a vanilla 1.21.1 client and with a development client. With OP on the development client, change Test Integer and save: the development client shows the new value, the vanilla client stays connected, and the server log has no `UnsupportedOperationException`. If the server refuses the vanilla client, its message names the channel that needs the mod: it must not be `s_lib:network`.
  - Join a vanilla 1.21.1 server, with no mods, from the `1.21.1-neoforge` development client: the client enters with no error. In Synced Config the server options are greyed out, and their description ends with "Warning: This server does not have the mod, so it uses the default value."

### 13. Text in the config file

- **Nodes:** `1.20.1-fabric`.
- **Steps and expected:**
  - Close the game, rename `testString` to `legacyString` in `config.json5`, give it the value `Old value`, and start the game. Test Text String shows `Old value`, and the file has `testString` again, with no `legacyString`.
  - Set Test Text String to the Spanish word for "year" (a, n with tilde, o), paste a grinning face emoji after it, and save. In `config.json5`, `testString` shows the n with tilde and the emoji as typed, with no `\u` escapes. The field may draw the emoji as a box. Restart the game: Test Text String shows the same text.
  - Add the entry `"say \"hi\"": Hello` to Translation Aliases and save. `translationAliases` in `config.json5` has the line `"say \"hi\"": "Hello"`. Restart the game: the log has no `is not valid JSON5` line, and Translation Aliases still has the entry. Remove it and save.
  - Close the game, rename `testInt` to `TESTINT` in `config.json5`, give it the value 7 and start the game. Test Integer shows 7, the file has `"testInt": 7` and no `TESTINT`, and there is no new backup file.
  - Close the game. In `config.json5`, set `testEnum` to `"OPTION_Z"`, `chatHighlightColor` to `000080` without quotes and `playerProfileId` to `null`, and add `"OPTION_Z": 9` to `enumWeights`. Start the game: the log has `Using defaults for invalid values in config.json5` and names the four values, and a new `config_backup_<date>.json5` holds the file as you wrote it. Test Enum Option shows Option B, Chat Highlight TextColor shows `gold`, Player Profile UUID ends in `0001`, and `enumWeights` in `config.json5` keeps its other keys without `OPTION_Z`. `TestModConfigLoadTest` checks the same values without the game.

### 14. Run folder per node

- **Nodes:** two of them, for example `1.20.1-fabric` and `1.21.1-neoforge`.
- **Steps:** run both clients and change a value in each one.
- **Expected:** each node has its own `run/<node>` with its own `config/s-lib_test_mod/`, logs and saves, and a change in one node does not show up in the other.

### 15. The host informs the server

- **Nodes:** `1.20.1-fabric`, `1.21.1-neoforge` and `26.3-fabric`.
- **Steps:** start the client and open a singleplayer world without changing any option. Then change Client Preferences in Synced Config and save.
- **Expected:** right after joining, the log has `<player> sent clientPreferences '<value>' and serverInformedInt <n>` once, with no option changed. Saving the new Client Preferences logs the line again with the new value.

### 16. Hand-made category

- **Nodes:** `1.20.1-fabric`, `1.21.1-neoforge` and `26.3-fabric`.
- **Steps and expected:**
  - Open the Hand-made tab. Item Or Tag shows `minecraft:diamond` and Item Only shows `minecraft:stick`.
  - In Item Or Tag type `log`: the suggestions include tags such as `#minecraft:logs`. In Item Only type `log`: the suggestions have item ids only, with no `#` entry, no `*` and no `minecraft:*`.
  - Pick `#minecraft:logs` in Item Or Tag and save. The log has `Hand-made category saved itemOrTag '#minecraft:logs'` once.
  - Close the screen, open it three more times and save a new value each time. Each save logs the line once, never two or more.
  - Change Item Only and press Undo: the field goes back to its saved value and nothing is logged. Change it again and press Save: the line is logged once.

### 17. Weapon stats

- **Nodes:** `1.20.1-fabric`, `1.21.1-neoforge` and `26.3-fabric`, in a world with cheats on.
- **Steps:** hover a diamond sword, a netherite axe and a trident (and a mace on 1.21.1, 1.21.3, 26.3 and 26.4). Then hold the diamond sword, run `/enchant @s minecraft:sharpness 5` and hover it again.
- **Expected:**
  - Each weapon has a last line `S-Lib: <damage> attack damage, <speed> attack speed`, with the same numbers as the vanilla "When in Main Hand" lines (S-Lib shows one decimal: `7.0` for vanilla's `7`). A diamond sword shows `7.0` and `1.6`.
  - With Sharpness V, on `1.20.1-fabric` both vanilla and S-Lib show 10. On 1.21.1, 1.21.3, 26.3 and 26.4 both still show 7: from 1.21 the Sharpness bonus is not part of the tooltip.
  - Items that are not weapons, such as a stick, have no S-Lib line.

### 18. Key mapping

- **Nodes:** all 10.
- **Steps:** open Options, Controls, Key Binds, and look in the Miscellaneous category.
- **Expected:** "S-Lib Test Ping" is listed, unbound, and can be bound to a key. On Forge and NeoForge the game starts with no `IllegalStateException` about key mappings.

### 19. Inherited config

- **Nodes:** `1.20.1-fabric`.
- **Steps:** start the client once, then open `run/1.20.1-fabric/config/s-lib_test_mod/config_inherited.json5` and the Inherited Config tab.
- **Expected:** both list `upperLevel`, then `upperFlag`, then `childValue`: the options of the parent class come first, even though `childValue` sorts first by name.

### 20. Bad elements in nested lists

- **Nodes:** `1.20.1-fabric`.
- **Steps:** close the game. In `run/1.20.1-fabric/config/s-lib_test_mod/config.json5`, set `allowed` of `minecraft:mending` under `enchantmentRules` to `["minecraft:infinity", "Not An Id"]`, and add `"not a color"` at the end of `textColors` of the first entry of `tooltipEntries`. Add `null` at the end of `itemRules`, and set `name` of its first rule to `null`. Start the client.
- **Expected:** the log has `Using defaults for invalid values in config.json5` with `enchantmentRules.minecraft:mending.allowed[1]`, `tooltipEntries[0].textColors[1]`, `itemRules[0].name` and the path of the `null` rule, such as `itemRules[2]`, and a new `config_backup_<date>.json5` holds the file as you wrote it. In `config.json5`, `allowed` of `minecraft:mending` is `minecraft:infinity` alone, `textColors` of the first entry keeps its other colors, the first rule is called `New Rule` and the `null` rule is gone. In Synced Config, under "5. Unrestricted Enchanting Rules (@Nest Map)", Allowed Enchantments of `minecraft:mending` shows `minecraft:infinity`.

### 21. MixinExtras on every loader

- **Nodes:** all, `1.20.1-forge` first.
- **Steps:** start the client and open a singleplayer world.
- **Expected:** the game starts with no mixin errors, and the log has `MixinExtras wrapped initServer, started: true` when the world opens. On `1.20.1-forge`, MixinExtras comes from the S-Lib jar: a `ClassNotFoundException` for `com.llamalad7.mixinextras` means the development run does not load the jars nested in S-Lib.

### 22. Minecraft 1.21.2 and 1.21.3

- **Nodes:** `1.21.3-fabric` and `1.21.3-neoforge`, which run Minecraft 1.21.3, and a Minecraft 1.21.2 instance of each loader for the last two steps.
- **Steps and expected:**
  - Start the client: it reaches the title screen. Open the config screen: the seven tabs open, and Synced Config starts with `Client pack: loaded`.
  - Open Options, Resource Packs: `S-Lib Test Pack` is in the Selected column and cannot be moved or removed.
  - Press F3+T and open the config screen again: the label still reads `Client pack: loaded`.
  - Change Test Integer and press Save Changes, then change it again and press Undo: the screen rebuilds both times with no error, and keeps the tab and the scroll.
  - Build the jars with `./gradlew :1.21.3-fabric:build :1.21.3-neoforge:build`. Put the test mod jar and the S-Lib jar of the same node (`versions/1.21.3-<loader>/build/libs` in the S-Lib repository) in a Minecraft 1.21.2 instance, with YACL and, on Fabric, Fabric API and Mod Menu for 1.21.2: the game starts and the first two checks pass there too.
  - In a Minecraft 1.21.3 instance, use the S-Lib jar of the `1.21.4` node instead: the loader refuses to start and names the Minecraft version that jar needs.

### 23. YACL below the minimum

- **Nodes:** `1.21.1-fabric` and `1.21.1-neoforge`, and a Minecraft 26.1 instance of each loader. The 26.3 nodes cannot run this test: no YACL older than 3.9.4 was built for 26.3.
- **Steps:**
  - On the 1.21.1 nodes, set the `deps.yacl` of 1.21.1 in `stonecutter.properties.toml` to a YACL older than 3.8.0 (a 3.7.x build) and start the client. On `1.21.1-fabric`, start the dedicated server too. Put the line back afterward.
  - Put the S-Lib jar of the `26.1` node (`versions/26.1-<loader>/build/libs` in the S-Lib repository) and YACL 3.9.3 in a Minecraft 26.1 instance, with Fabric API on Fabric, and start the game.
- **Expected:** the loader stops before the title screen with a message that names YACL and the version S-Lib needs. It is not a crash with `NoSuchMethodError`. The Fabric dedicated server stops the same way, because YACL loads on both sides. On 1.21.1, with the original line the game starts, and with `-PnoYacl` it starts too. On 26.1, with YACL 3.9.7 in place of 3.9.3 the game starts, and with no YACL jar it starts too.

### 24. Search and collapsed groups after Save and Undo

- **Nodes:** `1.20.1-fabric`, `1.20.1-forge`, `1.21.1-fabric` and `26.3-fabric`.
- **Steps and expected:**
  - Type `color` in the search box of Synced Config and scroll down. Change an option and press Save Changes, then change another one and press Undo: the search text, the scroll and the open groups stay after both, and no entry of a list or a map shows up without its group title.
  - On `26.3-fabric`, with `color` typed in Synced Config, open Local Config: its search box shows `color` too and its list is filtered. Change an option and press Save Changes, then change it again and press Undo: every tab still shows `color` and is filtered by it.
  - On `1.20.1-fabric` and `1.20.1-forge`, type `test` in the search box of Synced Config, so several groups match, and collapse one of them: it disappears, as YACL does during a search. Change an option of another group and press Undo, then change it again and press Save Changes: the collapsed group stays hidden both times and the other groups stay as they were. Clear the search: every group shows, expanded.

### 25. A save that fails

- **Nodes:** `1.20.1-fabric` on Windows, from the title screen.
- **Steps:** open the config screen and change Test Integer. Without closing the game, mark `run/1.20.1-fabric/config/s-lib_test_mod/config.json5` as read-only (file properties, or `attrib +R`) and press Save Changes. Then clear the read-only mark and press Save Changes again.
- **Expected:** after the first Save the screen stays open, Test Integer still shows the new value and Save Changes is still lit. The log has `Kept the screen changes of` and no `Synced config changed` line, and the file has the old value. After the second Save the file has the new value and the log has one `Synced config changed` line.

### 26. Pattern without an inline form

- **Nodes:** `1.20.1-fabric` and `26.3-neoforge`.
- **Steps:** in Synced Config, group "2. Built-in Type Adapters", look at Literal Filter. Change another option and save. Then press Reset and save.
- **Expected:** the screen opens with no error. Literal Filter is greyed out, shows `minecraft:stone.bricks`, and its description ends with "Warning: This pattern uses LITERAL. Edit it in the config file." `literalFilter` in `config.json5` keeps its pattern and its flag after both saves.

### 27. Select dropdown and color field clicks

- **Nodes:** `1.20.1-fabric`, `1.21.1-fabric` and `26.3-fabric`.
- **Steps and expected:**
  - Set Client Preferences to `balanced` and save. Click it: the list opens with `balanced` highlighted, not the first entry.
  - With the list open, click the field again: the list closes and the value is still `balanced`. Open it and press Escape, then open it and click outside the list: the value is still `balanced` both times.
  - Right-click and middle-click Client Preferences: the list does not open. Open it with a left click and right-click an entry: nothing is picked. A left click, Enter or Space on an entry picks it. With the list open, right-click and middle-click the field: the list stays open and the value does not change.
  - Right-click and middle-click the text and the color square of Primary Color: the caret does not move and the color picker does not open. A left click still does both. With the picker open, right-click outside it: the picker closes.

### 28. LAN guests and joining a server on Fabric

- **Nodes:** `1.20.1-fabric`, `1.21.1-fabric` and `26.3-fabric`.
- **Steps and expected:**
  - Open a world to LAN with cheats allowed and join it from a second client with another player name. On the guest, change Test Integer and save: the host and any other guest show the new value, the host's `config.json5` has it, and no log has a threading error such as `ConcurrentModificationException`.
  - Start the dedicated server of the node, set up as in [Dedicated server](#dedicated-server), and join it: Synced Config shows the server's values, and no option shows "This server does not have the mod". Leave and join again: the same.

### 29. Number fields keep their decimals

- **Nodes:** `1.20.1-fabric`, `1.21.1-fabric` and `26.3-fabric`.
- **Steps:** check that `preciseDouble` is `0.12345` in `config.json5`. Open the config screen, which starts on Synced Config, and open Local Config from the tab bar without clicking any option first. Press Done. Open the screen again, open Local Config the same way, change Test Integer there and press Save Changes.
- **Expected:** Done closes the screen, because Save Changes was never lit. After the save, `preciseDouble` in `config.json5` is still `0.12345`. On the screen Precise Double reads `0.12345`, with and without focus.
- **Clicks on other options:** on the same nodes, open the config screen. In Synced Config, click Precise Double, then click Test Integer, then click an empty part of the option list, then open Local Config and come back: Precise Double still reads `0.12345`, Save Changes is never lit, and Done closes the screen.
- **A number typed and not left:** on the same nodes, open the config screen. In Synced Config, click Precise Double, press Ctrl+A, type `0.54321` and, without pressing Enter or clicking anything else, press Done. The screen stays open, `preciseDouble` in `config.json5` is `0.54321`, and Precise Double reads `0.54321`. Type `0.12345` the same way and press Done to put the value back. Press Done once more: the screen closes, and `preciseDouble` is still `0.12345`.

### 30. Map keys that differ only by case

- **Nodes:** `1.20.1-fabric`, from the title screen.
- **Steps:** in Synced Config, add the entry `GUI.confirm: Twin` to Translation Aliases, which already has `gui.confirm`, and press Save Changes. Then remove that entry and press Save Changes again.
- **Expected:** the first Save does not close the game. The screen keeps the change pending with Save Changes lit, the log has `Kept the screen changes of` with `has keys that differ only by case` and both keys, and `config.json5` does not change. After the entry is removed, Save Changes works and goes dark.

### 31. Client pack

- **Nodes:** `1.20.1-fabric`, `1.20.1-forge`, `26.3-fabric` and `26.3-neoforge`.
- **Steps:** open the config screen from the title screen. Open Options, Resource Packs. Press F3+T and open the config screen again.
- **Expected:** Synced Config starts with the label `Client pack: loaded`; without the pack it would read `Client pack: not loaded`. `S-Lib Test Pack` is in the Selected column once, and it cannot be moved or removed. After F3+T the label still reads `Client pack: loaded`.

### 32. Drawing on top of the screen

- **Nodes:** `1.20.1-fabric`, `1.21.1-neoforge`, `26.3-fabric`, `26.3-neoforge`, `26.4-fabric` and `26.4-neoforge`.
- **Steps and expected:**
  - In Custom Tooltips, press Edit First Entry and move the mouse over the Tooltip Entry screen: a crosshair in the color of Border Accent Color follows the mouse, on top of the options.
  - Type `#55FF55` in Border Accent Color: the crosshair turns green before saving. Press Undo: it goes back to the saved color.
  - Open the color picker of Border Accent Color, then close it and open the suggestion list of Target: while either one is open there is no crosshair, not even in the top left corner. Close it: the crosshair is at the mouse again.
  - Leave the mouse still and move between the options with Tab: the crosshair stays at the mouse.
  - Change Comment / Label and save, then change the size of the game window: the crosshair still follows the mouse after both. Go back to the main screen: it has no crosshair.

### 33. Minecraft 26.4 and 26.4.1

- **Nodes:** `26.4-fabric` and `26.4-neoforge`, which run Minecraft 26.4, and a Minecraft 26.4.1 instance of each loader for the last step.
- **Steps and expected:**
  - On both nodes, run the checks of sections 6, 7, 10, 11, 17, 24, 27, 29 and 31 that name `26.3-fabric` or `26.3-neoforge`: each one gives the same result as on 26.3. Sections 1, 2, 18, 21 and 32 already name the 26.4 nodes.
  - Run section 12 on `26.4-neoforge` with its dedicated server, and section 28 on `26.4-fabric`. 26.4 changed how players log in, so joining, `op`, `deop` and World Options are where a sync problem would show.
  - In Synced Config, change Test Text String to any other text, then press Tab until the reset button of Test Text String is selected and press Enter: it shows `Hello World!` again. YACL 3.9.12 is the first that lets Tab reach that button, and S-Lib has a mixin on that focus.
  - If the game hangs when you change the size of the window, as section 6 asks, repeat that step with OpenGL before blaming S-Lib: 26.4 draws with Vulkan by default, and resizing can hang it.
  - Build the jars with `./gradlew :26.4-fabric:build :26.4-neoforge:build`. Put the test mod jar and the S-Lib jar of the same node (`versions/26.4-<loader>/build/libs` in the S-Lib repository) in a Minecraft 26.4.1 instance, with YACL and, on Fabric, Fabric API and Mod Menu for 26.4.1: the game starts, the config screen opens with its eight tabs, and Synced Config starts with `Client pack: loaded`.

### 34. Curve names

- **Nodes:** `1.20.1-fabric`, `1.21.1-neoforge` and `26.4-fabric`.
- **Steps and expected:**
  - In Local Config, group "1. Primitives & Numeric Constraints", Fade Curve shows `Ease Out Cubic`. Open its list: it has 13 curves, from `Linear` to `Ease In Out Expo`, and none of them shows a constant name such as `EASE_IN_SINE`.
  - Slide Curve shows `Constant Speed`. Open its list: the first curve is `Constant Speed`, and the other 12 have the same names as in Fade Curve.
  - Pick `Ease In Quad` in Slide Curve and save: `slideCurve` in `config_local.json5` is `EASE_IN_QUAD`.
  - Switch the game language to Spanish (`es_es`) and open Local Config again: Fade Curve shows `Salida cubica`, with an accent on the u, and the other curves of both lists are in Spanish too. The first curve of Slide Curve still reads `Constant Speed`: this mod has no Spanish names, so the game uses its English one. Switch the language back.

### 35. Item Rules

- **Nodes:** `1.20.1-fabric` and `26.4-neoforge`, since 26.2 changed how screens open. The server steps use the dedicated server of `26.4-neoforge`, set up as in [Dedicated server](#dedicated-server).
- **Steps and expected:**
  - Open Item Rules. Under Test Integer there is Create Rule, then Mining in gold with `Targets: 2`, and Dangerous in red with `Targets: 1`.
  - Press Create Rule. The rule screen has no Delete Entry. Press Done without changing anything: no rule was added. Press Create Rule again, set Name to `Food` and a color, and save: Delete Entry shows up at the bottom. Go back: `Food` is the last button, with its color, and it is the last rule of `itemRules` in `config.json5`.
  - Turn Glow off in Mining: Glow Strength is greyed out right away, before saving. Clear Name and save: back in Item Rules the button reads `Unnamed`, still in gold. Put `Mining` back.
  - Change Test Integer without saving, open Dangerous, change its color, save and go back: Dangerous has the new color, Test Integer keeps the unsaved value and Save is lit. Save: both changes are in `config.json5`.
  - Create rules until the tab scrolls. Scroll to the bottom, collapse the Pending Edit group, open the last rule and go back: the tab, the scroll and the collapsed group stay as they were.
  - Open Dangerous, change its name without saving and press Delete Entry. The question names the rule. Answer No: the rule screen is back with the unsaved name. Do the same with Escape.
  - Press Delete Entry again and answer Yes: Item Rules no longer has the rule, and neither does `config.json5`.
  - In a rule, open the dropdown of a Targets row and pick an item. Go back and use the dropdown of Item Blacklist in Synced Config: it still has its suggestions.
  - On the dedicated server without OP, every button of Item Rules is greyed out, and its description ends with "Warning: This server does not let you edit this."
  - With OP, open a rule, change its name without saving, and run `deop <player>` in the server console: the options of the rule are greyed out at once.
  - Join with two clients with OP. On both, open the same rule. Delete it on the first one, then change its name on the second one and save: the list of the server does not change, the second client logs `Kept the screen changes of 'ItemRule' pending because they could not be saved`, and the game keeps running.
  - With both clients again, open the last rule on the second one and delete the first rule on the first one. Change the name of the open rule and save: only that rule has the new name.

## License

[MIT](LICENSE)
