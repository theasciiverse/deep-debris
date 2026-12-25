package debris.render.screen;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.MenuHint;
import debris.TextUtil;
import debris.data.FileUtil;
import debris.world.TutorialWorld;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class EscapeScreen extends MenuScreen {
    boolean confirmNoSave = false;
    boolean hcDoubleConfirm = false;
    final MenuHint randomHint;

    public EscapeScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.return", (option, game2, window2, screen) ->
                        game2.currentScreen = returnScreen),
                new MenuOption("menu.setting", (option, game2, window2, screen) ->
                        game2.currentScreen = new ConfigScreen(screen, game2, window2)),
                new MenuOption("menu.quit_save", (option, game2, window2, screen) -> {
                    game2.currentScreen = new StartScreen(null, game2, window2);
                    try {
                        //Save world.
                        Logger logger = LogManager.getRootLogger();
                        logger.info("Saving world...");
                        if(FileUtil.saveWorld(game2.session, false)) {
                            logger.info("World has been saved to '{}'",
                                    FileUtil.saveDir+"/"+game2.session.name+"/session.json");
                        } else {logger.info("Saving is disabled!");}
                        game2.session = null;
                    } catch(IOException e) {
                        throw new RuntimeException(e);
                    }
                    game2.tickAcceleration = 1;
                }),
                new MenuOption(game.session.hardcore || game.session instanceof TutorialWorld ? "menu.quit_erase" : "menu.quit",
                        (option, game2, window2,
                         screen) -> {
                            EscapeScreen cScreen = ((EscapeScreen)screen);
                            if(cScreen.confirmNoSave && (!game2.session.hardcore || cScreen.hcDoubleConfirm)) {
                                game2.currentScreen = new StartScreen(null, game2, window2);
                                if(game2.session.hardcore || game2.session instanceof TutorialWorld) {
                                    File dirToDel = new File(FileUtil.saveDir.getPath()+"/"+game2.session.name);
                                    if(dirToDel.exists()) {
                                        for(File saveData : Objects.requireNonNull(dirToDel.listFiles())) {
                                            if(!saveData.delete()) {
                                                throw new RuntimeException("Fatal. Illegal deletion attempted.");
                                            }
                                        }
                                        if(!dirToDel.delete()) {
                                            throw new RuntimeException("Fatal. Illegal deletion attempted.");
                                        }
                                    }
                                }
                                game2.session = null;
                            } else if(cScreen.confirmNoSave) {
                                cScreen.hcDoubleConfirm = true;
                            } else {cScreen.confirmNoSave = true;}
                            game2.tickAcceleration = 1;
                        })
        ));

        Random rand = new Random();
        MenuHint[] allHints = MenuHint.values();
        tooltipsEnabled = false;
        this.randomHint = allHints[rand.nextInt(allHints.length)];
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);
        String sString;

        if(game.session instanceof TutorialWorld) {this.options.get(2).setEnabled(false);}

        sString = confirmNoSave ? 
                (game.session.hardcore && hcDoubleConfirm ?
                        TextUtil.translate("menu.confirm_enter_2") : TextUtil.translate("menu" + ".confirm_enter")) : "";
        writeNewValue(textG, options.get(3), sString);
    }

    @Override
    protected void displayExtra(TextGraphics textG) {
        super.displayExtra(textG);
        textG.putString(0, boxHeight+2, randomHint.translate(game.getSettings().keys));
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(cursorIndex != 3) {confirmNoSave = false;} //Unconfirm no-save quit if cursor shifts elsewhere.
    }
}
