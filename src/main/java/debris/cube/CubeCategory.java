package debris.cube;

import com.googlecode.lanterna.TextColor;

/**
 * Cube categories represent how significantly a cube impacts gameplay, and its frequency to appear in the game.
 * Cubes marked with TOKEN or CRAFTONLY will never appear as part of natural falling.
 */
public enum CubeCategory {
    PLAYER(new TextColor.RGB(31,81,255)),
    TOKEN(TextColor.ANSI.GREEN_BRIGHT),
    TERRAIN(TextColor.ANSI.WHITE_BRIGHT),
    FEATURE(TextColor.ANSI.CYAN_BRIGHT),
    VOLATILE(TextColor.ANSI.MAGENTA_BRIGHT),
    CRAFTONLY(new TextColor.RGB(31,81,255)),
    UNIQUE(TextColor.ANSI.RED_BRIGHT);
    public final TextColor mapColour;

    CubeCategory(TextColor mapColour) {
        this.mapColour = mapColour;
    }
}
