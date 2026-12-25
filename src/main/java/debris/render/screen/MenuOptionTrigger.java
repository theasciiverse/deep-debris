package debris.render.screen;

import com.googlecode.lanterna.screen.Screen;
import debris.Game;

public interface MenuOptionTrigger {
    void onTrigger(MenuScreen.MenuOption option, Game game, Screen window, MenuScreen screen);
}
