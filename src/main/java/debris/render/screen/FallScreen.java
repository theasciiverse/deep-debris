package debris.render.screen;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.ability.TutorialAbility;
import debris.cube.content.TutorialCube;
import debris.world.TutorialWorld;

import java.io.IOException;

public class FallScreen extends CubeScreen {
    public FallScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window,
                customCubeReg(game));

        this.fCubeReg = this.cubeReg;

        keybindHelps.put("menu.cube.details", (l)->"ENTER");
    }

    /**
     * The tutorial prepends a tutorial cube at the beginning of the fallen cubes list.
     * @return The normal fallen cubes list, or the fallen cubes list with a tutorial cube prepended to the list.
     */
    private static Cube[] customCubeReg(Game game) {
        Cube[] defaultCubeReg = game.session.allFalls.stream().map(str -> CubeRegistry.getRegistry().fromId(str)).toArray(Cube[]::new);
        if(game.session instanceof TutorialWorld) {
            Cube[] cubeRegWithHelp = new Cube[defaultCubeReg.length+1];
            cubeRegWithHelp[0] = new TutorialCube();
            cubeRegWithHelp[0].getOriginalAbilities().add(0, new TutorialAbility("fallen_cubes", null));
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

        this.divVal = (short)(boxLength+2);

        drawCubeMap(textG, fCubeReg, boxStartX, boxStartY, (short)(boxLength+1), boxHeight);
        drawSearch(textG, (short)(boxStartY+boxHeight+2));
    }

    @Override
    protected void doEnterKeyThings() {
        super.doEnterKeyThings();
        searchCursor = 0;
        infoScroll = 0;
        if(search) {
            search = false;
        } else if(index < fCubeReg.length) { //Access selected cube, according to index.
            game.currentScreen = new CubeInfoScreen(this, game, window, fCubeReg[index], true);
        }
    }

    @Override
    protected void doCancelKeyThings() {
        super.doCancelKeyThings();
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
            if(keyStroke.getKeyType() == KeyType.Character && keyStroke.getCharacter() != null) {
                if(!search && keyStroke.getCharacter() == game.getSettings().keys.fallViewKey) { //Leaving menu with 'f.'
                    game.currentScreen = returnScreen;
                }
            } else if(keyStroke.getKeyType() == KeyType.Escape) {
                doCancelKeyThings();
            } else if(keyStroke.getKeyType() == KeyType.Enter) { //Access selected cube, or exit search.
                doEnterKeyThings();
            }
        }
    }
}
