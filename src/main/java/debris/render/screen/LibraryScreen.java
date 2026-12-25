package debris.render.screen;

import com.googlecode.lanterna.Symbols;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;
import debris.assets.AudioType;
import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.ability.Ability;
import debris.option.KeyList;
import it.unimi.dsi.fastutil.shorts.ShortList;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

public class LibraryScreen extends CubeScreen {

    protected Ability[] fAbReg; //Filters applied.


    public LibraryScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window,
                CubeRegistry.getRegistry().getRegistryItems().stream().sorted(Comparator.comparing(c -> c.alias)).toArray(Cube[]::new));

        fCubeReg = cubeReg;
        fAbReg = abReg;

        keybindHelps.put("menu.library.key", (l)->"TAB");
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);

        //Draw divider line.
        textG.setBackgroundColor(backColour).setForegroundColor(TextColor.ANSI.BLUE_BRIGHT);
        textG.setCharacter(divVal, 0, Symbols.DOUBLE_LINE_T_DOWN);
        textG.setCharacter(divVal, boxStartY+boxHeight+1, Symbols.DOUBLE_LINE_T_UP);
        textG.drawLine(divVal, boxStartY, divVal, boxStartY+boxHeight,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(TextColor.ANSI.BLUE_BRIGHT));

        if(viewMode == 0) { //Cubes
            divVal = (short)(11+(boxLength-61));

            //Draw cube map.
            drawCubeMap(textG, fCubeReg, boxStartX, boxStartY, (short)(divVal-1), boxHeight);

            //Draw infoCube
            if(fCubeReg.length != 0) {
                displayInfoCube(textG, fCubeReg[index], (short)(divVal+1), boxStartY, (short)(boxLength-divVal+1),
                        boxHeight);
            }

        } else if(viewMode == 1) { //Abilities
            divVal = (short)(25+(boxLength-61));

            drawAbilityList(textG, (short)(divVal-1), boxHeight);

            //Draw infoAbility.
            if(fAbReg.length != 0) {
                drawAbilityInfo(textG, fAbReg[index], (short)(divVal+1), (short)(boxLength-divVal+1));
            }
        }

        //Draw search
        drawSearch(textG, (short)(boxStartY+boxHeight+2));
    }

    @Override
    protected void displayInfoCube(TextGraphics textG, Cube infoCube, short boxStartX, short boxStartY, short boxLen,
                                   short boxHeight) {
        super.displayInfoCube(textG, infoCube, boxStartX, boxStartY, boxLen, boxHeight);
        //Print rarity.
        textG.setForegroundColor(TextColor.ANSI.WHITE).putString(boxStartX+boxLen-String.valueOf(infoCube.baseWeight).length(), boxStartY,
                String.valueOf(infoCube.baseWeight));
    }

    protected void drawAbilityInfo(TextGraphics textG, Ability infoAbility, short boxStartX, short boxLen) {
        textG.setBackgroundColor(backColour);
        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX, boxStartY, infoAbility.getAlias());

        textG.setForegroundColor(TextColor.ANSI.WHITE);
        lines = TextUtil.fitText(infoAbility.getDesc(), (short)(boxLen-1));
        ShortList abIndex;
        String toWrite;
        for(int i = 0; i < lines.size(); i++) {
            toWrite = lines.get(i);
            textG.setForegroundColor(TextColor.ANSI.WHITE).putString(boxStartX, boxStartY+1+i, toWrite);

            abIndex = TextUtil.containsAbilityNameAll(toWrite, abReg);
            if(!abIndex.isEmpty()) { //Replace foreground colour of ability names in strings
                for(int i2 = 0; i2 < abIndex.size(); i2 += 3) {
                    textG.setForegroundColor(abIndex.getShort(i2+2) == 1 ? TextColor.ANSI.CYAN_BRIGHT :
                            TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+abIndex.getShort(i2), boxStartY+i+1,
                            toWrite.substring(abIndex.getShort(i2), abIndex.getShort(i2)+abIndex.getShort(i2+1)));
                }
            }
        }
    }

    protected void drawAbilityList(TextGraphics textG, short boxLen, short boxHeight) {
        if(boxLen < 0 || boxHeight < 0) {return;} //Do not crash.

        Ability cur;
        String alias;
        scroll = Math.max(0, Math.min(fAbReg.length-boxHeight, index-boxHeight/2));
        for(int i = scroll; i < boxStartY+boxHeight+scroll && i < fAbReg.length; i++) {
            cur = fAbReg[i];
            alias = cur.getAlias();
            textG.setForegroundColor(cur.isPlayerRemovable() ? cur.isSpecial() ? TextColor.ANSI.CYAN_BRIGHT :
                            TextColor.ANSI.WHITE_BRIGHT : cur.isSpecial() ? TextColor.ANSI.CYAN : DISTINGUISHABLE_WHITE)
                    .setBackgroundColor(index == i ? TextColor.ANSI.RED : backColour)
                    .putString(boxStartX, boxStartX+i-scroll, alias.substring(0, Math.min(boxLen, alias.length())));
        }
    }

    @Override
    protected void doEnterKeyThings() {
        super.doEnterKeyThings();
        if(!search) {
            searchString = "";
            index = 0;
            updateCubeFilters();
        }
        searchCursor = 0;
        infoScroll = 0;
        search = !search;
    }

    @Override
    protected void doCancelKeyThings() {
        super.doCancelKeyThings();
        if(viewMode == 0 && (search || Arrays.compare(Arrays.stream(cubeReg).map(a -> a.id).toArray(String[]::new),
                Arrays.stream(fCubeReg).map(a -> a.id).toArray(String[]::new)) != 0)) {
            clearParamCategorySearch();
            fCubeReg = cubeReg;
            search = false;
            searchString = "";
            searchCursor = 0;
            infoScroll = 0;
        } else if(viewMode == 1 && (search || Arrays.compare(Arrays.stream(abReg).map(a -> a.id).toArray(String[]::new),
                Arrays.stream(fAbReg).map(a -> a.id).toArray(String[]::new)) != 0)) {
            fAbReg = abReg;
            search = false;
            searchString = "";
            searchCursor = 0;
            infoScroll = 0;
        } else {
            game.currentScreen = returnScreen;
        }
    }

    @Override
    protected void trySound() {
        if(viewMode == 0) {
            super.trySound();
        } else if(viewMode == 1) {
            if(index < 0 || index >= fAbReg.length) {return;}
            Ability toPlay = fAbReg[index];
            if(game.getAudioManager().queueForcedSound(AudioType.ABILITY, toPlay.id+".wav")) {
                audioDelay = Game.frameSecond;
            }
        }
    }

    @Override
    protected void updateCubeFilters() {
        if(viewMode == 0) {
            super.updateCubeFilters();
        } else if(viewMode == 1) {
            fAbReg = Arrays.stream(abReg).filter(
                    a -> a.id.toLowerCase().contains(searchString) || a.getAlias().toLowerCase().contains(searchString) || a.getDesc().contains(
                            searchString)).toArray(Ability[]::new);
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null) {
            KeyList keys = game.getSettings().keys;
            if(keyStroke.getCharacter() != null && keyStroke.getKeyType() == KeyType.Character) {
                if(viewMode == 1) { //If abilities.
                    if(search && keyStroke.getCharacter() != keys.searchKey) { //Disable movement and handle keys for
                        // searching.
                        searchString =
                                (searchString.substring(0, searchCursor)+keyStroke.getCharacter()+searchString.substring(searchCursor)).toLowerCase();
                        updateCubeFilters();
                        searchCursor++;
                    } else { //Ability navigation.
                        if(keyStroke.getCharacter() == keys.northKey) {
                            index--;
                            navThings();
                        } else if(keyStroke.getCharacter() == keys.eastKey) {
                            index++;
                            navThings();
                        } else if(keyStroke.getCharacter() == keys.southKey) {
                            index++;
                            navThings();
                        } else if(keyStroke.getCharacter() == keys.westKey) {
                            index--;
                            navThings();
                        }
                    }
                    if(index >= fAbReg.length) {
                        index = 0;
                    } else if(index < 0) {
                        index = fAbReg.length-1;
                    }
                }
            } else if(keyStroke.getKeyType() == KeyType.Tab) {
                viewMode++;

                index = 0;
                scroll = 0;
                clearParamCategorySearch();
                fCubeReg = cubeReg;
                fAbReg = abReg;
                infoScroll = 0;
                search = false;
                searchString = "";
                if(viewMode > 1) {
                    viewMode = 0;
                }
            } else if(keyStroke.getKeyType() == KeyType.Escape) {
                doCancelKeyThings();
            } else if(keyStroke.getKeyType() == KeyType.Enter) { //Begin or exit search.
                doEnterKeyThings();
            } else if((keyStroke.getKeyType() == KeyType.ArrowDown ||
                    keyStroke.getKeyType() == KeyType.ArrowLeft ||
                    keyStroke.getKeyType() == KeyType.ArrowUp ||
                    keyStroke.getKeyType() == KeyType.ArrowRight ||
                    keyStroke.getKeyType() == KeyType.Home ||
                    keyStroke.getKeyType() == KeyType.End ||
                    keyStroke.getKeyType() == KeyType.Backspace)) {
                if(search) { //If searching, navigate/handle search query.
                    if(keyStroke.getKeyType() == KeyType.Backspace && searchCursor != 0) {
                        //Parent class handles the actual effects of backspacing, so all that's left is to update the ability registry if viewMode 1.
                        if(viewMode == 1) {
                            fAbReg = Arrays.stream(abReg).filter(
                                    c -> c.id.toLowerCase().contains(searchString)
                                            || c.getAlias().toLowerCase().contains(searchString)
                                            || c.getDesc().toLowerCase().contains(searchString)).toArray(Ability[]::new);
                        }
                    }
                } else if(viewMode == 1) { //Ability navigation (arrows)
                    if(keyStroke.getKeyType() == KeyType.ArrowUp) {
                        index--;
                    } else if(keyStroke.getKeyType() == KeyType.ArrowRight) {
                        index++;
                    } else if(keyStroke.getKeyType() == KeyType.ArrowDown) {
                        index++;
                    } else if(keyStroke.getKeyType() == KeyType.ArrowLeft) {
                        index--;
                    } else if(keyStroke.getKeyType() == KeyType.End) {
                        index = fAbReg.length-1;
                    }

                    navThings();

                    if(index >= fAbReg.length) {
                        index = 0;
                    } else if(index < 0) {
                        index = fAbReg.length-1;
                    }
                }
            }
        }
    }
}
