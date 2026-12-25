package debris.render.screen;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PerformanceConfigScreen extends BaseConfigScreen {
    public PerformanceConfigScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.setting.performance.cache_sounds", (option, game2, window2, screen) -> {
                    game2.getSettings().cacheSounds = !game2.getSettings().cacheSounds;
                }),
                new MenuOption("menu.setting.performance.max_abilities_per_tick", (option, game2, window2, screen) -> {
                    game2.getSettings().tickAbilityCap+=200000;
                    if(game2.getSettings().tickAbilityCap > 2000000) {
                        game2.getSettings().tickAbilityCap = 200000;
                    }
                }),
                new MenuOption("menu.setting.performance.exile_lag_culprits", (option, game2, window2, screen) -> {
                    game2.getSettings().exileLagCulprits = !game2.getSettings().exileLagCulprits;
                })
        ));
    }

    @Override
    public void display(TextGraphics textG) { //Display current selection for each setting.
        super.display(textG);
        List<String> sStrings = new ArrayList<>();

        sStrings.add(TextUtil.translate("word."+settings.cacheSounds));
        sStrings.add(String.valueOf(settings.tickAbilityCap));
        sStrings.add(TextUtil.translate("word."+settings.exileLagCulprits));

        short index = 0;
        while(index < sStrings.size()) {
            if(writeNewValue(textG, options.get(index), sStrings.get(index))==1) {break;}
            index++;
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null && keyStroke.getKeyType() == KeyType.Escape) {
            settings.save();
        }
    }
}
