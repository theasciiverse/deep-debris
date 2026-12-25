package debris.render.screen;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.MathUtil;
import debris.TextUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AccessibilityConfigScreen extends BaseConfigScreen {
    public AccessibilityConfigScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.setting.text_size_restart", (option, game2, window2, screen) -> {
                    game2.getSettings().textSize += 2;
                    if(game2.getSettings().textSize > 60) {game2.getSettings().textSize = 28;}
                }),
                new MenuOption("menu.setting.tick_time", (option, game2, window2, screen) -> {
                    game2.getSettings().tickRate = (float)MathUtil.round(game2.getSettings().tickRate+0.1f, 1);
                    if(game2.getSettings().tickRate > 2f) {game2.getSettings().tickRate = 1f;}
                }),
                new MenuOption("menu.setting.paused_movement", (option, game2, window2, screen) -> {
                    game2.getSettings().allowPausedMovement = !game2.getSettings().allowPausedMovement;
                }),
                new MenuOption("menu.setting.pause_when_hurt", (option, game2, window2, screen) -> {
                    game2.getSettings().hurtAutoPause = !game2.getSettings().hurtAutoPause;
                }),
                new MenuOption("menu.setting.opacity_fade", (option, game2, window2, screen) -> {
                    game2.getSettings().opacityFade = !game2.getSettings().opacityFade;
                    if(!game2.getSettings().opacityFade) {game2.getSettings().opacityIcons = true;}
                }),
                new MenuOption("menu.setting.show_opacity_icons", (option, game2, window2, screen) -> {
                    game2.getSettings().opacityIcons = !game2.getSettings().opacityIcons;
                }),
                new MenuOption("menu.setting.depth_numbers", (option, game2, window2, screen) -> {
                    game2.getSettings().depthNumbers = !game2.getSettings().depthNumbers;
                }),
                new MenuOption("menu.setting.view_layer_below", (option, game2, window2, screen) -> {
                    game2.getSettings().viewLayerBelow = !game2.getSettings().viewLayerBelow;
                })
        ));
    }

    @Override
    public void display(TextGraphics textG) { //Display current selection for each setting.
        super.display(textG);
        List<String> sStrings = new ArrayList<>();

        sStrings.add(String.valueOf(settings.textSize));
        sStrings.add(String.valueOf(settings.tickRate));
        sStrings.add(TextUtil.translate("word."+settings.allowPausedMovement));
        sStrings.add(TextUtil.translate("word."+settings.hurtAutoPause));
        sStrings.add(TextUtil.translate("word."+settings.opacityFade));
        sStrings.add(TextUtil.translate("word."+settings.opacityIcons));
        sStrings.add(TextUtil.translate("word."+settings.depthNumbers));
        sStrings.add(TextUtil.translate("word."+settings.viewLayerBelow));


        short index = 0; //The first two entries are empty, so we start on the third.
        while(index < sStrings.size()) {
            if(writeNewValue(textG, options.get(index), sStrings.get(index)) == 1) {break;}
            index++;
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if(keyStroke != null && keyStroke.getKeyType() == KeyType.Escape) {
            game.getSettings().save();
        }
    }
}
