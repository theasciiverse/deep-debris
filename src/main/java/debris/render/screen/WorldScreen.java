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
import debris.assets.AudioManager;
import debris.assets.AudioType;
import debris.command.CommandRegistry;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;
import debris.cube.content.Player;
import debris.data.FileUtil;
import debris.option.AbilitySimplification;
import debris.option.GameSettings;
import debris.option.KeyList;
import debris.world.*;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.*;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class WorldScreen extends GameScreen {
    private final GameSettings gameSettings;
    private final long clientId;

    public boolean consoleEnabled = false;
    public String consoleString = "";
    public int consoleCursor = 0;
    public final List<String> commandHistory = new ArrayList<>();
    public int consoleHistoryIndex = -1;
    public boolean commandSeemsValid = false;

    private final World world;
    private final TextColor borderColour = TextColor.ANSI.BLUE_BRIGHT;
    private final TextColor mapBorderColour = TextColor.ANSI.YELLOW_BRIGHT;
    private final TextColor mapBorderColour2 = TextColor.ANSI.YELLOW;
    private final TextColor infoBoxBorderColour = TextColor.ANSI.BLUE;
    private final TextColor layerBelowBackColour = new TextColor.RGB(40, 40, 40);

    private final char[] depthChars = new char[]{'₀', '₁', '₂', '₃', '₄', '₅', '₆', '₇', '₈', '₉'};
    private boolean invertDepth = false;

    private short viewedLayer;
    private short lookX, lookY;
    /** Cube which the player is observing. */
    private Cube infoCube;
    private Cube cameraCube;
    private boolean infoCubeLocked = false;
    /** The list index of the cube to display in the infobox. */
    private short infoCubeIndex = 0;
    /**
     * If not in look mode, prevents the infocube from changing if its index changes in-world (i.e. from cube
     * movement).
     */
    private boolean lockInfoCubeIndex = false;
    private short infoCubeScroll = 0;
    /** Lines for infocube abilities. */
    List<String> lines;
    protected boolean hasConfirmedAddons = false;
    protected final List<Ability> addonAbilities = new ArrayList<>();
    protected List<Ability> lastAbilitiesChecked = new ArrayList<>();

    /**
     * The list of cubes available for searching. Cleared after exiting look mode.
     */
    public final ObjectList<Cube> currentSearch = new ObjectArrayList<>();
    /**
     * The list of corresponding cube view indexes available for searching. Cleared after exiting look mode.
     */
    public final ShortList currentSearchIndexes = new ShortArrayList();
    private int currentSearchIndex = -1;

    Cube building;
    /**
     * If cubes placed by the player will inherit their original faction.
     */
    public boolean inheritOriginalFaction = false;

    public static boolean atkHeld = false;
    public int playerAbilityCount;
    public int worldAbilityCount;
    public int tetherAbilityCount;

    protected int ambienceTick = 0;
    protected int maxAmbienceTimer;
    protected int ambienceTimer = 0;
    protected final Object2IntMap<String> suspendedCubeSounds = new Object2IntArrayMap<>();

    /**
     * Identifies what cube's tile will be displayed on the map, in the case of multiple tiles.
     * 0 - default, recent
     * 1 - first cube to enter tile
     * 2 - rarest
     * 3 - most common
     * 4 - highest category
     * 5 - lowest category
     */
    private byte viewMode = 0;
    private boolean playerViewPriority = true;
    private boolean cameraViewPriority = true;

    public final Int2ObjectMap<Cube> hotbar = new Int2ObjectArrayMap<>();

    public WorldScreen(Game game, Screen window, World world) {
        super(game, window);
        this.gameSettings = game.getSettings();

        this.world = world;
        this.clientId = gameSettings.clientId;
        this.cameraCube = getClientPlayer();
        this.playerAbilityCount = getClientPlayer().getAbilities().size();
        this.worldAbilityCount = world.worldCube.getAbilities().size();
        if(world.playerTether != null) {this.tetherAbilityCount = world.playerTether.getAbilities().size();}

        //Set initial look values to camera, as loading a previous save automatically boots into look mode.
        this.lookX = cameraCube.x;
        this.lookY = cameraCube.y;
        this.viewedLayer = cameraCube.z;

        keybindHelps.put("word.navigate_infobox", (l)-> String.valueOf(l.scrollLeft1)+l.scrollRight1);
        keybindHelps.put("down", l->String.valueOf(l.moveDownKey));
        keybindHelps.put("up", l->String.valueOf(l.moveUpKey));
        keybindHelps.put("word.look", l->String.valueOf(l.lookKey));
        keybindHelps.put("menu.library", (l)->String.valueOf(l.libraryKey));
        keybindHelps.put("menu.craft", l->String.valueOf(l.craftKey));
        keybindHelps.put("menu.fallen", l->String.valueOf(l.fallViewKey));
        keybindHelps.put("search", l->String.valueOf(l.searchKey));
        keybindHelps.put("word.navigate_search", l->String.valueOf(l.scrollLeft3)+l.scrollRight3);
        keybindHelps.put("word.hotbar", (l)->String.valueOf(l.hot1)+l.hot2+l.hot3+l.hot4);
        keybindHelps.put("menu.world.stats", l->String.valueOf(l.statsKey));
        keybindHelps.put("gameplay.pause", l->String.valueOf(l.togglePauseKey));
        keybindHelps.put("gameplay.tick_world", l->String.valueOf(l.tickWorldKey));
        keybindHelps.put("gameplay.accelerate", l->String.valueOf(l.toggleSpeedKey));
        keybindHelps.put("word.viewmodes", l->String.valueOf(
                l.viewModeRecentKey)+l.viewModeOldKey+" "+l.viewModeRareKey+l.viewModeCommonKey+" "+l.viewModeHighCatKey+l.viewModeLowCatKey);
        keybindHelps.put("word.navigate_4d", (l)-> String.valueOf(l.scrollLeft2)+l.scrollRight2);
        keybindHelps.put("word.camera", l->String.valueOf(l.setCameraKey)+l.setCameraToPlayerKey);
        keybindHelps.put("word.views", l->String.valueOf(
                l.playerInfoCubeKey)+l.playerInfoCubeScreenKey
                +" "+l.tetherInfoCubeKey+l.tetherInfoCubeScreenKey
                +" "+l.worldInfoCubeKey+l.worldInfoCubeScreenKey);
        keybindHelps.put("word.aux_attack_vertical", l->String.valueOf(l.auxAttackDown)+l.auxAttackUp);
        keybindHelps.put("menu.cube.toggle_build_factions", l->String.valueOf(l.toggleBuildFactionsKey));
        keybindHelps.put("gameplay.toggle_depth_inversion", l->String.valueOf(l.invertDepthKey));
        keybindHelps.put("word.lowest_highest_cubes", l->String.valueOf(l.viewLowestCubeKey)+l.viewHighestCubeKey);
        keybindHelps.put("gameplay.view_lowest_layer", l->String.valueOf(l.viewLowestLayerKey));
        keybindHelps.put("gameplay.view_layer_one", l->String.valueOf(l.viewLayerOneKey));
        keybindHelps.put("word.pending_last_cubes", l->String.valueOf(l.viewPendingDropLocKey)+l.viewLastDropLocKey);
        keybindHelps.put("gameplay.view_last_hit_player", l->String.valueOf(l.viewLastHitPlayerKey));
        keybindHelps.put("gameplay.switch_camera", l->String.valueOf(l.switchCameraKey));
        keybindHelps.put("gameplay.lock_infocube", l->String.valueOf(l.lockInfoCubeKey));
        keybindHelps.put("console", l->String.valueOf(l.consoleKey));
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);

        if(world.shouldSetNewPlayerCamera) { //Set new camera cube to a new player if the world calls for it.
            world.shouldSetNewPlayerCamera = false;
            cameraCube = getClientPlayer();
        }

        drawMap(textG);
        drawInfoBox(textG);
        drawGameInfo(textG);
        drawExtra(textG);

        if(building != null) {
            doBuilding();
        }

        if(gameSettings.ambientVolume != 0 && gameSettings.masterVolume != 0) {
            tryAmbience();
        }
    }

    public void requestAbilitySound(Cube caster, Ability ability) {
        if(caster.z>cameraCube.z-2 && caster.z<cameraCube.z+2) {
            game.getAudioManager().queueSound(ability.id+".wav", AudioType.ABILITY);
        }
    }

    protected void tryAmbience() {
        if(ambienceTick == ambienceTimer && gameSettings.ambienceConcurrent > 0) {
            ambienceTick = 0;

            maxAmbienceTimer = (Game.frameSecond*gameSettings.MAX_AMBIENCE_CONCURRENT)/gameSettings.ambienceConcurrent;
            Random rand = new Random();
            ambienceTimer = rand.nextInt(maxAmbienceTimer/2, maxAmbienceTimer);

            //Get all the lists in the current layer, layer below, and layer above.
            List<List<Cube>> allLists = new ArrayList<>();
            for(int i = -1; i < 2; i++) {
                allLists.addAll(AbilityMethods.getCubeListsAtLayer(world, viewedLayer+i));
            }
            if(allLists.isEmpty()) {return;} //If empty, then there's no sound that can be played.

            AudioManager audioMan = game.getAudioManager();
            List<Cube> randomList;
            Cube randomCube;
            int readyState;
            final byte DEFAULT_MAX_READY_RANDOM = 6;
            final byte FLATADDITION = 7;
            Set<String> toBump = new HashSet<>();

            short maxReadyAdd = (short)((gameSettings.MAX_AMBIENCE_CONCURRENT)/gameSettings.ambienceConcurrent+FLATADDITION);
            //Dynamic scale, so if there isn't much going on, keep it that way and don't spam the same things so often.
            int dynamicScale = Math.max(0, (gameSettings.MAX_AMBIENCE_CONCURRENT*gameSettings.dynamicScaleMultiplier/Math.max(1, audioMan.currentAmbiencePlaying()))-2);
            int newDelay = rand.nextInt(DEFAULT_MAX_READY_RANDOM)+maxReadyAdd+dynamicScale;

            for(int i = 0; i < 128; i++) {
                randomList = allLists.get(rand.nextInt(allLists.size()));
                randomCube = randomList.get(rand.nextInt(randomList.size()));

                readyState = suspendedCubeSounds.getInt(randomCube.id);
                if(readyState == 0) {
                    if(audioMan.queueSound(randomList.get(rand.nextInt(randomList.size())).id+".wav", AudioType.CUBE_AMBIENT)) {
                        suspendedCubeSounds.put(randomCube.id, newDelay);
                        break;
                    } else if(AbilityMethods.isAbilityContainedInCube("addon", randomCube)) {
                        if(suspendedCubeSounds.getInt("addons")==0) {
                            audioMan.queueSound("addon_default.wav", AudioType.CUBE_AMBIENT);
                            suspendedCubeSounds.put("addons", newDelay);
                            break;
                        } else {
                            toBump.add("addons"); //The addon cube will always be ready, but the 'addons' as a whole won't, necessarily.
                        }
                    } else { //If a cube doesn't have an ambient audio file, suspend it forever.
                        suspendedCubeSounds.put(randomCube.id, -1);
                    }
                } else if(readyState > 0) {
                    toBump.add(randomCube.id);
                }
            }

            for(String id : toBump) {
                suspendedCubeSounds.put(id, suspendedCubeSounds.getInt(id)-1);
            }


        } else {
            ambienceTick++;
        }
    }

    private void doBuilding() {
        if(building != null) {
            infoCubeIndex = 0;
            if(!world.isLookMode()) {
                world.setLookMode(true); //Set fake look mode.
                lookX = (short)(world.size/2);
                lookY = (short)(world.size/2);
            }

            if(!world.canAfford(clientId, building) && world.gameMode == GameMode.SURVIVAL) {
                setInfoCubeToLook();
                disengageBuildMode();
            }
        }
    }

    private void drawExtra(TextGraphics textG) {
        short startX = 0;
        short startY = (short)(window.getTerminalSize().getRows()-1);
        short maxLen = (short)(window.getTerminalSize().getColumns()-1);

        flushBox(textG, (short)window.getTerminalSize().getColumns(), (short)1, startX, startY, backColour);

        if(consoleEnabled) {
            textG.setBackgroundColor(backColour).setForegroundColor(commandSeemsValid ? TextColor.ANSI.WHITE_BRIGHT : TextColor.ANSI.RED_BRIGHT)
                    .putString(0, startY, consoleString);

            char consoleKey = game.getSettings().keys.consoleKey;
            //Add tint to cursor position if cursor is on screen.
            if(consoleCursor <= maxLen) {
                char cursorChar = textG.getCharacter(consoleCursor, startY).getCharacter();
                textG.setBackgroundColor(TextColor.ANSI.BLACK_BRIGHT).setCharacter(consoleCursor, startY, cursorChar);
            }

            if(consoleString.isEmpty()) { //If empty, tell player that they are currently in console.
                textG.setBackgroundColor(TextColor.ANSI.BLACK).setForegroundColor(TextColor.ANSI.BLACK_BRIGHT)
                        .putString(1, startY, TextUtil.translate("menu.world.how_to_exit_console", new char[]{consoleKey}));
            }

        } else {
            //Draw total count of cubes, minus the worldcube.
            String score = String.valueOf(world.getPhysicalCubeCount()-1);
            String score2 = (game.tickAcceleration > 1 ? "⏩" : "") + world.getTicksElapsed();
            textG.setBackgroundColor(backColour).setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString(maxLen-score.length(), startY, score)
                    .putString(maxLen-score.length()-score2.length()-1, startY, score2);
        }
    }

    private void drawGameInfo(TextGraphics textG) {
        short startX = 1;
        short startY = 11;
        short maxLen = 10;

        flushBox(textG, maxLen, (short)(window.getTerminalSize().getRows()-startY-2), startX, startY, TextColor.ANSI.BLACK);

        //Write hp.
        //Variables.
        double pHealth = getClientPlayer().getHealth();
        double cHealth = cameraCube.getHealth();
        double healthtoWrite = getClientPlayer().living ? pHealth : cHealth;
        String hp =
                String.format("%.2f", healthtoWrite).replaceAll("0*$", "").replaceAll("\\.$", "");
        TextColor hpColour = healthtoWrite <= 10 && world.gameMode==GameMode.SURVIVAL ? healthtoWrite <= 5 ? TextColor.ANSI.RED_BRIGHT : TextColor.ANSI.RED :
                TextColor.ANSI.WHITE;
        textG.setBackgroundColor(backColour);
        int columnPlayerHp = startX+((maxLen-hp.length())/2);

        //Writing
        if(world.playerTether == null) { //Draw only player hp.
            textG.setBackgroundColor(backColour).setForegroundColor(hpColour).putString(columnPlayerHp, startY, hp);
        } else { //Draw core and player hp.
            double tHealth = world.playerTether.getHealth();
            String tHp =
                    String.format("%.2f", tHealth).replaceAll("0*$", "").replaceAll("\\.$", "");
            TextColor tHpColour = tHealth <= 20 ? tHealth <= 10 ? TextColor.ANSI.RED_BRIGHT :
                    TextColor.ANSI.RED :
                    TextColor.ANSI.WHITE;
            int columnTetherHp = columnPlayerHp+2;
            columnPlayerHp = columnPlayerHp-2;

            textG.setForegroundColor(hpColour).putString(columnPlayerHp, startY, hp);
            textG.setBackgroundColor(backColour).setForegroundColor(tHpColour).putString(columnTetherHp, startY, tHp); //Draw text.
        }
        textG.setForegroundColor(TextColor.ANSI.WHITE); //Reset Colour

        //View settings
        textG.putString(startX, startY+1, String.valueOf(viewedLayer)); //Write currently-viewed layer.
        char v = ' ';
        if(viewMode == 0) {v = 'v';} else if(viewMode == 1) {v = 'V';} else if(viewMode == 2) {
            v = 'b';
        } else if(viewMode == 3) {v = 'B';} else if(viewMode == 4) {v = 'n';} else if(viewMode == 5) {v = 'N';}
        textG.setCharacter(startX+maxLen-4, startY+1, v); //Write viewmode.
        textG.setCharacter(startX+maxLen-3, startY+1, invertDepth ? '↑' : '↓');
        if(playerViewPriority) {textG.setCharacter(startX+maxLen-1, startY+1, '@');}
        if(cameraViewPriority) {textG.setCharacter(startX+maxLen-2, startY+1, 'C');}

        if(infoCube == getClientPlayer()) { //If player has seen their and the world's new abilities, reset the respective
            // notification variables.
            playerAbilityCount = getClientPlayer().getAbilities().size();
        } else if(infoCube == world.worldCube) {
            worldAbilityCount = world.worldCube.getAbilities().size();
        } else if(world.playerTether != null && infoCube == world.playerTether) {
            worldAbilityCount = world.playerTether.getAbilities().size();
        }
        boolean warn = false; //If warn char will be highlighted.
        StringBuilder warnString = new StringBuilder(8);
        if(worldAbilityCount != world.worldCube.getAbilities().size()) {
            warn = true;
            warnString.append("WA ");
        }
        if(playerAbilityCount != getClientPlayer().getAbilities().size()) {
            warn = true;
            warnString.append("PA ");
        }
        if(world.playerTether != null && tetherAbilityCount != world.playerTether.getAbilities().size()) {
            warn = true;
            warnString.append("TA ");
        }
        if(!getClientPlayer().living) {
            warn = true;
            warnString.append("ζ ");
        }
        if(warn) {
            String warns = warnString.toString().trim();
            textG.putString(startX, startY+2, warns);
        }
        if(world.hardcore) {
            textG.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT).putString(maxLen, startY+2, "H");
        }
    }

    private void drawInfoBox(TextGraphics textG) {
        //Prepare dimensions to draw in.
        short boxLen = (short)(window.getTerminalSize().getColumns()-14);
        short boxHeight = (short)(window.getTerminalSize().getRows()-5);
        short boxStartX = 12;
        short boxStartY = 2;

        flushBox(textG, boxLen, boxHeight, boxStartX, boxStartY, backColour);

        //Prepare data to draw.
        prepareInfoCube();

        //Draw info
        //If player has died in the tutorial, display this instead.
        if(world instanceof TutorialWorld && !world.players.get(clientId).player.living) {
            textG.setForegroundColor(TextColor.ANSI.RED_BRIGHT).putString(boxStartX, boxStartY, TextUtil.translate("tutorial.died_again"));
            return;
        }
        //Draw infoCube
        displayInfoCube(textG, boxLen, boxHeight, boxStartX, boxStartY);
        //Draw falling cube, pending categories, and current player resources.
        displayFallingCube(textG, boxHeight, boxStartX, boxStartY);
    }

    private void drawMap(TextGraphics textG) {
        final int worldSize = world.size;
        final int worldArea = world.area;
        final int mapBorderSize = 10;

        //Draw gamemode abbreviation.
        textG.setForegroundColor(mapBorderColour2);
        textG.putString(5, 10, world.gameMode.abbreviation);

        //Draw symbols if paused or building.
        if(world.paused || world.isLookMode()) {
            textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);
            char toDraw = building == null ? (world.isLookMode() ? 'L' : 'P') : 'B';
            textG.setCharacter(5, 1, toDraw);
            textG.setCharacter(6, 1, toDraw);
        } else {
            viewedLayer = cameraCube.z;
        }

        //Determine vertical indicators
        int cPos = world.getCubePos(cameraCube);
        List<Cube> cubes;
        short traceLimit = (mapBorderSize-2)/2;

        //Trace up to get height of up indicator and cube.
        Cube upCube = null;
        int upUntilHit = 0;
        for(int i = cPos+worldArea; i < cPos+worldArea*traceLimit; i += worldArea) {
            cubes = world.cubes.get(i);
            if(cubes == null || cubes.isEmpty()) {
                continue;
            }
            upCube = cubes.get(cubes.size()-1);
            upUntilHit = (i-cPos)/worldArea;
            break;

        }
        //Trace down to get height of up indicator and cube.
        Cube downCube = null;
        int downUntilHit = 0;
        for(int i = cPos-worldArea; i > cPos-worldArea*traceLimit; i -= worldArea) {
            cubes = world.cubes.get(i);
            if(cubes == null || cubes.isEmpty()) {
                continue;
            }
            downCube = cubes.get(cubes.size()-1);
            downUntilHit = (cPos-i)/worldArea;
            break;
        }
        //Draw vertical indicators
        //noinspection UnnecessaryLocalVariable Currently the map border starts at X 1, but as this iterating starts at 0... 1+size-1
        short vIndicatorsX = mapBorderSize;
        char line = '|';
        textG.setBackgroundColor(backColour);
        //Down
        textG.setForegroundColor(mapBorderColour2);
        if(downCube != null) {
            char downArrow = 'v';
            char lineStartDown = '⫯';
            short vIndicatorsDownStart = mapBorderSize/2+1;
            TextColor downCubeColour = downCube.opaque ? downCube.category.mapColour :
                    ColourUtil.lightlyFadeColour(downCube.category.mapColour);
            for(int i = vIndicatorsDownStart; i < downUntilHit+vIndicatorsDownStart; i++) {
                if(i == downUntilHit+vIndicatorsDownStart-1) {
                    textG.setCharacter(vIndicatorsX, i, downArrow);
                    textG.setForegroundColor(downCubeColour).putString(vIndicatorsX, i+1,
                            downCube.tile);
                } else if (i == vIndicatorsDownStart) {
                    textG.setCharacter(vIndicatorsX, i, lineStartDown);
                } else {
                    textG.setCharacter(vIndicatorsX, i, line);
                }
            }
        }
        //Up
        textG.setForegroundColor(mapBorderColour2);
        if(upCube != null) {
            char upArrow = 'ʌ';
            char lineStartUp = '⫰';
            short vIndicatorsUpStart = mapBorderSize/2;
            TextColor upCubeColour = upCube.opaque ? upCube.category.mapColour :
                    ColourUtil.lightlyFadeColour(upCube.category.mapColour);
            for(int i = vIndicatorsUpStart; i > vIndicatorsUpStart-upUntilHit; i--) {
                if(i == vIndicatorsUpStart-upUntilHit+1) {
                    textG.setCharacter(vIndicatorsX, i, upArrow);
                    textG.setForegroundColor(upCubeColour).putString(vIndicatorsX, i-1, upCube.tile);
                } else if (i == vIndicatorsUpStart) {
                    textG.setCharacter(vIndicatorsX, i, lineStartUp);
                }  else {
                    textG.setCharacter(vIndicatorsX, i, line);
                }
            }
        }


        //Flush the map if its size is less than the viewer's span.
        if(worldSize < 8) {
            for(short y = 2; y < mapBorderSize; y++) {
                for(short x = 2; x < mapBorderSize; x++) {
                    textG.setBackgroundColor(backColour).setCharacter(x, y, ' ');
                }
            }
        }

        int worldPos;
        Cube cubeAtPos;
        int depth;
        for(short y = 2; y < worldSize+2; y++) {
            for(short x = 2; x < worldSize+2; x++) {
                short x2 = (short)(x-2);
                short y2 = (short)(worldSize+1-y); //The accessed map positions.

                worldPos = world.toMap(x2, y2, viewedLayer); //Int-based world position
                if(world.isPositionEmpty(worldPos)) { //If the position on the viewed layer is empty, draw faded
                    // layer below (if enabled).
                    worldPos = invertDepth ? worldPos+(world.area) : worldPos-(world.area);
                    if(gameSettings.viewLayerBelow && !world.isPositionEmpty(worldPos)) { //If sub-layer
                        // viewing is enabled and position below isn't empty, display below cube as faded.
                        cubeAtPos = getDisplayCubeForView(worldPos); //Display the most (typically) recent cube in
                        // the list, or the player, or something else, depending on view mode.

                        //Write the character to screen.
                        assert cubeAtPos != null;
                        textG.setBackgroundColor(condBackColour(x2, y2, true))
                                .setForegroundColor(
                                cameraCube == cubeAtPos || getClientPlayer() == cubeAtPos ? CubeCategory.PLAYER.mapColour :
                                        (cubeAtPos.opaque || !gameSettings.opacityFade) ? ColourUtil.fadeColour(cubeAtPos.category.mapColour) :
                                                ColourUtil.heavyFadeColour(cubeAtPos.category.mapColour))
                                .putString(x, y, cubeAtPos.tile);
                    } else {
                        //If nothing there, display black tile or depth, depending on setting.
                        depth = Math.min(10, invertDepth ? AbilityMethods.firstNonemptyPosAbove(worldPos-(world.area)
                                , 10, world) : AbilityMethods.firstNonemptyPosBelow(worldPos+(world.area), 10, world));
                        if(gameSettings.depthNumbers && depth != 0) {
                            textG.setBackgroundColor(condBackColour(x2, y2, false)).setForegroundColor(
                                    ColourUtil.lightlyFadeColour(TextColor.ANSI.BLACK_BRIGHT)).setCharacter(x, y, depthChars[depth-1]);
                        } else {
                            textG.setBackgroundColor(condBackColour(x2, y2, false)).setCharacter(x, y, ' ');
                        }
                    }
                } else { //If position on the viewed layer isn't empty, draw cube.
                    cubeAtPos = getDisplayCubeForView(worldPos); //Display the most (typically) recent cube in the
                    // list, or the player.
                    TextColor cubeColour = cubeAtPos == cameraCube ? CubeCategory.PLAYER.mapColour :
                            cubeAtPos.category.mapColour;

                    //Write the character to screen.
                    textG.setBackgroundColor(condBackColour(x2, y2, false)).setForegroundColor(
                            world.canMoveInto(worldPos) && gameSettings.opacityFade ? ColourUtil.lightlyFadeColour(cubeColour) :
                                    cubeColour).putString(x, y,
                            cubeAtPos.tile);
                }
            }
        }
    }

    @Override
    protected void drawBorders(TextGraphics textG) {
        int width = window.getTerminalSize().getColumns()-1;
        int height = window.getTerminalSize().getRows()-1;

        //Draw border
        //Corners
        textG.setForegroundColor(borderColour);
        textG.setCharacter(0, 0, Symbols.DOUBLE_LINE_TOP_LEFT_CORNER);
        textG.setCharacter(width, 0, Symbols.DOUBLE_LINE_TOP_RIGHT_CORNER);
        textG.setCharacter(0, height-1, Symbols.DOUBLE_LINE_BOTTOM_LEFT_CORNER);
        textG.setCharacter(width, height-1, Symbols.DOUBLE_LINE_BOTTOM_RIGHT_CORNER);
        //Border lines
        textG.drawLine(1, 0, width-1, 0,
                new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL).withForegroundColor(borderColour));
        textG.drawLine(1, height-1, width-1, height-1,
                new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL).withForegroundColor(borderColour));
        textG.drawLine(0, 1, 0, height-2,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(borderColour));
        textG.drawLine(width, 1, width, height-2,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(borderColour));

        //Infobox
        int boxVal = 11; //9 for 8 spaces, +1 for offset from main border. +1 for offset from map border.
        textG.setForegroundColor(infoBoxBorderColour);
        //Corners
        textG.setCharacter(boxVal, 1, Symbols.DOUBLE_LINE_TOP_LEFT_CORNER);
        textG.setCharacter(width-1, 1, Symbols.DOUBLE_LINE_TOP_RIGHT_CORNER);
        textG.setCharacter(boxVal, height-2, Symbols.DOUBLE_LINE_BOTTOM_LEFT_CORNER);
        textG.setCharacter(width-1, height-2, Symbols.DOUBLE_LINE_BOTTOM_RIGHT_CORNER);
        //Lines
        textG.drawLine(boxVal+1, 1, width-2, 1, new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL));
        textG.drawLine(boxVal+1, height-2, width-2, height-2, new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL));
        textG.drawLine(boxVal, 2, boxVal, height-3, new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL));
        textG.drawLine(width-1, 2, width-1, height-3, new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL));

        //Map
        boxVal = 10; //9 for 8 spaces, +1 for offset from main border.
        textG.setForegroundColor(mapBorderColour);
        //Corners
        textG.setCharacter(1, 1, Symbols.DOUBLE_LINE_TOP_LEFT_CORNER);
        textG.setCharacter(boxVal, 1, Symbols.DOUBLE_LINE_TOP_RIGHT_CORNER);
        textG.setCharacter(1, boxVal, Symbols.DOUBLE_LINE_BOTTOM_LEFT_CORNER);
        textG.setCharacter(boxVal, boxVal, Symbols.DOUBLE_LINE_BOTTOM_RIGHT_CORNER);
        //Lines
        textG.drawLine(2, 1, boxVal-1, 1,
                new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL).withForegroundColor(mapBorderColour2));
        textG.drawLine(2, boxVal, boxVal-1, boxVal,
                new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL).withForegroundColor(mapBorderColour2));
        textG.drawLine(1, 2, 1, boxVal-1,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(mapBorderColour2));
        textG.drawLine(boxVal, 2, boxVal, boxVal-1,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(mapBorderColour2));
    }

    private void displayFallingCube(TextGraphics textG, short boxHeight, short boxStartX, short boxStartY) {
        short maxLen = (short)((window.getTerminalSize().getColumns()-1)-boxStartX);

        //Display fragments and wisdom.
        textG.setForegroundColor(TextColor.ANSI.WHITE);
        String pFrag = "["+getClientPlayer().fragmentsToString(true)+"]";
        String wisdom = (int)world.players.get(clientId).wisdom+"W";
        textG.putString(boxStartX+maxLen-pFrag.length()-wisdom.length()-2, boxStartY+boxHeight-1, wisdom);
        textG.putString(boxStartX+maxLen-pFrag.length()-1, boxStartY+boxHeight-1, pFrag);

        if(world.gameMode == GameMode.SANDBOX_NO_FALL) {
            return;
        } //Don't continue to display falling cube as it will never occur.

        if(!(world instanceof TutorialWorld) || viewedLayer > ((TutorialWorld)world).skyfallViewThreshold) {
            //Colours for tail tiles.
            TextColor[] catColour = new TextColor[world.pendingDrops.size()];
            for(int i = 0; i < catColour.length; i++) {
                catColour[i] = world.pendingDrops.get(i).category.mapColour;
            }
            TextColor headColour = world.pendingDrops.get(0).opaque || !gameSettings.opacityFade ? catColour[0] :
                    ColourUtil.lightlyFadeColour(catColour[0]); //Text Colour for head tile (next to fall).



            textG.setBackgroundColor(TextColor.ANSI.RED); //Set default background colour for head tile (red).
            textG.setForegroundColor(headColour).putString(boxStartX, boxStartY+boxHeight-1,
                    world.pendingDrops.get(0).tile); //Add head tile icon.

            //Colour each character beyond head according to queue categories.
            int queueHeight = boxStartY+boxHeight-1; //UI Height to render the falling cubes in queue.
            textG.setForegroundColor(TextColor.ANSI.BLACK).setBackgroundColor(catColour[1]).putString(boxStartX+1,
                    queueHeight, " ");
            String alias = world.pendingDrops.get(0).alias;
            boolean isAliasLonger = alias.length() > catColour.length-2;
            for(int i = 2; i < Math.max(catColour.length, alias.length()); i++) {
                textG.setBackgroundColor(catColour[i]).putString(boxStartX+i, queueHeight, i-2 < alias.length() ?
                        String.valueOf(alias.charAt(i-2)) : " ");
                if(isAliasLonger && i == catColour.length-1) { //Continue writing text without queue colours if the alias
                    // length is longer than the queue.
                    break;
                }
            }
            if(isAliasLonger) {
                textG.setBackgroundColor(TextColor.ANSI.BLACK).setForegroundColor(TextColor.ANSI.WHITE).putString(boxStartX+catColour.length,
                        queueHeight,
                        alias.substring(catColour.length-2));
            }
        }

        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).setBackgroundColor(backColour); //Reset colours to normal.
    }

    private void displayInfoCube(TextGraphics textG, short boxLen, short boxHeight, short boxStartX, short boxStartY) {
        if(infoCube == null) {return;}

        displayInfoCubeBasicAttributes(textG, boxStartX, boxStartY, boxLen);

        //Acquire abilities and print to infobox
        printInfoCubeAbilities(textG, acquireAbilityString(), boxStartX, boxStartY, boxLen, boxHeight);
    }

    private void displayInfoCubeBasicAttributes(TextGraphics textG, int boxStartX, int boxStartY, int boxLen) {
        boolean opaqueOrColoursDisabled = !gameSettings.opacityFade || infoCube.opaque;
        byte faded = cameraCube == infoCube || getClientPlayer() == infoCube ? 4 :
                (byte)(infoCube.z != viewedLayer && building == null && infoCube != world.worldCube ?
                        (opaqueOrColoursDisabled ? 2 : 3) : (opaqueOrColoursDisabled ? 0 : 1));
        TextColor tileColour = cameraCube == infoCube || getClientPlayer() == infoCube ? CubeCategory.PLAYER.mapColour :
                faded == 3 ?
                        ColourUtil.heavyFadeColour(infoCube.category.mapColour) :
                        (faded == 2 ? ColourUtil.fadeColour(infoCube.category.mapColour) :
                                (faded == 1 ? ColourUtil.lightlyFadeColour(infoCube.category.mapColour) :
                                        infoCube.category.mapColour)); //4-Camera or player.3-background+nonopaque.2-background.1-nonopaque.0-opaque.
        TextColor tileBackColour = faded == 3 || faded == 2 ? layerBelowBackColour : backColour;

        //First line (cube and hp, plus how many other cubes are in the stack)
        String tileString = infoCube.tile + (gameSettings.opacityIcons ? (infoCube.opaque ? "×" : "∘") : "");
        textG.setForegroundColor(tileColour).setBackgroundColor(tileBackColour).putString(boxStartX, boxStartY,
                tileString); //Add tile icon.
        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).setBackgroundColor(backColour); //Reset colours.
        //Name
        String name = infoCube.alias;
        if(infoCube instanceof Player) {
            PlayerReference possibleRef = world.playerRefFromPlayer((Player)infoCube);
            if(possibleRef != null) {name = possibleRef.playerName;}
        }
        textG.putString(boxStartX+1+tileString.length(), boxStartY, String.format("%s  %.2f/%.2f", name, infoCube.getHealth(),
                infoCube.getMaxHealth()));

        List<Cube> cubeList = world.cubes.get(world.getCubePos(infoCube));
        if(cubeList != null && cubeList.size() > 1 && building == null) {
            textG.putString(boxStartX+boxLen-1-String.valueOf(cubeList.size()).length(), boxStartY,
                    "+"+(cubeList.size()-1));
            if(infoCubeIndex != 0) {
                textG.putString(boxStartX+boxLen-2-String.valueOf(infoCubeIndex).length()-String.valueOf(cubeList.size()-1).length(), boxStartY,
                        String.valueOf(infoCubeIndex));
            }
        } //Display how many other cubes are in this tile, and, if in lookmode, the current viewing index.


        //Second line (resources and factions)
        //Resources
        textG.setForegroundColor(TextColor.ANSI.WHITE).setBackgroundColor(backColour);
        String fragStr = infoCube.fragmentsToString(true);
        textG.putString(boxStartX, boxStartY+1, fragStr);
        //Factions
        StringBuilder factionStrBuilder = new StringBuilder();
        for(int f : infoCube.getFactions()) {
            factionStrBuilder.append(TextUtil.getFactionLetter(f));
            factionStrBuilder.append(" ");
        }
        List<String> factionStrs = TextUtil.fitText(factionStrBuilder.toString().trim(),
                (short)(boxLen-fragStr.length()-1));
        if(factionStrs.size() > 1) {
            String line0 = factionStrs.get(0);
            if(!line0.endsWith(" ") && !line0.isEmpty()) {
                line0 = line0.substring(0, line0.lastIndexOf(" "));
            }
            factionStrs.set(0, line0.trim());
        }
        textG.putString(boxStartX+boxLen-factionStrs.get(0).length(), boxStartY+1, factionStrs.get(0));
    }

    private StringBuilder acquireCustomDataString(StringBuilder dStrBuilder, Object2DoubleMap<String> data) {
        String key;
        double val;
        boolean start = true;
        for(Object2DoubleMap.Entry<String> dataEntry : data.object2DoubleEntrySet()) {
            key = dataEntry.getKey();
            val = dataEntry.getDoubleValue();

            if(key.equals("LastHitPos") || key.equals("FirstHitTime")) {continue;} //These stay hidden.

            if(!start) {
                dStrBuilder.append("\n");
            } else {
                dStrBuilder.append("\n\n").append(TextUtil.translate("infobox.data")).append("\n");
                start = false;
            }

            dStrBuilder.append(key).append(" ").append(val);
        }

        return dStrBuilder;
    }

    private StringBuilder acquireAbilityString() {
        StringBuilder abStrBuilder = new StringBuilder();
        List<Ability> allAbilities = infoCube.getAbilities(); //This is normally all of the infocube abilities, alone, but if building it may show
        // anything an addon will be giving them.

        //If building, determine list of abilities from active addons.
        if(building != null && !hasConfirmedAddons) {
            for(Ability ab : world.getListeners(WorldEvent.CubeCreates)) {
                if(ab instanceof Addon || ab instanceof DivineAddon) {
                    for(Ability casterAb : ab.cubeCaster.getOriginalAbilities()) {
                        if(!(casterAb instanceof Addon || casterAb instanceof DivineAddon)) {
                            addonAbilities.add(casterAb.copy(infoCube));
                            /*We need to add a copy in case an addon has two instances of Addon, which would normally cause a duplicate of the same
                             abilities; those would be blacklisted instead of displaying as 2X as they should.*/
                        }
                    }
                }
            }
            hasConfirmedAddons = true;
        }
        //Inform player that the cube will receive the effects of an addon if placed.
        if(hasConfirmedAddons && !addonAbilities.isEmpty()) {
            abStrBuilder.append(TextUtil.translate("infobox.addons_active")).append("\n\n");
            allAbilities.addAll(addonAbilities);
        }

        //Determine duplicates
        Object2IntLinkedOpenHashMap<Ability> abilityCounts = new Object2IntLinkedOpenHashMap<>();
        List<Ability> blacklist = new ArrayList<>(); //Duplicate abilities should share an entry.
        for(Ability ability : allAbilities) {
            if(blacklist.contains(ability)) {continue;}
            abilityCounts.put(ability, 1);
            for(Ability compared : allAbilities) {
                if(ability.getClass() == compared.getClass() && Arrays.equals(ability.customData,
                        compared.customData) && ability != compared && ability.id.equals(compared.id)) {
                    abilityCounts.put(ability, abilityCounts.getInt(ability)+1);
                    blacklist.add(compared);
                }
            }
            blacklist.add(ability);
        }
        boolean start = true;
        if(gameSettings.simpleAbilityList == AbilitySimplification.ALL) { //Write simple list of abilities.
            //Build the string.
            for(Object2IntMap.Entry<Ability> entry : abilityCounts.object2IntEntrySet()) {
                if(!start) {
                    abStrBuilder.append(", ");
                } else {start = false;}
                if(entry.getIntValue() == 1) {
                    abStrBuilder.append(entry.getKey().getAlias());
                } else {
                    abStrBuilder.append(entry.getKey().getAlias());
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
            boolean simpleCommons = gameSettings.simpleAbilityList == AbilitySimplification.COMMON;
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

        //Write cube custom data, if it exists.
        Object2DoubleMap<String> data = infoCube.customData;

        if(data.isEmpty()) {
            return abStrBuilder;
        } else {return acquireCustomDataString(abStrBuilder, data);}
    }

    private void printInfoCubeAbilities(TextGraphics textG, StringBuilder abStrBuilder, int boxStartX, int boxStartY,
                                        int boxLen, int boxHeight) {
        lines = TextUtil.fitText(abStrBuilder.toString(), (short)(boxLen-1));
        if(lines.size()>boxHeight-3) {
            //Indicate the end of the ability list more intuitively if it exceeds the edges of the screen.
            abStrBuilder.append("\n").append(TextUtil.translate("infobox.end"));
            lines = TextUtil.fitText(abStrBuilder.toString(), (short)(boxLen-1));
        }

        infoCubeScroll = (short)Math.min(infoCubeScroll, lines.size()-1);
        ShortList abIndex;
        String toWrite;

        List<Ability> allAbilities = infoCube.getAbilities();
        if(hasConfirmedAddons && !addonAbilities.isEmpty()) {
            allAbilities.addAll(addonAbilities);
        }

        Ability[] regAb = allAbilities.stream().allMatch(ab-> ab == lastAbilitiesChecked) ?
                lastAbilitiesChecked.toArray(Ability[]::new) : AbilityRegistry.getRegistry().getRegistryItems().toArray(Ability[]::new);
        if(lines.size()-infoCubeScroll > boxHeight-3) {
            for(int i = 0; i < boxHeight-4; i++) {
                toWrite = lines.get(i+infoCubeScroll);
                textG.setForegroundColor(DISTINGUISHABLE_WHITE).putString(boxStartX, boxStartY+i+2, toWrite);

                if(gameSettings.simpleAbilityList != AbilitySimplification.ALL) {
                    abIndex = TextUtil.containsAbilityNameAll(toWrite, regAb);
                    if(!abIndex.isEmpty()) { //Replace foreground colour of ability names in strings
                        for(int i2 = 0; i2 < abIndex.size(); i2 += 3) {
                            textG.setForegroundColor(abIndex.getShort(i2+2) == 1 ? TextColor.ANSI.CYAN_BRIGHT :
                                    TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+abIndex.getShort(i2),
                                    boxStartY+i+2, toWrite.substring(abIndex.getShort(i2),
                                            abIndex.getShort(i2)+abIndex.getShort(i2+1)));
                        }
                    }
                }
            }
            textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+boxLen/2-2,
                    boxStartY+boxHeight-2, "+++");
        } else {
            for(int i = 0; i < lines.size()-infoCubeScroll; i++) {
                toWrite = lines.get(Math.min(lines.size()-1, i+infoCubeScroll));
                textG.setForegroundColor(DISTINGUISHABLE_WHITE).putString(boxStartX, boxStartY+i+2, toWrite);

                if(gameSettings.simpleAbilityList != AbilitySimplification.ALL) {
                    abIndex = TextUtil.containsAbilityNameAll(toWrite, regAb);
                    if(!abIndex.isEmpty()) { //Replace foreground colour of ability names in strings
                        for(int i2 = 0; i2 < abIndex.size(); i2 += 3) {
                            textG.setForegroundColor(abIndex.getShort(i2+2) == 1 ? TextColor.ANSI.CYAN_BRIGHT :
                                    TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+abIndex.getShort(i2),
                                    boxStartY+i+2, toWrite.substring(abIndex.getShort(i2),
                                            abIndex.getShort(i2)+abIndex.getShort(i2+1)));
                        }
                    }
                }
            }
        }
        lastAbilitiesChecked = allAbilities;
    }

    public void prepareInfoCube() {
        if(building != null) {
            infoCube = building;
            return;
        }
        Player player = getClientPlayer();
        assert player != null;
        int playerPos = world.toMap(player.x, player.y, player.z);

        //Determine what cube is in active view.
        if(world.isLookMode()) { //Lookmode follows the cursor rather than player actions.
            short depthToUse = (short)(invertDepth ? viewedLayer+1 : viewedLayer-1);
            List<Cube> cubes = world.cubes.get(world.toMap(lookX, lookY, viewedLayer)); //Cubes at cursor position.
            List<Cube> cubes2 = world.cubes.get(world.toMap(lookX, lookY, depthToUse)); //Cubes below or above cursor
            // position, depending on depth inversion.
            if(cubes != null && !cubes.isEmpty()) {
                if(infoCubeIndex == 0) {
                    infoCube = getDisplayCubeForView(world.toMap(lookX, lookY, viewedLayer));
                } else {
                    List<Cube> sortedList = getSortedListForView(world.toMap(lookX, lookY, viewedLayer));
                    //If the current viewed index dies, this can cause an out of bounds exception, so we double-check the index is correct
                    infoCubeIndex = (short)Math.max(0, Math.min(infoCubeIndex, sortedList.size()-1));
                    infoCube = sortedList.get(infoCubeIndex);
                }
            } else if(cubes2 != null && !cubes2.isEmpty()) {
                if(infoCubeIndex == 0) {
                    infoCube = getDisplayCubeForView(world.toMap(lookX, lookY, depthToUse));
                } else {
                    List<Cube> sortedList = getSortedListForView(world.toMap(lookX, lookY, depthToUse));
                    //If the current viewed index dies, this can cause an out of bounds exception, so we double-check the index is correct.
                    infoCubeIndex = (short)Math.max(0, Math.min(infoCubeIndex, sortedList.size()-1));
                    infoCube = sortedList.get(infoCubeIndex);
                }
            }
        } else if(!infoCubeLocked) {
            double lastHit = player.customData.getDouble("LastHitPos");
            if(lastHit == Integer.MIN_VALUE) {
                //Info from previous will persist if no hit since look mode, or if the last hit position was
                // unchanged since.
                //The index can be changed, however, and if so, that cube will become tracked instead.
                if(infoCubeIndex != 0 && !lockInfoCubeIndex) {
                    List<Cube> sortedList = getSortedListForView(world.getCubePos(infoCube));
                    infoCubeIndex = (short)Math.min(infoCubeIndex, sortedList.size()-1);
                    infoCube = sortedList.get(infoCubeIndex);
                    lockInfoCubeIndex = true;
                }
            } else if(playerPos == lastHit) { //Players attacking their current tile hit the oldest that isn't a player.
                for(Cube cubeInPos : world.cubes.get((int)lastHit)) {
                    if(!(cubeInPos instanceof Player)) {
                        infoCube = cubeInPos;
                        getClientPlayer().customData.put("LastHitPos", Integer.MIN_VALUE); //Don't modify until value is
                        // set again.
                        infoCubeScroll = 0;
                        infoCubeIndex = 0;
                        break;
                    }
                }
            } else { //Players attacking a tile outside their own hit the newest.
                List<Cube> lastHitCubes = world.cubes.get((int)lastHit);
                if(lastHitCubes != null && !lastHitCubes.isEmpty()) { //The cube may be dead.
                    infoCube = lastHitCubes.get(lastHitCubes.size()-1);
                    getClientPlayer().customData.put("LastHitPos", Integer.MIN_VALUE); //Don't modify until value is set
                    // again.
                    infoCubeScroll = 0;
                    infoCubeIndex = 0;
                }
            }
        }

    }

    public TextColor condBackColour(short x, short y, boolean below) {
        if(world.isLookMode()) {
            if(x == lookX && y == lookY) { //If the input position matches the cursor's position, this tile should be
                // red.
                return TextColor.ANSI.RED;
            }
        }
        //If tile is assigned to the impending cube drop, prioritize.
        Cube pendingCube = world.pendingDrops.get(0);
        boolean isPendingCubePos = x == pendingCube.x && y == pendingCube.y;
        if(isPendingCubePos && world.gameMode != GameMode.SANDBOX_NO_FALL) {
            if(world instanceof TutorialWorld) {
                if(viewedLayer > ((TutorialWorld)world).skyfallViewThreshold) {
                    return TextColor.ANSI.RED_BRIGHT;
                }
            } else {
                return TextColor.ANSI.RED_BRIGHT;
            }
        }

        //Finally, assign normal colours according to their position below or equal to current view, and if there are
        // multiple cubes on the tile.
        List<Cube> cubeList = world.cubes.get(world.toMap(x, y, below ? (short)(viewedLayer-1) : viewedLayer));
        boolean listOfCubes = cubeList != null && cubeList.size() > 1;
        if(below) {
            return listOfCubes ? new TextColor.RGB(72, 72, 0) : layerBelowBackColour; //Dark yellow if list.
        } else {
            return listOfCubes ? TextColor.ANSI.YELLOW : backColour;
        }
    }

    public List<Cube> getSortedListForView(int worldPos) {
        List<Cube> cubeListAtPos = new ArrayList<>(world.cubes.get(worldPos));
        if(cubeListAtPos.isEmpty()) {return cubeListAtPos;}

        List<Cube> newList = new ArrayList<>();

        if(viewMode == 0) { //Recent
            Collections.reverse(cubeListAtPos);
        } else { //Other view modes will require iterating through the list.
            if(viewMode == 2) { //Rarest
                cubeListAtPos.sort(Comparator.comparingInt(c -> c.baseWeight));
            } else if(viewMode == 3) { //Most common
                cubeListAtPos.sort(Comparator.comparingInt(c -> -c.baseWeight));
            } else if(viewMode == 4) { //Highest Category
                cubeListAtPos.sort(Comparator.comparingInt(c -> -c.category.ordinal()));
            } else if(viewMode == 5) { //Lowest Category
                cubeListAtPos.sort(Comparator.comparingInt(c -> c.category.ordinal()));
            }
        } //Viewmode 1 doesn't require its own condition, as its simply the default list appended.

        //Prioritize player and camera cubes if set to do so.
        assert getClientPlayer() != null;
        if(playerViewPriority && worldPos == world.toMap(getClientPlayer().x, getClientPlayer().y, getClientPlayer().z) && getClientPlayer().living) {
            cubeListAtPos.remove(getClientPlayer()); //Remove duplicate.
            newList.add(0, getClientPlayer());
        }
        if(!(cameraCube == getClientPlayer()) && cameraViewPriority && worldPos == world.toMap(cameraCube.x, cameraCube.y,
                cameraCube.z) && cameraCube.living) {
            cubeListAtPos.remove(cameraCube); //Remove duplicate.
            newList.add(0, cameraCube);
        }

        newList.addAll(cubeListAtPos); //Add all cubes from cubeListAtPos to the new list.
        return newList;
    }

    /** Return what would display as the infoCube for a given position. Assumes the position isn't null. */
    public Cube getDisplayCubeForView(int worldPos) {
        List<Cube> cubeListAtPos = world.cubes.get(worldPos);
        assert getClientPlayer() != null;
        if(playerViewPriority && worldPos == world.toMap(getClientPlayer().x, getClientPlayer().y, getClientPlayer().z)
                && getClientPlayer().living) { //If the same position as the player, don't iterate through every cube.
            return getClientPlayer();
        } else if(!(cameraCube == getClientPlayer()) && cameraViewPriority && worldPos == world.toMap(cameraCube.x,
                cameraCube.y, cameraCube.z) && cameraCube.living) {
            return cameraCube;
        } else if(viewMode == 0) { //Recent
            return cubeListAtPos.get(cubeListAtPos.size()-1);
        } else if(viewMode == 1) { //Oldest
            return cubeListAtPos.get(0);
        } else { //Other view modes will require iterating through the list.
            return getDisplayCubeForExtraViews(cubeListAtPos);
        }
    }

    private Cube getDisplayCubeForExtraViews(List<Cube> cubeListAtPos) {
        Cube cubeAtPos = null;
        for(Cube possiblePriority : cubeListAtPos) {
            if(viewMode == 2) { //Rarest
                if(cubeAtPos == null || cubeAtPos.baseWeight > possiblePriority.baseWeight) {
                    cubeAtPos = possiblePriority;
                }
            } else if(viewMode == 3) { //Most common
                if(cubeAtPos == null || cubeAtPos.baseWeight < possiblePriority.baseWeight) {
                    cubeAtPos = possiblePriority;
                }
            } else if(viewMode == 4) { //Highest Category
                if(cubeAtPos == null || cubeAtPos.category.ordinal() < possiblePriority.category.ordinal()) {
                    cubeAtPos = possiblePriority;
                }
            } else if(viewMode == 5) { //Lowest Category
                if(cubeAtPos == null || cubeAtPos.category.ordinal() > possiblePriority.category.ordinal()) {
                    cubeAtPos = possiblePriority;
                }
            }
        }
        return cubeAtPos;
    }

    protected void doEnterKeyThings() {
        if(consoleEnabled) {
            if(CommandRegistry.getRegistry().parseAndExecute(consoleString, world)) {
                //TODO Tell user if there was an error in parsing.
                world.soul = false;
            }
            commandHistory.add(consoleString);
            clearConsole();
        } else if(building != null) { //Place building
            if(world.gameMode.ordinal() > 0 || (world.canMoveInto(lookX, lookY, viewedLayer) && viewedLayer <= world.findHighestZOfXY(
                    lookX, lookY, false)+10 && viewedLayer >= world.lowestLayer)) {
                //If either sandbox, or it's both not too far from the current world boundaries, and a
                // movable position.
                List<Cube> selectedList = world.cubes.get(world.toMap(lookX, lookY, viewedLayer));
                if(selectedList == null || selectedList.size() < world.MAXIMUM_4D) {//Fails anyway if
                    // tile contains maximum
                    // cubes.
                    try {
                        world.deductCost(gameSettings.clientId, building);
                        Cube buildingInstance = building.getClass().getDeclaredConstructor().newInstance();
                        if(!inheritOriginalFaction) {
                            buildingInstance.eraseFactionData();
                        }
                        world.createCube(buildingInstance, lookX, lookY, viewedLayer, false,
                                world.worldCube, CreationType.PLAYER); //Create the cube.


                        world.exStats.categoryPlacements.put(buildingInstance.category,
                                world.exStats.categoryPlacements.getInt(buildingInstance.category)+1);

                        /*Reset the current displayed addon abilities to be listed with creation, as the last set just triggered.*/
                        hasConfirmedAddons = false;
                        addonAbilities.clear();

                    } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                            NoSuchMethodException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        } else if(infoCube != null) {
            game.currentScreen = new CubeInfoScreen(this, game, window, infoCube);
        }
    }

    protected void doCancelKeyThings() {
        if(keyStroke.getKeyType()==KeyType.Escape && keyStroke.isShiftDown()) {
            FileUtil.lastMapScreenshot = getSaveInfoShot();
            game.currentScreen = new EscapeScreen(this, game, window);
        } else if(consoleEnabled) {
            clearConsole();
        } else if(building != null) {
            setInfoCubeToLook();
            disengageBuildMode();
            disengageLookMode();
        } else if(world.isLookMode()) {
            disengageLookMode();
        } else if(getClientPlayer().living && cameraCube != getClientPlayer()) {
            cameraCube = getClientPlayer();
        } else {
            FileUtil.lastMapScreenshot = getSaveInfoShot();
            game.currentScreen = new EscapeScreen(this, game, window);
        }
    }

    protected void doLookNavThings() {
        if(!infoCubeLocked) {
            infoCubeIndex = 0;
            infoCubeScroll = 0;
        }
    }

    public void doHotbarThings(int index) {
        building = hotbar.get(index);
        if(building == null) {return;}
        if(inheritOriginalFaction) {
            try {
                building.setInitialFactions(building.getClass().getDeclaredConstructor().newInstance().getOriginalFactions());
            } catch(InstantiationException|IllegalAccessException|InvocationTargetException|NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        } else {building.eraseFactionData();}
        doBuilding();
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null) {
            KeyList keys = gameSettings.keys;
            if(consoleEnabled) { //If typing in console, navigate typing.
                if(keyStroke.getCharacter() != null && keyStroke.getKeyType() == KeyType.Character) {
                    //If console key, enable console.
                    if(keyStroke.getCharacter() != keys.consoleKey && keyStroke.getCharacter() != keys.help) {
                        //Add character.
                        consoleString =
                                (consoleString.substring(0, consoleCursor)+keyStroke.getCharacter()+consoleString.substring(
                                        consoleCursor)).toLowerCase();
                        consoleCursor++;
                    }
                } else if (keyStroke.getKeyType() == KeyType.ArrowUp && !commandHistory.isEmpty()) {
                    consoleHistoryIndex--;
                    if(consoleHistoryIndex < 0) {
                        consoleHistoryIndex = commandHistory.size()-1;
                    }
                    consoleString = commandHistory.get(consoleHistoryIndex);
                    consoleCursor = consoleString.length();
                } else if(keyStroke.getKeyType() == KeyType.ArrowDown && !commandHistory.isEmpty()) {
                    consoleHistoryIndex++;
                    if(consoleHistoryIndex >= commandHistory.size()) {
                        consoleHistoryIndex = 0;
                    }
                    consoleString = commandHistory.get(consoleHistoryIndex);
                    consoleCursor = consoleString.length();
                } else if(keyStroke.getKeyType() == KeyType.End) {
                    consoleCursor = (short)(consoleString.length());
                } else if(keyStroke.getKeyType() == KeyType.ArrowRight) {
                    consoleCursor = (short)Math.min(consoleString.length(), consoleCursor+1);
                } else if(keyStroke.getKeyType() == KeyType.Home) {
                    consoleCursor = 0;
                } else if(keyStroke.getKeyType() == KeyType.ArrowLeft) {
                    consoleCursor = (short)Math.max(0, consoleCursor-1);
                } else if(keyStroke.getKeyType() == KeyType.Backspace && consoleCursor != 0) {
                    consoleString =
                            consoleString.substring(0, consoleCursor-1)+(consoleCursor == consoleString.length() ?
                                    "" : consoleString.substring(consoleCursor));
                    //TODO Update text prediction.
                    consoleCursor--;
                }

                commandSeemsValid = CommandRegistry.getRegistry().seemsValid(consoleString);
            } else if(world.isLookMode()) { //Only in look mode
                if(keyStroke.getCharacter() != null) {
                    if(keyStroke.getCharacter() == keys.moveUpKey) {
                        viewedLayer++;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.moveDownKey) {
                        viewedLayer--;
                        if(!infoCubeLocked) {
                            doLookNavThings();
                        }
                    } else if(keyStroke.getCharacter() == keys.northKey && (lookY+1 < world.size)) {
                        lookY++;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.eastKey && (lookX+1 < world.size)) {
                        lookX++;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.southKey && (lookY-1 > -1)) {
                        lookY--;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.westKey && (lookX-1 > -1)) {
                        lookX--;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.northwestKey && (lookY+1 < world.size && lookX-1 > -1)) {
                        lookX--;
                        lookY++;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.northeastKey && (lookY+1 < world.size && lookX+1 < world.size)) {
                        lookX++;
                        lookY++;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.southwestKey && (lookY-1 > -1 && lookX-1 > -1)) {
                        lookX--;
                        lookY--;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.southeastKey && (lookY-1 > -1 && lookX+1 < world.size)) {
                        lookX++;
                        lookY--;
                        doLookNavThings();
                    } else if(keyStroke.getCharacter() == keys.scrollLeft3 && currentSearchIndex != -1) {
                        currentSearchIndex--;
                        if(currentSearchIndex < 0) { //Do wrapping if necessary.
                            currentSearchIndex = currentSearchIndexes.size()-1;
                        }
                        infoCube = currentSearch.get(currentSearchIndex);
                        infoCubeIndex = currentSearchIndexes.getShort(currentSearchIndex);
                        setLookToInfoCube(true);
                    } else if(keyStroke.getCharacter() == keys.scrollRight3 && currentSearchIndex != -1) {
                        currentSearchIndex++;
                        if(currentSearchIndex >= currentSearchIndexes.size()) { //Do wrapping if necessary.
                            currentSearchIndex = 0;
                        }
                        infoCube = currentSearch.get(currentSearchIndex);
                        infoCubeIndex = currentSearchIndexes.getShort(currentSearchIndex);
                        setLookToInfoCube(true);
                    } else if(keyStroke.getCharacter() == keys.viewLowestLayerKey) { //Set view to lowest
                        // worldcube-generated stone layer.
                        viewedLayer = world.lowestLayer;
                    } else if(keyStroke.getCharacter() == keys.viewLowestCubeKey) { //Set view to lowest cube.
                        viewedLayer = world.findLowestZ(false);
                    } else if(keyStroke.getCharacter() == keys.viewLayerOneKey) { //Set view to layer 1.
                        viewedLayer = 1;
                    } else if(keyStroke.getCharacter() == keys.viewHighestCubeKey) { //Set view to highest cube.
                        viewedLayer = world.findHighestZ(false);
                    } else if(keyStroke.getCharacter() == keys.viewPendingDropLocKey) { //Set view to pending drop.
                        lookX = world.pendingDrops.get(0).x;
                        lookY = world.pendingDrops.get(0).y;
                        viewedLayer = (short)(Math.min(32767, world.findHighestZOfXY(world.pendingDrops.get(0).x,
                                world.pendingDrops.get(0).y, true)+1));
                    } else if(keyStroke.getCharacter() == keys.viewLastDropLocKey && world.lastFall != null) { //Set view to pending drop.
                        Cube lF = world.lastFall;
                        lookX = lF.x;
                        lookY = lF.y;
                        viewedLayer = (short)(Math.min(32767, world.findHighestZOfXY(lF.x,
                                lF.y, true)));
                    } else if(keyStroke.getCharacter() == keys.viewLastHitPlayerKey
                            && getClientPlayer().lastToHit != null) { //Set view to what last hit player.
                        lookX = getClientPlayer().lastToHit.x;
                        lookY = getClientPlayer().lastToHit.y;
                        viewedLayer = getClientPlayer().lastToHit.z;
                    } else if(keyStroke.getCharacter() == keys.viewInfoCubeKey) { //Set view to infocube.
                        setLookToInfoCube(false);
                    } else if(keyStroke.getCharacter() == keys.playerInfoCubeKey) { //Set cursor to player.
                        lookX = getClientPlayer().x;
                        lookY = getClientPlayer().y;
                        viewedLayer = getClientPlayer().z;
                    }
                } else if(keyStroke.getKeyType() != null) {
                    if(keyStroke.getKeyType() == KeyType.ArrowUp && lookY+1 < world.size) {
                        lookY++;
                        doLookNavThings();
                    } else if(keyStroke.getKeyType() == KeyType.ArrowRight && lookX+1 < world.size) {
                        lookX++;
                        doLookNavThings();
                    } else if(keyStroke.getKeyType() == KeyType.ArrowDown && lookY-1 > -1) {
                        lookY--;
                        doLookNavThings();
                    } else if(keyStroke.getKeyType() == KeyType.ArrowLeft && lookX-1 > -1) {
                        lookX--;
                        doLookNavThings();
                    } else if((keyStroke.getKeyType() == KeyType.Home)) {
                        lookX--;
                        lookY++;
                        doLookNavThings();
                    } else if((keyStroke.getKeyType() == KeyType.PageUp)) {
                        lookX++;
                        lookY++;
                        doLookNavThings();
                    } else if((keyStroke.getKeyType() == KeyType.End)) {
                        lookX--;
                        lookY--;
                        doLookNavThings();
                    } else if((keyStroke.getKeyType() == KeyType.PageDown)) {
                        lookX++;
                        lookY--;
                        doLookNavThings();
                    } else if(keyStroke.getKeyType() == KeyType.Delete && world.gameMode.ordinal() > 0) {
                        if(building == null && infoCube != null) {
                            world.killCube(infoCube, world.worldCube, true);
                        } else {
                            List<Cube> cursorCubes = world.cubes.get(world.toMap(lookX, lookY, viewedLayer));
                            if(cursorCubes != null && !cursorCubes.isEmpty()) {
                                world.killCube(cursorCubes.get(cursorCubes.size()-1), world.worldCube, true);
                            }
                        }
                    }
                }
            } else if (!world.isLookMode() && !consoleEnabled) { //Only outside of lookmode and console.
                if((!world.paused || gameSettings.allowPausedMovement) && (!world.hardcore || getClientPlayer().living)) { //Check if paused. If world is
                    // hardcore, don't transmit if the original player isn't alive.
                    atkHeld =
                            keyStroke.isCtrlDown() || keyStroke.isAltDown() || (gameSettings.shiftIsAttackModifier && keyStroke.isShiftDown());
                    Character key = keyStroke.getCharacter();
                    boolean pauseTrick = gameSettings.allowPausedMovement;

                    if(key != null) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube, key);
                        if(key == keys.auxAttackUp || key == keys.auxAttackDown) {atkHeld = true;}
                    } else if(keyStroke.getKeyType() == KeyType.ArrowUp) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube, keys.northKey);
                    } else if(keyStroke.getKeyType() == KeyType.ArrowRight) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube, keys.eastKey);
                    } else if(keyStroke.getKeyType() == KeyType.ArrowDown) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube, keys.southKey);
                    } else if(keyStroke.getKeyType() == KeyType.ArrowLeft) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube, keys.westKey);
                    } else if((keyStroke.getKeyType() == KeyType.Home)) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube,
                                keys.northwestKey);
                    } else if((keyStroke.getKeyType() == KeyType.PageUp)) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube,
                                keys.northeastKey);
                    } else if((keyStroke.getKeyType() == KeyType.End)) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube,
                                keys.southwestKey);
                    } else if((keyStroke.getKeyType() == KeyType.PageDown)) {
                        world.engageEvent(WorldEvent.AfterKeyPress, getClientPlayer(), world.worldCube,
                                keys.southeastKey);
                    } else {pauseTrick = false;} //No action was actually taken so don't tick world.

                    if(pauseTrick) {world.tick();}

                }
                assert getClientPlayer() != null;
                viewedLayer = cameraCube.z;
            }

            if(!consoleEnabled) {
                //These are triggered regardless of look mode status, but not if console is up.
                //If console key, enable console.
                if(keyStroke.getCharacter() != null) {
                    if(keyStroke.getCharacter() == keys.auxEnter) {
                        doEnterKeyThings();
                    } else if(keyStroke.getCharacter() == keys.auxCancel) {
                        doCancelKeyThings();
                    } else if(keyStroke.getCharacter() == keys.lookKey) {
                        if(building != null) {
                            disengageBuildMode();
                        } else if(world.isLookMode()) {
                            disengageLookMode();
                        } else {
                            engageLookMode();
                        }
                    } else if(keyStroke.getCharacter() == keys.hot1) {
                        doHotbarThings(1);
                    } else if(keyStroke.getCharacter() == keys.hot2) {
                        doHotbarThings(2);
                    } else if(keyStroke.getCharacter() == keys.hot3) {
                        doHotbarThings(3);
                    } else if(keyStroke.getCharacter() == keys.hot4) {
                        doHotbarThings(4);
                    } else if(keyStroke.getCharacter() == keys.viewModeRecentKey) { //Normal (typically most-recent tile entry)
                        setViewMode(0);
                    } else if(keyStroke.getCharacter() == keys.viewModeOldKey) { //First to enter tile
                        setViewMode(1);
                    } else if(keyStroke.getCharacter() == keys.viewModeRareKey) { //Rarest
                        setViewMode(2);
                    } else if(keyStroke.getCharacter() == keys.viewModeCommonKey) { //Most common
                        setViewMode(3);
                    } else if(keyStroke.getCharacter() == keys.viewModeHighCatKey) { //Highest category
                        setViewMode(4);
                    } else if(keyStroke.getCharacter() == keys.viewModeLowCatKey) { //Lowest Category
                        setViewMode(5);
                    } else if(keyStroke.getCharacter() == keys.switchCameraKey) { //Switch camera/player view priorities.
                        if(playerViewPriority && cameraViewPriority) {
                            playerViewPriority = false;
                            cameraViewPriority = false;
                        } else if(!playerViewPriority && !cameraViewPriority) {
                            cameraViewPriority = true;
                        } else if(cameraViewPriority) {
                            cameraViewPriority = false;
                            playerViewPriority = true;
                        } else {
                            cameraViewPriority = true;
                        }
                    } else if(keyStroke.getCharacter() == keys.lockInfoCubeKey) { //Lock viewed cube and exit look mode.
                        infoCubeLocked = !infoCubeLocked;
                        disengageLookMode();
                    } else if(keyStroke.getCharacter() == keys.worldInfoCubeKey) { //Set worldcube as infobox cube.
                        infoCube = world.worldCube;
                    } else if(keyStroke.getCharacter() == keys.worldInfoCubeScreenKey) { //View the world cube (detailed)
                        worldAbilityCount = world.worldCube.getAbilities().size();
                        game.currentScreen = new CubeInfoScreen(this, game, window, world.worldCube);
                    } else if(keyStroke.getCharacter() == keys.playerInfoCubeKey) { //Set player as infobox cube.
                        infoCube = getClientPlayer();
                    } else if(keyStroke.getCharacter() == keys.playerInfoCubeScreenKey) { //View the player cube (detailed)
                        playerAbilityCount = getClientPlayer().getAbilities().size();
                        game.currentScreen = new CubeInfoScreen(this, game, window, getClientPlayer());
                    } else if(keyStroke.getCharacter() == keys.tetherInfoCubeKey) { //Set tether as infobox cube.
                        infoCube = world.playerTether;
                    } else if(keyStroke.getCharacter() == keys.tetherInfoCubeScreenKey
                            && world.playerTether != null) { //View the tether cube (detailed)
                        tetherAbilityCount = getClientPlayer().getAbilities().size();
                        game.currentScreen = new CubeInfoScreen(this, game, window, world.playerTether);
                    } else if(keyStroke.getCharacter() == keys.scrollLeft1 && lines != null && infoCube != null) {
                        infoCubeScroll--;
                        if(infoCubeScroll < 0) {
                            infoCubeScroll = (short)Math.max(0, ((lines.size()-1)-(window.getTerminalSize().getRows()-9)));
                        }
                    } else if(keyStroke.getCharacter() == keys.scrollRight1 && lines != null && infoCube != null) {
                        infoCubeScroll++;
                        if(infoCubeScroll > lines.size()-1-(window.getTerminalSize().getRows()-10)) {
                            infoCubeScroll = 0;
                        }
                    } else if(keyStroke.getCharacter() == keys.setCameraToPlayerKey) {
                        cameraCube = getClientPlayer();
                        viewedLayer = getClientPlayer().z;
                    } else if(keyStroke.getCharacter() == keys.setCameraKey && infoCube != null) {
                        if(infoCube != world.worldCube) { //Don't confuse players who try to set the camera to worldcube.
                            List<Cube> lookList = world.cubes.get(world.toMap(lookX, lookY, viewedLayer));
                            if(building != null && lookList != null && !lookList.isEmpty()) {
                                //If building, things are handled slightly differently as the infocube is a nonexistent cube.
                                Cube toGet = lookList.get(lookList.size()-1);
                                cameraCube = toGet;
                                infoCube = toGet;
                                disengageBuildMode();
                                disengageLookMode();
                            } else {
                                if(building != null) {
                                    //If building, we don't want to get a dead spell or anything useless, so try to get a real infocube.
                                    int pos = world.toMap(lookX, lookY, viewedLayer);
                                    Cube possibleInfoCube;
                                    if(world.cubes.get(pos) == null || world.cubes.get(pos).isEmpty()) {
                                        pos -= world.area; //Down 1.
                                        if(world.cubes.get(pos) == null || world.cubes.get(pos).isEmpty()) {
                                            possibleInfoCube = null;
                                        } else {
                                            possibleInfoCube = getDisplayCubeForView(pos);
                                        }
                                    } else {
                                        possibleInfoCube = getDisplayCubeForView(pos);
                                    }

                                    if(possibleInfoCube != null) {
                                        infoCube = possibleInfoCube;
                                    }
                                }
                                cameraCube = infoCube;
                            }
                        }
                    } else if(keyStroke.getCharacter() == keys.togglePauseKey) {
                        world.paused = !world.paused;
                    } else if(world.paused && keyStroke.getCharacter() == keys.tickWorldKey) {
                        world.tick();
                    } else if(keyStroke.getCharacter() == keys.toggleSpeedKey) {
                        if(world instanceof TutorialWorld) { //No accelerating the tutorial.
                            popupKey = "popup.tutorial_acceleration";
                        } else {game.tickAcceleration = game.tickAcceleration == 1 ? (short)10 : (short)1;}
                    } else if(keyStroke.getCharacter() == gameSettings.keys.libraryKey) {
                        game.currentScreen = new LibraryScreen(this, game, window);
                    } else if(keyStroke.getCharacter() == gameSettings.keys.craftKey && !(world.hardcore && !getClientPlayer().living)) {
                        disengageSearchMode();
                        game.currentScreen = new CraftScreen(this, game, window, world);
                    } else if(keyStroke.getCharacter() == keys.invertDepthKey) {
                        invertDepth = !invertDepth;
                        if(gameSettings.showDepthInversionTutorial && invertDepth) {
                            //If player enters depth inversion mode for the first time, tell them what they're looking at.
                            popupKey = "popup.depth_inversion_tutorial";
                            popupChars = new char[]{keys.invertDepthKey};
                            gameSettings.showDepthInversionTutorial = false;
                            gameSettings.save();
                        }
                    } else if(keyStroke.getCharacter() == gameSettings.keys.fallViewKey) {
                        game.currentScreen = new FallScreen(this, game, window);
                    } else if(keyStroke.getCharacter() == gameSettings.keys.statsKey) {
                        game.currentScreen = new WorldStatsScreen(this, game, window);
                    } else if(keyStroke.getCharacter() == keys.searchKey) {
                        disengageBuildMode();
                        game.currentScreen = new CubeSearchScreen(this, game, window);
                    } else if(keyStroke.getCharacter() == keys.scrollLeft2 && infoCube != null) {
                        List<Cube> cubeList = world.cubes.get(world.getCubePos(infoCube));
                        if(cubeList != null) {
                            infoCubeIndex--;
                            if(infoCubeIndex < 0) {
                                infoCubeIndex = (short)(cubeList.size()-1);
                            }
                        } else {infoCubeIndex = 0;}
                        infoCubeScroll = 0;
                        lockInfoCubeIndex = false;
                    } else if(keyStroke.getCharacter() == keys.scrollRight2 && infoCube != null) {
                        List<Cube> cubeList = world.cubes.get(world.getCubePos(infoCube));
                        if(cubeList != null) {
                            infoCubeIndex++;
                            if(infoCubeIndex >= cubeList.size()) {
                                infoCubeIndex = 0;
                            }
                        } else {infoCubeIndex = 0;}
                        infoCubeScroll = 0;
                        lockInfoCubeIndex = false;
                    } else if(keyStroke.getCharacter() == keys.toggleBuildFactionsKey && world.gameMode.ordinal() > 0) {
                        inheritOriginalFaction = !inheritOriginalFaction;
                        if(building != null) { //If currently building, toggle the displayed faction.
                            try {
                                if(inheritOriginalFaction) {
                                    building.setInitialFactions(building.getClass().getDeclaredConstructor().newInstance().getOriginalFactions());
                                } else {building.eraseFactionData();}
                            } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                    NoSuchMethodException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                }
            }

            //Regardless of anything.
            if(keyStroke.getKeyType() == KeyType.Enter) {
                doEnterKeyThings();
            } else if(keyStroke.getKeyType() == KeyType.Escape) {
                doCancelKeyThings();
            } else if(keyStroke.getCharacter() != null && keyStroke.getCharacter() == keys.consoleKey) {
                if(consoleEnabled) {
                    clearConsole();
                } else {
                    world.paused = true;
                    consoleEnabled = true;
                }
            }
        } else {
            atkHeld = false;
        }
    }

    private void engageLookMode() {
        if(building != null) {
            world.setLookMode(false);
            return;
        } //Cannot enter look mode while building.
        world.setLookMode(true);
        lookX = cameraCube.x;
        lookY = cameraCube.y;
        infoCube = null;
        getClientPlayer().customData.put("LastHitPos", Integer.MIN_VALUE); //Reset last to hit. When lookmode is
        // disengaged, viewed cube should persist in infobox until another is hit.
        infoCubeIndex = 0;
        infoCubeScroll = 0;
        infoCubeLocked = false;
    }

    private void disengageLookMode() {
        world.setLookMode(false);
        viewedLayer = cameraCube.z;
        if(!infoCubeLocked) {infoCubeScroll = 0;}

        //Disengage search mode.
        disengageSearchMode();
    }

    private void disengageSearchMode() {
        currentSearch.clear();
        currentSearchIndexes.clear();
        currentSearchIndex = -1;
    }

    /**
     * Engage world search mode, which enables use of `;` and `'` to iterate the current infoCube according to the
     * provided searchList.
     * @param searchList The list of cubes to target.
     * @param startIndex The index of the inital cube to target as the infoCube.
     */
    public void engageSearchMode(Cube[] searchList, int startIndex) {
        //Set up look mode.
        engageLookMode();
        lockInfoCubeIndex = true;

        //Set up search.
        for(Cube cube : searchList) {
            currentSearch.add(cube);
            currentSearchIndexes.add(getCubeIndex(cube));
        }
        currentSearchIndex = startIndex;

        //Set up current infocube.
        setInfoCube(searchList[startIndex]);
        setLookToInfoCube(true);
    }

    public void disengageBuildMode() {
        building = null;
        hasConfirmedAddons = false;
        addonAbilities.clear();
    }

    /**
     * Assuming the provided cube exists in the world, returns the relative index of that cube for the current view
     * filter.
     * @param cube The target cube to search.
     * @return The index of the provided cube.
     */
    protected short getCubeIndex(Cube cube) {
        return (short)getSortedListForView(world.getCubePos(cube)).indexOf(cube);
    }

    /**
     * Sets the current lookmode position to the infocube. If outside of look mode or an alternate view mode, this will
     * be overwritten next frame.
     * @param lockIndex If lockInfoCubeIndex is to be enabled.
     */
    protected void setLookToInfoCube(boolean lockIndex) {
        lookX = infoCube.x;
        lookY = infoCube.y;
        viewedLayer = infoCube.z;
        lockInfoCubeIndex = lockIndex;
    }

    public int getViewedLayer() {return viewedLayer;}

    /**
     * Set the Z value of the current 'look.' If look mode or an alternate view mode is not engaged, this will be
     * overwritten next frame.
     * @param viewedLayer The Z position to set current look position to.
     */
    public void setViewedLayer(short viewedLayer) {this.viewedLayer = viewedLayer;}

    public short getLookX() {return lookX;}

    /**
     * Set the X value of the current 'look.' If look mode or an alternate view mode is not engaged, this will be
     * overwritten next frame.
     * @param lookX The Y position to set current look position to.
     */
    public void setLookX(short lookX) {this.lookX = lookX;}

    public short getLookY() {return lookY;}

    /**
     * Set the Y value of the current 'look.' If look mode or an alternate view mode is not engaged, this will be
     * overwritten next frame.
     * @param lookY The Y position to set current look position to.
     */
    public void setLookY(short lookY) {this.lookY = lookY;}

    public Cube getInfoCube() {return infoCube;}

    public void setInfoCube(Cube infoCube) {
        lockInfoCubeIndex = true;

        infoCubeIndex = (short)getSortedListForView(world.getCubePos(infoCube)).indexOf(infoCube);
        this.infoCube = infoCube;
        this.infoCubeScroll = 0;
    }

    public void setInfoCube(int pos, short index) {
        lockInfoCubeIndex = true;

        //Find the cube.
        List<Cube> cubeList = getSortedListForView(pos);
        Cube infoCube = cubeList.get(index);

        infoCubeIndex = index;
        this.infoCube = infoCube;
        this.infoCubeScroll = 0;
    }

    /**
     * Identifies if a position contains a cube. If true, sets the current infocube to the return of
     * getDisplayCubeForView() for that position.
     */
    public void setInfoCubeToLook() {
        int viewedPos = world.toMap(lookX, lookY, viewedLayer);
        if(!world.isPositionEmpty(viewedPos)) {
            infoCube = getDisplayCubeForView(viewedPos);
        }
    }

    /**
     * Set viewmode for ordering the indexes in which cubes appear on the map.
     * @param viewMode The view mode to set. Valid view modes are 0 (inclusive) to 5 (inclusive).
     */
    private void setViewMode(int viewMode) {
        this.viewMode = (byte)viewMode;
        if(currentSearchIndex != -1) {
            currentSearchIndexes.clear();
            for(Cube cube : currentSearch) {
                currentSearchIndexes.add(getCubeIndex(cube));
            }
        }
    }

    public void clearConsole() {
        consoleEnabled = false;
        consoleString = "";
        consoleCursor = 0;
        consoleHistoryIndex = -1;
        commandSeemsValid = false;
    }

    public String getSaveInfoShot() {
        StringBuilder mapAndInfoBuilder = new StringBuilder();
        int rows = window.getTerminalSize().getRows();
        int columns = window.getTerminalSize().getColumns();
        for(int y = 1; y < 14 && y < rows; y++) {
            for(int x = 1; x < 11 && x < columns; x++) {
                mapAndInfoBuilder.append(window.getFrontCharacter(x, y).getCharacter());
            }
            mapAndInfoBuilder.append("\n");
        }
        return mapAndInfoBuilder.toString();
    }
    
    public Player getClientPlayer() {return world.playerFromId(clientId);}
}
