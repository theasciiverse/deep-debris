package debris.render.screen;

import com.googlecode.lanterna.Symbols;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.ColourUtil;
import debris.Game;
import debris.TextUtil;
import debris.assets.AudioType;
import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.CubeTag;
import debris.option.KeyList;
import debris.world.PlayerReference;
import debris.world.World;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class CraftScreen extends CubeScreen {
    private final PlayerReference pRef; //TODO This will probably need to be sent back to server and verified if networking becomes a thing?
    private final World world;
    private Cube[] replicated;
    private Cube[] unreplicated;

    private boolean searchAffordable = false;

    private int categoryMode = 0; //0 - replicated, 1 - unlockable, 2 - all

    private final Int2ObjectMap<Cube> hotbar;

    private int flashFragments = 0;
    private int flashWisdom = 0;

    public CraftScreen(WorldScreen returnScreen, Game game, Screen window, World world) {
        super(returnScreen, game, window,
                Arrays.stream(world.getCraftable().stream().map(o -> CubeRegistry.getRegistry().fromId(o)).toArray(Cube[]::new)).sorted(
                        Comparator.comparing(c -> c.alias)).toArray(Cube[]::new));

        this.world = world;
        long clientId = game.getSettings().clientId;
        this.pRef = world.players.get(clientId);

        this.replicated = pRef.replicated.stream().map(o -> CubeRegistry.getRegistry().fromId(o)).toArray(Cube[]::new);
        this.unreplicated = Arrays.stream(cubeReg).filter(o -> !pRef.replicated.contains(o.id)).toArray(Cube[]::new);

        fCubeReg = replicated; //Replicated, as screen begins in viewMode 0.

        this.hotbar = returnScreen.hotbar;

        keybindHelps.put("menu.craft.key", (l)->"TAB");
        keybindHelps.put("menu.craft.toggle_show_affordable_only", (l)->String.valueOf(l.toggleAffordableOnly));
        keybindHelps.put("menu.craft.assign_hotbar",l->String.valueOf(l.hot1)+l.hot2+l.hot3+l.hot4);
        keybindHelps.put("menu.cube.toggle_build_factions", l->String.valueOf(l.toggleBuildFactionsKey));
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG); //Flushes box and sets foreground colour to bright white.

        divVal = (short)(11+(boxLength-61));

        //Draw divider line.
        textG.setBackgroundColor(backColour).setForegroundColor(TextColor.ANSI.BLUE_BRIGHT);
        textG.setCharacter(divVal, 0, Symbols.DOUBLE_LINE_T_DOWN);
        textG.setCharacter(divVal, boxStartY+boxHeight+1, Symbols.DOUBLE_LINE_T_UP);
        textG.drawLine(divVal, boxStartY, divVal, boxStartY+boxHeight,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(TextColor.ANSI.BLUE_BRIGHT));

        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);
        String build = TextUtil.translate("menu.craft.build");
        String replicate = TextUtil.translate("menu.craft.replicate");
        String probe = TextUtil.translate("menu.craft.probe");
        textG.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT);
        if(categoryMode == 0) {
            textG.putString((int)((window.getTerminalSize().getColumns()-probe.length())*0.2), 0, probe);
            textG.putString((int)((window.getTerminalSize().getColumns()-replicate.length())*0.8), 0, replicate);
            textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString((window.getTerminalSize().getColumns()-build.length())/2, 0, build);
        } else if(categoryMode == 1) {
            textG.putString((int)((window.getTerminalSize().getColumns()-build.length())*0.2), 0, build);
            textG.putString((int)((window.getTerminalSize().getColumns()-probe.length())*0.8), 0, probe);
            textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString((window.getTerminalSize().getColumns()-replicate.length())/2, 0, replicate);
        } else if(categoryMode == 2) {
            textG.putString((int)((window.getTerminalSize().getColumns()-replicate.length())*0.2), 0, replicate);
            textG.putString((int)((window.getTerminalSize().getColumns()-build.length())*0.8), 0, build);
            textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString((window.getTerminalSize().getColumns()-probe.length())/2, 0, probe);
        }
        if(fCubeReg.length > 0) {
            drawCubeMap(textG, fCubeReg, boxStartX, boxStartY, (short)(divVal-1), boxHeight);
            displayInfoCube(textG, fCubeReg[index], (short)(divVal+1), boxStartY, (short)(boxLength-divVal+1),
                    boxHeight);
        } else if (boxLength>0 && boxHeight>0){
            List<String> lines;
            if(categoryMode == 0) {
                lines = TextUtil.fitText(TextUtil.translate("menu.craft.clear_or_replicate"), (short)(boxLength-divVal+1));
            } else if (categoryMode == 1){
                lines = TextUtil.fitText(TextUtil.translate("menu.craft.clear_or_wait"), (short)(boxLength-divVal+1));
            } else if (categoryMode == 2){
                lines = TextUtil.fitText(TextUtil.translate("menu.craft.clear_or_wait_probe"), (short)(boxLength-divVal+1));
            } else {lines = new ArrayList<>();}
            for(int i = 0; i < lines.size(); i++) {
                textG.putString(divVal+1, boxStartY+i, lines.get(i));
            }
        }

        //Draw currency.
        drawSearch(textG, (short)(window.getTerminalSize().getRows()-1));
        drawExtra(textG);
    }

    @Override
    protected StringBuilder acquireSearchParamString() {
        StringBuilder params = super.acquireSearchParamString();
        if(searchAffordable) {params.append('$');}
        return params;
    }

    @Override
    protected void drawSearchParams(TextGraphics textG, int rowToDrawOn) {
        int scoreLength = world.playerFromId(game.getSettings().clientId).fragmentsToString(true).length(); //Fragments
        int score2Length = ((int)world.players.get(game.getSettings().clientId).wisdom+"W").length(); //Wisdom

        short maxLen = (short)(window.getTerminalSize().getColumns()-1);
        StringBuilder params = acquireSearchParamString();
        textG.putString(maxLen-params.length()-scoreLength-score2Length-3, rowToDrawOn, params.toString());
    }

    private void drawExtra(TextGraphics textG) {
        String score = world.playerFromId(game.getSettings().clientId).fragmentsToString(true); //Fragments
        String score2 = (int)world.players.get(game.getSettings().clientId).wisdom+"W"; //Fallen cubes.
        short startX = (short)(window.getTerminalSize().getColumns()-1-(score.length()+score2.length()+1));
        short startY = (short)(window.getTerminalSize().getRows()-1);
        short maxLen = (short)(window.getTerminalSize().getColumns()-1);

        flushBox(textG, (short)(window.getTerminalSize().getColumns()-startX), (short)1, startX, startY, backColour);

        //Draw wisdom and fragments.
        textG.setBackgroundColor(backColour).setForegroundColor(flashFragments > 0 ? TextColor.ANSI.RED_BRIGHT : TextColor.ANSI.WHITE_BRIGHT).putString(maxLen-score.length(), startY, score)
                .setForegroundColor(flashWisdom > 0 ? TextColor.ANSI.RED_BRIGHT : TextColor.ANSI.WHITE_BRIGHT).putString(maxLen-score.length()-score2.length()-2, startY, score2);
        if(flashFragments > 0) {flashFragments--;}
        if(flashWisdom > 0) {flashWisdom--;}
    }

    @Override
    protected void displayInfoCube(TextGraphics textG, Cube infoCube, short boxStartX, short boxStartY, short boxLen,
                                   short boxHeight) {
        super.displayInfoCube(textG, infoCube, boxStartX, boxStartY, boxLen, boxHeight);
        //Print rarity (as cost)
        String cost = getUnlockCost(fCubeReg[index]) + "W";
        textG.setForegroundColor(canAffordUnlock(fCubeReg[index]) && !pRef.replicated.contains(fCubeReg[index].id) ?
                TextColor.ANSI.WHITE_BRIGHT : DISTINGUISHABLE_WHITE).putString(boxStartX+boxLen-cost.length(),
                boxStartY, cost);
    }

    @Override
    protected void writeSecondCubeInfoLine(TextGraphics textG, Cube infoCube, short boxStartX, short boxStartY,
                                           short boxLen, short boxHeight) {
        textG.setForegroundColor(TextColor.ANSI.WHITE).setBackgroundColor(backColour);
        String fragStr = infoCube.fragmentsToString(true);
        textG.putString(boxStartX, boxStartY+1, fragStr);
        if(((WorldScreen)returnScreen).inheritOriginalFaction) {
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
    }

    @Override
    protected void drawCubeMap(TextGraphics textG, Cube[] toDraw, short boxStartX, short boxStartY, short boxLen,
                               short boxHeight) {
        Cube cur;
        TextColor tileBackColour;

        index = Math.min(Math.max(0, index), fCubeReg.length-1);
        //How many cubes forward the iterating will start.
        scroll = Math.max(0, Math.min((fCubeReg.length/Math.max(1,boxLen))-boxHeight,(index/Math.max(1,boxLen))-boxHeight/2)) * boxLen;

        for(int i = 0; i < (boxHeight+1)*boxLen && i < toDraw.length-scroll; i++) {
            int finalI = i+scroll;
            cur = toDraw[finalI];
            if(index == finalI) {
                tileBackColour = Arrays.stream(unreplicated).anyMatch(o -> fCubeReg[index] == o) ?
                        ColourUtil.fadeColour(TextColor.ANSI.RED) : TextColor.ANSI.RED;
            } else {
                if((categoryMode == 0 || categoryMode == 2) && hotbar.values().stream().anyMatch(o -> o.id.equals(toDraw[finalI].id))) {
                    tileBackColour = TextColor.ANSI.YELLOW;
                } else {
                    tileBackColour = Arrays.stream(unreplicated).anyMatch(o -> fCubeReg[finalI] == o) ?
                            TextColor.ANSI.BLACK_BRIGHT : backColour;
                }
            }

            textG.setForegroundColor(cur.opaque ? cur.category.mapColour :
                    ColourUtil.lightlyFadeColour(cur.category.mapColour)).setBackgroundColor(tileBackColour).putString(boxStartX+(i)%boxLen,
                    boxStartY+(i)/boxLen, cur.tile);
        }
    }

    @Override
    protected void doEnterKeyThings() {
        super.doEnterKeyThings();
        if(search) {
            search = false;
            searchCursor = 0;
            infoScroll = 0;
        } else if (index < fCubeReg.length && index > -1) {
            Cube toBuy = fCubeReg[index];

            if(!((WorldScreen)returnScreen).inheritOriginalFaction) { //This is a cosmetic change. When the cube
                // is actually built, a new instance of it is created.
                toBuy.eraseFactionData();
            }

            if(Arrays.stream(replicated).anyMatch(o -> o.id.equals(toBuy.id))) { //If placing into world.
                if(world.gameMode.ordinal() > 0 || world.canAfford(game.getSettings().clientId, toBuy)) {
                    ((WorldScreen)returnScreen).building = fCubeReg[index];
                    game.currentScreen = returnScreen;
                } else {
                    flashFragments = game.getFps()/2; //Blink fragments for half a second
                    game.getAudioManager().queueSound("invalid.wav", AudioType.MENU);
                }
            } else if(world.gameMode.ordinal() > 0 || canAffordUnlock(toBuy)) { //If unlocking.
                deductUnlock(toBuy);
                pRef.replicated.add(fCubeReg[index].id);
                this.replicated =
                        pRef.replicated.stream().map(o -> CubeRegistry.getRegistry().fromId(o)).toArray(Cube[]::new);
                this.unreplicated =
                        Arrays.stream(cubeReg).filter(o -> !pRef.replicated.contains(o.id)).toArray(Cube[]::new);
                updateCubeFilters();
            } else { //Unlocking failed.
                game.getAudioManager().queueSound("invalid.wav", AudioType.MENU);
                flashWisdom = game.getFps()/2;
            }
        }
    }

    @Override
    protected void doCancelKeyThings() {
        super.doCancelKeyThings();
        if(search) {
            search = false;
            searchString = "";
            infoScroll = 0;
            index = 0;
            searchCursor = 0;
        } else {
            game.currentScreen = returnScreen;
        }
    }

    private void doHotbarThings(int hotbarIndex) {
        if(!search && index > -1 && index < fCubeReg.length) {
            if(Arrays.stream(replicated).anyMatch(o -> o.id.equals(fCubeReg[index].id))) {
                hotbar.put(hotbarIndex, fCubeReg[index]);
            }
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null) {
            KeyList keys = game.getSettings().keys;
            if(keyStroke.getCharacter() != null && keyStroke.getKeyType() == KeyType.Character) {
                if(keyStroke.getCharacter() == keys.hot1) {
                    doHotbarThings(1);
                } else if(keyStroke.getCharacter() == keys.hot2) {
                    doHotbarThings(2);
                } else if(keyStroke.getCharacter() == keys.hot3) {
                    doHotbarThings(3);
                } else if(keyStroke.getCharacter() == keys.hot4) {
                    doHotbarThings(4);
                } else if(keyStroke.getCharacter() == keys.toggleBuildFactionsKey && world.gameMode.ordinal() > 0) {
                    ((WorldScreen)returnScreen).inheritOriginalFaction =
                            !((WorldScreen)returnScreen).inheritOriginalFaction;
                } else if(keyStroke.getCharacter() == keys.toggleAffordableOnly && !search) {
                    searchAffordable = !searchAffordable;
                    infoScroll = 0;
                    index = 0;
                    updateCubeFilters();
                }
            }
            if(keyStroke.getKeyType() == KeyType.Tab) {
                search = false;
                searchString = "";
                infoScroll = 0;
                index = 0;
                searchCursor = 0;
                clearParamCategorySearch();

                categoryMode++;
                if(categoryMode > 2) {categoryMode = 0;}
                if(categoryMode == 0) {
                    fCubeReg = replicated;
                } else if(categoryMode == 1) {
                    fCubeReg = unreplicated;
                } else if(categoryMode == 2) {
                    fCubeReg = cubeReg;
                }
            } else if(keyStroke.getKeyType() == KeyType.Escape) {
                doCancelKeyThings();
            } else if(keyStroke.getKeyType() == KeyType.Enter) {
                doEnterKeyThings();
            }
        }
    }

    @Override
    protected void updateCubeFilters() {
        fCubeReg = Arrays.stream(categoryMode == 0 ? replicated : categoryMode == 1 ? unreplicated : cubeReg).filter(
                c -> (!searchAffordable || (categoryMode == 1 ? canAffordUnlock(c) : world.canAfford(game.getSettings().clientId, c)))
                        && (!searchPlayer || c.getOriginalFactions().contains(0))
                        && (!searchNatural || c.getOriginalFactions().contains(1))
                        && (!searchEntropy || c.getOriginalFactions().contains(2))
                        && (!searchConstruct || c.getOriginalFactions().contains(3))
                        && (
                        c.id.toLowerCase().contains(searchString)
                                || Arrays.stream(Cube.tags.getOrDefault(c.getClass(), new CubeTag[]{})).anyMatch(t ->
                                Arrays.stream(t.aliases).anyMatch(a ->
                                        a.contains(searchString)))
                                || c.alias.toLowerCase().contains(searchString)
                                || c.getAbilities().stream().anyMatch(
                                a -> a.getAlias().toLowerCase().contains(searchString))
                )
        ).toArray(Cube[]::new);
    }

    /**
     * Returns the usual wisdom cost to enable a cube for building on the map, according to its category and rarity.
     * VOLATILE and CRAFTONLY are the inverse of their rarity/base weight, while other categories determine wisdom price
     * by this inverse divided by the maximum of one and (6-(ordinal-1)*2). The minimum wisdom cost for any cube is 10.
     * @param toBuy The cube in which the wisdom cost is calculated.
     * @return The wisdom requirement to unlock the provided cube for building.
     */
    private int getUnlockCost(Cube toBuy) {
        return Math.max(10, toBuy.category.ordinal() > 3 ? Byte.MAX_VALUE-toBuy.baseWeight : (Byte.MAX_VALUE-toBuy.baseWeight)/(Math.max(1,
                6-(toBuy.category.ordinal()-1)*2)));
    }

    private boolean canAffordUnlock(Cube toBuy) {
        return pRef.wisdom >= getUnlockCost(toBuy);
    }

    private void deductUnlock(Cube toBuy) {
        if(toBuy.category.ordinal() > 3) {
            pRef.wisdom -= (127-toBuy.baseWeight);
        } else {
            pRef.wisdom -= getUnlockCost(toBuy);
        }
    }

    @Override
    protected void clearParamCategorySearch() {
        super.clearParamCategorySearch();
        searchAffordable = false;
    }
}
