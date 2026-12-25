package debris.world;

public enum CreationType {
    /**
     * From WorldCube. However, while Sky and World are distinguished, not all World creations are sky creations, while all Sky creations are world
     * creations.
     */
    WORLD,
    /**
     * From sky. However, while Sky and World are distinguished, not all World creations are sky creations, while all Sky creations are world
     * creations.
     */
    SKY,
    /**
     * From cube.
     */
    CUBE,
    /**
     * From Player. Only applies to crafted cubes, not player abilities.
     */
    PLAYER
}
