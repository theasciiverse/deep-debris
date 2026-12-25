package debris.render.screen;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;
import debris.data.FileUtil;
import debris.world.GameMode;
import debris.world.World;
import debris.world.WorldModifier;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NewGameScreen extends MenuScreen {
    public GameMode mode = GameMode.SURVIVAL;
    String name;
    public String seed = "";
    public byte size = 8;
    public String lateStart = "0";
    public final Set<WorldModifier> modifiers = new HashSet<>();

    protected boolean startLoading = false;
    protected boolean loading = false;

    public NewGameScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.new_game", (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);

                    cScreen.startLoading = true;
                }),
                new MenuOption("menu.world.setting.sandbox", (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    int modeInc = cScreen.mode.ordinal()+1;
                    if(modeInc > GameMode.values().length-1) {modeInc = 0;}
                    cScreen.mode = GameMode.values()[modeInc];
                }),
                new MenuOption("menu.world.setting.seed", (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    cScreen.typing = !cScreen.typing;
                }),
                new MenuOption("menu.world.setting.area", (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    cScreen.size++;
                    if(cScreen.size > 8) {cScreen.size = 2;}
                }),
                new MenuOption("menu.world.setting.late_start", (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    cScreen.typing = !cScreen.typing;
                }),
                new MenuOption(WorldModifier.EASE.translationKey, (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    cScreen.toggleModifier(WorldModifier.EASE);
                }, "menu.world.setting.sandbox", (s,o1,o2) -> {
                    NewGameScreen s1 = (NewGameScreen)s;
                    return s1.mode != GameMode.SANDBOX_NO_FALL;
                }),
                new MenuOption(WorldModifier.TETHERCORE.translationKey, (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    cScreen.toggleModifier(WorldModifier.TETHERCORE);
                }),
                new MenuOption(WorldModifier.HUNGER.translationKey, (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    cScreen.toggleModifier(WorldModifier.HUNGER);
                }),
                new MenuOption(WorldModifier.HARDCORE.translationKey, (option, game2, window2, screen) -> {
                    NewGameScreen cScreen = ((NewGameScreen)screen);
                    cScreen.toggleModifier(WorldModifier.HARDCORE);
                }, "menu.world.setting.sandbox", (s,o1,o2) -> {
                        NewGameScreen s1 = (NewGameScreen)s;
                        boolean prerequisite = s1.mode == GameMode.SURVIVAL;
                        if(!prerequisite) {s1.modifiers.remove(WorldModifier.HARDCORE);}
                        return prerequisite;
                })
        ));
        name = TextUtil.randomSyllables(TextUtil.parseSeed(seed), 4, 17);
        toggleModifier(WorldModifier.EASE);
    }

    protected void generateWorld() {
        startLoading = false;
        loading = false;

        int startTick = lateStart.isBlank() ? 0 : Integer.parseInt(lateStart);

        int i = 0;
        while(new File(FileUtil.saveDir+"/"+name+(i == 0 ? "" : "_"+i)).exists()) {
            i++;
        }
        game.session = new World(name+(i == 0 ? "" : "_"+i), TextUtil.parseSeed(seed.isEmpty() ? name
                : seed), mode, size, startTick, 500, modifiers);
        //TODO Pool cube limit should be customizable, up to 500 cubes in a game. Not yet, though; not enough cubes exist.
        game.currentScreen = new WorldScreen(game, window, game.session);
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);

        List<String> sStrings = new ArrayList<>();
        TextColor.ANSI defaultForeground = TextColor.ANSI.WHITE_BRIGHT;
        textG.setForegroundColor(defaultForeground).setBackgroundColor(backColour);

        sStrings.add(name);
        sStrings.add(TextUtil.translate(mode.translationKey));
        sStrings.add(seed);
        sStrings.add(size+"x"+size+":"+size*size);
        sStrings.add(String.valueOf(lateStart));
        sStrings.add(TextUtil.translate("word." + modifiers.contains(WorldModifier.EASE)));
        sStrings.add(TextUtil.translate("word." + modifiers.contains(WorldModifier.TETHERCORE)));
        sStrings.add(TextUtil.translate("word." + modifiers.contains(WorldModifier.HUNGER)));
        sStrings.add(TextUtil.translate("word." + modifiers.contains(WorldModifier.HARDCORE)));

        short index = 0; //The first two entries are empty, so we start on the third.
        while(index < sStrings.size()) {
            writeNewValue(textG, options.get(index), sStrings.get(index));
            index++;
        }

        textG.setForegroundColor(defaultForeground); //Reset colour.

        if(startLoading) {
            if(loading) { //We need to call loading only after the loading indicator has rendered.
                generateWorld();
            } else {
                loading = true;
            }
        }
    }

    @Override
    protected void displayExtra(TextGraphics textG) {
        if(startLoading) {
            currentTooltip = "menu.world.loading";
        }
        super.displayExtra(textG);
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();

        if(keyStroke != null) {
            if(keyStroke.getCharacter() != null) {
                if(keyStroke.getKeyType() == KeyType.Character && typing) {
                    if(cursorIndex == 2) { //Typing seed.
                        seed += keyStroke.getCharacter();
                        name = TextUtil.randomSyllables(TextUtil.parseSeed(seed), 4, 17);
                    } else if (cursorIndex == 4 && keyStroke.getCharacter() > 47 && keyStroke.getCharacter() < 58) {
                        int tryLateStart = Integer.parseInt(lateStart+keyStroke.getCharacter());
                        if(tryLateStart > 300000) {
                            tryLateStart = 300000;
                        }
                        lateStart = String.valueOf(tryLateStart);
                    }
                }
            }
            if(keyStroke.getKeyType() == KeyType.Backspace && typing) {
                if(cursorIndex == 2 && !seed.isEmpty()) {
                    seed = seed.substring(0, seed.length()-1);
                    name = TextUtil.randomSyllables(TextUtil.parseSeed(seed), 4, 17);
                } else if (cursorIndex == 4 && !lateStart.isEmpty()) {
                    lateStart = lateStart.substring(0, lateStart.length()-1);
                }
            }
        }
    }

    protected void toggleModifier(WorldModifier mod) {
        if(modifiers.contains(mod)) {
            modifiers.remove(mod);
        } else {
            modifiers.add(mod);
        }
    }
}
