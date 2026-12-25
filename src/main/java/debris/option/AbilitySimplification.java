package debris.option;

public enum AbilitySimplification {
    NONE("menu.setting.simple_abilities.none"),
    COMMON("menu.setting.simple_abilities.common"),
    ALL("menu.setting.simple_abilities.all");

    public final String translationKey;

    AbilitySimplification(String translationKey) {
        this.translationKey = translationKey;
    }
}