package debris.cube;

/**
 * Local events are always triggered by actions related to the cube itself. This is more efficient than reading through
 * every cube in the world only to test if it's the same cube.
 * Local events are almost always queried before WorldEvents.
 */
public enum LocalEvent {
    /** For abilities which don't trigger, but are queried by other abilities. */
    Nothing("Nothing"),
    /**
     * Called after the new cube is initialized but before placement into the world. Input 0 is the cube is being created by world, 1 if sky, 2 if
     * another cube, 3 if from player. However, while Sky and World are distinguished, not all World creations are sky creations, while all Sky
     * creations are world creations. If the output is -1, the cube will not spawn.
     */
    BeforeCubeCreatesHere("BeforeCubeCreatesHere"),
    /**
     * Called after cube is initialized but before placement into the world. Input 0 is the cube is being created by world, 1 if sky, 2 if another
     * cube, 3 if from player. However, while Sky and World are distinguished, not all World creations are sky creations, while all Sky creations
     * are world creations. If the output is -1, the cube will not spawn.
     */
    BeforeThisCreates("BeforeThisCreates"),
    /** Before this cube spawns another cube. If input remains 1, the cube will be created. */
    BeforeThisCreatesOther("BeforeThisCreatesOther"),
    /**
     * After this spawns into the world. Input 0 is the cube was created by world, 1 if sky, 2 if another cube, 3 if from player. However, while
     * Sky and World are distinguished, not all World creations are sky creations, while all Sky creations are world creations.
     */
    AfterThisCreates("AfterThisCreates"),
    /** After this cube creates another. Input is source ordinal. */
    AfterThisCreatesOther("AfterThisCreatesOther"),
    /** If the input remains 1, the cube will die. */
    BeforeThisDies("BeforeThisDies"),
    AfterThisDies("AfterThisDies"),
    /**
     * Input represents new position, which may be modified to alter the result. Keep in mind this will trigger even if
     * the move is to the same tile.
     */
    BeforeThisMoves("BeforeThisMoves"),
    /** Input represents old position. */
    AfterThisMoves("AfterThisMoves"),
    /**
     * Input is the cube's attempted new position. Can be altered. Keep in mind this will trigger even if the move is to
     * the same tile.
     */
    BeforeCubeLeavesThis("BeforeCubeLeavesThis"),
    /**
     * Input is the cube's new attempted position. Called only when another cube enters this, not if this enters another
     * cube. Input can be altered. Keep in mind this will trigger even if the move is to the same tile.
     */
    BeforeCubeEntersThis("BeforeCubeEntersThis"),
    /**
     * Input is the cube's new attempted position. Called only when another cube enters this, not if this enters another
     * cube. Input can be altered. Keep in mind this will trigger even if the move is to the same tile.
     */
    BeforeCubeEntersAboveThis("BeforeCubeEntersAboveThis"),
    /**
     * Input is this cube's previous position. Called only when this moves into a cube, not if another cube enters this.
     */
    AfterThisEntersCube("AfterThisEntersCube"),
    /**
     * Input is the entering cube's previous position. Called only when another cube enters this, not if this enters
     * another cube.
     */
    AfterCubeEntersThis("AfterCubeEntersThis"),
    /**
     * Input is the entering cube's previous position. Called only when another cube enters this, not if this enters
     * another cube.
     */
    AfterCubeEntersAboveThis("AfterCubeEntersAboveThis"),
    /** Input is increment. */
    BeforeThisChangesMaxHealth("BeforeThisChangesMaxHealth"),
    /** Input is increment. Also triggers when changes own health, thus filter if necessary. */
    BeforeThisChangesMaxHealthOther("BeforeThisChangesMaxHealthOther"),
    /** Input is increment. */
    AfterThisChangesMaxHealth("AfterThisChangesMaxHealth"),
    /** Input is increment. */
    AfterThisChangesMaxHealthOther("AfterThisChangesMaxHealthOther"),
    /** Input is increment. */
    BeforeCubeAboveChangesHealth("BeforeCubeAboveChangesHealth"),
    /** Input is increment. */
    BeforeThisChangesHealth("BeforeThisChangesHealth"),
    /** Input is increment. */
    BeforeThisHeals("AfterThisHeals"),
    /** Input is increment. */
    BeforeThisDamages("BeforeThisDamages"),
    /** Input is increment. Also triggers when changes own health, thus filter if necessary */
    BeforeThisChangesHealthOther("BeforeThisChangesHealthOther"),
    /** Input is increment. */
    BeforeThisHealsOther("BeforeThisHealsOther"),
    /** Input is increment. Also triggers when changes own health, thus filter if necessary */
    BeforeThisDamagesOther("BeforeThisDamagesOther"),
    /** Input is increment. */
    AfterThisChangesHealth("AfterThisChangesHealth"),
    /** Input is increment. */
    AfterThisHeals("AfterThisHeals"),
    /** Input is increment. */
    AfterThisDamages("AfterThisDamages"),
    /** Input is increment. Also triggers when changes own health, thus filter if necessary */
    AfterThisChangesHealthOther("AfterThisChangesHealthOther"),
    /** Input is increment. Also triggers when changes own health, thus filter if necessary */
    AfterThisHealsOther("AfterThisHealsOther"),
    /** Input is increment. Also triggers when changes own health, thus filter if necessary */
    AfterThisDamagesOther("AfterThisDamagesOther"),
    /** If input remains 1, the cube will gain the ability. */
    BeforeThisGainsAbility("BeforeThisGainsAbility"),
    /** If input remains 1, the cube will lose the ability. */
    BeforeThisDropsAbility("BeforeThisDropsAbility"),
    AfterThisGainsAbility("AfterThisGainsAbility"),
    AfterThisDropsAbility("AfterThisDropsAbility"),
    /** After a cube dies, this local event receives first priority. */
    AfterThisKills("AfterThisKills"),
    /**
     * Input is the faction to be gained. If set to -1, no faction will be acquired, otherwise cube gains the faction of
     * input.
     */
    BeforeThisGainsFaction("BeforeThisGainsFaction"),
    /**
     * Input is the faction to be lost. If set to -1, no faction will be lost, otherwise cube loses the faction of
     * input.
     */
    BeforeThisDropsFaction("BeforeThisDropsFaction"),
    /** Input is the acquired faction. */
    AfterThisGainsFaction("AfterThisGainsFaction"),
    /** Input is the dropped faction. */
    AfterThisDropsFaction("AfterThisDropsFaction");

    public final String aliasKey;

    LocalEvent(String aliasKey) {
        this.aliasKey = aliasKey;
    }
}
