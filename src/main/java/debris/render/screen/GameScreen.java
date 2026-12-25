package debris.render.screen;

import com.googlecode.lanterna.Symbols;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;
import debris.option.KeyList;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;

import java.awt.event.KeyEvent;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;


public abstract class GameScreen {
    protected Game game;
    protected Screen window;
    protected KeyStroke keyStroke;
    protected KeyEvent keyEvent; //I don't think anything uses this.

    public static final TextColor DISTINGUISHABLE_WHITE = new TextColor.RGB(135, 135, 135);
    protected TextColor borderColour = TextColor.ANSI.BLUE_BRIGHT;
    protected final TextColor backColour = TextColor.ANSI.BLACK;

    //String here is translation key.
    protected final Object2ObjectLinkedOpenHashMap<String, HelpKeybind> keybindHelps = new Object2ObjectLinkedOpenHashMap<>();
    protected boolean keybindHelpsShown = false;
    protected short helpsScroll = 0;

    /** Set this variable to a translation key, and the game will show a popup of the translated text. **/
    public String popupKey = null;
    /** Set this variable to any custom character embedded within a popup translation key. Usually these are characters for i.e. keybinds.**/
    public char[] popupChars = null;


    public GameScreen(Game game, Screen window) {
        this.game = game;
        this.window = window;

        keybindHelps.put("menu.help", (k)->String.valueOf(k.help));
        keybindHelps.put("menu.text_screenshot", (k)->String.valueOf(k.textScreenshot));
        //keybindHelps.put("word.navigate", (l)->"←→↑↓");
        //keybindHelps.put("word.enter", (l)->"ENTER");
        //keybindHelps.put("word.cancel", (l)->"ESC");
        keybindHelps.put("menu.auxiliary_enter", (l)->String.valueOf(l.auxEnter));
        keybindHelps.put("menu.auxiliary_cancel", (l)->String.valueOf(l.auxCancel));

        //Empty any remnants of the previous screen, if any.
        flushBox(window.newTextGraphics(), (short)window.getTerminalSize().getColumns(),
                (short)window.getTerminalSize().getRows(), (short)0, (short)0, backColour);
    }

    public void display(TextGraphics textG) {drawBorders(textG);}

    protected void drawBorders(TextGraphics textG) {
        int width = window.getTerminalSize().getColumns()-1;
        int height = window.getTerminalSize().getRows()-1;

        //Draw border
        //Corners
        textG.setBackgroundColor(backColour);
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
    }

    public void flushBox(TextGraphics textG, short boxLen, short boxHeight, short boxStartX, short boxStartY,
                         TextColor backgroundColour) {
        textG.setBackgroundColor(backgroundColour);
        short boxEndY = (short)(boxStartY+boxHeight);
        short boxEndX = (short)(boxStartX+boxLen);
        for(int y = boxStartY; y < boxEndY; y++) {
            for(int x = boxStartX; x < boxEndX; x++) {
                textG.setCharacter(x, y, ' ');
            }
        }
    }

