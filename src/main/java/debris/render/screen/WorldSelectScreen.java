package debris.render.screen;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;
import debris.data.FileUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;
import java.util.stream.Collectors;

public class WorldSelectScreen extends MenuScreen {
    private int confirm = -1;

    public WorldSelectScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, FileUtil.getSessionDirs().stream().map(f -> new MenuOption(new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(Date.from(Instant.ofEpochSecond(f.lastModified()/1000))) + " " + f.getName(),
                (option, game2, window2, screen) -> {
                    game2.session = FileUtil.readWorld(f);
                    game2.currentScreen = new WorldScreen(game2, window2, game2.session);
                })).collect(Collectors.toList()));

        keybindHelps.put("menu.world.delete", (l)->"DEL");
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);
        if(options.isEmpty()) {return;} //Nothing to do.

        int boxLen = window.getTerminalSize().getColumns()-2;
        String sString;

        File dirToView = FileUtil.getSessionDirs().get(cursorIndex);
        File preview = Paths.get(dirToView+"/preview.txt").toFile();
        if(confirm == -1) { //If we aren't confirming a world deletion.
            if(preview.exists()) { //Show preview if one exists.
                textG.setBackgroundColor(backColour).setForegroundColor(TextColor.ANSI.WHITE);
                try {
                    BufferedReader reader = new BufferedReader(new FileReader(preview, StandardCharsets.UTF_8));

                    String line;
                    for(int y = 1; y < 14 && (line = reader.readLine()) != null; y++) {
                        textG.putString(boxLen-10, y, line);
                    }

                    reader.close();
                } catch(IOException e) {
                    throw new RuntimeException(e);
                }
            }
        } else {
            sString = TextUtil.translate("menu.confirm_delete");
            writeNewValue(textG, options.get(cursorIndex), sString);
        }
    }

    @Override
    public void handleInput() throws IOException {
        int prevIndex = cursorIndex;
        super.handleInput();
        if(cursorIndex != prevIndex) { //Cursor has moved. And if cursor moved, we already know the input was navigation, and thus can move on.
            confirm = -1;
            return;
        }
        if(keyStroke != null && keyStroke.getKeyType() == KeyType.Delete && !options.isEmpty()) {
            if(confirm != -1) {
                File dirToDel = FileUtil.getSessionDirs().get(cursorIndex);
                for(File saveData : Objects.requireNonNull(dirToDel.listFiles())) {
                    if(!saveData.delete()) {
                        throw new RuntimeException("Fatal. Illegal deletion attempted.");
                    }
                }
                if(!dirToDel.delete()) {
                    throw new RuntimeException("Fatal. Illegal deletion attempted.");
                }
                options.remove(cursorIndex);
                confirm = -1;
                cursorIndex = Math.max(0, Math.min(cursorIndex,options.size()-1)); //If last index, be sure cursor is set back to within bounds.
            } else {
                confirm = cursorIndex;
            }
        }
    }
}
