package debris.render.screen;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.ColourUtil;
import debris.Game;
import debris.TextUtil;
import debris.assets.AudioType;
import debris.cube.Cube;
import debris.cube.CubeTag;
import debris.cube.ability.Ability;
import debris.cube.ability.AbilityMethods;
import debris.cube.ability.AbilityRegistry;
import debris.option.AbilitySimplification;
import debris.option.KeyList;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.shorts.ShortList;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public abstract class CubeScreen extends GameScreen {
    protected final GameScreen returnScreen;

    protected final short boxStartX;
    protected final short boxStartY;
    protected short boxLength;
    protected short boxHeight;
    protected short divVal;

    /**
     * I.e. If viewing cubes or abilities under LibraryScreen.
     * If view mode remains zero, will use default keyboard movement, and will assume the default cube registry for search. Otherwise, will need to
     * detail the implementations independently. However, HOME outside search always sets index to 0.
     * That's all it does by default, as CubeScreen has a lot of stuff that's useful for more than just cubes.
     **/
    protected byte viewMode = 0;

    protected int index = 0;
    protected int scroll = 0;
    protected short infoScroll = 0;
    protected List<String> lines; //Lines for infocube abilities.
    /**
     * If search is accepting input.
     */
    protected boolean search = false;
    protected String searchString = "";
    protected short searchCursor = 0;
    protected boolean searchPlayer = false;
    protected boolean searchNatural = false;
    protected boolean searchEntropy = false;
    protected boolean searchConstruct = false;
    protected byte categoryFilter = -1;

    protected final Cube[] cubeReg;
    protected final Ability[] abReg;
    protected Cube[] fCubeReg; //Filters applied.

    protected boolean showAbilityDesc = game.getSettings().simpleAbilityListCubescreens != AbilitySimplification.ALL;

    protected int audioDelay = 0;

    public CubeScreen(GameScreen returnScreen, Game game, Screen window, Cube[] cubeList) {
        super(game, window);
        this.returnScreen = returnScreen;

        this.cubeReg = cubeList;
        this.abReg =
                AbilityRegistry.getRegistry().getRegistryItems().stream().sorted(Comparator.comparing(Ability::getAlias)).toArray(Ability[]::new);

        this.boxStartX = 1;
        this.boxStartY = 1;

        keybindHelps.put("word.navigate_infobox", (l)-> String.valueOf(l.scrollLeft1)+l.scrollRight1);
        keybindHelps.put("search", (l)->String.valueOf(l.searchKey));
        keybindHelps.put("menu.cube.toggle_show_player", (l)->String.valueOf(l.togglePlayerFactionKey));
        keybindHelps.put("menu.cube.toggle_show_natural", (l)->String.valueOf(l.toggleNaturalKey));
        keybindHelps.put("menu.cube.toggle_show_entropy", (l)->String.valueOf(l.toggleEntropyKey));
        keybindHelps.put("menu.cube.toggle_show_construct", (l)->String.valueOf(l.toggleConstructKey));
        keybindHelps.put("menu.cube.toggle_show_simple_desc", (l)->String.valueOf(l.toggleSimpleDescKey));
        keybindHelps.put("menu.cube.play_sound", (l)->String.valueOf(l.playSoundKey));


    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);

        index = Math.max(0, index); //Failsafe.

        boxLength = (short)(window.getTerminalSize().getColumns()-3);
        boxHeight = (short)(window.getTerminalSize().getRows()-4);
        if(boxLength < 1 || boxHeight < 1) {return;}

        flushBox(textG, (short)(boxLength+1), (short)(boxHeight+1), boxStartX, boxStartY, backColour);

        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);

        if(audioDelay > 0) {
            audioDelay--;
        }
    }

    protected StringBuilder acquireSearchParamString() {
        StringBuilder params = new StringBuilder();

        if(categoryFilter != -1) {params.append(' ');}
        if(searchPlayer) {params.append('P');}
        if(searchNatural) {params.append('N');}
        if(searchEntropy) {params.append('E');}
        if(searchConstruct) {params.append('C');}

        return params;
    }

    protected void drawSearchParams(TextGraphics textG, int rowToDrawOn) {
        short maxLen = (short)(window.getTerminalSize().getColumns()-1);
        StringBuilder params = acquireSearchParamString();
        textG.putString(maxLen-params.length(), rowToDrawOn, params.toString());
    }

    protected void drawSearch(TextGraphics textG, short boxStartY) {
        short columns = (short)window.getTerminalSize().getColumns();
        flushBox(textG, columns, boxStartY, (short)0, boxStartY, backColour);
        textG.setBackgroundColor(backColour).setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString(0, boxStartY,
                searchString);

        char searchKey = game.getSettings().keys.searchKey;
        if(search) {
            //Add tint to cursor position if cursor is on screen.
            if(searchCursor <= columns-1) {
                char cursorChar = textG.getCharacter(searchCursor, boxStartY).getCharacter();
                textG.setBackgroundColor(TextColor.ANSI.BLACK_BRIGHT).setCharacter(searchCursor, boxStartY, cursorChar);
            }

            if(searchString.isEmpty()) { //If empty, tell player that they are currently searching.
                textG.setBackgroundColor(TextColor.ANSI.BLACK).setForegroundColor(TextColor.ANSI.BLACK_BRIGHT)
                        .putString(1, boxStartY, TextUtil.translate("menu.cube.how_to_exit_search", new char[]{searchKey}));
            }
        } else if (searchString.isEmpty()) {
            textG.setBackgroundColor(TextColor.ANSI.BLACK).setForegroundColor(TextColor.ANSI.BLACK_BRIGHT)
                    .putString(0, boxStartY, TextUtil.translate("menu.cube.how_to_search", new char[]{searchKey}));
        }

        //Reset colours and draw search params.
        textG.setBackgroundColor(backColour).setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString(0, boxStartY, searchString);
        drawSearchParams(textG, boxStartY);
    }

    protected void displayInfoCube(TextGraphics textG, Cube infoCube, short boxStartX, short boxStartY, short boxLen,
                                   short boxHeight) {
        if(boxLen < 0 || boxHeight < 0) {return;} //Do not crash.

        //Cube, hp(first line).
        writeFirstCubeInfoLine(textG, infoCube, boxStartX, boxStartY, boxLen, boxHeight);

        //Resources and factions (second line).
        writeSecondCubeInfoLine(textG, infoCube, boxStartX, boxStartY, boxLen, boxHeight);

        //Acquire and Print abilities to infobox
        printInfoCubeAbilities(infoCube, textG, boxStartX, boxStartY, boxLen, boxHeight);
    }

    protected void writeFirstCubeInfoLine(TextGraphics textG, Cube infoCube, short boxStartX, short boxStartY,
                                          short boxLen, short boxHeight) {
        TextColor tileColour = infoCube.category.mapColour;

        String tileString = infoCube.tile + (game.getSettings().opacityIcons ? (infoCube.opaque ? "×" : "∘") : "");
        textG.setForegroundColor(infoCube.opaque || !game.getSettings().opacityFade ? tileColour : ColourUtil.lightlyFadeColour(tileColour)).setBackgroundColor(backColour).putString(
                boxStartX, boxStartY, tileString); //Add tile icon.
        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).setBackgroundColor(backColour); //Reset colours.
        textG.putString(boxStartX+tileString.length()+1, boxStartY, String.format("%s  %.2f/%.2f", infoCube.alias, infoCube.getHealth(),
                infoCube.getMaxHealth()));
    }

    protected void writeSecondCubeInfoLine(TextGraphics textG, Cube infoCube, short boxStartX, short boxStartY,
                                           short boxLen, short boxHeight) {
        textG.setForegroundColor(TextColor.ANSI.WHITE).setBackgroundColor(backColour);
        String fragStr = infoCube.fragmentsToString(true);
        textG.putString(boxStartX, boxStartY+1, fragStr);
        StringBuilder factionStrBuilder = new StringBuilder();
        for(int f : infoCube.getFactions()) {
            factionStrBuilder.append(TextUtil.getFactionLetter(f));
            factionStrBuilder.append(" ");
        }
        List<String> factionStrs = TextUtil.fitText(factionStrBuilder.toString().trim(),
                (short)(boxLen-fragStr.length()-1));
        if(factionStrs.size() > 1) {
            String line0 = factionStrs.get(0);
            if(!line0.endsWith(" ")) {
                line0 = line0.substring(0, line0.lastIndexOf(" "));
            }
            factionStrs.set(0, line0.trim());
        }
        textG.putString(boxStartX+boxLen-factionStrs.get(0).length(), boxStartY+1, factionStrs.get(0));
    }

    protected void printInfoCubeAbilities(Cube infoCube, TextGraphics textG, int boxStartX, int boxStartY, int boxLen
            , int boxHeight) {
        lines = TextUtil.fitText(acquireAbilityString(infoCube).toString(), (short)(boxLen-1));
        infoScroll = (short)Math.min(infoScroll, lines.size()-1);
        ShortList abIndex;
        String toWrite;

        if(lines.size()-infoScroll > boxHeight-1) {
            for(int i = 0; i < boxHeight-2; i++) {
                toWrite = lines.get(i+infoScroll);
                textG.setForegroundColor(DISTINGUISHABLE_WHITE).putString(boxStartX, boxStartY+i+2, toWrite);

                abIndex = TextUtil.containsAbilityNameAll(toWrite, abReg);
                if(!abIndex.isEmpty()) { //Replace foreground colour of ability names in strings
                    for(int i2 = 0; i2 < abIndex.size(); i2 += 3) {
                        textG.setForegroundColor(abIndex.getShort(i2+2) == 1 ? TextColor.ANSI.CYAN_BRIGHT :
                                TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+abIndex.getShort(i2), boxStartY+i+2,
                                toWrite.substring(abIndex.getShort(i2), abIndex.getShort(i2)+abIndex.getShort(i2+1)));
                    }
                }
            }
            textG.putString(boxStartX+boxLen/2-3, boxStartY+boxHeight, "+++++");
        } else {
            for(int i = 0; i < lines.size()-infoScroll; i++) {
                toWrite = lines.get(Math.min(lines.size()-1, i+infoScroll));
                textG.setForegroundColor(DISTINGUISHABLE_WHITE).putString(boxStartX, boxStartY+i+2, toWrite);

                abIndex = TextUtil.containsAbilityNameAll(toWrite, abReg);
                if(!abIndex.isEmpty()) { //Replace foreground colour of ability names in strings
                    for(int i2 = 0; i2 < abIndex.size(); i2 += 3) {
                        textG.setForegroundColor(abIndex.getShort(i2+2) == 1 ? TextColor.ANSI.CYAN_BRIGHT :
                                TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+abIndex.getShort(i2), boxStartY+i+2,
                                toWrite.substring(abIndex.getShort(i2), abIndex.getShort(i2)+abIndex.getShort(i2+1)));
                    }
                }
            }
        }
    }

    protected StringBuilder acquireAbilityString(Cube infoCube) {
        //Ability list
        StringBuilder abStrBuilder = new StringBuilder();
        //Determine duplicates
        Object2IntLinkedOpenHashMap<Ability> abilityCounts = new Object2IntLinkedOpenHashMap<>();
        List<Ability> blacklist = new ArrayList<>(); //Duplicate abilities should share an entry.
        for(Ability ability : infoCube.getAbilities()) {
            if(blacklist.contains(ability)) {continue;}
            abilityCounts.put(ability, 1);
            for(Ability compared : infoCube.getAbilities()) {
                if(ability.getClass() == compared.getClass() && Arrays.equals(ability.customData,
                        compared.customData) && ability != compared && ability.id.equals(compared.id)) {
                    abilityCounts.put(ability, abilityCounts.getInt(ability)+1);
                    blacklist.add(compared);
                }
            }
            blacklist.add(ability);
        }
        boolean start = true;
        if(!showAbilityDesc) { //Write simple list of abilities.
            //Build the string.
            for(Object2IntMap.Entry<Ability> entry : abilityCounts.object2IntEntrySet()) {
                if(!start) {
                    abStrBuilder.append(", ");
                } else {start = false;}
                abStrBuilder.append(entry.getKey().getAlias());
                if(entry.getIntValue() != 1) {
                    abStrBuilder.append("X");
                    abStrBuilder.append(entry.getIntValue());
                }
                double[] data = entry.getKey().customData;
                if(entry.getKey().customData != null && entry.getKey().customData.length != 0) {
                    for(double d : data) {
                        abStrBuilder.append(" ");
                        abStrBuilder.append(String.valueOf(d).replaceAll("0*$", "").replaceAll("\\.$", ""));
                    }
                }

            }
        } else { //Write abilities with descriptions
            boolean simpleCommons = game.getSettings().simpleAbilityListCubescreens == AbilitySimplification.COMMON;
            //Build the string.
            for(Object2IntMap.Entry<Ability> entry : abilityCounts.object2IntEntrySet()) {
                if(!start) {
                    abStrBuilder.append("\n");
                } else {start = false;}
                if(entry.getIntValue() == 1) {
                    abStrBuilder.append(entry.getKey().getAlias());
                } else {
                    abStrBuilder.append(entry.getIntValue());
                    abStrBuilder.append("X");
                    abStrBuilder.append(entry.getKey().getAlias());
                }
                if(simpleCommons && entry.getKey().common) {
                    double[] data = entry.getKey().customData;
                    if(entry.getKey().customData != null && entry.getKey().customData.length != 0) {
                        for(double d : data) {
                            abStrBuilder.append(" ");
                            abStrBuilder.append(String.valueOf(d).replaceAll("0*$", "").replaceAll("\\.$", ""));
                        }
                    }
                } else {
                    abStrBuilder.append(": ");
                    abStrBuilder.append(entry.getKey().getDesc());
                }
            }
        }
        return abStrBuilder;
    }

    protected void drawCubeMap(TextGraphics textG, Cube[] toDraw, short boxStartX, short boxStartY, short boxLen,
                               short boxHeight) {
        Cube cur;
        //How many cubes forward the iterating will start.
        scroll = Math.max(0, Math.min((fCubeReg.length/Math.max(1,boxLen))-boxHeight,(index/Math.max(1,boxLen))-boxHeight/2)) * boxLen;
        for(int i = 0; i < (boxHeight+1)*boxLen && i < toDraw.length-scroll; i++) {
            cur = toDraw[i+scroll];
            textG.setForegroundColor(cur.opaque || !game.getSettings().opacityFade ? cur.category.mapColour :
                    ColourUtil.lightlyFadeColour(cur.category.mapColour)).setBackgroundColor(index == i+scroll ?
                    TextColor.ANSI.RED : backColour).putString(boxStartX+(i)%boxLen, boxStartY+(i)/boxLen, cur.tile);
        }
    }

    protected void doEnterKeyThings() {}
    protected void doCancelKeyThings() {}

    protected void trySound() {
        if(index < 0 || index >= fCubeReg.length) {return;}
        Cube toPlay = fCubeReg[index];
        if(game.getAudioManager().queueForcedSound(AudioType.CUBE_AMBIENT, toPlay.id+".wav") ||
                game.getAudioManager().queueForcedSound(AudioType.CUBE_CREATED, toPlay.id+".wav")) {
            audioDelay = Game.frameSecond*2;
        } else if(AbilityMethods.isAbilityContainedInCube("addon", toPlay)) {
            game.getAudioManager().queueForcedSound(AudioType.CUBE_AMBIENT, "addon_default.wav");
            audioDelay = Game.frameSecond*2;
        } else if(AbilityMethods.isAbilityContainedInCube("ordeal", toPlay)) {
            game.getAudioManager().queueForcedSound(AudioType.CUBE_CREATED, "ordeal_default.wav");
            audioDelay = Game.frameSecond*2;
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null) {
            KeyList keys = game.getSettings().keys;
            if(keyStroke.getCharacter() != null && keyStroke.getKeyType() == KeyType.Character) {
                byte diagVal = (byte)(divVal-1);
                if(viewMode == 0) { //If cubes
                    if(search && keyStroke.getCharacter() != keys.searchKey) { //Disable movement and handle keys for searching.
                        searchString =
                                (searchString.substring(0, searchCursor)+keyStroke.getCharacter()+searchString.substring(searchCursor)).toLowerCase();
                        updateCubeFilters();
                        searchCursor++;
                    }
                    if(index >= fCubeReg.length) {
                        index = Math.max(0, index-fCubeReg.length-(diagVal-(fCubeReg.length%(diagVal))));
                    } else if(index < 0) {
                        index = Math.min(fCubeReg.length-1,
                                fCubeReg.length+index+(diagVal-(fCubeReg.length%(diagVal))));
                    }
                }

                if(!search && keyStroke.getCharacter() == keys.auxEnter) {
                    keyStroke = new KeyStroke(KeyType.Enter); //Must modify the input, or it will input whatever is bound to auxEnter into the field.
                    //We don't need to call doEnterKeyThings() as a later check (in the respective subclass) for ENTER will do so if relevant.
                } else if (viewMode == 0 && !search && keyStroke.getCharacter() != keys.searchKey) {
                    if(keyStroke.getCharacter() == keys.northKey) {
                        index -= diagVal;
                        navThings0(diagVal);
                    } else if(keyStroke.getCharacter() == keys.eastKey) {
                        index++;
                        navThings0(diagVal);
                    } else if(keyStroke.getCharacter() == keys.southKey) {
                        index += diagVal;
                        navThings0(diagVal);
                    } else if(keyStroke.getCharacter() == keys.westKey) {
                        index--;
                        navThings0(diagVal);
                    } else if(keyStroke.getCharacter() == keys.northwestKey) {
                        index -= diagVal+1;
                        navThings0(diagVal);
                    } else if(keyStroke.getCharacter() == keys.northeastKey) {
                        index -= diagVal-1;
                        navThings0(diagVal);
                    } else if(keyStroke.getCharacter() == keys.southwestKey) {
                        index += diagVal-1;
                        navThings0(diagVal);
                    } else if(keyStroke.getCharacter() == keys.southeastKey) {
                        index += diagVal+1;
                        navThings0(diagVal);
                    }
                }

                if(!search && keyStroke.getCharacter() == keys.auxCancel) {
                    doCancelKeyThings();
                } else if(keyStroke.getCharacter() == keys.searchKey) { //Begin or exit search.
                    if(!search) {
                        searchString = "";
                        searchCursor = 0;
                        index = 0;
                        updateCubeFilters();
                    }
                    search = !search;
                    infoScroll = 0;
                } else if(keyStroke.getCharacter() == keys.scrollLeft1 && lines != null) { //Scroll infocube.
                    infoScroll--;
                    if(infoScroll < 0) {
                        infoScroll = (short)Math.max(0, (lines.size()-1-(boxHeight-3)));
                    }
                } else if(keyStroke.getCharacter() == keys.scrollRight1 && lines != null) { //Scroll infocube.
                    infoScroll++;
                    if(infoScroll > lines.size()-1-(boxHeight-4)) {
                        infoScroll = 0;
                    }
                } else if(keyStroke.getCharacter() == keys.togglePlayerFactionKey && !search) {
                    searchPlayer = !searchPlayer;
                    infoScroll = 0;
                    index = 0;
                    updateCubeFilters();
                } else if(keyStroke.getCharacter() == keys.toggleNaturalKey && !search) {
                    searchNatural = !searchNatural;
                    infoScroll = 0;
                    index = 0;
                    updateCubeFilters();
                } else if(keyStroke.getCharacter() == keys.toggleEntropyKey && !search) {
                    searchEntropy = !searchEntropy;
                    infoScroll = 0;
                    index = 0;
                    updateCubeFilters();
                } else if(keyStroke.getCharacter() == keys.toggleConstructKey && !search) {
                    searchConstruct = !searchConstruct;
                    infoScroll = 0;
                    index = 0;
                    updateCubeFilters();
                } else if(keyStroke.getCharacter() == keys.playSoundKey && !search && audioDelay == 0) {
                    trySound();
                } else if(keyStroke.getCharacter() == keys.toggleSimpleDescKey && !search) {
                    showAbilityDesc = !showAbilityDesc;
                } else {
                    infoScroll = 0;
                }
            } else if((keyStroke.getKeyType() == KeyType.ArrowDown ||
                    keyStroke.getKeyType() == KeyType.ArrowLeft ||
                    keyStroke.getKeyType() == KeyType.ArrowUp ||
                    keyStroke.getKeyType() == KeyType.ArrowRight ||
                    keyStroke.getKeyType() == KeyType.Home ||
                    keyStroke.getKeyType() == KeyType.End ||
                    keyStroke.getKeyType() == KeyType.Backspace)) {
                if(search) { //If searching, navigate/handle search query.
                    if(keyStroke.getKeyType() == KeyType.ArrowUp || keyStroke.getKeyType() == KeyType.End) {
                        searchCursor = (short)(searchString.length());
                    } else if(keyStroke.getKeyType() == KeyType.ArrowRight) {
                        searchCursor = (short)Math.min(searchString.length(), searchCursor+1);
                    } else if(keyStroke.getKeyType() == KeyType.ArrowDown || keyStroke.getKeyType() == KeyType.Home) {
                        searchCursor = 0;
                    } else if(keyStroke.getKeyType() == KeyType.ArrowLeft) {
                        searchCursor = (short)Math.max(0, searchCursor-1);
                    } else if(keyStroke.getKeyType() == KeyType.Backspace && searchCursor != 0) {
                        searchString =
                                searchString.substring(0, searchCursor-1)+(searchCursor == searchString.length() ?
                                        "" : searchString.substring(searchCursor));
                        if(viewMode == 0) {
                            updateCubeFilters();
                        }
                        searchCursor--;
                    }
                } else { //Navigate lists with arrows.
                    if(viewMode == 0) {
                        int diagVal = divVal-1;
                        if(keyStroke.getKeyType() == KeyType.ArrowUp) {
                            index -= diagVal;
                        } else if(keyStroke.getKeyType() == KeyType.ArrowRight) {
                            index++;
                        } else if(keyStroke.getKeyType() == KeyType.ArrowDown) {
                            index += diagVal;
                        } else if(keyStroke.getKeyType() == KeyType.ArrowLeft) {
                            index--;
                        } else if(keyStroke.getKeyType() == KeyType.End) {
                            index = fCubeReg.length-1;
                        }

                        navThings0(diagVal);
                    }

                    //Home always does what it does.
                    if(keyStroke.getKeyType() == KeyType.Home) {
                        index = 0;
                    }
                }
            }
        }
    }

    protected void navThings() {
        infoScroll = 0;
    }

    /** Only to be used in viewMode 0 or when targeting fCubeReg. **/
    protected void navThings0(int diagVal) {
        navThings();
        if(index >= fCubeReg.length) {
            index = Math.max(0, index-fCubeReg.length-(diagVal-(fCubeReg.length%(diagVal))));
        } else if(index < 0) {
            index = Math.min(fCubeReg.length-1,
                    fCubeReg.length+index+(diagVal-(fCubeReg.length%(diagVal))));
        }
    }

    protected void updateCubeFilters() {
        fCubeReg = Arrays.stream(cubeReg).filter(
                c -> (categoryFilter == -1 || c.category.ordinal() == categoryFilter)
                        && (!searchPlayer || c.getOriginalFactions().contains(0))
                        && (!searchNatural || c.getOriginalFactions().contains(1))
                        && (!searchEntropy || c.getOriginalFactions().contains(2))
                        && (!searchConstruct || c.getOriginalFactions().contains(3))
                        && (
                        c.id.toLowerCase().contains(searchString)
                                || c.alias.toLowerCase().contains(searchString)
                                || Arrays.stream(Cube.tags.getOrDefault(c.getClass(), new CubeTag[]{})).anyMatch(t ->
                                Arrays.stream(t.aliases).anyMatch(
                                        a -> a.contains(searchString)))
                                || c.getAbilities().stream().anyMatch(
                                a -> a.getAlias().toLowerCase().contains(searchString))
                )
        ).toArray(Cube[]::new);
    }

    protected void clearParamCategorySearch() {
        searchPlayer = false;
        searchNatural = false;
        searchEntropy = false;
        searchConstruct = false;
        categoryFilter = -1;
    }
}
