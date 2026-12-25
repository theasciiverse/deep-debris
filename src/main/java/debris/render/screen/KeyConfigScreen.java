package debris.render.screen;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;
import debris.option.GameSettings;
import debris.option.KeyList;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

public class KeyConfigScreen extends BaseConfigScreen {
    protected final int START = 1; //The first option is always setting all to default.
    protected int currentlySetting = -1; //If a keybind option is selected for modification, the current index to
    // modify.

    public KeyConfigScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.setting.default", (option, game2, window2, screen) -> game2.getSettings().keys = new KeyList()),
                new MenuOption("menu.auxiliary_enter", defAction()),
                new MenuOption("menu.auxiliary_cancel", defAction()),
                new MenuOption("menu.help", defAction()),
                new MenuOption("menu.library", defAction()),
                new MenuOption("menu.craft", defAction()),
                new MenuOption("gameplay.look", defAction()),
                new MenuOption("menu.fallen", defAction()),
                new MenuOption("menu.world.stats", defAction()),
                new MenuOption("gameplay.tick_world", defAction()),
                new MenuOption("gameplay.pause", defAction()),
                new MenuOption("gameplay.accelerate", defAction()),
                new MenuOption("gameplay.view_recent", defAction()),
                new MenuOption("gameplay.view_old", defAction()),
                new MenuOption("gameplay.view_rare", defAction()),
                new MenuOption("gameplay.view_common", defAction()),
                new MenuOption("gameplay.view_high_cat", defAction()),
                new MenuOption("gameplay.view_low_cat", defAction()),
                new MenuOption("gameplay.depth_inversion", defAction()),
                new MenuOption("gameplay.view_lowest_layer", defAction()),
                new MenuOption("gameplay.view_lowest_cube", defAction()),
                new MenuOption("gameplay.view_layer_one", defAction()),
                new MenuOption("gameplay.view_highest_cube", defAction()),
                new MenuOption("gameplay.view_pending_drop_loc", defAction()),
                new MenuOption("gameplay.view_last_drop_loc", defAction()),
                new MenuOption("gameplay.view_last_hit_player", defAction()),
                new MenuOption("gameplay.view_infocube", defAction()),
                new MenuOption("gameplay.switch_camera", defAction()),
                new MenuOption("gameplay.set_camera_to_player", defAction()),
                new MenuOption("gameplay.set_camera", defAction()),
                new MenuOption("gameplay.lock_infocube", defAction()),
                new MenuOption("gameplay.world_as_infocube", defAction()),
                new MenuOption("gameplay.world_as_infocube_screen", defAction()),
                new MenuOption("gameplay.player_as_infocube", defAction()),
                new MenuOption("gameplay.player_as_infocube_screen", defAction()),
                new MenuOption("gameplay.tether_as_infocube", defAction()),
                new MenuOption("gameplay.tether_as_infocube_screen", defAction()),
                new MenuOption("up", defAction()),
                new MenuOption("down", defAction()),
                new MenuOption("current_tile", defAction()),
                new MenuOption("north", defAction()),
                new MenuOption("east", defAction()),
                new MenuOption("south", defAction()),
                new MenuOption("west", defAction()),
                new MenuOption("northwest", defAction()),
                new MenuOption("northeast", defAction()),
                new MenuOption("southwest", defAction()),
                new MenuOption("southeast", defAction()),
                new MenuOption("scroll_left_1", defAction()),
                new MenuOption("scroll_right_1", defAction()),
                new MenuOption("scroll_left_2", defAction()),
                new MenuOption("scroll_right_2", defAction()),
                new MenuOption("scroll_left_3", defAction()),
                new MenuOption("scroll_right_3", defAction()),
                new MenuOption("search", defAction()),
                new MenuOption("console", defAction()),
                new MenuOption("auxiliary_attack_up", defAction()),
                new MenuOption("auxiliary_attack_down", defAction()),
                new MenuOption("hotbar_one", defAction()),
                new MenuOption("hotbar_two", defAction()),
                new MenuOption("hotbar_three", defAction()),
                new MenuOption("hotbar_four", defAction()),
                new MenuOption("menu.cube.toggle_build_factions", defAction()),
                new MenuOption("menu.cube.play_sound", defAction()),
                new MenuOption("menu.cube.toggle_show_player", defAction()),
                new MenuOption("menu.cube.toggle_show_natural", defAction()),
                new MenuOption("menu.cube.toggle_show_entropy", defAction()),
                new MenuOption("menu.cube.toggle_show_construct", defAction()),
                new MenuOption("menu.cube.toggle_show_simple_desc", defAction()),
                new MenuOption("menu.cube.toggle_show_desc", defAction()),
                new MenuOption("menu.craft.toggle_show_affordable_only", defAction()),
                new MenuOption("menu.text_screenshot", defAction())

        ));
    }

    @Override
    public void display(TextGraphics textG) { //Display current selection for each setting.
        super.display(textG);

        //Get keys
        Field[] keys = settings.keys.getClass().getFields();
        //Set up other base variables.
        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).setBackgroundColor(backColour);

        //Display current keybinds.
        short index = 0;
        MenuOption op;
        String sString;
        while(index < keys.length) {
            op = options.get(index+START);
            if(index == currentlySetting) {
                sString = TextUtil.translate("menu.input");
                writeNewValue(textG, op, sString);
            } else {
                try {
                    sString = String.valueOf((char)keys[index].get(settings.keys));
                    if(sString.equals(" ")) {sString = TextUtil.translate("menu.keys.space");}

                    if(writeNewValue(textG, op, sString) == 1) {
                        break;
                    }
                } catch(IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            index++;
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        GameSettings settings = game.getSettings();
        KeyList settingsKeys = settings.keys;
        Field[] keys;
        if(keyStroke != null) {
            if(keyStroke.getCharacter() != null && keyStroke.getKeyType() == KeyType.Character && currentlySetting != -1) {
                keys = settingsKeys.getClass().getFields();
                try {
                    keys[currentlySetting].set(settingsKeys, keyStroke.getCharacter());
                } catch(IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
                currentlySetting = -1;
            }
            if(keyStroke.getKeyType() == KeyType.Escape) {
                settings.save();
            } else if(keyStroke.getKeyType() == KeyType.Delete) { //Sets keybind to default.
                keys = settingsKeys.getClass().getFields();
                try {
                    keys[cursorIndex-1].setAccessible(true);
                    keys[cursorIndex-1].set(settingsKeys, (char)KeyList.class.getFields()[cursorIndex-1].get(new KeyList()));
                } catch(IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private static MenuOptionTrigger defAction() {
        return (a, b, c, screen) ->
                ((KeyConfigScreen)screen).currentlySetting = screen.cursorIndex-((KeyConfigScreen)screen).START;
    }
}
