package debris.render.screen;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.ColourUtil;
import debris.Game;
import debris.TextUtil;
import debris.assets.AudioType;
import debris.cube.Cube;
import debris.cube.ability.Ability;
import debris.cube.ability.AbilityMethods;
import debris.cube.ability.AbilityRegistry;
import debris.cube.content.Player;
import debris.option.AbilitySimplification;
import debris.option.KeyList;
import debris.world.GameMode;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.shorts.ShortList;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class CubeInfoScreen extends GameScreen {
    protected final Cube infoCube;
    protected short infoCubeScroll = 0;
    List<String> lines; //Lines for infocube abilities.

    protected final short boxStartX;
    protected final short boxStartY;
    protected short boxHeight;
    protected final GameScreen returnScreen;
    protected int deletionScroll = 0;
    protected int deletionConfirms = 0;

    protected final Ability[] abReg;

    protected boolean showAbilityDesc;

    protected int audioDelay = 0;

    public CubeInfoScreen(GameScreen returnScreen, Game game, Screen window, Cube infoCube, boolean forceAbilityDesc) {
        super(game, window);
        this.returnScreen = returnScreen;
        this.infoCube = infoCube;
        this.showAbilityDesc = forceAbilityDesc || game.getSettings().simpleAbilityList != AbilitySimplification.ALL;

        boxStartX = 1;
        boxStartY = 1;

        abReg = AbilityRegistry.getRegistry().getRegistryItems().stream().sorted(Comparator.comparing(c -> c.id)).toArray(Ability[]::new);
        keybindHelps.put("word.navigate", (l)->"↑↓/"+l.scrollLeft1+l.scrollRight1);
        keybindHelps.put("menu.cube.toggle_show_simple_desc", (l)->String.valueOf(l.toggleSimpleDescKey));
        keybindHelps.put("menu.cubeinfo.scroll", (l)->"TAB");
        keybindHelps.put("menu.cubeinfo.delete", (l)->"DEL");
        keybindHelps.put("menu.cube.play_sound", (l)->String.valueOf(l.playSoundKey));
    }

    public CubeInfoScreen(GameScreen returnScreen, Game game, Screen window, Cube infoCube) {
        this(returnScreen, game, window, infoCube, false);
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);

        short boxLen = (short)(window.getTerminalSize().getColumns()-4);
        boxHeight = (short)(window.getTerminalSize().getRows()-3);

        flushBox(textG, boxLen, boxHeight, boxStartX, boxStartY, backColour);
        textG.setBackgroundColor(TextColor.ANSI.BLACK).drawLine(0, boxStartY+boxHeight+1,
                window.getTerminalSize().getColumns(), boxStartY+boxHeight+1, ' '); //Flush bottom section.

        //Display the infoCube.
        if(infoCube == null) {
            game.currentScreen = returnScreen;
            return;
        }

        displayBasicAttributes(textG, boxLen);

        //Ability list
        StringBuilder abStrBuilder = acquireAbilityString();
        //Print abilities to infobox
        printAbilities(textG, abStrBuilder, boxLen);

        displayDeletionConfirm(textG);

        if(audioDelay > 0) {
            audioDelay--;
        }
    }

    private void displayBasicAttributes(TextGraphics textG, int boxLen) {
        TextColor tileColour = infoCube.opaque || !game.getSettings().opacityFade ? infoCube.category.mapColour :
                ColourUtil.lightlyFadeColour(infoCube.category.mapColour);

        //Cube and hp (first line).
        String tileString = infoCube.tile + (game.getSettings().opacityIcons ? (infoCube.opaque ? "×" : "∘") : "");
        textG.setForegroundColor(tileColour).setBackgroundColor(backColour).putString(boxStartX, boxStartY,
                tileString); //Add tile icon.
        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).setBackgroundColor(backColour); //Reset colours.
        textG.putString(boxStartX+tileString.length()+1, boxStartY, String.format("%s  %.2f/%.2f", infoCube.alias, infoCube.getHealth(),
                infoCube.getMaxHealth()));

        //Resources and factions (second line).
        textG.setForegroundColor(TextColor.ANSI.WHITE).setBackgroundColor(backColour);
        String fragStr = infoCube.fragmentsToString(false);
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
        textG.putString(boxStartX+boxLen+1-factionStrs.get(0).length(), boxStartY+1, factionStrs.get(0));
    }

    private StringBuilder acquireAbilityString() {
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
                abStrBuilder.append(": ");
                abStrBuilder.append(entry.getKey().getDesc());
            }
        }
        return abStrBuilder;
    }

    private void printAbilities(TextGraphics textG, StringBuilder abStrBuilder, int boxLen) {
        lines = TextUtil.fitText(abStrBuilder.toString(), (short)(boxLen-1));
        infoCubeScroll = (short)Math.min(infoCubeScroll, lines.size()-1);
        ShortList abIndex;
        String toWrite;

        if(lines.size()-infoCubeScroll > boxHeight-2) {
            for(int i = 0; i < boxHeight-2; i++) {
                toWrite = lines.get(i+infoCubeScroll);
                textG.setForegroundColor(TextColor.ANSI.WHITE).putString(boxStartX, boxStartY+i+2, toWrite);

                //Replace foreground colour of ability names in strings
                abIndex = TextUtil.containsAbilityNameAll(toWrite, abReg);
                if(!abIndex.isEmpty()) {
                    for(int i2 = 0; i2 < abIndex.size(); i2 += 3) {
                        textG.setForegroundColor(abIndex.getShort(i2+2) == 1 ? TextColor.ANSI.CYAN_BRIGHT :
                                TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+abIndex.getShort(i2),
                                boxStartY+i+2, toWrite.substring(abIndex.getShort(i2),
                                        abIndex.getShort(i2)+abIndex.getShort(i2+1)));
                    }
                }
            }
            textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString(boxStartX+boxLen/2-3, boxStartY+boxHeight
                    , "+++++");
        } else {
            for(int i = 0; i < lines.size()-infoCubeScroll; i++) {
                toWrite = lines.get(Math.min(lines.size()-1, i+infoCubeScroll));
                textG.setForegroundColor(TextColor.ANSI.WHITE).putString(boxStartX, boxStartY+i+2, toWrite);
                //Replace foreground colour of ability names in strings
                abIndex = TextUtil.containsAbilityNameAll(toWrite, abReg);
                if(!abIndex.isEmpty()) {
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

    private void displayDeletionConfirm(TextGraphics textG) {
        if(!(infoCube instanceof Player && !infoCube.getAbilities().isEmpty())) {return;} //Pointless to display if not player or lost all abilities

        StringBuilder abStrBuilder = acquireDeletionConfirmString();
        if(game.session.gameMode.ordinal() > 0 || infoCube.getAbilities().get(deletionScroll).isPlayerRemovable()) { //If in sandbox, or selected ability is removable.
            textG.setForegroundColor(deletionConfirms == 0 ? TextColor.ANSI.WHITE_BRIGHT : TextColor.ANSI.RED_BRIGHT).putString(0,
                    boxStartY+boxHeight+1, TextUtil.translate("menu.cubeinfo.delete_prompt_true") + " " +abStrBuilder);
        } else { //Unable to delete.
            textG.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT).putString(0,
                    boxStartY+boxHeight+1, TextUtil.translate("menu.cubeinfo.delete_prompt_false") + " " +abStrBuilder);
        }
    }

    private StringBuilder acquireDeletionConfirmString() {
        Ability delAbility = infoCube.getAbilities().get(deletionScroll);
        StringBuilder abStrBuilder = new StringBuilder();
        abStrBuilder.append(delAbility.getAlias());
        if(delAbility.customData != null) {
            for(double d : delAbility.customData) {
                abStrBuilder.append(" ");
                abStrBuilder.append(String.valueOf(d).replaceAll("0*$", "").replaceAll("\\.$", ""));
            }
        }
        return abStrBuilder;
    }

    protected void doEnterKeyThings() {

    }

    protected void doCancelKeyThings() {
        if(returnScreen instanceof WorldScreen) {
            assert infoCube != null;
            ((WorldScreen)returnScreen).playerAbilityCount = game.session.playerFromId(game.getSettings().clientId).getAbilities().size();
        }
        game.currentScreen = returnScreen;
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null) {
            KeyList keys = game.getSettings().keys;
            if(keyStroke.getCharacter() != null) {
                if(keyStroke.getCharacter() == keys.auxCancel || keyStroke.getCharacter() == keys.auxEnter) {
                    doCancelKeyThings();
                } else if(keyStroke.getCharacter() == keys.scrollLeft1 && lines != null) {
                    infoCubeScroll--;
                    if(infoCubeScroll < 0) {
                        infoCubeScroll = (short)Math.max(0, (lines.size()-1-(boxHeight-3)));
                    }
                } else if(keyStroke.getCharacter() == keys.scrollRight1 && lines != null) {
                    infoCubeScroll++;
                    if(infoCubeScroll > lines.size()-1-(boxHeight-4)) {
                        infoCubeScroll = 0;
                    }
                } else if(keyStroke.getCharacter() == keys.toggleSimpleDescKey) {
                    showAbilityDesc = !showAbilityDesc;
                } else if(keyStroke.getCharacter() == keys.playSoundKey && audioDelay == 0) {
                    if(game.getAudioManager().queueForcedSound(AudioType.CUBE_AMBIENT, infoCube.id+".wav") ||
                            game.getAudioManager().queueForcedSound(AudioType.CUBE_CREATED, infoCube.id+".wav")) {
                        audioDelay = Game.frameSecond*2;
                    } else if(AbilityMethods.isAbilityContainedInCube("addon", infoCube)) {
                        game.getAudioManager().queueForcedSound(AudioType.CUBE_AMBIENT, "addon_default.wav");
                        audioDelay = Game.frameSecond*2;
                    }
                }
            }
            if(keyStroke.getKeyType() == KeyType.Escape || keyStroke.getKeyType() == KeyType.Enter) {
                doCancelKeyThings();
            } else if(keyStroke.getKeyType() == KeyType.Tab && infoCube instanceof Player) {
                deletionScroll++;
                if(deletionScroll > infoCube.getAbilities().size()-1) {
                    deletionScroll = 0;
                }
                Ability removAbility = infoCube.getAbilities().get(deletionScroll);
                int oldScroll = deletionScroll;
                if(game.session.gameMode == GameMode.SURVIVAL) {
                    while(!removAbility.isPlayerRemovable()) {
                        removAbility = infoCube.getAbilities().get(deletionScroll);
                        if(deletionScroll > infoCube.getAbilities().size()-1) { //Loop back.
                            deletionScroll = 0;
                        } else if(deletionScroll == oldScroll) { //If no removable ability found.
                            break;
                        }
                    }
                }
                deletionConfirms = 0;
            } else if(keyStroke.getKeyType() == KeyType.Delete) {
                if(infoCube instanceof Player && (game.session.gameMode.ordinal() > 0 || infoCube.getAbilities().get(
                        deletionScroll).isPlayerRemovable()) && deletionConfirms > 0) {
                    infoCube.removeAbility(deletionScroll, infoCube, true);
                    deletionScroll = Math.max(0, deletionScroll-1);
                    deletionConfirms = -1;
                }
                deletionConfirms++;
            } else if(keyStroke.getKeyType() == KeyType.ArrowUp && lines != null) {
                infoCubeScroll--;
                if(infoCubeScroll < 0) {
                    infoCubeScroll = (short)Math.max(0, (lines.size()-1-(boxHeight-3)));
                }
            } else if(keyStroke.getKeyType() == KeyType.ArrowDown && lines != null) {
                infoCubeScroll++;
                if(infoCubeScroll > lines.size()-1-(boxHeight-4)) {
                    infoCubeScroll = 0;
                }
            }
        }

    }
}
