package debris.cube.ability;

import debris.MathUtil;
import debris.cube.Cube;
import debris.world.World;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public final class AbilityMethods {
    /**
     * This method is intended for attaining cubes from the immediate 26 directions, and will otherwise provide false
     * results.
     * @param startPos  The initial position.
     * @param increment The value by which the position would be increment.
     * @return The cubes of the new position if valid under the world size, otherwise null if invalid or no cubes are
     * present.
     */
    public static List<Cube> getCubesIfNoSpill(World world, int startPos, int increment) {
        final byte size = world.size;
        final short squareSize = world.area;
        final int endPos = startPos+increment;
        short[] startCoords;
        short[] endCoords;
        if(startPos > -1) {
            startCoords = new short[]{(short)((startPos%squareSize)%size), (short)((startPos%(squareSize))/size)};
        } else { //If negative. World is weird as only Z can be negative.
            startCoords = new short[]{(short)((size-1)+(((startPos+1)%squareSize)%size)),
                    (short)((size-1)+(((startPos+1)%squareSize)/size))};
        }
        if(endPos > -1) {
            endCoords = new short[]{(short)((endPos%squareSize)%size), (short)((endPos%(squareSize))/size),
                    (short)(endPos/squareSize)};
        } else { //If negative. World is weird as only Z can be negative.
            endCoords = new short[]{(short)((size-1)+(((endPos+1)%squareSize)%size)),
                    (short)((size-1)+(((endPos+1)%squareSize)/size))};
        }

        //If would increase or decrease either X or Y positions by more than one.
        if(Math.abs(endCoords[0]-startCoords[0]) > 1 || Math.abs(endCoords[1]-startCoords[1]) > 1) {
            return null;
        }
        return world.cubes.get(startPos+increment);
    }

    /**
     * This method is intended for attaining cubes from the immediate 26 directions, and will otherwise provide false
     * results.
     * @param startPos  The initial position.
     * @param increment The value by which the position would be increment.
     * @return If the new position does not spill over the world border.
     */
    public static boolean isSpillSafe(World world, int startPos, int increment) {
        byte size = world.size;
        int squareSize = world.area;
        int endPos = startPos+increment;
        short[] startCoords;
        short[] endCoords;
        if(startPos > -1) {
            startCoords = new short[]{(short)((startPos%squareSize)%size), (short)((startPos%(squareSize))/size)};
        } else { //If negative. World is weird as only Z can be negative.
            startCoords = new short[]{(short)((size-1)+(((startPos+1)%squareSize)%size)),
                    (short)((size-1)+(((startPos+1)%squareSize)/size))};
        }
        if(endPos > -1) {
            endCoords = new short[]{(short)((endPos%squareSize)%size), (short)((endPos%(squareSize))/size),
                    (short)(endPos/(squareSize))};
        } else { //If negative. World is weird as only Z can be negative.
            endCoords = new short[]{(short)((size-1)+(((endPos+1)%squareSize)%size)),
                    (short)((size-1)+(((endPos+1)%squareSize)/size))};
        }
        //If would increase or decrease either X or Y positions by more than one.
        return Math.abs(endCoords[0]-startCoords[0]) <= 1 && Math.abs(endCoords[1]-startCoords[1]) <= 1;
    }

    /**
     * This method is intended for attaining cubes from the immediate 26 directions, and will otherwise provide false
     * results.
     * @param startPos The initial position.
     * @param endPos   The end position.
     * @return If the new position does not spill over the world border.
     */
    public static boolean isPosSpillSafe(World world, int startPos, int endPos) {
        byte size = world.size;
        int squareSize = world.area;
        short[] startCoords;
        short[] endCoords;
        if(startPos > -1) {
            startCoords = new short[]{(short)((startPos%squareSize)%size), (short)((startPos%(squareSize))/size)};
        } else { //If negative. World is weird as only Z can be negative.
            startCoords = new short[]{(short)((size-1)+(((startPos+1)%squareSize)%size)),
                    (short)((size-1)+(((startPos+1)%squareSize)/size))};
        }
        if(endPos > -1) {
            endCoords = new short[]{(short)((endPos%squareSize)%size), (short)((endPos%(squareSize))/size),
                    (short)(endPos/(squareSize))};
        } else { //If negative. World is weird as only Z can be negative.
            endCoords = new short[]{(short)((size-1)+(((endPos+1)%squareSize)%size)),
                    (short)((size-1)+(((endPos+1)%squareSize)/size))};
        }

        //If would increase or decrease either X or Y positions by more than one.
        return Math.abs(endCoords[0]-startCoords[0]) <= 1 && Math.abs(endCoords[1]-startCoords[1]) <= 1;
    }

    public static List<Cube> getRandomCubeList(World world) {
        it.unimi.dsi.fastutil.objects.ObjectCollection<List<Cube>> cubeLists = world.cubes.values();
        return cubeLists.stream().toList().get(world.rand.nextInt(cubeLists.size()));
    }

    public static IntList getMovablePositionsAtLayer(World world, int z) {
        int area = world.area;
        int bounds = z*area+area;

        IntList movable = new IntArrayList();
        for(z = z*area; z < bounds; z++) { //Yes, we're re-using the z variable for world position.
            if(world.canMoveInto(z)) {movable.add(z);}
        }

        return movable;
    }

    public static List<List<Cube>> getCubeListsAtLayer(World world, int z) {
        int area = world.area;
        int bounds = z*area+area;

        List<List<Cube>> lists = new ArrayList<>();
        List<Cube> toAdd;
        for(z = z*area; z < bounds; z++) { //Yes, we're re-using the z variable for world position.
            toAdd = world.cubes.get(z);
            if(toAdd != null && !toAdd.isEmpty()) {lists.add(toAdd);}
        }

        return lists;
    }

    public static List<Cube> getRandomCubeListAtLayer(World world, int z) {
        List<List<Cube>> lists = getCubeListsAtLayer(world, z);
        return lists.isEmpty() ? new ArrayList<>() : lists.get(world.rand.nextInt(lists.size()));
    }

    /**
     * Returns all cubelists within all 26 cubic directions from the specified position.
     * @param worldPos The position to acquire adjacent cubes from.
     * @param world    The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubelists to worldPos, each layer beginning from the lower
     * bottom-left, and ending in the middle. Second (middle) layer begins at array position 9, while the final layer
     * starts at position 17. Lists may be null or empty.
     */
    public static List<Cube>[] getAllAdjacentCubes(int worldPos, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[26];
        int totalSize = world.area;
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -1-world.size-totalSize);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, -world.size-totalSize);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, 1-world.size-totalSize);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, 1-totalSize);
        adjacents[4] = getCubesIfNoSpill(world, worldPos, 1+world.size-totalSize);
        adjacents[5] = getCubesIfNoSpill(world, worldPos, world.size-totalSize);
        adjacents[6] = getCubesIfNoSpill(world, worldPos, -1+world.size-totalSize);
        adjacents[7] = getCubesIfNoSpill(world, worldPos, -1-totalSize);
        adjacents[8] = getCubesIfNoSpill(world, worldPos, -totalSize);
        adjacents[9] = getCubesIfNoSpill(world, worldPos, -1-world.size);
        adjacents[10] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[11] = getCubesIfNoSpill(world, worldPos, 1-world.size);
        adjacents[12] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[13] = getCubesIfNoSpill(world, worldPos, 1+world.size);
        adjacents[14] = getCubesIfNoSpill(world, worldPos, +world.size);
        adjacents[15] = getCubesIfNoSpill(world, worldPos, -1+world.size);
        adjacents[16] = getCubesIfNoSpill(world, worldPos, -1);
        adjacents[17] = getCubesIfNoSpill(world, worldPos, -1-world.size+totalSize);
        adjacents[18] = getCubesIfNoSpill(world, worldPos, -world.size+totalSize);
        adjacents[19] = getCubesIfNoSpill(world, worldPos, 1-world.size+totalSize);
        adjacents[20] = getCubesIfNoSpill(world, worldPos, 1+totalSize);
        adjacents[21] = getCubesIfNoSpill(world, worldPos, 1+world.size+totalSize);
        adjacents[22] = getCubesIfNoSpill(world, worldPos, world.size+totalSize);
        adjacents[23] = getCubesIfNoSpill(world, worldPos, -1+world.size+totalSize);
        adjacents[24] = getCubesIfNoSpill(world, worldPos, -1+totalSize);
        adjacents[25] = getCubesIfNoSpill(world, worldPos, totalSize);
        return adjacents;
    }

    /**
     * Returns all cubelists within all 17 cubic directions from the specified position.
     * @param worldPos The position to acquire adjacent cubes from.
     * @param world    The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubelists to worldPos, each layer beginning from the lower
     * bottom-left, and ending in the middle. Top layer begins at array position 8. Lists may be null or empty.
     */
    public static List<Cube>[] getAllHorizontalAdjacentCubesAndAbove(int worldPos, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[17];
        int totalSize = world.area;
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -1-world.size);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, 1-world.size);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[4] = getCubesIfNoSpill(world, worldPos, 1+world.size);
        adjacents[5] = getCubesIfNoSpill(world, worldPos, +world.size);
        adjacents[6] = getCubesIfNoSpill(world, worldPos, -1+world.size);
        adjacents[7] = getCubesIfNoSpill(world, worldPos, -1);
        adjacents[8] = getCubesIfNoSpill(world, worldPos, -1-world.size+totalSize);
        adjacents[9] = getCubesIfNoSpill(world, worldPos, -world.size+totalSize);
        adjacents[10] = getCubesIfNoSpill(world, worldPos, 1-world.size+totalSize);
        adjacents[11] = getCubesIfNoSpill(world, worldPos, 1+totalSize);
        adjacents[12] = getCubesIfNoSpill(world, worldPos, 1+world.size+totalSize);
        adjacents[13] = getCubesIfNoSpill(world, worldPos, world.size+totalSize);
        adjacents[14] = getCubesIfNoSpill(world, worldPos, -1+world.size+totalSize);
        adjacents[15] = getCubesIfNoSpill(world, worldPos, -1+totalSize);
        adjacents[16] = getCubesIfNoSpill(world, worldPos, totalSize);
        return adjacents;
    }

    /**
     * Returns all cubelists immediately within the eight horizontal directions of the specified position.
     * @param worldPos The position to acquire adjacent cubes from.
     * @param world    The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubelists to worldPos, beginning from the bottom-left. Lists may
     * be null or empty.
     */
    public static List<Cube>[] getHorizontallyAdjacentCubes(int worldPos, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[8];
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -1-world.size);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, 1-world.size);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[4] = getCubesIfNoSpill(world, worldPos, 1+world.size);
        adjacents[5] = getCubesIfNoSpill(world, worldPos, world.size);
        adjacents[6] = getCubesIfNoSpill(world, worldPos, -1+world.size);
        adjacents[7] = getCubesIfNoSpill(world, worldPos, -1);
        return adjacents;
    }

    /**
     * Returns the cubes immediately within the eight horizontal directions of the specified position.
     * @param x     The X position to acquire adjacent cubes from.
     * @param y     The Y position to acquire adjacent cubes from.
     * @param z     The Z position to acquire adjacent cubes from.
     * @param world The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubes to worldPos, beginning from the bottom-left. Lists may be
     * null or empty.
     */
    public static List<Cube>[] getHorizontallyAdjacentCubes(short x, short y, short z, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[8];
        int worldPos = world.toMap(x, y, z);
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -1-world.size);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, 1-world.size);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[4] = getCubesIfNoSpill(world, worldPos, 1+world.size);
        adjacents[5] = getCubesIfNoSpill(world, worldPos, world.size);
        adjacents[6] = getCubesIfNoSpill(world, worldPos, -1+world.size);
        adjacents[7] = getCubesIfNoSpill(world, worldPos, -1);
        return adjacents;
    }

    /**
     * Returns all cubelists immediately within the eight horizontal directions of the specified position, and the
     * positions immediately above and below them.
     * @param worldPos The position to acquire adjacent cubes from.
     * @param world    The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubelists to worldPos, beginning from the bottom-left. Positions 8
     * and 9 in the array refer to below and above, respectively. Lists may be null or empty.
     */
    public static List<Cube>[] getHorizontallyAdjacentCubesUpDown(int worldPos, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[10];
        int totalSize = world.area;
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -1-world.size);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, 1-world.size);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[4] = getCubesIfNoSpill(world, worldPos, 1+world.size);
        adjacents[5] = getCubesIfNoSpill(world, worldPos, world.size);
        adjacents[6] = getCubesIfNoSpill(world, worldPos, -1+world.size);
        adjacents[7] = getCubesIfNoSpill(world, worldPos, -1);
        adjacents[8] = getCubesIfNoSpill(world, worldPos, -totalSize);
        adjacents[9] = getCubesIfNoSpill(world, worldPos, totalSize);
        return adjacents;
    }

    /**
     * Returns all cubelists immediately within the four horizontal cardinal directions of the specified position.
     * @param worldPos The position to acquire adjacent cubes from.
     * @param world    The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubelists to worldPos, beginning from the bottom. Lists may be
     * null or empty.
     */
    public static List<Cube>[] getCardinalCubes(int worldPos, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[4];
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, world.size);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, -1);
        return adjacents;
    }

    /**
     * Returns all positions in the four horizontal cardinal directions provided distance of the specified position.
     * @param worldPos The position to acquire positions from.
     * @param world    The world which the positions reside in.
     * @return A counter-clockwise list of valid positions at provided cardinal distance from worldPos.
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getCardinalPositionsAtDistance(int worldPos, World world, int distance) {
        int[] adjArray = new int[4];
        adjArray[0] = -world.size;
        adjArray[1] = 1;
        adjArray[2] = world.size;
        adjArray[3] = -1;

        Int2IntMap cur = new Int2IntArrayMap();
        for(int i : adjArray) {
            cur.put(i, worldPos);
        }

        for(int i2 = 0; i2 < distance; i2++) {
            for(int i : adjArray) {
                if(!cur.containsKey(i)) {continue;}
                if(isSpillSafe(world, cur.get(i), i)) {
                    cur.put(i, cur.get(i)+i);
                } else {
                    cur.remove(i);
                }
            }
        }

        IntList adjacents = new IntArrayList();
        for(int i : cur.values()) {adjacents.add(i);}
        return adjacents;
    }

    /**
     * Returns all cubelists immediately within the four horizontal cardinal directions of the specified position, and
     * the position above.
     * @param worldPos The position to acquire adjacent cubes from.
     * @param world    The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubelists to worldPos, beginning from the bottom, and ending with
     * the position above. Lists may be null or empty.
     */
    public static List<Cube>[] getCardinalCubesUp(int worldPos, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[5];
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, world.size);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, -1);
        adjacents[4] = getCubesIfNoSpill(world, worldPos, world.area);
        return adjacents;
    }

    /**
     * Returns all cubelists immediately within the six cardinal+up-down directions of the specified position.
     * @param worldPos The position to acquire adjacent cubes from.
     * @param world    The world which the cubes reside in.
     * @return A counter-clockwise array of adjacent cubelists to worldPos, beginning from the bottom.
     * Assuming the procedure is not interrupted by the world border, positions 4 and 5 in the array refer to below and
     * above, respectively. Lists may be null or empty.
     */
    public static List<Cube>[] getCardinalCubesUpDown(int worldPos, World world) {
        @SuppressWarnings("unchecked")
        List<Cube>[] adjacents = (ArrayList<Cube>[])new ArrayList[6];
        int totalSize = world.area;
        adjacents[0] = getCubesIfNoSpill(world, worldPos, -world.size);
        adjacents[1] = getCubesIfNoSpill(world, worldPos, 1);
        adjacents[2] = getCubesIfNoSpill(world, worldPos, world.size);
        adjacents[3] = getCubesIfNoSpill(world, worldPos, -1);
        adjacents[4] = getCubesIfNoSpill(world, worldPos, -totalSize);
        adjacents[5] = getCubesIfNoSpill(world, worldPos, totalSize);
        return adjacents;
    }

    /**
     * Returns all positions within all 26 cubic directions from the specified position.
     * @param worldPos The position to acquire adjacent positions from.
     * @param world    The world which the positions reside in.
     * @return A counter-clockwise list of adjacent positions to worldPos, each layer beginning from the lower
     * bottom-left, and ending in the middle.
     * Assuming the procedure is not interrupted by the world border, second (middle) layer begins at array position 9,
     * while the final layer starts at position 17.
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getAllAdjacentPositions(int worldPos, World world) {
        int[] adjArray = new int[26];
        int totalSize = world.area;
        adjArray[0] = -1-world.size-totalSize;
        adjArray[1] = -world.size-totalSize;
        adjArray[2] = 1-world.size-totalSize;
        adjArray[3] = 1-totalSize;
        adjArray[4] = 1+world.size-totalSize;
        adjArray[5] = world.size-totalSize;
        adjArray[6] = -1+world.size-totalSize;
        adjArray[7] = -1-totalSize;
        adjArray[8] = -totalSize;
        adjArray[9] = -1-world.size;
        adjArray[10] = -world.size;
        adjArray[11] = 1-world.size;
        adjArray[12] = 1;
        adjArray[13] = 1+world.size;
        adjArray[14] = world.size;
        adjArray[15] = -1+world.size;
        adjArray[16] = -1;
        adjArray[17] = -1-world.size+totalSize;
        adjArray[18] = -world.size+totalSize;
        adjArray[19] = 1-world.size+totalSize;
        adjArray[20] = 1+totalSize;
        adjArray[21] = 1+world.size+totalSize;
        adjArray[22] = world.size+totalSize;
        adjArray[23] = -1+world.size+totalSize;
        adjArray[24] = -1+totalSize;
        adjArray[25] = totalSize;

        IntList adjacents = new IntArrayList();
        for(int i : adjArray) {
            if(isSpillSafe(world, worldPos, i)) {adjacents.add(worldPos+i);}
        }
        return adjacents;
    }

    /**
     * Returns all positions of all 9 cubic directions below the specified position.
     * @param worldPos The position to acquire adjacent positions from.
     * @param world    The world which the positions reside in.
     * @return A counter-clockwise list of adjacent positions below provided worldPos
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getAllAdjacentPositionsBelow(int worldPos, World world) {
        int[] adjArray = new int[9];
        int totalSize = world.area;
        adjArray[0] = -1-world.size-totalSize;
        adjArray[1] = -world.size-totalSize;
        adjArray[2] = 1-world.size-totalSize;
        adjArray[3] = 1-totalSize;
        adjArray[4] = 1+world.size-totalSize;
        adjArray[5] = world.size-totalSize;
        adjArray[6] = -1+world.size-totalSize;
        adjArray[7] = -1-totalSize;
        adjArray[8] = -totalSize;

        IntList adjacents = new IntArrayList();
        for(int i : adjArray) {
            if(isSpillSafe(world, worldPos, i)) {adjacents.add(worldPos+i);}
        }
        return adjacents;
    }

    /**
     * Returns all positions immediately within the eight horizontal directions of the specified position.
     * @param worldPos The position to acquire adjacent positions from.
     * @param world    The world which the positions reside in.
     * @return A counter-clockwise list of adjacent positions to worldPos, beginning from the bottom-left.
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getHorizontallyAdjacentPositions(int worldPos, World world) {
        int[] adjArray = new int[8];
        adjArray[0] = -1-world.size;
        adjArray[1] = -world.size;
        adjArray[2] = 1-world.size;
        adjArray[3] = 1;
        adjArray[4] = 1+world.size;
        adjArray[5] = world.size;
        adjArray[6] = -1+world.size;
        adjArray[7] = -1;

        IntList adjacents = new IntArrayList();
        for(int i : adjArray) {
            if(isSpillSafe(world, worldPos, i)) {adjacents.add(worldPos+i);}
        }
        return adjacents;
    }

    /**
     * Returns the positions immediately within the eight horizontal directions of the specified position.
     * @param x     The X position to acquire adjacent positions from.
     * @param y     The Y position to acquire adjacent positions from.
     * @param z     The Z position to acquire adjacent positions from.
     * @param world The world which the positions reside in.
     * @return A counter-clockwise list of adjacent positions to worldPos, beginning from the bottom-left.
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getHorizontallyAdjacentPositions(short x, short y, short z, World world) {
        int[] adjArray = new int[8];
        int worldPos = world.toMap(x, y, z);
        adjArray[0] = -1-world.size;
        adjArray[1] = -world.size;
        adjArray[2] = 1-world.size;
        adjArray[3] = 1;
        adjArray[4] = 1+world.size;
        adjArray[5] = world.size;
        adjArray[6] = -1+world.size;
        adjArray[7] = -1;

        IntList adjacents = new IntArrayList();
        for(int i : adjArray) {
            if(isSpillSafe(world, worldPos, i)) {adjacents.add(worldPos+i);}
        }
        return adjacents;
    }

    /**
     * Returns all positions immediately within the eight horizontal directions of the specified position, and the
     * positions immediately above and below them.
     * @param worldPos The position to acquire adjacent positions from.
     * @param world    The world which the positions reside in.
     * @return A counter-clockwise list of adjacent positions to worldPos, beginning from the bottom-left.
     * Assuming the procedure is not interrupted by the world border, positions 8 and 9 in the array refer to below and
     * above, respectively.
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getHorizontallyAdjacentPositionsUpDown(int worldPos, World world) {
        int[] adjArray = new int[10];
        int totalSize = world.area;
        adjArray[0] = -1-world.size;
        adjArray[1] = -world.size;
        adjArray[2] = 1-world.size;
        adjArray[3] = 1;
        adjArray[4] = 1+world.size;
        adjArray[5] = world.size;
        adjArray[6] = -1+world.size;
        adjArray[7] = -1;
        adjArray[8] = -totalSize;
        adjArray[9] = totalSize;

        IntList adjacents = new IntArrayList();
        for(int i : adjArray) {
            if(isSpillSafe(world, worldPos, i)) {adjacents.add(worldPos+i);}
        }
        return adjacents;
    }

    /**
     * Returns all positions immediately within the four horizontal cardinal directions of the specified position.
     * @param worldPos The position to acquire adjacent positions from.
     * @param world    The world which the positions reside in.
     * @return A counter-clockwise list of adjacent positions to worldPos, beginning from the bottom.
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getCardinalPositions(int worldPos, World world) {
        int[] adjArray = new int[4];
        adjArray[0] = -world.size;
        adjArray[1] = 1;
        adjArray[2] = world.size;
        adjArray[3] = -1;

        IntList adjacents = new IntArrayList();
        for(int i : adjArray) {
            if(isSpillSafe(world, worldPos, i)) {adjacents.add(worldPos+i);}
        }
        return adjacents;
    }

    /**
     * Returns all positions immediately within the six cardinal+up-down directions of the specified position.
     * @param worldPos The position to acquire adjacent positions from.
     * @param world    The world which the positions reside in.
     * @return A counter-clockwise list of adjacent positions to worldPos, beginning from the bottom.
     * Assuming the procedure is not interrupted by the world border, positions 4 and 5 in the array refer to below and
     * above, respectively.
     * List may not contain all positions, as it will exclude those which are outside world border.
     */
    public static IntList getCardinalPositionsUpDown(int worldPos, World world) {
        int[] adjArray = new int[6];
        int totalSize = world.area;
        adjArray[0] = -world.size;
        adjArray[1] = 1;
        adjArray[2] = world.size;
        adjArray[3] = -1;
        adjArray[4] = -totalSize;
        adjArray[5] = totalSize;

        IntList adjacents = new IntArrayList();
        for(int i : adjArray) {
            if(isSpillSafe(world, worldPos, i)) {adjacents.add(worldPos+i);}
        }
        return adjacents;
    }

    public static boolean isPositionOnlyCubeIds(List<String> ids, int position, World world) {
        List<Cube> cubeList = world.cubes.get(position);
        int fails = 0;
        if(cubeList != null && !cubeList.isEmpty()) {
            for(Cube cube : cubeList) {
                for(String id : ids) {
                    if(!cube.id.equals(id)) {fails++;}
                }
                if(fails == ids.size()) {return false;}
                fails = 0;
            }
            return true;
        }
        return false;
    }

    public static boolean isPositionOnlyCubeId(String id, int position, World world) {
        List<Cube> cubeList = world.cubes.get(position);
        if(cubeList != null && !cubeList.isEmpty()) {
            for(Cube cube : cubeList) {
                if(!cube.id.equals(id)) {return false;}
            }
            return true;
        }
        return false;
    }

    public static boolean isCubeIdAtPosition(String id, int position, World world) {
        List<Cube> cubeList = world.cubes.get(position);
        if(cubeList != null && !cubeList.isEmpty()) {
            for(Cube cube : cubeList) {
                if(cube.id.equals(id)) {return true;}
            }
        }
        return false;
    }

    /**
     * Tests if a list of each cubes' abilities or ability complements contains a specific ability by id.
     * @param abilityId  The ID of the ability to compare other abilities against.
     * @param containers The cubes which may contain this ability.
     * @return If all cubes in the provided list bear an ability with abilityId.
     */
    public static boolean isAbilityContainedInAllCubes(String abilityId, List<Cube> containers) {
        boolean cubeContains = false;
        for(Cube container : containers) {
            cubeContains = false;
            for(Ability ability : container.getOriginalAbilities()) {
                if(ability.id.equals(abilityId)) {
                    cubeContains = true;
                    break;
                } else if(!ability.complements.isEmpty()) {
                    cubeContains = isAbilityContainedInAbility(abilityId, ability);
                    if(cubeContains) {
                        //There are no more checks possible for this cube.
                        break;
                    }
                }
            }
            if(!cubeContains) {return false;}
        }
        return cubeContains; //Either no cubes in list (false), or completed loop without fail.
    }

    /**
     * Tests if a list of cubes' abilities or ability complements contains a specific ability by id.
     * @param abilityId  The ID of the ability to compare other abilities against.
     * @param containers The cubes which may contain this ability.
     * @return If any ids of abilities or complements in the cube match the provided abilityId.
     */
    public static boolean isAbilityContainedInCubes(String abilityId, List<Cube> containers) {
        for(Cube container : containers) {
            for(Ability ability : container.getOriginalAbilities()) {
                if(ability.id.equals(abilityId)) {
                    return true;
                } else if(!ability.complements.isEmpty()) {
                    return isAbilityContainedInAbility(abilityId, ability);
                }
            }
        }
        return false;
    }

    /**
     * Tests if a cube's abilities or ability complements contains a specific ability by id.
     * @param abilityId The ID of the ability to compare other abilities against.
     * @param container The cube which may contain this ability.
     * @return If any ids of abilities or complements in the cube match the provided abilityId.
     */
    public static boolean isAbilityContainedInCube(String abilityId, Cube container) {
        for(Ability ability : container.getOriginalAbilities()) {
            if(ability.id.equals(abilityId)) {
                return true;
            } else if(!ability.complements.isEmpty()) {
                if(isAbilityContainedInAbility(abilityId, ability)) {return true;}
            }
        }
        return false; //If the above loop doesn't return anything, the cube lacks any abilities.
    }

    /**
     * Tests if a cube's abilities or ability complements contains a specific ability by id, then returns that ability.
     * @param abilityId The ID of the ability to compare other abilities against.
     * @param container The cube which may contain this ability.
     * @return The found ability if any ids of abilities or complements in the cube match the provided abilityId,
     * otherwise null.
     */
    public static Ability findAbilityInCube(String abilityId, Cube container) {
        for(Ability ability : container.getOriginalAbilities()) {
            if(ability.id.equals(abilityId)) {
                return ability;
            } else if(!ability.complements.isEmpty()) {
                Ability ab = findAbilityInAbility(abilityId, ability);
                if(ab != null) {return ab;}
            }
        }
        return null; //If the above loop doesn't return anything, the cube lacks any abilities.
    }

    /**
     * Tests if an ability or its entire tree of complements matches a provided ability id.
     * @param abilityId The ID of the ability to compare other abilities against.
     * @param container The ability which may contain this ability.
     * @return If any ids of abilities or complements in the container match the provided abilityId.
     */
    public static boolean isAbilityContainedInAbility(String abilityId, Ability container) {
        for(Ability complement : container.complements) {
            if(complement.id.equals(abilityId)) {
                return true;
            } else if(!complement.complements.isEmpty()) {
                if(isAbilityContainedInAbility(abilityId, complement)) {return true;}
            }
        }
        return false; //If the above loop doesn't return anything, the cube lacks any complements.
    }

    /**
     * Tests if an ability or its entire tree of complements matches a provided ability id, then returns that ability.
     * @param abilityId The ID of the ability to compare other abilities against.
     * @param container The ability which may contain this ability.
     * @return Ability if any ids of abilities or complements in the container match the provided abilityId,
     * otherwise null.
     */
    public static Ability findAbilityInAbility(String abilityId, Ability container) {
        for(Ability complement : container.complements) {
            if(complement.id.equals(abilityId)) {
                return complement;
            } else if(!complement.complements.isEmpty()) {
                Ability ab = findAbilityInAbility(abilityId, complement);
                if(ab != null) {return ab;}
            }
        }
        return null; //If the above loop doesn't return anything, the cube lacks any complements.
    }

    /**
     * Identifies whether any two cubes share an integer value within their factions array, or are the same cube
     * id.
     * @param cube1 First cube to be compared.
     * @param cube2 Second cube to be compared.
     * @return True if either cubes share a similar faction, or both input values are equal.
     */
    public static boolean isAlly(Cube cube1, Cube cube2) {
        if(cube1.id.equals(cube2.id)) {return true;}
        boolean ally = false;
        for(int f : cube1.getOriginalFactions()) {
            if(cube2.getOriginalFactions().contains(f)) {
                ally = true;
                break;
            }
        }
        return ally;
    }

    public static boolean isAllyAtPosition(Cube caster, int position, World world) {
        List<Cube> cubeList = world.cubes.get(position);
        if(cubeList != null && !cubeList.isEmpty()) {
            for(Cube target : cubeList) {
                if(caster.id.equals(target.id)) {return true;}
                for(int f : caster.getOriginalFactions()) {

                    if(target.getOriginalFactions().contains(f)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Returns whether any integer in an array of factions can be found in a target Cube.
     * @param target   The cube to compare the factions of.
     * @param factions The factions to validate the presence of.
     * @return True if any of the target's factions match the provided factions array.
     */
    public static boolean containsAnyFaction(Cube target, int[] factions) {
        boolean contained = false;
        for(int f : factions) {
            if(target.getOriginalFactions().contains(f)) {
                contained = true;
                break;
            }
        }
        return contained;
    }

    /**
     * Identifies the first position containing a cube below the provided position, within the given limit. If the limit
     * is exceeded, return 0.
     * @param pos   The initial position to trace from.
     * @param limit The total quantity of cubes to check. I.e. if 1, this will check one cube.
     * @return The world position of the detected cube, or 0 if none found within the provided limit, or the value would
     * otherwise exceed the negative short limit.
     */
    public static int firstNonemptyPosBelow(int pos, int limit, World world) {
        List<Cube> newCubeList;
        for(int i = 1; i < limit+1 && i < 32767; i++) {
            newCubeList = world.cubes.get(pos-(i*world.area));
            if(newCubeList != null && !newCubeList.isEmpty()) {
                return i;
            }
        }
        return 0;
    }

    /**
     * Identifies the first position containing a cube above the provided position, within the given limit. If the limit
     * is exceeded, return 0.
     * @param pos   The initial position to trace from.
     * @param limit The total quantity of cubes to check. I.e. if 1, this will check one cube.
     * @return The world position of the detected cube, or 0 if none found within the provided limit, or the value would
     * otherwise exceed the negative short limit.
     */
    public static int firstNonemptyPosAbove(int pos, int limit, World world) {
        List<Cube> newCubeList;
        for(int i = 1; i < limit+1 && i < 32767; i++) {
            newCubeList = world.cubes.get(pos+(i*world.area));
            if(newCubeList != null && !newCubeList.isEmpty()) {
                return i;
            }
        }
        return 0;
    }

    /**
     * @param pos   The position of the world which is being tested.
     * @param world The world in which the operation is performed.
     * @return If the cube list corresponding with the provided position contains an opaque cube.
     */
    public static boolean isListOfPositionOpaque(int pos, World world) {
        List<Cube> cubeList = world.cubes.get(pos);
        if(cubeList == null) {return false;}

        for(Cube cube : cubeList) {
            if(cube.opaque) {return true;}
        }
        return false;
    }

    public static boolean genericTransferCharge(World world, Cube caster, Ability ability, double transferAmount,
                                                boolean ignoreCasterCapacityTransferAnyway) {
        String charge = "Charge";
        double formerCharge = caster.customData.getDouble(charge);

        //If there isn't enough charge to make a transfer, don't.
        List<Ability> complements = ability.complements;
        if(complements.isEmpty()) {return false;} //If you don't have Wirable, you can't transfer charge.

        Ability shouldBeWirable = complements.get(0);
        Wirable capacityBearer = shouldBeWirable instanceof Wirable ? (Wirable)shouldBeWirable : null;
        if(formerCharge < transferAmount || (!ignoreCasterCapacityTransferAnyway && (capacityBearer == null || capacityBearer.getCapacity() > formerCharge))) {
            return false;
        }

        //Try to transfer charge to cardinal and vertical cubes.
        boolean success = false;
        double otherCharge;
        List<List<Cube>> cubeLists  = new ArrayList<>(Arrays.stream(getCardinalCubesUpDown(world.toMap(caster.x, caster.y,
                caster.z), world)).toList());
        MathUtil.shuffle(cubeLists, world.rand);
        for(List<Cube> cubeList : cubeLists) {
            if(cubeList != null) {
                for(Cube cube : cubeList) {
                    if(cube != null) {
                        //Check if any of those cubes contain this ability as well.
                        Wirable otherWire = (Wirable)AbilityMethods.findAbilityInCube("wirable", cube);
                        if(otherWire == null || otherWire.customData == null) {continue;}
                        otherCharge = cube.customData.getDouble(charge);
                        if(otherCharge < otherWire.getCapacity()) {
                            //Transfer transferAmount charge if they haven't reached their own transfer capacity.
                            caster.customData.put(charge, formerCharge-transferAmount);
                            cube.customData.put(charge, otherCharge+transferAmount);
                            success = true;
                            break;
                        }
                    }
                }
            }
            if(success) {break;}
        }
        return success;
    }

    public static @Nullable Wirable genericTransferChargeLowest(World world, Cube caster, Ability ability, double transferAmount,
                                                                boolean ignoreCasterCapacityTransferAnyway) {
        String charge = "Charge";
        double formerCharge = caster.customData.getDouble(charge);

        //If there isn't enough charge to make a transfer, don't.
        List<Ability> complements = ability.complements;
        if(complements.isEmpty()) {return null;} //If you don't have Wirable, you can't transfer charge.

        Ability shouldBeWirable = complements.get(0);
        Wirable capacityBearer = shouldBeWirable instanceof Wirable ? (Wirable)shouldBeWirable : null;
        if(formerCharge < transferAmount || (!ignoreCasterCapacityTransferAnyway && (capacityBearer == null || capacityBearer.getCapacity() > formerCharge))) {
            return null;
        }

        //Try to transfer charge to cardinal and vertical cubes.
        Wirable lowest = null;
        double lowestCharge = -1;
        double otherCharge;
        for(List<Cube> cubeList : getCardinalCubesUpDown(world.toMap(caster.x, caster.y, caster.z), world)) {
            if(cubeList != null) {
                for(Cube cube : cubeList) {
                    if(cube != null) {
                        //Check if any of those cubes contain this ability as well.
                        Wirable otherWire = (Wirable)AbilityMethods.findAbilityInCube("wirable", cube);
                        if(otherWire == null || otherWire.customData == null) {continue;}
                        otherCharge = cube.customData.getDouble(charge);
                        if(otherCharge < otherWire.getCapacity() && (lowest==null || lowestCharge > otherCharge)) {
                            //Set new lowest if they haven't reached their own transfer capacity, and has the lowest charge so far in the list.
                            lowest = otherWire;
                            lowestCharge = otherCharge;
                        }
                    }
                }
            }
        }

        if(lowest!=null) {
            Cube lowestCube = lowest.cubeCaster;

            caster.customData.put(charge, formerCharge-transferAmount);
            lowestCube.customData.put(charge, lowestCube.customData.getDouble(charge)+transferAmount);
        }

        return lowest;
    }

    /** Returns if any cube is within the 26 adjacent positions. */
    public static boolean isCubeNearbyExcludeLayerAbove(int worldPos, @Nullable String excludedCubeId, World world) {
        int totalSize = world.area;
        int size = world.size;

        List<Cube> cubesAtPos;
        int allAdders;
        for(int topBottomAdder = -totalSize; topBottomAdder <= 0; topBottomAdder += totalSize) {
            for(int upDownAdder = -size; upDownAdder <= size; upDownAdder += size) {
                for(int leftRightAdder = -1; leftRightAdder <= 1; leftRightAdder++) {
                    allAdders = leftRightAdder+upDownAdder+topBottomAdder;
                    cubesAtPos = getCubesIfNoSpill(world, worldPos, allAdders);
                    if(cubesAtPos != null && !cubesAtPos.isEmpty()
                            && (excludedCubeId == null
                                || !AbilityMethods.isPositionOnlyCubeId(excludedCubeId, worldPos+allAdders, world))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Returns if any cube is within the 26 adjacent positions. */
    public static boolean isCubeNearby(int worldPos, @Nullable String excludedCubeId, World world) {
        int totalSize = world.area;
        int size = world.size;

        List<Cube> cubesAtPos;
        int allAdders;
        for(int topBottomAdder = -totalSize; topBottomAdder <= totalSize; topBottomAdder += totalSize) {
            for(int upDownAdder = -size; upDownAdder <= size; upDownAdder += size) {
                for(int leftRightAdder = -1; leftRightAdder <= 1; leftRightAdder++) {
                    allAdders = leftRightAdder+upDownAdder+topBottomAdder;
                    cubesAtPos = getCubesIfNoSpill(world, worldPos, allAdders);
                    if(cubesAtPos != null && !cubesAtPos.isEmpty()
                            && (excludedCubeId == null ||
                                !AbilityMethods.isPositionOnlyCubeId(excludedCubeId, worldPos+allAdders, world))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static List<Cube> extractCubesFromListArray(List<Cube>[] arrays) {
        return Arrays.stream(arrays).filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());
    }

    public static List<Cube> extractCubesFromCubeLists(List<List<Cube>> lists) {
        return lists.stream().flatMap(List::stream).filter(Objects::nonNull).toList();
    }
}
