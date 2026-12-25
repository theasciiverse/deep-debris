package debris.world.event;

/**
 * WorldEvents are triggered whenever something occurs in the world, and these signals are dispatched to every cube.
 * If a cube possessed a related trigger, it will continue with its action.
 */
public enum WorldEvent {
    /** Provides the current time the world has existed, as input. 50 ticks occur within a second. */
    EveryTick("EveryTick"),
    /**
     * Cube position is not yet set, and its future position is provided as input. Input can be modified. Keep in mind
     * this will trigger even if the move is to the same tile.
     */
    BeforeCubeMoves("BeforeCubeMoved"),
    /** Cube position is set. Previous location is provided as input, but unused as output. */
    AfterCubeMoves("AfterCubeMoved"),
    CubeChanges("CubeChanged"),
    /** Called before cube health is updated, and queries the increment by which the health will be modified. */
    CubeHealthChanging("CubeHealthChanging"),
    /**
     * Called before cube health is healed (accepts value 0 from heal()), and queries the increment by which the health
     * will be modified.
     */
    CubeHealed("CubeHealed"),
    /**
     * Called before cube health is damaged (accepts value 0 from damage()), and queries the increment by which the
     * health will be modified.
     */
    CubeDamaging("CubeDamaging"),
    /** Called before cube max health is updated, and queries the increment by which the max health will be modified. */
    CubeMaxHealthChanged("CubeMaxHealthChanged"),
    /**
     * Called after cube is initialized but before placement into the world.
     * Input 0 is the cube was created by world, 1 if sky, 2 if another cube, 3 if from player. However, while Sky and World are distinguished, not
     * all World creations are sky creations, while all Sky creations are world creations.
     */
    BeforeCubeCreates("BeforeCubeCreated"),
    /**
     * Called after a cube has been placed into the world. Input 0 is the cube was created by world, 1 if sky, 2 if another cube, 3 if from player.
     * However, while Sky and World are distinguished, not all World creations are sky creations, while all Sky creations are world creations.
     */
    CubeCreates("CubeCreated"),
    /** If input remains 1, the cube will gain the ability. */
    BeforeCubeGainsAbility("BeforeCubeGainsAbility"),
    /** Called after a cube gains an ability. Input is 0 and output is unused. */
    AfterCubeGainsAbility("AfterCubeGainsAbility"),
    /** If input remains 1, the cube will lose the ability. */
    BeforeCubeDropsAbility("BeforeCubeDropsAbility"),
    /** Called after a cube loses an ability. Input is 0 and output is unused. */
    AfterCubeDropsAbility("AfterCubeGainsAbility"),
    /** If the input remains 1, the cube will die. */
    BeforeCubeDies("BeforeCubeDies"),
    AfterCubeDies("AfterCubeDies"),
    AfterPlayerDies("AfterPlayerDies"),
    /** Input is the double-represented value of the keyboard char. */
    AfterKeyPress("AfterKeyPress"),
    /**
     * Input is the faction to be gained. If set to -1, no faction will be acquired, otherwise cube gains the faction of
     * input.
     */
    BeforeCubeGainsFaction("BeforeCubeGainsFaction"),
    /**
     * Input is the faction to be lost. If set to -1, no faction will be lost, otherwise cube loses the faction of
     * input.
     */
    BeforeCubeDropsFaction("BeforeCubeDropsFaction"),
    /** Input is the acquired faction. */
    AfterCubeGainsFaction("AfterCubeGainsFaction"),
    /** Input is the dropped faction. */
    AfterCubeDropsFaction("AfterCubeDropsFaction");
    public final String aliasKey;

    WorldEvent(String aliasKey) {
        this.aliasKey = aliasKey;
    }
}
