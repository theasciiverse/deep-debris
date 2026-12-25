package debris.render.screen;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;
import debris.option.AbilitySimplification;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ConfigScreen extends BaseConfigScreen {
    boolean confirmResetDefault = false;

    public ConfigScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.setting.accessibility", (option, game2, window2, screen) -> {
                    try {
                        game2.getSettings().save();
                    } catch(IOException e) {
                        throw new RuntimeException(e);
                    }
                    game2.currentScreen = new AccessibilityConfigScreen(screen, game2, window2);
                }),
                new MenuOption("menu.setting.keys", (option, game2, window2, screen) -> {
                    try {
                        game2.getSettings().save();
                    } catch(IOException e) {
                        throw new RuntimeException(e);
                    }
                    game2.currentScreen = new KeyConfigScreen(screen, game2, window2);
                }),
                new MenuOption("menu.setting.audio", (option, game2, window2, screen) -> {
                    try {
                        game2.getSettings().save();
                    } catch(IOException e) {
                        throw new RuntimeException(e);
                    }
                    game2.currentScreen = new AudioConfigScreen(screen, game2, window2);
                }),
                new MenuOption("menu.setting.performance", (option, game2, window2, screen) -> {
                    try {
                        game2.getSettings().save();
                    } catch(IOException e) {
                        throw new RuntimeException(e);
                    }
                    game2.currentScreen = new PerformanceConfigScreen(screen, game2, window2);
                }),
                new MenuOption("menu.setting.network", (option, game2, window2, screen) -> {
                    try {
                        game2.getSettings().save();
                    } catch(IOException e) {
                        throw new RuntimeException(e);
                    }
                    game2.currentScreen = new NetworkConfigScreen(screen, game2, window2);
                }),
                new MenuOption("menu.setting.default_all", (option, game2, window2, screen) -> {
                    ConfigScreen thisScreen = (ConfigScreen)screen;
                    if(thisScreen.confirmResetDefault) {
                        try {
                            thisScreen.settings.reset();
                            thisScreen.confirmResetDefault = false;
                        } catch(IOException e) {
                            throw new RuntimeException(e);
                        }
                    } else {thisScreen.confirmResetDefault = true;}
                }),
                new MenuOption("menu.setting.simple_abilities", (option, game2, window2, screen) -> {
                    AbilitySimplification[] modes = AbilitySimplification.values();
                    int maxOrdinal = modes.length-1;
                    int currentOrdinal = game2.getSettings().simpleAbilityList.ordinal();
                    currentOrdinal++;
                    if(currentOrdinal > maxOrdinal) {currentOrdinal = 0;}
                    game2.getSettings().simpleAbilityList = modes[currentOrdinal];
                }),
                new MenuOption("menu.setting.simple_cubescreen_abilities", (option, game2, window2, screen) -> {
                    AbilitySimplification[] modes = AbilitySimplification.values();
                    int maxOrdinal = modes.length-1;
                    int currentOrdinal = game2.getSettings().simpleAbilityListCubescreens.ordinal();
                    currentOrdinal++;
                    if(currentOrdinal > maxOrdinal) {currentOrdinal = 0;}
                    game2.getSettings().simpleAbilityListCubescreens = modes[currentOrdinal];
                }),
                new MenuOption("menu.setting.notation", (option, game2, window2, screen) -> {
                    game2.getSettings().notation = !game2.getSettings().notation;
                }),
                new MenuOption("menu.setting.autosave", (option, game2, window2, screen) -> {
                    game2.getSettings().autosave = !game2.getSettings().autosave;
                }),
                new MenuOption("menu.setting.merge_autosave", (option, game2, window2, screen) -> {
                    game2.getSettings().mergeAutosave = !game2.getSettings().mergeAutosave;
                }, "menu.setting.autosave", (s, o, o2)-> game.getSettings().autosave),
                new MenuOption("menu.setting.shift_attacks", (option, game2, window2, screen) -> {
                    game2.getSettings().shiftIsAttackModifier = !game2.getSettings().shiftIsAttackModifier;
                })
        ));
    }

    @Override
    public void display(TextGraphics textG) { //Display current selection for each setting.
        super.display(textG);
        List<String> sStrings = new ArrayList<>();

        sStrings.add(confirmResetDefault ? TextUtil.translate("menu.confirm_enter") : "");
        sStrings.add(TextUtil.translate(settings.simpleAbilityList.translationKey));
        sStrings.add(TextUtil.translate(settings.simpleAbilityListCubescreens.translationKey));
        sStrings.add(TextUtil.translate("word."+settings.notation));
        sStrings.add(TextUtil.translate("word."+settings.autosave));
        sStrings.add(settings.mergeAutosave ? TextUtil.translate("menu.setting.autosave.merge") :
                TextUtil.translate("menu.setting.autosave.backup"));
        sStrings.add(TextUtil.translate("word."+settings.shiftIsAttackModifier));

        short start = 5; //The first few entries are empty, so we start later.
        short index = 0;
        while(index < sStrings.size()) {
            if(writeNewValue(textG, options.get(index+start), sStrings.get(index))==1) {break;}
            index++;
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null && keyStroke.getKeyType() == KeyType.Escape) {
            game.getSettings().save();
        } else if(keyStroke != null && keyStroke.getKeyType() != KeyType.Enter) {
            confirmResetDefault = false;
        }
    }
}
