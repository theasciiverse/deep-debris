package debris.world;

public enum GameMode {
    SURVIVAL("menu.world.setting.sandbox.survival", "SU"),
    SANDBOX("menu.world.setting.sandbox.sandbox", "C1"),
    SANDBOX_NO_FALL("menu.world.setting.sandbox.sandbox2", "C2");

    public final String translationKey;
    public final String abbreviation;

    GameMode(String translationKey, String abbreviation) {
        this.translationKey = translationKey;
        this.abbreviation = abbreviation;
    }
}
