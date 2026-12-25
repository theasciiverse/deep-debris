package debris;

import debris.option.KeyList;
import debris.world.World;
import it.unimi.dsi.fastutil.chars.CharArrayList;
import it.unimi.dsi.fastutil.chars.CharList;

public enum MenuHint {
    STAGGER_WIRES,
    QUICK_COUNTER,
    TICKING_PAUSED((l)-> CharList.of(l.tickWorldKey)),
    HARDCORE,
    README,
    SET_CAMERA((l)-> CharList.of(l.setCameraKey, l.setCameraToPlayerKey)),
    USE_TAB,
    USE_SEARCH_CUBESCREEN((l)-> CharList.of(l.searchKey)),
    TOGGLE_AFFORDABLE((l)-> CharList.of(l.toggleAffordableOnly)),
    USE_EVOKE,
    USE_ASSASSINATE,
    ROCK_NAVIGATION,
    USE_BRANDING,
    BUILD_FARM,
    LIMITED_POOL,
    ATTACK_RETENTION,
    VOLATILITY_SCALING,
    FALL_RATE_SCALING,
    PHYLACTERY_DOPPEL,
    TARGET_SAME((l)-> CharList.of(l.currentTileKey)),
    UNIQUE_CAP((l)-> CharList.of((char)(World.UNIQUECAP+TextUtil.NUMBER_CHARACTER_START))),
    HOTBAR((l)-> CharList.of(l.hot1, l.hot2, l.hot3, l.hot4)),
    REMOVE_ABILITY((l)-> CharList.of(l.playerInfoCubeScreenKey)),
    MENU_KEYS((l)-> CharList.of(l.help)),
    UNIQUE_PRESENCE((l)-> CharList.of(l.statsKey))
    ;
    private final KeysGetter keysGetter;

    MenuHint() {
        this.keysGetter = ((a)->new CharArrayList());
    }

    MenuHint(KeysGetter keysGetter) {
        this.keysGetter = keysGetter;
    }

    public String getKey() {
        return "hint."+name().toLowerCase();
    }

    public String translate(KeyList currentKeyBindings) {
        String key = getKey();
        CharList keyMappings = keysGetter.getMappings(currentKeyBindings);

        return TextUtil.translate(key, keyMappings.toCharArray());
    }

    public interface KeysGetter {
        /** Get this AudioType's specific volume, not accounting for master volume. */
        CharList getMappings(KeyList keyList);
    }
}
