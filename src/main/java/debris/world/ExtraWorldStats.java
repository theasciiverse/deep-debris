package debris.world;

import debris.cube.map.CubeCategory2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;

public final class ExtraWorldStats {
    public int startTick;
    /**
     * Tracked non-exiles.
     */
    public final CubeCategory2IntMap categoryDeaths = new CubeCategory2IntMap();

    /**
     * Tracks whenever a cube is created, regardless of source.
     */
    public int allCreated = 0;

    /**
     * Total amount of skyfalls accumulated through the run, expressed for each CubeCategory.
     */
    public final CubeCategory2IntMap skyfallsAcc = new CubeCategory2IntMap();

    /**
     * Tracked non-silent creations.
     */
    public final Int2IntMap factionCreations = new Int2IntLinkedOpenHashMap();

    /**
     * Tracked non-exiles.
     */
    public final Int2IntMap factionDeaths = new Int2IntLinkedOpenHashMap();

    /**
     * Tracked non-silent creations.
     */
    public final CubeCategory2IntMap categoryCreations = new CubeCategory2IntMap();

    /**
     * Tracked placements from the player crafting system.
     */
    public final CubeCategory2IntMap categoryPlacements = new CubeCategory2IntMap();
}