    protected void doTextBoxBorders(TextGraphics textG, int interiorStartX, int interiorLength, int interiorStartY, int interiorHeight) {
        //Corners
        TextColor cornerColour = TextColor.ANSI.YELLOW_BRIGHT;
        textG.setForegroundColor(cornerColour);
        textG.setCharacter(interiorStartX-1, interiorStartY-1, Symbols.DOUBLE_LINE_TOP_LEFT_CORNER);
        textG.setCharacter(interiorStartX+interiorLength, interiorStartY-1, Symbols.DOUBLE_LINE_TOP_RIGHT_CORNER);
        textG.setCharacter(interiorStartX-1, interiorStartY+interiorHeight, Symbols.DOUBLE_LINE_BOTTOM_LEFT_CORNER);
        textG.setCharacter(interiorStartX+interiorLength, interiorStartY+interiorHeight, Symbols.DOUBLE_LINE_BOTTOM_RIGHT_CORNER);

        //Borders
        TextColor borderColour = TextColor.ANSI.YELLOW;
        textG.drawLine(interiorStartX, interiorStartY-1, interiorStartX+interiorLength-1, interiorStartY-1,
                new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL).withForegroundColor(borderColour));
        textG.drawLine(interiorStartX, interiorStartY+interiorHeight, interiorStartX+interiorLength-1, interiorStartY+interiorHeight,
                new TextCharacter(Symbols.DOUBLE_LINE_HORIZONTAL).withForegroundColor(borderColour));
        textG.drawLine(interiorStartX-1, interiorStartY, interiorStartX-1, interiorStartY+interiorHeight-1,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(borderColour));
        textG.drawLine(interiorStartX+interiorLength, interiorStartY, interiorStartX+interiorLength, interiorStartY+interiorHeight-1,
                new TextCharacter(Symbols.DOUBLE_LINE_VERTICAL).withForegroundColor(borderColour));
    }

    /** This method is automatically called from Game.
     * If you would like to show a popup, manually set the `popupKey` to a valid translation key.
     * Set `popupChars` to any custom variables present in that translation.
     **/
    public void displayPopup(TextGraphics textG, String textKey) {
        String translated = TextUtil.translate(textKey, popupChars);
        String howToClose = TextUtil.translate("popup.how_to_close");

        TerminalSize size = textG.getSize();
        if(size.getColumns() == 0) {return;} //Prevent division by zero.
        int maxLength = size.getColumns()/2;

        int interiorLength = Math.max(howToClose.length()+2, Math.min(maxLength, translated.length()));
        List<String> text = TextUtil.fitText(translated, (short)interiorLength);
        int textBoxHeight = text.size();
        int interiorStartX = size.getColumns()/2-interiorLength/2;
        int interiorStartY = Math.max(0,size.getRows()/2-textBoxHeight/2);

        //Flush box
        flushBox(textG, (short)interiorLength, (short)textBoxHeight, (short)interiorStartX, (short)interiorStartY, TextColor.ANSI.BLACK);

        //Write everything.
        textG.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT).setBackgroundColor(TextColor.ANSI.BLACK);
        for(int y = interiorStartY, i = 0; i < text.size(); i++, y++) {
            textG.putString(interiorStartX, y, text.get(i));
        }

        //Draw borders.
        doTextBoxBorders(textG, interiorStartX, interiorLength, interiorStartY, textBoxHeight);

        //Inform how to close.
        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).setBackgroundColor(TextColor.ANSI.BLACK);
        textG.putString(interiorStartX+interiorLength/2-howToClose.length()/2,interiorStartY+textBoxHeight, howToClose);
    }

    public void displayKeybindPopup(TextGraphics textG) {
        String[] translations = new String[keybindHelps.size()];
        int i = 0;
        String desc;
        String bind;
        int longest = 0;
        for(Object2ObjectMap.Entry<String, HelpKeybind> entry : keybindHelps.object2ObjectEntrySet()) {
            bind = entry.getValue().onTrigger(game.getSettings().keys);
            if(!bind.isEmpty() && bind.isBlank()) {bind = TextUtil.translate("menu.keys.space");}
            desc = TextUtil.translate(entry.getKey());

            translations[i] = bind + " - " + desc;
            longest = Math.max(longest, translations[i].length());
            i++;
        }

        TerminalSize size = textG.getSize();

        int interiorLength = Math.min(size.getColumns()-2, longest);
        int interiorStartX = size.getColumns()/2-interiorLength/2;
        int interiorStartY = Math.max(0,size.getRows()/2-translations.length/2);
        i = helpsScroll;

        //Flush box
        flushBox(textG, (short)interiorLength, (short)translations.length, (short)interiorStartX, (short)interiorStartY, TextColor.ANSI.BLACK);

        //Write strings.
        textG.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT).setBackgroundColor(TextColor.ANSI.BLACK);
        for(int y = interiorStartY; i < translations.length; i++, y++) {
            textG.putString(interiorStartX, y, translations[i]);
        }

        doTextBoxBorders(textG, interiorStartX, interiorLength, interiorStartY, translations.length);
    }

    /**
     * //Fulfills the key queue and polls for current keyStroke.
     * @throws IOException Polls lanterna input for keystroke.
     */
    public void handleInput() throws IOException {
        keyStroke = window.pollInput(); //Set current keystroke.
        //If the player closes the tab, the application should not continue as a ghost.
        KeyList keys = game.getSettings().keys;
        if(keyStroke != null) {
            if(keyStroke.getKeyType() == KeyType.EOF) {
                game.quit();
            } else if(keyStroke.getKeyType() == KeyType.Character) {
                if(keyStroke.getCharacter() == keys.textScreenshot) {
                    saveScreenshot();
                }
                if(keyStroke.getCharacter() == keys.help) {
                    keybindHelpsShown = !keybindHelpsShown;
                    popupKey = null;
                    popupChars = null;
                } else if(keybindHelpsShown && keyStroke.getCharacter() == keys.scrollLeft1) {
                    if(helpsScroll > 0) {helpsScroll--;}
                } else if(keybindHelpsShown && keyStroke.getCharacter() == keys.scrollRight1) {
                    helpsScroll++;
                    short limit = (short)(Math.max(0, keybindHelps.size()-window.getTerminalSize().getRows()));
                    if(helpsScroll > limit) {helpsScroll = limit;}
                } else { //Any other key will disable helps.
                    closePopups();
                }
            } else { //Any other key will disable helps.
                closePopups();
            }
        }
    }

    public String saveScreenshot() {
        try {
            Files.createDirectories(Paths.get("./screenshots/")); //Create directory if it doesn't exist.

            FileOutputStream outputStream = new FileOutputStream("./screenshots/screenshot-"+TextUtil.standardDateFormat()+".txt");

            byte[] strToBytes = window.toString().getBytes();
            outputStream.write(strToBytes);

            outputStream.close();
            return this.window.toString();
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setKeyEvent(KeyEvent event) {this.keyEvent = event;}

    public boolean isKeybindHelpsShown() {return keybindHelpsShown;}

    public void closePopups() {
        keybindHelpsShown = false;
        popupKey = null;
        popupChars = null;
    }
}
