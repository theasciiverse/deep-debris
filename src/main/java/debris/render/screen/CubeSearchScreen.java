package debris.render.screen;

import com.googlecode.lanterna.Symbols;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.cube.Cube;
import debris.cube.ability.TutorialAbility;
import debris.cube.content.TutorialCube;
import debris.world.TutorialWorld;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

public class CubeSearchScreen extends CubeScreen {
    boolean cubeDescriptions = true;

    public CubeSearchScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, customCubeReg(game));

        this.fCubeReg = this.cubeReg;
        search = true;

        keybindHelps.put("menu.cube.toggle_show_desc", (l)->String.valueOf(l.toggleDescKey));
        keybindHelps.put("menu.cube.enter_goto", (l)->"ENTER");
    }

    /**
     * The tutorial prepends a tutorial cube at the beginning of the fallen cubes list.
     * @return The normal fallen cubes list, or the fallen cubes list with a tutorial cube prepended to the list.
     */
    private static Cube[] customCubeReg(Game game) {
        Cube[] defaultCubeReg = game.session.cubes.values().stream().flatMap(List::stream).toList().stream().sorted(Comparator.comparing(c -> c.alias)).toArray(
                Cube[]::new);
        if(game.session instanceof TutorialWorld) {
            Cube[] cubeRegWithHelp = new Cube[defaultCubeReg.length+1];
            cubeRegWithHelp[0] = new TutorialCube();
            cubeRegWithHelp[0].getOriginalAbilities().add(0, new TutorialAbility("search_2", null));
            if(defaultCubeReg.length-1 >= 0) {
                System.arraycopy(defaultCubeReg, 0, cubeRegWithHelp, 1, defaultCubeReg.length);
            }
            return cubeRegWithHelp;
        } else {
            return defaultCubeReg;
        }
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);

        if(boxLength < 0 || boxHeight < 0) {return;} //Do not crash.

        this.divVal = cubeDescriptions ? (short)(11+(boxLength-61)) : (short)(boxLength+2);

        if(cubeDescriptions) {
            //Draw divider line.
            textG.setBackgroundColor(backColour).setForegroundColor(TextColor.ANSI.BLUE_BRIGHT);
            textG.setCharacter(divVal, 0, Symbols.DOUBLE_LINE_T_DOWN);
            textG.setCharacter(divVal, boxStartY+boxHeight+1, Symbols.DOUBLE_LINE_T_UP);
            textG.drawLine(divVal, boxStartY, divVal, boxStartY+boxHeight,
                    new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(TextColor.ANSI.BLUE_BRIGHT));

            //Draw infoCube
            if(fCubeReg.length != 0) {
                displayInfoCube(textG, fCubeReg[index], (short)(divVal+1), boxStartY, (short)(boxLength-divVal+1),
                        boxHeight);
            }
        }

        drawCubeMap(textG, fCubeReg, boxStartX, boxStartY, (short)(divVal-1), boxHeight);
        drawSearch(textG, (short)(boxStartY+boxHeight+2));
    }

    @Override
    protected void doEnterKeyThings() {
        super.doEnterKeyThings();
        // Initiate search mode.
        infoScroll = 0;
        if(search) {
            search = false;
        } else {
            if(returnScreen instanceof WorldScreen worldScreen && index<fCubeReg.length) {
                worldScreen.engageSearchMode(fCubeReg, index);
            }
            game.currentScreen = returnScreen;
        }
    }

    @Override
    protected void doCancelKeyThings() {
        if(cubeReg.length == fCubeReg.length && !search) {
            game.currentScreen = returnScreen;
        } else { //Clear search and reset view.
            fCubeReg = cubeReg;
            search = false;
            searchString = "";
            searchCursor = 0;
            infoScroll = 0;
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null) {
            if(keyStroke.getCharacter() != null
                    && keyStroke.getKeyType() == KeyType.Character
                    && keyStroke.getCharacter().equals(game.getSettings().keys.toggleDescKey)
                    && !search) {
                cubeDescriptions = !cubeDescriptions;
            } else if(keyStroke.getKeyType() == KeyType.Escape) {
                doCancelKeyThings();
            } else if(keyStroke.getKeyType() == KeyType.Enter) { //Exit search. Otherwise, exit filtering UI and
                doEnterKeyThings();
            }
        }
    }
}
