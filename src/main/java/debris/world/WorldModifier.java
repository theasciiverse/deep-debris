package debris.world;

public enum WorldModifier {
    HARDCORE("world.hardcore"),
    TETHERCORE("menu.world.setting.tether_enabled"),
    HUNGER("menu.world.setting.hunger"),
    EASE("menu.world.setting.ease")
    ;

    public final String translationKey;

    WorldModifier(String translationKey) {
        this.translationKey = translationKey;
    }
}
