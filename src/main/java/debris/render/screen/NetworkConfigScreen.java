package debris.render.screen;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class NetworkConfigScreen extends BaseConfigScreen {
    public NetworkConfigScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.setting.username", (option, game2, window2, screen) -> {
                    NetworkConfigScreen cScreen = ((NetworkConfigScreen)screen);
                    cScreen.typing = !cScreen.typing;
                })
        ));
    }

    @Override
    public void display(TextGraphics textG) { //Display current selection for each setting.
        super.display(textG);
        List<String> sStrings = new ArrayList<>();

        sStrings.add(String.valueOf(settings.displayName));

        short index = 0;
        while(index < sStrings.size()) {
            if(writeNewValue(textG, options.get(index), sStrings.get(index)) == 1) {break;}
            index++;
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null) {
            if(keyStroke.getCharacter() != null && keyStroke.getKeyType() == KeyType.Character && typing) {
                if(cursorIndex == 0) { //Typing username.
                    if(Character.isAlphabetic(keyStroke.getCharacter())) {
                        settings.displayName += keyStroke.getCharacter();
                    }
                }
            } else if(keyStroke.getKeyType() == KeyType.Backspace && typing) {
                if(cursorIndex == 0 && !settings.displayName.isEmpty()) {
                    settings.displayName = settings.displayName.substring(0, settings.displayName.length()-1);
                }
            }else if(keyStroke.getKeyType() == KeyType.Escape) {
                game.getSettings().save();
            }
        }
    }
}
