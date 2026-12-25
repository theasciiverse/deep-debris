package debris.world;

import debris.Game;
import debris.assets.AudioManager;
import debris.assets.AudioType;
import debris.cube.*;
import debris.cube.ability.*;
import debris.cube.content.Player;
import debris.cube.content.Stone;
import debris.cube.content.TetherCore;
import debris.cube.map.Cube2IntMap;
import debris.data.FileUtil;
import debris.option.GameSettings;
import debris.render.screen.GameScreen;
import debris.render.screen.WorldScreen;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.booleans.BooleanArrayList;
import it.unimi.dsi.fastutil.booleans.BooleanList;
import it.unimi.dsi.fastutil.ints.*;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.*;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import org.apache.commons.rng.RestorableUniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.stream.Collectors;

public class World {
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable protected transient Game game = Game.getInstance();
    @Nullable protected transient GameSettings settings;

    private String gameVersion;

    public final byte size; //Size/single length of the world grid.
    public final short area; //Area of the world grid.
    private final long initSeed; //Initial seed for posterity.
    public final String name;
    private final RestorableUniformRandomProvider skyRand; //Random for all skycubes.
    public final RestorableUniformRandomProvider rand; //Random for all player and entity actions.
    public final GameMode gameMode;
    public final boolean hardcore;
    public final int MAXIMUM_4D = 50;
    private boolean silentMode; //Don't play sounds during initial late start (if late start is enabled). Also don't autosave.

    protected Cube2IntMap weightMapTerrain = new Cube2IntMap();
    protected Cube2IntMap weightMapFeature = new Cube2IntMap();
    protected Cube2IntMap weightMapVolatile = new Cube2IntMap();
    protected Cube2IntMap weightMapUnique = new Cube2IntMap();
    protected int totalCubeWeightTerrain;
    protected int totalCubeWeightFeature;
    protected int totalCubeWeightVolatile;
    protected int totalCubeWeightUnique;
    private byte categoryBalance = 0; //Value 0-5 which increases the chance of features and volatiles over cubes.
    private short cubeSpawnDelay = (short)(Game.second*5);
    public final List<Cube> pendingDrops = new ObjectArrayList<>();
    private final List<Short> dropXList = new ShortArrayList(); //For deserialization.
    private final List<Short> dropYList = new ShortArrayList(); //For deserialization.
    public final static int UNIQUECAP = 3; //TODO Update this to like, 10, when we have a lot more of them.
    protected final boolean ease;
    protected final short poolLimit;

    public final List<String> allFalls = new ArrayList<>();
    @Nullable public Cube lastFall;

    public final CubeMap cubes = new CubeMap(); //All cubes in the world.
    private transient Map<WorldEvent, List<Ability>> listeners;

    public final LinkedHashSet<String> craftable = new LinkedHashSet<>(); //All non-unique cubes ever to fall in this world, plus CRAFTONLY.
    public double wisdomTotal = 0; //Increments whenever a cube falls, and isn't expended.

    public final Long2PlayerReferenceMap players = new Long2PlayerReferenceMap();
    /**Deprecated but continues to exist so old worlds still work. Do not use this.**/
    @SuppressWarnings("FieldCanBeLocal")
    @Nullable private Player player;
    /**Deprecated but continues to exist so old worlds still work. Do not use these.**/ private short pX,
    /**Deprecated but continues to exist so old worlds still work. Do not use these.**/ pY,
    /**Deprecated but continues to exist so old worlds still work. Do not use these.**/ pZ,
    /**Deprecated but continues to exist so old worlds still work. Do not use these.**/ pI;
    /**Deprecated but continues to exist so old worlds still work. Do not use this.**/ @Nullable private Player backupPlayer;
    /**Deprecated but continues to exist so old worlds still work. Do not use this.**/ private int wisdom;
    /**Deprecated but continues to exist so old worlds still work. Do not use this.**/ @Nullable private LinkedHashSet<String> replicated;
    public boolean soul = true;

    @Nullable public transient TetherCore playerTether; //If this is null outside postDeserialization(), tether is disabled.
    public short tX, tY, tZ, tI; //Last tether position and index before game quit, for post-deserialization.
    @Nullable protected TetherCore backupTether; //If the tether dies, this is serialized as the former tether so the tether data isn't entirely lost.

    public boolean doNotSave = false;
    public final WorldCube worldCube;
    public short lowestLayer = -2;

    private long ticksElapsed;
    private long lastSkyCubeTick;
    private transient boolean lookMode = false;
    public transient boolean paused = false;
    public transient boolean shouldSetNewPlayerCamera = false; //Tells the current WorldScreen that a new player
    // should get camera privileges, usually after a revival.

    protected int tickAbilityCap = game == null ? 500000 : game.getSettings().tickAbilityCap;
    private final List<Ability> activeAbilities = new ArrayList<>(10010);
    private transient short activeCounter = 0;
    private transient int chainPersistentActiveCounter = 0;

    private final List<Cube> killNextTick = new ArrayList<>();
    private final List<Cube> killNextTickCulprits = new ArrayList<>();
    private final BooleanList killNextTickSilents = new BooleanArrayList();

    //A few world statistics.
    public final ExtraWorldStats exStats = new ExtraWorldStats();

    public World(String name, long seed, GameMode gameMode, byte size, int startTick, int poolCubeLimit, @Nullable Set<WorldModifier> modifiers) {
        //Ensure modifiers is not null for later use.
        modifiers = modifiers == null ? new HashSet<>() : modifiers;
        //Get settings if not headless.
        if(game != null) {
            settings = game.getSettings();
        }
        //Establish game version (used to determine missing content when updated).
        Scanner versionFinder;
        try {
            versionFinder = new Scanner(new File("VERSION"));
        } catch(FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        this.gameVersion = versionFinder.nextLine();
        versionFinder.close();

        //Fill in base world variables.
        this.name = name;
        this.initSeed = seed;
        this.rand = RandomSource.ISAAC.create(initSeed);
        this.skyRand = RandomSource.ISAAC.create(initSeed);
        this.gameMode = gameMode;
        this.size = size;
        this.area = (short)(size*size);
        this.hardcore = modifiers.contains(WorldModifier.HARDCORE);
        this.ease = modifiers.contains(WorldModifier.EASE);
        this.poolLimit = (short)poolCubeLimit;

        this.exStats.startTick = startTick;

        //Build skycube weights.
        if(ease) {buildInitialWeightsEaseMode(poolCubeLimit);
        } else {buildInitialWeights(poolCubeLimit);}

        //Setup ability listeners.
        setupListeners();

        //Initiate world cube.
        this.worldCube = new WorldCube();
        if(modifiers.contains(WorldModifier.HUNGER)) {
            worldCube.appendPreInitAbility(new Hunger());
        }
        initWorldCube();

        //Spawn base worldgen stone layers.
        generateStoneFoundation();

        //Initiate first cube drop.
        initFirstDrop();

        //Build up a skyfall queue of 8.
        accumulateSkyfallQueue(7);

        //Add craftable and replicable cubes to the correct craft menu tabs.
        setupCraftables();

        //Create temp player, and tick world until number of late start ticks. Then, remove the temp player.
        applyLateStart(startTick);

        //Initiate player
        initiatePlayer();

        //Initiate Tether Core and append tether ability to player.
        if(modifiers.contains(WorldModifier.TETHERCORE)) {
            initiateTetherCore();
        }
    }

    private void setupListeners() {
        listeners = new LinkedHashMap<>();
        for(WorldEvent event : WorldEvent.values()) {
            listeners.put(event, new ArrayList<>());
        }
    }

    protected void buildWeightForCube(@Nullable Cube cube) {
        if(cube == null) {
            LOGGER.warn("buildCubeWeight() received null value!");
        } else if(cube.category == CubeCategory.TERRAIN) {
            weightMapTerrain.put(cube, cube.baseWeight);
            if(cube.baseWeight > 0) {
                totalCubeWeightTerrain += cube.baseWeight;
            }
        } else if(cube.category == CubeCategory.FEATURE) {
            weightMapFeature.put(cube, cube.baseWeight);
            if(cube.baseWeight > 0) {
                totalCubeWeightFeature += cube.baseWeight;
            }
        } else if(cube.category == CubeCategory.VOLATILE) {
            weightMapVolatile.put(cube, cube.baseWeight);
            if(cube.baseWeight > 0) {
                totalCubeWeightVolatile += cube.baseWeight;
            }
        } else if(cube.category == CubeCategory.UNIQUE && weightMapUnique.size()<UNIQUECAP) {
            weightMapUnique.put(cube, cube.baseWeight);
            if(cube.baseWeight > 0) {
                totalCubeWeightUnique += cube.baseWeight;
            }
        }
    }

    protected void easeNewCubes() {
        //Don't add more cubes if we've reached the set pool limit.
        if(weightMapTerrain.size() + weightMapFeature.size() + weightMapVolatile.size() > poolLimit) {return;}

        RestorableUniformRandomProvider discardRand = RandomSource.ISAAC.create(initSeed);
        List<Cube> registryCubes = CubeRegistry.getRegistry().getShuffledRegistryItems(discardRand);
        registryCubes = registryCubes.stream().filter(c-> !c.id.equals("rock")).toList();

        boolean[] empty = new boolean[3];
        Arrays.fill(empty, true);
        for(Cube cube : registryCubes) {
            if(empty[0] && cube.category == CubeCategory.TERRAIN && weightMapTerrain.keySet().stream().noneMatch(c->c.id.equals(cube.id))) {
                buildWeightForCube(cube);
                empty[0] = false;
            } else if(empty[1] && cube.category == CubeCategory.FEATURE && weightMapFeature.keySet().stream().noneMatch(c->c.id.equals(cube.id))) {
                buildWeightForCube(cube);
                empty[1] = false;
            } else if(empty[2] && cube.category == CubeCategory.VOLATILE && weightMapVolatile.keySet().stream().noneMatch(c->c.id.equals(cube.id))) {
                buildWeightForCube(cube);
                empty[2] = false;
            } else if(!(empty[0] || empty[1] || empty[2])) {
                break;
            }
        }
    }

    protected void buildInitialWeightsEaseMode(float poolCubeLimit) {
        RestorableUniformRandomProvider discardRand = RandomSource.ISAAC.create(initSeed);
        List<Cube> registryCubes = CubeRegistry.getRegistry().getShuffledRegistryItems(discardRand);

        //Always rock!
        registryCubes = registryCubes.stream().filter(c-> !c.id.equals("rock")).toList();
        Cube rock = CubeRegistry.getRegistry().fromId("rock");
        if(rock != null) {rock.alias = "cube.rock";} //Match alias to ensure consistency.
        buildWeightForCube(rock);

        //Actually do the real setup.
        int terrainCounter = 0;
        int featureCounter = 0;
        int volatileCounter = 0;
        int uniqueCounter = 0;
        final int maxStartTerrain = 7;
        final int maxStartFeature = 4;
        final int maxStartVolatile = 2;
        for(Cube cube : registryCubes) { //Build frequency weights for skyfall.
            if(cube.category == CubeCategory.UNIQUE && uniqueCounter < UNIQUECAP) {
                uniqueCounter++;
                buildWeightForCube(cube);
            } else if(cube.category == CubeCategory.VOLATILE && (volatileCounter < maxStartVolatile
                    || (totalCubeWeightVolatile < 1 && cube.baseWeight > 0))) {
                volatileCounter++;
                buildWeightForCube(cube);
            } else if(cube.category == CubeCategory.FEATURE && (featureCounter < maxStartFeature
                    || (totalCubeWeightFeature < 1 && cube.baseWeight > 0))) {
                featureCounter++;
                buildWeightForCube(cube);
            } else if(cube.category == CubeCategory.TERRAIN && (terrainCounter < maxStartTerrain
                    || (totalCubeWeightTerrain < 1 && cube.baseWeight > 0))) {
                terrainCounter++;
                buildWeightForCube(cube);
            } else if(terrainCounter == maxStartTerrain && featureCounter == maxStartFeature && volatileCounter == maxStartVolatile && uniqueCounter == UNIQUECAP) {
                //If we meet quotas, we're done.
                break;
            }
        }
    }

    protected void buildInitialWeights(float poolCubeLimit) {
        boolean[] hasCategory = new boolean[CubeCategory.values().length];
        RestorableUniformRandomProvider discardRand = RandomSource.ISAAC.create(initSeed);
        List<Cube> registryCubes = CubeRegistry.getRegistry().getShuffledRegistryItems(discardRand);
        int uniqueCounter = 0;
        int i = 0;
        for(Cube cube : registryCubes) { //Build frequency weights for skyfall.
            if(i < poolCubeLimit) {
                if(cube.category == CubeCategory.UNIQUE) {
                    if(uniqueCounter < UNIQUECAP) {
                        uniqueCounter++;
                    } else {continue;}
                }
                buildWeightForCube(cube);
                hasCategory[cube.category.ordinal()] = true;
            } else if(hasCategory[2] && hasCategory[3] && hasCategory[4] && hasCategory[6]) {
                //If we hit the poolCubeLimit and have at least terrain, feature, volatile, and unique, each, we're done.
                break;
            } else if(!hasCategory[cube.category.ordinal()] && cube.baseWeight>0) {
                //If we've hit the pool limit but still don't have a cube for a category, check if that cube is from the missing category and add it.
                //Of course, need to be sure base weight of the extra cube is over 0.
                //This part will trigger for tokens and such but it doesn't really matter as they'll just be ignored.
                buildWeightForCube(cube);
                hasCategory[cube.category.ordinal()] = true;
            }
            i++;
        }
    }

    protected void initWorldCube() {
        if(this instanceof TutorialWorld && Game.getInstance() != null && Game.getInstance().getSettings() != null
                && Game.getInstance().getSettings().keys != null) {
            worldCube.getOriginalAbilities().add(0,
                    new TutorialAbility("worldcube_tip", new double[]{
                            (int)Game.getInstance().getSettings().keys.worldInfoCubeKey,
                            (int)Game.getInstance().getSettings().keys.worldInfoCubeScreenKey
                    }));
        }
        worldCube.worldInit((short)0, (short)0, (short)0, this, true);
    }

    protected void generateStoneFoundation() {
        for(int i = size*size*lowestLayer; i < size*size; i++) {
            createCube(new Stone(), i, true, worldCube, CreationType.WORLD);
        }
    }

    protected void initFirstDrop() {
        pendingDrops.add(CubeRegistry.getRegistry().fromId("rock"));
        dropXList.add(0, (short)skyRand.nextInt(size));
        dropYList.add(0, (short)skyRand.nextInt(size));
        pendingDrops.get(0).worldInit(dropXList.get(0), dropYList.get(0), (short)0, this, false);
    }

    protected void accumulateSkyfallQueue(int extraQueue) {
        for(int i = 0; i != extraQueue; i++) {
            queueNextDrop(false);
        }
        allFalls.add(0, pendingDrops.get(0).id);
    }

    protected void setupCraftables() {
        if(gameMode.ordinal() > 0) {
            craftable.addAll(CubeRegistry.getRegistry().getRegistryItems().stream().map(o -> o.id).toList());
        } else {
            craftable.addAll(CubeRegistry.getRegistry().getRegistryItems().stream().filter(o -> o.category == CubeCategory.CRAFTONLY).map(
                    o -> o.id).toList()); //Add all CRAFTONLY cubes.
        }
    }

    protected void applyLateStart(int startTick) {
        if(startTick > 0) {
            long clientId = getClientId();
            //Temp player to avoid NullPointerException while the game does late start ticks.
            Player fakeHost = new Player(clientId);
            PlayerReference ref = new PlayerReference(fakeHost, "fake");
            players.put(clientId, ref);

            fakeHost.worldInit((short)0, (short)0, (short)1, this, true);
            this.silentMode = true;
            for(int i = 0; i < startTick; i++) {
                this.tick();
            }
            //Quietly wipe the temp player.
            for(Ability ability : fakeHost.getOriginalAbilities()) { //Cease listening to temp player.
                removeAbilityListener(ability);
            }
            //Remove the temp player from the world if it's somehow there.
            int killPos = getCubePos(fakeHost);
            if(cubes.get(killPos) != null) {
                cubes.get(killPos).remove(fakeHost);
            }
            fakeHost.living = false; //Mark temp player as dead.
            this.silentMode = false; //Finish silent mode.
        }
    }

    protected Player initiatePlayer() {
        long clientId = getClientId();
        Player host = new Player(clientId);
        PlayerReference ref = new PlayerReference(host, getClientName());
        if(gameMode.ordinal() > 0) {
            ref.replicated.addAll(CubeRegistry.getRegistry().getRegistryItems().stream().map(o -> o.id).toList());
        }
        ref.isPlaying = true;
        players.put(clientId, ref);
        createCube(host, (short)(size/2), (short)(size/2), (short)(findHighestZOfXY((short)(size/2),
                (short)(size/2), true)+1), true, worldCube, CreationType.WORLD);
        return host;
    }

    protected void initiateTetherCore() {
        //Initiate tether cube.
        playerTether = (TetherCore)CubeRegistry.getRegistry().fromId("tether_core");
        assert playerTether != null;
        createCube(playerTether, (short)(size/2-1), (short)(size/2), (short)(findHighestZOfXY((short)(size/2-1),
                (short)(size/2), true)+1), true, worldCube, CreationType.WORLD);

        //Add ability to players.
        for(Player player : allPlayers()) {
            player.addAbility(new PlayerTetherAbility(), worldCube, true);
        }
    }


    public void tick() {
        tickAbilityCap = game == null ? 500000 : game.getSettings().tickAbilityCap;

        doKillQueue();

        engageEvent(WorldEvent.EveryTick, worldCube, worldCube, ticksElapsed);
        chainPersistentActiveCounter = 0;

        attemptCubeDrop();

        ticksElapsed++;
        if(ticksElapsed % 3000 == 0) {
            if(ease) {
                easeNewCubes();
            }
            if(ticksElapsed % 15000 == 0) {
                try {
                    autosave();
                } catch(IOException e) {throw new RuntimeException(e);}
            } //Autosave a world backup.
        }
    }

    public void resetUnique(Cube uniqueToReset) { //If a unique is in the pool and has negative weight, reset its weight to normal.
        if(uniqueToReset.category==CubeCategory.UNIQUE) {
            for(Cube cube : weightMapUnique.keySet()) {
                if(cube.id.equals(uniqueToReset.id)) {
                    int uniqueWeight = weightMapUnique.getInt(cube);
                    if(uniqueWeight < 0) {
                        totalCubeWeightUnique += uniqueWeight + uniqueToReset.baseWeight;
                        weightMapUnique.replace(cube, uniqueToReset.baseWeight);
                    }
                    break;
                }
            }
        } else {
            throw new RuntimeException(
                    "Attempted to reset non-unique " + uniqueToReset.id + "of category " + uniqueToReset.category + " using resetUnique() method.");
        }
    }

    protected void eliminateUnique(Cube uniqueToEliminate) {
        if(uniqueToEliminate.category==CubeCategory.UNIQUE) {
            for(Cube cube : weightMapUnique.keySet()) {
                if(cube.id.equals(uniqueToEliminate.id)) {
                    int uniqueWeight = weightMapUnique.getInt(cube);
                    if(uniqueWeight > 0) {
                        totalCubeWeightUnique -= uniqueWeight;
                    }
                    weightMapUnique.replace(cube, Integer.MIN_VALUE);
                    break;
                }
            }
        } else {
            throw new RuntimeException(
                    "Attempted to eliminate non-unique " + uniqueToEliminate.id + "of category " + uniqueToEliminate.category + " using eliminateUnique() method.");
        }
    }

    protected void removePreviousDrop() {
        this.pendingDrops.remove(0);
        this.dropXList.remove(0);
        this.dropYList.remove(0);
    }

    protected void queueNextDrop(boolean removePrevious) {
        //Prepare next drop.
        if(removePrevious) {
            removePreviousDrop();
        } //Remove the previous drop from queue so to continue with the next. Not called during initial queuing phase.

        int categoryOdds = skyRand.nextInt(100); //The odds of selecting a specific category shift over time.
        int cubeOdds; //Value is selected according to a random int within bounds of all cumulative cube weights of a
        // category. The game will them iterate through the list of cubes, decreasing this value by their rarity,
        // until less than 0.
        Cube toDrop = null; //The cube selected.
        int weightIncrement; //The increment by which to increase a random cube's weight. Will be updated depending
        // on category.

        if(categoryOdds < 80-categoryBalance*4) { //Terrain
            cubeOdds = skyRand.nextInt(totalCubeWeightTerrain);
            for(Object2IntMap.Entry<Cube> entry : weightMapTerrain.object2IntEntrySet()) {
                int weight = entry.getIntValue();
                if(weight > 0) {
                    cubeOdds -= entry.getIntValue();
                    if(cubeOdds < 0) {
                        try {
                            toDrop = entry.getKey().getClass().getDeclaredConstructor().newInstance();
                        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                NoSuchMethodException e) {
                            throw new RuntimeException(e);
                        }
                        break;
                    }
                }
            }

            if(toDrop == null) {
                throw new RuntimeException(
                        "Falling TERRAIN could not queue: was null! Selected weight was "+cubeOdds+" out of assigned maximum "+totalCubeWeightTerrain+
                                ". Actual maximum was "+weightMapTerrain.object2IntEntrySet().stream().mapToInt(
                                o -> Math.max(0, o.getIntValue())).sum()+".");
            }

            //Add additional weight to a random cube of this category, and 1 weight to all cubes of this category with negative/zero weight.
            Object2IntMap.Entry<Cube> randomElement =
                    weightMapTerrain.object2IntEntrySet().stream().toList().get(skyRand.nextInt(weightMapTerrain.size()));
            weightIncrement = randomElement.getIntValue() > 0 ? (int)Math.min(10000000, totalCubeWeightTerrain*0.01) :
                    1+weightMapTerrain.size()/50;
            weightMapTerrain.put(randomElement.getKey(), randomElement.getIntValue()+weightIncrement);
            if(randomElement.getIntValue() > 0) {
                totalCubeWeightTerrain += Math.min(randomElement.getIntValue(), weightIncrement);
            }
            if(wisdomTotal%7 == 1) {
                weightMapTerrain.object2IntEntrySet().stream().filter(w -> w.getIntValue() < 1).forEach(w -> w.setValue(w.getIntValue()+1));
            }
        } else if(categoryOdds < 97-categoryBalance*2) { //Feature
            cubeOdds = skyRand.nextInt(totalCubeWeightFeature);
            for(Object2IntMap.Entry<Cube> entry : weightMapFeature.object2IntEntrySet()) {
                int weight = entry.getIntValue();
                if(weight > 0) {
                    cubeOdds -= entry.getIntValue();
                    if(cubeOdds < 0) {
                        try {
                            toDrop = entry.getKey().getClass().getDeclaredConstructor().newInstance();
                        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                NoSuchMethodException e) {
                            throw new RuntimeException(e);
                        }
                        break;
                    }
                }
            }

            if(toDrop == null) {
                throw new RuntimeException(
                        "Falling FEATURE could not queue: was null! Selected weight was "+cubeOdds+" out of "+totalCubeWeightFeature+
                                ". Actual maximum was "+weightMapFeature.object2IntEntrySet().stream().mapToInt(
                                o -> Math.max(0, o.getIntValue())).sum()+".");
            }

            //Add additional weight to a random cube of this category, and 1 weight to all cubes of this category with negative/zero weight.
            Object2IntMap.Entry<Cube> randomElement =
                    weightMapFeature.object2IntEntrySet().stream().toList().get(skyRand.nextInt(weightMapFeature.size()));
            weightIncrement = randomElement.getIntValue() > 0 ? (int)Math.min(1000000, totalCubeWeightFeature*0.02) :
                    5+weightMapFeature.size()/50;
            weightMapFeature.put(randomElement.getKey(), randomElement.getIntValue()+weightIncrement);
            if(randomElement.getIntValue() > 0) {
                totalCubeWeightFeature += Math.min(randomElement.getIntValue(), weightIncrement);
            }
            weightMapFeature.object2IntEntrySet().stream().filter(w -> w.getIntValue() < 1).forEach(w -> w.setValue(w.getIntValue()+1));

        } else if(categoryOdds!=99 || totalCubeWeightUnique<1 || ticksElapsed < 30000) { //Volatile
            cubeOdds = skyRand.nextInt(totalCubeWeightVolatile);
            for(Object2IntMap.Entry<Cube> entry : weightMapVolatile.object2IntEntrySet()) {
                int weight = entry.getIntValue();
                if(weight > 0) {
                    cubeOdds -= entry.getIntValue();
                    if(cubeOdds < 0) {
                        try {
                            toDrop = entry.getKey().getClass().getDeclaredConstructor().newInstance();
                        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                NoSuchMethodException e) {
                            throw new RuntimeException(e);
                        }
                        break;
                    }
                }
            }

            if(toDrop == null) {
                throw new RuntimeException(
                        "Falling VOLATILE could not queue: was null! Selected weight was "+cubeOdds+" out of "+totalCubeWeightVolatile+
                                ". Actual maximum was "+weightMapVolatile.object2IntEntrySet().stream().mapToInt(
                                o -> Math.max(0, o.getIntValue())).sum()+".");
            }

            //Add additional weight to a random cube of this category, and 1 weight to all cubes of this category with negative/zero weight.
            Object2IntMap.Entry<Cube> randomElement =
                    weightMapVolatile.object2IntEntrySet().stream().toList().get(skyRand.nextInt(weightMapVolatile.size()));
            weightIncrement = randomElement.getIntValue() > 0 ? (int)Math.min(100000, totalCubeWeightVolatile*0.03) :
                    5+weightMapVolatile.size()/50;
            weightMapVolatile.put(randomElement.getKey(), randomElement.getIntValue()+weightIncrement);
            if(randomElement.getIntValue() > 0) {
                totalCubeWeightVolatile += Math.min(randomElement.getIntValue(), weightIncrement);
            }
            weightMapVolatile.object2IntEntrySet().stream().filter(w -> w.getIntValue() < 1).forEach(w -> w.setValue(w.getIntValue()+1));
        } else { //Unique
            cubeOdds = skyRand.nextInt(totalCubeWeightUnique);
            for(Object2IntMap.Entry<Cube> entry : weightMapUnique.object2IntEntrySet()) {
                int weight = entry.getIntValue();
                if(weight > 0) {
                    cubeOdds -= entry.getIntValue();
                    if(cubeOdds < 0) {
                        try {
                            Cube cube = entry.getKey().getClass().getDeclaredConstructor().newInstance();
                            toDrop = cube;
                            eliminateUnique(cube);
                        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                NoSuchMethodException e) {
                            throw new RuntimeException(e);
                        }
                        break;
                    }
                }
            }

            if(toDrop == null) {
                throw new RuntimeException(
                        "Falling UNIQUE could not queue: was null! Selected weight was "+cubeOdds+" out of "+totalCubeWeightUnique+
                                ". Actual maximum was "+weightMapUnique.object2IntEntrySet().stream().mapToInt(
                                o -> Math.max(0, o.getIntValue())).sum()+".");
            }

            //Add additional weight to a random cube of this category, and 1 weight to all cubes of this category with negative/zero weight.
            Object2IntMap.Entry<Cube> randomElement =
                    weightMapUnique.object2IntEntrySet().stream().toList().get(skyRand.nextInt(weightMapUnique.size()));
            weightIncrement = randomElement.getIntValue() > 0 ? (int)Math.min(100000, totalCubeWeightUnique*0.05) :
                    5+weightMapUnique.size()/50;
            weightMapUnique.put(randomElement.getKey(), randomElement.getIntValue()+weightIncrement);
            if(randomElement.getIntValue() > 0) {
                totalCubeWeightUnique += Math.min(randomElement.getIntValue(), weightIncrement);
            }
            weightMapUnique.object2IntEntrySet().stream().filter(w -> w.getIntValue() < 1).forEach(w -> w.setValue(w.getIntValue()+1));
        }

        //Init and queue pending drop.
        dropXList.add(dropXList.size(), (short)skyRand.nextInt(size));
        dropYList.add(dropYList.size(), (short)skyRand.nextInt(size));
        toDrop.worldInit(dropXList.get(dropXList.size()-1), dropYList.get(dropYList.size()-1), (short)0, this, false);
        this.pendingDrops.add(toDrop);

        cubeSpawnDelay = (short)Math.max(Game.second*2, cubeSpawnDelay-(skyRand.nextInt(5) == 0 ? 1 : 0));
        categoryBalance = (byte)Math.min(5, ticksElapsed/(Game.second*600));
        lastSkyCubeTick = ticksElapsed;

        //Ensure weights are sane and stable.
        if(!compressWeightsIfNecessary()) {
            //Ensure all cubes possess a remote chance of falling.
            //compressWeightsIfNecessary() already calls this, thus isn't called again if that check succeeded.
            if(wisdomTotal%20 == 0) {
                bumpWeights();
            }
        }
    }

    protected boolean attemptCubeDrop() {
        if(ticksElapsed-lastSkyCubeTick > cubeSpawnDelay && (Game.getInstance() == null
                || gameMode != GameMode.SANDBOX_NO_FALL)) { //If sufficient time has elapsed, spawn a falling cube, while queuing the next.
            Cube pendingDrop = this.pendingDrops.get(0);
            CubeCategory dropCategory = pendingDrop.category;

            //Create pending drop, and add to crafting set.
            if(dropCategory != CubeCategory.TOKEN && dropCategory!=CubeCategory.UNIQUE) {
                craftable.add(pendingDrop.id);
            }

            createCube(pendingDrop, pendingDrop.x, pendingDrop.y, (short)(Math.min(32767,
                            findHighestZOfXY(pendingDrop.x, pendingDrop.y, true)+1)), false, worldCube,
                    CreationType.SKY);
            List<PlayerReference> playersPlaying = getPlaying();
            double wisdomIncrement = 1.0/getPlaying().size();
            for(PlayerReference ref : getPlaying()) {
                ref.wisdom += wisdomIncrement;
                wisdomTotal += wisdomIncrement;
            }

            lastFall = pendingDrop;

            requestCreationSound(pendingDrop, CreationType.SKY);


            queueNextDrop(true);

            //Log the pending drop.
            allFalls.add(0, pendingDrops.get(0).id);
            int MAXFALLHISTORY = 10000;
            if(allFalls.size() > MAXFALLHISTORY) {allFalls.remove(MAXFALLHISTORY);} //Limit to last 1k falls.
            exStats.skyfallsAcc.put(pendingDrop.category,exStats.skyfallsAcc.getInt(pendingDrop.category)+1);

            return true;
        } //Concluded spawning a cube.
        return false;
    }

    /**
     * If total weights of a category exceed 1270000 multiplied by the size of the category's map, this method
     * compresses those weights to reasonable levels.
     */
    private boolean compressWeightsIfNecessary() {
        //
        if(totalCubeWeightTerrain > weightMapTerrain.size()*1270000) {
            int oldWeight = totalCubeWeightTerrain;

            totalCubeWeightTerrain = 0;
            Cube2IntMap newWeightMapTerrain = new Cube2IntMap();

            int newWeight;
            for(Object2IntMap.Entry<Cube> weightEntry : weightMapTerrain.object2IntEntrySet()) {
                if(weightEntry.getIntValue() > 0) {
                    newWeight = (int)(weightEntry.getIntValue()/100.0);
                    totalCubeWeightTerrain += newWeight;
                } else {
                    newWeight = weightEntry.getIntValue();
                }
                newWeightMapTerrain.put(weightEntry.getKey(), newWeight);
            }
            weightMapTerrain = newWeightMapTerrain;
            LOGGER.debug("Compressed TERRAIN weights from {} to {}.", oldWeight, totalCubeWeightTerrain);
        } else if(totalCubeWeightFeature > weightMapFeature.size()*1270000) {
            int oldWeight = totalCubeWeightFeature;

            totalCubeWeightFeature = 0;
            Cube2IntMap newWeightMapFeature = new Cube2IntMap();

            int newWeight;
            for(Object2IntMap.Entry<Cube> weightEntry : weightMapFeature.object2IntEntrySet()) {
                if(weightEntry.getIntValue() > 0) {
                    newWeight = (int)(weightEntry.getIntValue()/100.0);
                    totalCubeWeightFeature += newWeight;
                } else {
                    newWeight = weightEntry.getIntValue();
                }
                newWeightMapFeature.put(weightEntry.getKey(), newWeight);
            }
            weightMapFeature = newWeightMapFeature;
            LOGGER.debug("Compressed FEATURE weights from {} to {}.", oldWeight, totalCubeWeightFeature);
        } else if(totalCubeWeightVolatile > weightMapVolatile.size()*1270000) {
            int oldWeight = totalCubeWeightVolatile;

            totalCubeWeightVolatile = 0;
            Cube2IntMap newWeightMapVolatile = new Cube2IntMap();

            int newWeight;
            for(Object2IntMap.Entry<Cube> weightEntry : weightMapVolatile.object2IntEntrySet()) {
                if(weightEntry.getIntValue() > 0) {
                    newWeight = (int)(weightEntry.getIntValue()/100.0);
                    totalCubeWeightVolatile += newWeight;
                } else {
                    newWeight = weightEntry.getIntValue();
                }
                newWeightMapVolatile.put(weightEntry.getKey(), newWeight);
            }
            weightMapVolatile = newWeightMapVolatile;
            LOGGER.debug("Compressed VOLATILE weights from {} to {}.", oldWeight, totalCubeWeightVolatile);
        } else {return false;}
        bumpWeights();
        return true;
    }

    /**
     * Fix all non-negative non-zero weights to be *at least* (100/total cubes in category/10)% of the total.
     */
    private void bumpWeights() {
        int inc;
        int weight;
        int counter = 0;
        int oldWeights = totalCubeWeightTerrain+totalCubeWeightFeature+totalCubeWeightVolatile;

        int min = (int)(totalCubeWeightTerrain*(20.0/weightMapTerrain.size())/100.0);
        for(Object2IntMap.Entry<Cube> weightEntry : weightMapTerrain.object2IntEntrySet()) {
            weight = weightEntry.getIntValue();
            if(weight > 0 && weight < min) {
                inc = min-weight;
                weightEntry.setValue(min);
                totalCubeWeightTerrain += inc;
                counter++;
            }
        }

        min = (int)(totalCubeWeightFeature*(20.0/weightMapFeature.size())/100.0);
        for(Object2IntMap.Entry<Cube> weightEntry : weightMapFeature.object2IntEntrySet()) {
            weight = weightEntry.getIntValue();
            if(weight > 0 && weight < min) {
                inc = min-weight;
                weightEntry.setValue(min);
                totalCubeWeightFeature += inc;
                counter++;
            }
        }

        min = (int)(totalCubeWeightVolatile*(20.0/weightMapVolatile.size())/100.0);
        for(Object2IntMap.Entry<Cube> weightEntry : weightMapVolatile.object2IntEntrySet()) {
            weight = weightEntry.getIntValue();
            if(weight > 0 && weight < min) {
                inc = min-weight;
                weightEntry.setValue(min);
                totalCubeWeightVolatile += inc;
                counter++;
            }
        }

        min = (int)(totalCubeWeightUnique*(20.0/weightMapUnique.size())/100.0);
        for(Object2IntMap.Entry<Cube> weightEntry : weightMapUnique.object2IntEntrySet()) {
            weight = weightEntry.getIntValue();
            if(weight > 0 && weight < min) {
                inc = min-weight;
                weightEntry.setValue(min);
                totalCubeWeightUnique += inc;
                counter++;
            }
        }
        LOGGER.debug("Bumped weights of {} cubes, from a total of {} to {}.", counter, oldWeights,
                totalCubeWeightTerrain+totalCubeWeightFeature+totalCubeWeightVolatile+totalCubeWeightUnique);
    }

    /**
     * Converts a set of coordinates to a single map position.
     * @param x The left-right axis coordinate.
     * @param y The bottom-top axis coordinate.
     * @param z The vertical axis coordinate.
     * @return An integer usable as a grid position.
     */
    public int toMap(short x, short y, short z) {
        return (z*size*size)+(y*size)+x;
    }

    /**
     * Converts a grid position into a readable set of coordinates.
     * @param pos The grid position.
     * @return An array of three shorts, representing xyz.
     */
    public short[] toCoords(int pos) {
        int squareSize = size*size;
        if(pos > -1) {
            return new short[]{(short)((pos%squareSize)%size), (short)((pos%(squareSize))/size),
                    (short)(pos/(squareSize))};
        } else { //If negative. World is weird as only Z can be negative.
            return new short[]{(short)((size-1)+(((pos+1)%squareSize)%size)),
                    (short)((size-1)+(((pos+1)%squareSize)/size)), (short)(-1+((pos+1)/squareSize))};
        }
    }

    /**
     * Adds an ability and its complements to the WorldEvent listener, to be called when the respective event occurs.
     * This returns prematurely if the value of worldTrigger is null.
     * @param ability The ability to add.
     */
    public void addAbilityListener(Ability ability) {
        if(!ability.getComplements().isEmpty()) {
            for(Ability complement : ability.getComplements()) {
                complement.cubeCaster = ability.cubeCaster;
                addAbilityListener(complement);
            }
        }
        if(ability.worldTrigger == null) {return;}

        listeners.get(ability.worldTrigger).add(ability);
    }

    /**
     * Removes an ability and its complements from the WorldEvent listener.
     * This returns prematurely if the value of worldTrigger is null.
     * @param ability The ability to remove
     */
    public void removeAbilityListener(Ability ability) {
        if(!ability.getComplements().isEmpty()) {
            for(Ability complement : ability.getComplements()) {
                removeAbilityListener(complement);
            }
        }
        if(ability.worldTrigger == null) {return;}

        listeners.get(ability.worldTrigger).remove(ability);
    }

    //Deprecated for engageAbility() as worldEvent listeners bundle complements and parent abilities without
    // discrimination.
    private double engageAbilityComplements(Ability ability, Cube abilityCube, WorldEvent event, Cube culprit,
                                            Cube eventCube, double input) {
        for(Ability compl : ability.getComplements()) {
            if(compl.worldTrigger == event) {
                input = compl.action.onTrigger(abilityCube, culprit, eventCube, this, compl, input);
            }
            if(!compl.getComplements().isEmpty()) { //Recursion hell
                input = engageAbilityComplements(compl, abilityCube, event, culprit, eventCube, input);
            }
        }
        return input;
    }

    private double engageAbilityComplements(Ability ability, Cube abilityCube, LocalEvent event, Cube culprit,
                                            Cube eventCube, double input) {
        for(Ability compl : ability.getComplements()) {
            if(compl.localTrigger == event && !activeAbilities.contains(compl) && activeCounter < 10000) {
                activeAbilities.add(compl);
                activeCounter++;
                input = compl.action.onTrigger(abilityCube, culprit, eventCube, this, compl, input);
                if(activeAbilities.remove(compl)) {activeCounter--;}
            }
            if(!compl.getComplements().isEmpty()) { //Recursion hell
                input = engageAbilityComplements(compl, abilityCube, event, culprit, eventCube, input);
            }
        }
        return input;
    }

    /**
     * Loops through and updates the current state of every ability from every cube, according to the event that has
     * been called.
     */
    public double engageEvent(WorldEvent event, Cube culprit, Cube eventCube, double input) {
        List<Ability> nonConcurrentListeners = new ArrayList<>(listeners.get(event)); //If an event is added from
        // another event, it shouldn't cause a concurrent modification exception, and instead wait until next trigger.
        for(Ability ability : nonConcurrentListeners) {
            if(ability.worldTrigger == event && !activeAbilities.contains(ability) && activeCounter < 10000
                    && (game == null || chainPersistentActiveCounter < tickAbilityCap)) {
                activeAbilities.add(ability);
                activeCounter++;
                chainPersistentActiveCounter++;
                input = ability.action.onTrigger(ability.cubeCaster, culprit, eventCube, this, ability, input);
                if(activeAbilities.remove(ability)) {activeCounter--;}
            } else if (settings!=null && chainPersistentActiveCounter >= tickAbilityCap && settings.exileLagCulprits && !activeAbilities.isEmpty()) {
                Set<Cube> targets = new HashSet<>();
                for(Ability ab : activeAbilities) {
                    targets.add(ab.cubeCaster);
                    if(targets.size()>9) {break;}
                }
                for(Cube target : targets) {
                    if(target != worldCube && !isOfficialPlayer(target)) {
                        killCube(target, worldCube, true);
                    }
                }
                chainPersistentActiveCounter = 0;

                LOGGER.warn("Panic exiles engaged from {} world event, culprit {}! The following cubes were suspected: {}",
                        culprit.toString(), event.aliasKey, targets.toString());
            }
        }
        return input;
    }

    /**
     * Loops through and updates the current state of a single cube, according to the local event called.
     * @param event     The event to query for applicable triggers.
     * @param caster    The cube to query.
     * @param culprit   The cube which triggered this event, usually the caster.
     * @param eventCube The cube involved with this event, such as the cube the culprit is creating. This is typically
     *                  the caster if none are applicable.
     * @param input     Double value for use as input. Some methods will utilize this input in calculating the final
     *                  outcome.
     */
    public double engageLocalEvent(LocalEvent event, Cube caster, Cube culprit, Cube eventCube, double input) {
        for(Ability ability : caster.getAbilityArray()) { //Trigger local actions.
            if(ability.localTrigger == event && !activeAbilities.contains(ability) && activeCounter < 10000
                    && (game == null || chainPersistentActiveCounter < tickAbilityCap)) {
                activeAbilities.add(ability);
                activeCounter++;
                chainPersistentActiveCounter++;
                input = ability.action.onTrigger(caster, culprit, eventCube, this, ability, input);
                if(activeAbilities.remove(ability)) {activeCounter--;}
            }  else if (settings!=null && chainPersistentActiveCounter > tickAbilityCap && settings.exileLagCulprits && !activeAbilities.isEmpty()) {
                Set<Cube> targets = new HashSet<>();
                for(Ability ab : activeAbilities) {
                    targets.add(ab.cubeCaster);
                    if(targets.size()>9) {break;}
                }
                for(Cube target : targets) {
                    if(target != worldCube && !isOfficialPlayer(target)) {
                        killCube(target, worldCube, true);
                    }
                }
                chainPersistentActiveCounter = 0;

                LOGGER.warn("Panic exiles engaged from {} local event, culprit {}! The following cubes were suspected: {}",
                        culprit.toString(), event.aliasKey, targets.toString());
            }
            input = engageAbilityComplements(ability, caster, event, culprit, eventCube, input);
        }
        return input;
    }

    public void createCube(Cube cube, short x, short y, short z, boolean silent, Cube culprit, CreationType source, boolean inheritFaction) {
        //Inherit faction if relevant. (Player inheritance is performed elsewhere.)
        if(inheritFaction && source == CreationType.CUBE && !isOfficialPlayer(culprit) && culprit != worldCube) {
            cube.eraseFactionData().setInitialFactions(culprit.getFactions());
        }

        //Initialize the cube and perform init events.
        cube.worldInit(x, y, z, this, true);
        boolean willCreate = true;
        int newPos = toMap(cube.x, cube.y, cube.z);
        List<Cube> posList = cubes.get(newPos);
        if(!silent) {
            if(posList!=null && !posList.isEmpty()) {//If created into another cube.
                for(Cube eCube : cubes.get(newPos).toArray(Cube[]::new)) {
                    if(eCube != cube && eCube.living) { //Don't trigger for the moving cube, or if the activating cube is dead.
                        willCreate = engageLocalEvent(LocalEvent.BeforeCubeCreatesHere, eCube, culprit, cube, newPos) != -1;
                    }
                    if(!willCreate) {break;}
                }
            }

            if(willCreate) {
                willCreate = engageLocalEvent(LocalEvent.BeforeThisCreates, cube, culprit, cube, source.ordinal()) != -1;
            }
            if(willCreate) {
                willCreate = engageLocalEvent(LocalEvent.BeforeThisCreatesOther, culprit, culprit, cube,
                        source.ordinal()) != -1;
            }
            if(willCreate) {
                willCreate = engageEvent(WorldEvent.BeforeCubeCreates, culprit, cube, source.ordinal()) != -1;
            }
        }

        //Perform position check as the above events may have altered it (and we'll need the variables later).
        newPos = toMap(cube.x, cube.y, cube.z);
        posList = cubes.get(newPos);
        if(posList != null && posList.size() >= MAXIMUM_4D) {
            willCreate = false;
        } //Don't create cube if this tile is already 'full.'

        if(willCreate) {
            setCubePosition(cube, newPos, true, culprit);
            posList = cubes.get(newPos);

            if(source == CreationType.PLAYER) { //Play creation sound if placed by player. Skyfalls play the sound elsewhere.
                requestCreationSound(cube, source);
            }

            if(!silent) {
                exStats.allCreated++;
                exStats.categoryCreations.put(cube.category, exStats.categoryCreations.getInt(cube.category)+1); //Track creation for this category.
                for(int f : cube.getOriginalFactions()) {
                    exStats.factionCreations.put(f, exStats.factionCreations.get(f)+1);
                }

                if(posList!=null && posList.size() > 1) {//If created into another cube.
                    for(Cube eCube : cubes.get(newPos).toArray(Cube[]::new)) {
                        if(eCube != cube) { //Don't trigger for the moving cube.
                            engageLocalEvent(LocalEvent.AfterCubeEntersThis, eCube, culprit, cube, newPos);
                            engageLocalEvent(LocalEvent.AfterThisEntersCube, cube, culprit, eCube, newPos);
                        }
                    }
                }
                engageLocalEvent(LocalEvent.AfterThisCreates, cube, culprit, cube, source.ordinal());
                engageLocalEvent(LocalEvent.AfterThisCreatesOther, culprit, culprit, cube, source.ordinal());

                int newPosBelow = newPos-area;
                List<Cube> cubesBelow = cubes.get(newPosBelow);
                if(cubesBelow != null && !cubesBelow.isEmpty()) {//If created above another cube.
                    for(Cube eCube : cubes.get(newPosBelow).toArray(Cube[]::new)) {
                        if(eCube != cube) { //Don't trigger for the moving cube.
                            engageLocalEvent(LocalEvent.AfterCubeEntersAboveThis, eCube, culprit, cube, newPos);
                        }
                    }
                }
                engageEvent(WorldEvent.CubeCreates, culprit, cube, source.ordinal());
            }
        } else { //Cubes are init before it's determined that they weren't meant to be. This kills that ghost.
            killCube(cube, worldCube, true);
            if(Game.getInstance() != null && source == CreationType.PLAYER) {
                Game.getInstance().getAudioManager().queueSound("fumble.wav", AudioType.MISC);
            }
        }
    }

    public void createCube(Cube cube, int pos, boolean silent, Cube culprit, CreationType source, boolean inheritFaction) {
        short[] xyz = toCoords(pos);
        createCube(cube, xyz[0], xyz[1], xyz[2], silent, culprit, source, inheritFaction);
    }

    public void createCube(Cube cube, short x, short y, short z, boolean silent, Cube culprit, CreationType source) {
        createCube(cube, x, y, z, silent, culprit, source, true);
    }

    public void createCube(Cube cube, int pos, boolean silent, Cube culprit, CreationType source) {
        createCube(cube, pos, silent, culprit, source, true);
    }

    /**
     * Set the current player parameter and perform any necessary tasks that come with this. This does NOT create a
     * player cube but sets the value the world observes when referencing the player.
     * @param newPlayer The Player to set the current official player to.
     */
    public void revivePlayer(Player oldPlayer, Player newPlayer) {
        newPlayer.customData.put("LastHitPos", Integer.MIN_VALUE);
        PlayerReference possibleRef = playerRefFromPlayer(oldPlayer);
        if(possibleRef != null) {
            possibleRef.player = newPlayer;
            newPlayer.pId = oldPlayer.pId;
            shouldSetNewPlayerCamera = true;
        }
    }

    /**
     * Kill a cube. This may be performed as an immediate action, or queueKillCube() may be used to delay until next
     * tick.
     * @param toKill  The cube to exile. This is also considered the event cube.
     * @param culprit The cube which killed the cube specified as toKill.
     * @param silent  If the cube should die without triggering World or Local events.
     */
    public void killCube(Cube toKill, Cube culprit, boolean silent) {
        if(toKill == worldCube || (gameMode.ordinal() > 0 && isOfficialPlayer(toKill)) || !toKill.living) {
            return;
        } //Don't kill sandbox players or already-dead cubes.
        double willDie = 1;
        if(!silent) {
            willDie = engageLocalEvent(LocalEvent.BeforeThisDies, toKill, culprit, toKill, willDie);
            willDie = engageEvent(WorldEvent.BeforeCubeDies, culprit, toKill, willDie);
        }
        if(willDie == 1) {
            if(!silent) {
                exStats.categoryDeaths.put(toKill.category, exStats.categoryDeaths.getInt(toKill.category)+1); //Track death for this category.
                for(int f : toKill.getOriginalFactions()) {
                    exStats.factionDeaths.put(f, exStats.factionDeaths.get(f)+1);
                }

                engageLocalEvent(LocalEvent.AfterThisDies, toKill, culprit, toKill, 0);
                engageLocalEvent(LocalEvent.AfterThisKills, culprit, culprit, toKill, 0);

                if(toKill.category == CubeCategory.PLAYER) {
                    engageEvent(WorldEvent.AfterPlayerDies, culprit, toKill, 0);
                    finalizePlayerDeath();
                } //If player, do whatever post-death things are necessary.

                engageEvent(WorldEvent.AfterCubeDies, culprit, toKill, 0);
            }

            int killPos = toMap(toKill.x, toKill.y, toKill.z);
            if(cubes.get(killPos) != null) { //Remove the cube from the world.
                cubes.get(killPos).remove(toKill);
            }

            for(Ability ability : toKill.getOriginalAbilities()) { //Cease listening to dead cube.
                removeAbilityListener(ability);
            }
            toKill.living = false;
        } else if(willDie == 0 && toKill.getHealth() <= 0) {
            queueKillCube(toKill, culprit, false);
        }
    }

    public void queueKillCube(Cube cube, Cube culprit, boolean silent) {
        killNextTick.add(cube);
        killNextTickCulprits.add(culprit);
        killNextTickSilents.add(silent);
    }

    private void doKillQueue() {
        for(int i = 0; i < killNextTick.size(); i++) {
            killCube(killNextTick.get(i), killNextTickCulprits.get(i), killNextTickSilents.getBoolean(i));
        }
        killNextTick.clear();
        killNextTickCulprits.clear();
        killNextTickSilents.clear();
    }

    /**
     * Set a cube's position according to a singular map position. This method will check the validity of ONLY Z.
     * This method will not confirm whether moving into a cube (opaque or not) would be valid, and canMoveInto() should
     * be used if this is relevant.
     * @param cube    The cube to set the position of.
     * @param newPos  The map position the cube will be set to.
     * @param silent  If this will trigger events.
     * @param culprit The cube which is moving the cube specified in `cube`.
     * @return If the operation succeeded; entering an invalid worldpos, below or above the maximum height, will cause
     * failure. If false, the cube will simply not move.
     */
    public boolean setCubePosition(Cube cube, int newPos, boolean silent, Cube culprit) {
        final short totalSize = area;

        if(!cube.living || newPos/totalSize <= Short.MIN_VALUE || newPos/totalSize >= Short.MAX_VALUE) {
            return false;
        } //Don't exceed map bounds, mate.

        final int oldPos = toMap(cube.x, cube.y, cube.z);
        final List<Cube> oldCubes = cubes.get(oldPos);

        newPos = (int)engageLocalEvent(LocalEvent.BeforeThisMoves, cube, culprit, cube, newPos);

        if(!silent && newPos != oldPos) {
            if(oldCubes!=null && oldCubes.size() > 1) {
                for(Cube otherCube : new ArrayList<>(oldCubes)) {
                    if(!otherCube.equals(cube)) {
                        newPos = (int)engageLocalEvent(LocalEvent.BeforeCubeLeavesThis, otherCube, culprit, cube,
                                newPos);
                    }
                    if(newPos == oldPos) {break;}
                }
            } //Some cubes exhibit effects if something attempts to escape them.

            if(cubes.get(newPos) != null && newPos != oldPos) {
                for(Cube eCube : cubes.get(newPos).toArray(Cube[]::new)) {
                    newPos = (int)engageLocalEvent(LocalEvent.BeforeCubeEntersThis, eCube, culprit, cube, newPos);
                    if(newPos == oldPos) {break;}
                }
            }

            int newPosBelow = newPos-area;
            if(cubes.get(newPosBelow) != null && newPos != oldPos) {
                if(!isPositionEmpty(newPosBelow)) {//If moved above another cube.
                    Cube[] positionDuplicates = cubes.get(newPosBelow).toArray(Cube[]::new);
                    for(Cube eCube : positionDuplicates) {
                        if(!eCube.equals(cube)) { //Don't trigger for the moving cube.
                            newPos = (int)engageLocalEvent(LocalEvent.BeforeCubeEntersAboveThis, eCube, culprit, cube, newPos);
                            if(newPos == oldPos) {break;}
                        }
                    }
                }
            }

            if(newPos != oldPos) {newPos = (int)engageEvent(WorldEvent.BeforeCubeMoves, culprit, cube, newPos);}

            List<Cube> newPosCubes = cubes.get(newPos);
            if(newPosCubes != null && newPosCubes.size() >= MAXIMUM_4D) {
                return false;
            } //Don't even try to exceed maximum size.
        }

        if(oldCubes != null) {
            oldCubes.remove(cube); //Remove the cube from its former position.
            if(oldCubes.isEmpty()) {cubes.remove(oldPos);} //Dump unused coordinate from map.
        }

        List<Cube> newPosCubes = cubes.get(newPos);
        if(newPosCubes == null) {
            cubes.put(newPos, new ArrayList<>(List.of(cube)));
        } else {
            newPosCubes.add(cube);
        }

        //Set what the cube thinks its new position is.
        final short[] xyz = toCoords(newPos);
        cube.x = xyz[0];
        cube.y = xyz[1];
        cube.z = xyz[2];

        if(!silent && newPos != oldPos) {
            engageLocalEvent(LocalEvent.AfterThisMoves, cube, culprit, cube, oldPos);

            if(!isPositionEmpty(newPos)) {//If moved into another cube.
                int i = 0;
                Cube[] positionDuplicates = cubes.get(newPos).toArray(Cube[]::new);
                for(Cube eCube : positionDuplicates) {
                    if(!eCube.equals(cube)) { //Don't trigger for the moving cube.
                        engageLocalEvent(LocalEvent.AfterCubeEntersThis, eCube, culprit, cube, oldPos);
                        engageLocalEvent(LocalEvent.AfterThisEntersCube, cube, culprit, positionDuplicates[i], oldPos);
                    }
                    i++;
                }
            }

            int newPosBelow = newPos-area;
            if(!isPositionEmpty(newPosBelow)) {//If moved above another cube.
                Cube[] positionDuplicates = cubes.get(newPosBelow).toArray(Cube[]::new);
                for(Cube eCube : positionDuplicates) {
                    if(!eCube.equals(cube)) { //Don't trigger for the moving cube.
                        engageLocalEvent(LocalEvent.AfterCubeEntersAboveThis, eCube, culprit, cube, oldPos);
                    }
                }
            }

            engageEvent(WorldEvent.AfterCubeMoves, culprit, cube, oldPos);
        }
        return true;
    }

    public void setCubeIndexZero(Cube cube) {
        int cubePos = getCubePos(cube);
        List<Cube> cubeList = cubes.get(cubePos);
        if(cubeList != null && !cubeList.isEmpty()) {
            cubeList.remove(cube);
            cubeList.add(0, cube);
        }
    }

    public void setCubeIndexLast(Cube cube) {
        int cubePos = getCubePos(cube);
        List<Cube> cubeList = cubes.get(cubePos);
        if(cubeList != null && !cubeList.isEmpty()) {
            cubeList.remove(cube);
            cubeList.add(cubeList.size(), cube);
        }
    }

    /**
     * Set a cube's position according to XYZ coordinates. This method will check the validity of X, Y, AND Z.
     * This method will not confirm whether moving into a cube (opaque or not) would be valid, and canMoveInto() should
     * be used if this is relevant.
     * @param cube    The cube to set the position of.
     * @param x       The X coordinate the cube will be set to.
     * @param y       The Y coordinate the cube will be set to.
     * @param z       The Z coordinate the cube will be set to.
     * @param silent  If this will trigger events.
     * @param culprit The cube which is moving the cube specified in `cube`.
     * @return If the operation succeeded; entering an invalid x or y coordinate will cause failure. If false, the cube
     * will simply not move.
     */
    public boolean setCubePosition(Cube cube, short x, short y, short z, boolean silent, Cube culprit) {
        if(!cube.living || x < 0 || x > size-1 || y < 0 || y > size-1) {
            return false;
        } //Don't exceed map bounds, mate.

        return setCubePosition(cube, toMap(x, y, z), silent, culprit);
    }

    protected void autosave() throws IOException {
        if(Game.getInstance() == null || doNotSave || silentMode) {return;} //Don't autosave during tests.
        LOGGER.info("Auto-saving world...");
        //Save map for later display in load menu.
        GameScreen screen = Game.getInstance().currentScreen;
        if(screen instanceof WorldScreen) {
            FileUtil.lastMapScreenshot = ((WorldScreen)screen).getSaveInfoShot();
        }

        //Save world.
        if(FileUtil.saveWorld(this, true)) {
            LOGGER.info("World backup has been saved to '{}'",
                    FileUtil.saveDir+"/"+this.name+"/session"+(Game.getInstance().getSettings().mergeAutosave || hardcore ? "" : "bak")+".json");
        } else {LOGGER.info("Autosave is disabled!");}
    }

    /**
     * Finalize the process of the player dying. Keep in mind that the player can potentially revive, and so this should
     * not perform any action which would somehow prevent that under fair circumstances (such as deleting the world).
     */
    private void finalizePlayerDeath() {
        if(hardcore) {
            try {
                autosave();
            } catch(IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public short findHighestZOfXY(short x, short y, boolean ignoreNonOpaque) {
        return findHighestZOfXYWithStartZ(x, y, Short.MAX_VALUE+1, ignoreNonOpaque);
    }

    public short findHighestZOfXYWithStartZ(short x, short y, int startZ, boolean ignoreNonOpaque) {
        Cube highest = findHighestCubeOfXYWithStartZ(x, y, startZ, ignoreNonOpaque);
        return highest == null ? 0 : highest.z;
    }

    public @Nullable Cube findHighestCubeOfXY(short x, short y, boolean ignoreNonOpaque) {
        return findHighestCubeOfXYWithStartZ(x, y, Short.MAX_VALUE+1, ignoreNonOpaque);
    }

    public @Nullable Cube findHighestCubeOfXYWithStartZ(short x, short y, int startZ, boolean ignoreNonOpaque) {
        Cube highest = null;
        int height = startZ*area;
        int testPos;
        while(height>Short.MIN_VALUE*area) {
            testPos = height+y*size+x;
            if(isPositionEmpty(testPos) || (ignoreNonOpaque && canMoveInto(testPos))) {
                height -= area;
            } else {
                highest = cubes.get(testPos).get(0);
                break;
            }
        }
        return highest;
    }

    public short findLowestZOfXY(short x, short y, boolean ignoreNonOpaque) {
        Cube lowest = findLowestCubeOfXY(x, y, ignoreNonOpaque);
        return lowest == null ? 0 : lowest.z;
    }

    public @Nullable Cube findLowestCubeOfXY(short x, short y, boolean ignoreNonOpaque) {
        Cube highest = null;
        int height = Short.MIN_VALUE*area;
        int testPos;
        while(height<32768*area) {
            testPos = height+y*size+x;
            if(isPositionEmpty(testPos) || (ignoreNonOpaque && canMoveInto(testPos))) {
                height += area;
            } else {
                highest = cubes.get(testPos).get(0);
                break;
            }
        }
        return highest;
    }

    public short findHighestZ(boolean ignoreNonOpaque) {
        Cube highestCube = findHighestCube(ignoreNonOpaque);
        return highestCube == null ? 0 : highestCube.z;
    }

    public @Nullable Cube findHighestCube(boolean ignoreNonOpaque) {
        Cube highest = null;
        Cube t;
        for(short x = 0; x < size; x++) {
            for(short y = 0; y < size; y++) {
                t = findHighestCubeOfXY(x, y, ignoreNonOpaque);
                if(t!=null && (highest == null || highest.z < t.z)) {highest = t;}
            }
        }
        return highest;
    }

    public short findLowestZ(boolean ignoreNonOpaque) {
        Cube lowestCube = findLowestCube(ignoreNonOpaque);
        return lowestCube == null ? 0 : lowestCube.z;
    }

    public @Nullable Cube findLowestCube(boolean ignoreNonOpaque) {
        Cube lowest = null;
        Cube t;
        for(short x = 0; x < size; x++) {
            for(short y = 0; y < size; y++) {
                t = findLowestCubeOfXY(x, y, ignoreNonOpaque);
                if(t!=null && (lowest == null || lowest.z > t.z)) {lowest = t;}
            }
        }
        return lowest;
    }

    /**
     * Return a list of all cubes in the world. This process is expensive, and not to be used frequently by cubes.
     * @return All cubes, including the non-physical world cube.
     */
    public List<Cube> getAllCubes() {
        List<Cube> cubeList = cubes.values().stream().flatMap(List::stream).collect(Collectors.toList());
        cubeList.add(worldCube);
        return cubeList;
    }

    /**
     * Return a list of all cubes alive in the world. This process is expensive, and not to be used frequently by cubes.
     * @return All cubes in the world, excluding the world cube.
     */
    public List<Cube> getAllPhysicalCubes() {
        return cubes.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }

    public int getPhysicalCubeCount() {
        return cubes.values().stream().mapToInt(List::size).sum();
    }

    /**
     * Returns true if a given coordinate does not contain a cube, or list of cubes. If any coordinate is out of bounds,
     * this will always return false.
     * @param x The X position of the world to check.
     * @param y The Y position of the world to check.
     * @param z The Z position of the world to check.
     * @return True if a cube is not found. If position is out of bounds, position is considered taken, and this
     * returns false.
     */
    public boolean isPositionEmpty(short x, short y, short z) {
        if(x < 0 || x > size-1 || y < 0 || y > size-1 || z == Short.MIN_VALUE || z == Short.MAX_VALUE) {
            return false;
        } //Don't exceed map bounds, mate.
        List<Cube> cubeList = cubes.get(toMap(x, y, z));
        return cubeList == null || cubeList.isEmpty();
    }

    public boolean isPositionEmpty(int position) {
        List<Cube> cubeList = cubes.get(position);
        return cubeList == null || cubeList.isEmpty();
    }

    public int getCubePos(Cube cube) {
        return toMap(cube.x, cube.y, cube.z);
    }

    /** This method does not check for X/Y validity. Please use the alternative method if this is a concern. */
    public boolean canMoveInto(int position) {
        List<Cube> cubeList = cubes.get(position);
        if(cubeList == null || cubeList.isEmpty()) {
            return true;
        } else if(cubeList.size() >= MAXIMUM_4D) {
            return false;
        } else if (position > Short.MAX_VALUE*size) {
            return false;
        } else {
            for(Cube cube : cubeList) {
                if(cube.opaque) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isXYZValid(short x, short y, int z) {
        return x >= 0 && x < size && y >= 0 && y < size && z >= Short.MIN_VALUE && z <= Short.MAX_VALUE;
    }

    public boolean canMoveInto(short x, short y, short z) {
        if(x < 0 || x >= size || y < 0 || y >= size) {
            return false;
        } //Don't exceed map bounds, mate.
        return canMoveInto(toMap(x, y, z));
    }

    public boolean canAfford(long clientId, Cube toBuy) {
        int[] pF = playerFromId(clientId).getFragments();
        int[] bF = toBuy.getFragments();
        //If can meet fragment cost.
        return pF[0] >= bF[0] && pF[1] >= bF[1] && pF[2] >= bF[2] && pF[3] >= bF[3] && pF[4] >= bF[4] && pF[5] >= bF[5];
    }

    public void deductCost(long clientId, Cube toBuy) {
        int[] pF = playerFromId(clientId).fragments;
        int[] bF = toBuy.fragments;
        pF[0] -= bF[0];
        pF[1] -= bF[1];
        pF[2] -= bF[2];
        pF[3] -= bF[3];
        pF[4] -= bF[4];
        pF[5] -= bF[5];
    }

    public Object2IntMap<Player> savePlayerAndCorePositions() {
        Object2IntMap<Player> recoverable = new Object2IntOpenHashMap<>(); //If this is an autosave, and the game isn't being quit, the players should be
        // recoverable.
        for(PlayerReference ref : players.values()) {
            Player p = ref.player;

            ref.pX = p.x;
            ref.pY = p.y;
            ref.pZ = p.z;

            ref.backupPlayer = p;


            //Also remove the players from the world as they're serialized separately.
            short i = 0;
            Int2IntMap willRemove = new Int2IntOpenHashMap();
            if(p.living) {
                for(Cube possiblePlayer : cubes.get(getCubePos(p))) {
                    if(possiblePlayer == p) {
                        willRemove.put(toMap(p.x, p.y, p.z), i);
                    }
                    i++;
                }
            }
            int pos;
            int cubeIndex;
            List<Cube> posToRemoveFrom;
            for(Int2IntMap.Entry ints : willRemove.int2IntEntrySet()) {
                pos = ints.getIntKey();
                cubeIndex = ints.getIntValue();
                posToRemoveFrom = cubes.get(pos);
                recoverable.put((Player)posToRemoveFrom.get(cubeIndex), cubeIndex);
                posToRemoveFrom.remove(cubeIndex);
            }
        }

        if(playerTether != null) { //Save tether and backup tether only if tether enabled.
            tX = playerTether.x;
            tY = playerTether.y;
            tZ = playerTether.z;
            short i2 = 0;
            if(playerTether.living) {
                backupTether = null;
                for(Cube possibleTether : cubes.get(getCubePos(playerTether))) {
                    if(possibleTether == playerTether) {
                        tI = i2;
                    }
                    i2++;
                }
            } else { //If tether is no longer alive, serialization becomes something else.
                tI = 0; //Placeholder.
                backupTether = playerTether;
            }
        }

        return recoverable;
    }

    protected void upgradeOldWorld(long clientId) {
        //noinspection ConstantValue
        if(players == null) {
            //Older worlds only have a single player, so this needs to be converted.
            try {
                Field statsField = World.class.getField("players");
                statsField.setAccessible(true);
                statsField.set(this, new Long2PlayerReferenceMap());
            } catch(NoSuchFieldException|IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if(backupPlayer == null) {
                player = (Player)cubes.get(toMap(pX, pY, pZ)).get(pI);
            } else {
                backupPlayer.x = pX;
                backupPlayer.y = pY;
                backupPlayer.z = pZ;
                player = backupPlayer;
            }

            cubes.get(toMap(pX, pY, pZ)).remove(pI); //Remove old player from map.
            PlayerReference newPlayerReference = new PlayerReference(player, getClientName());
            newPlayerReference.pX = pX;
            newPlayerReference.pY = pY;
            newPlayerReference.pZ = pZ;
            newPlayerReference.backupPlayer = player;
            players.put(clientId, newPlayerReference);

            player.pId = clientId;

            player = null;
            backupPlayer = null;
        }

        //noinspection ConstantValue
        if(exStats == null) {
            //Worlds on older versions will not have exStats serialized, so create a new variable.
            try {
                Field statsField = World.class.getField("exStats");
                statsField.setAccessible(true);
                statsField.set(this, new ExtraWorldStats());
            } catch(NoSuchFieldException|IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        if(replicated != null) {
            double playerCount = players.size();
            double dividedWisdom = wisdom/playerCount;
            for(PlayerReference ref : players.values()) {
                ref.replicated.addAll(replicated);
                ref.wisdom = dividedWisdom;
            }
            replicated = null;
        }
    }

    protected void versionMatchCubes() {
        Scanner versionFinder;
        try {
            versionFinder = new Scanner(new File("VERSION"));
        } catch(FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        String currentVersion = versionFinder.nextLine();
        versionFinder.close();
        if(gameVersion != null && !gameVersion.equals(currentVersion)) { //If game versions mismatch, there may be
            // new skycubes to add to the pool.
            LOGGER.info("World version mismatch! Updating world from version {} to {}...", gameVersion, currentVersion);

            //Get all the current cubes that can fall in this world.
            ObjectSet<Cube> currentCubes = new ObjectOpenHashSet<>();
            currentCubes.addAll(weightMapTerrain.keySet().stream().toList());
            currentCubes.addAll(weightMapFeature.keySet().stream().toList());
            currentCubes.addAll(weightMapVolatile.keySet().stream().toList());
            if(weightMapUnique!=null) { //This could be null if coming from an earlier version before uniques existed.
                currentCubes.addAll(weightMapUnique.keySet().stream().toList());
            } else {
                weightMapUnique = new Cube2IntMap();
            }
            ObjectSet<String> newCubes = new ObjectOpenHashSet<>();

            for(Cube registered : CubeRegistry.getRegistry().getRegistryItems()) { //Add missing cubes to skycube pool.
                //Ignore cubes that don't fall, like tokens, CRAFTONLY, and player.
                if(registered.category.ordinal() < 2 || (registered.category == CubeCategory.UNIQUE && weightMapUnique.size() <= UNIQUECAP)
                        || registered.category == CubeCategory.CRAFTONLY) {continue;}

                if(currentCubes.stream().noneMatch(cc -> cc.id.equals(registered.id))) {
                    buildWeightForCube(registered);
                    newCubes.add(registered.id);
                }
            }

            ObjectSet<String> newCraftOnlyCubes = new ObjectOpenHashSet<>();
            boolean willThisFail;
            for(Cube registered : CubeRegistry.getRegistry().getRegistryItems()) { //Add missing cubes to craftable.
                //If survival, don't register tokens and player.
                willThisFail = registered.category.ordinal() < 2 || registered.category == CubeCategory.UNIQUE;
                if(gameMode.ordinal() == 0 && willThisFail) {continue;}

                if(craftable.stream().noneMatch(cc -> cc.equals(registered.id))) {
                    if(registered.category == CubeCategory.CRAFTONLY  ||
                            (gameMode.ordinal() > 0 && willThisFail)) { //Sandbox gets tokens and uniques.
                        newCraftOnlyCubes.add(registered.id);
                    }
                }
            }


            if(!newCubes.isEmpty()) {
                if(this.gameMode.ordinal() > 0) { //Add skycubes to crafting if sandbox.
                    craftable.addAll(newCubes);
                    for(PlayerReference pRef : players.values()) {
                        pRef.replicated.addAll(newCubes);
                    }
                }
                LOGGER.info("The following cubes were added to the pool:\n{}", newCubes);
            }
            if(!newCraftOnlyCubes.isEmpty()) { //Add craftonlies.
                craftable.addAll(newCraftOnlyCubes);
                if(this.gameMode.ordinal() > 0) { //Sandbox immediately replicates them.
                    for(PlayerReference pRef : players.values()) {
                        pRef.replicated.addAll(newCraftOnlyCubes);
                    }
                }
                LOGGER.info("The following cubes are now available to craft:\n{}", newCraftOnlyCubes);
            }

            //Finalize.
            bumpWeights(); //Bump weights to ensure the new cubes stand a chance of falling.
            gameVersion = currentVersion;

            //Log successful update.
            LOGGER.info("World updated!");
        }
    }

    public void postDeserialize() {
        game = Game.getInstance();
        long clientId = getClientId();

        if(game != null) {
            settings = game.getSettings();
            tickAbilityCap = settings.tickAbilityCap;
        } else {
            tickAbilityCap = 500000;
        }

        upgradeOldWorld(clientId);

        setupListeners();

        //Set up players from references.
        for(Long2ObjectMap.Entry<PlayerReference> entry : players.long2ObjectEntrySet()) {
            PlayerReference ref = entry.getValue();
            ref.backupPlayer.x = ref.pX;
            ref.backupPlayer.y = ref.pY;
            ref.backupPlayer.z = ref.pZ;
            ref.player = ref.backupPlayer;
        }

        //Init all the cubes in world (not players (at this point), worldcube, etc.)
        short[] cPos;
        int key;
        Int2ObjectMap<Player> pos2Player2RemoveMap = new Int2ObjectOpenHashMap<>();
        for(Int2ObjectMap.Entry<List<Cube>> entry : cubes.int2ObjectEntrySet()) {
            key = entry.getIntKey();
            cPos = toCoords(key);
            for(Cube cube : entry.getValue()) {
                cube.worldInit(cPos[0], cPos[1], cPos[2], this, true);
            }
        }

        //Add currently-present players to world (just the host in this case)
        long id;
        PlayerReference ref;
        Player p;
        int posMap;
        for(Long2ObjectMap.Entry<PlayerReference> player : players.long2ObjectEntrySet()) {
            id = player.getLongKey();
            ref = player.getValue();
            p = ref.player;


            if(!p.living || id == clientId) {
                //Not removing the host or players which already aren't in the world, obviously.
                posMap = toMap(p.x, p.y, p.z);
                cubes.get(posMap).add(p);
                p.worldInit(p.x, p.y, p.z, this, true);
                ref.isPlaying = true;
            }
        }

        //If the player has a differing id than anyone who already exists, create a new player.
        boolean isNewPlayer = !players.containsKey(clientId);
        if(isNewPlayer) {
            p = initiatePlayer();
            p.addAbility(new PlayerTetherAbility(), worldCube, true);
        }

        //Be sure names match after loading in.
        players.get(clientId).playerName = getClientName();


        if(backupTether == null) {
            List<Cube> a = cubes.get(toMap(tX, tY, tZ));
            if(a != null) {
                Cube b = a.get(tI);
                if(b instanceof TetherCore) {
                    playerTether = (TetherCore)b;
                }
            }
        } else {
            backupTether.x = tX;
            backupTether.y = tY;
            backupTether.z = tZ;
            playerTether = backupTether;
        }

        worldCube.worldInit((short)0, (short)0, (short)0, this, true); //Reinitialize worldcube.
        for(int i = 0; i < pendingDrops.size(); i++) { //Reinitialize pending drops positions.
            pendingDrops.get(i).worldInit(dropXList.get(i), dropYList.get(i), (short)0, this, false);
        }

        //Prepare to match up game versions if necessary.
        versionMatchCubes();

        //Enter loaded world in look mode, to avoid nasty surprises.
        lookMode = true;
        paused = true;
    }

    protected void requestCreationSound(Cube cubeToPlay, CreationType source) {
        Game game = Game.getInstance();
        if(game != null && !silentMode) {
            AudioManager audioMan = game.getAudioManager();
            if(!audioMan.queueSound(cubeToPlay.id+".wav", AudioType.CUBE_CREATED)) { //First try to detect if a unique sound exists.
                if(AbilityMethods.isAbilityContainedInCube("ordeal", cubeToPlay)) { //If it's an ordeal, play default ordeal sound.
                    audioMan.queueSound("ordeal_default.wav", AudioType.CUBE_CREATED);
                } else if(cubeToPlay.category == CubeCategory.UNIQUE) { //If it's still a unique, play a default sound.
                    audioMan.queueSound("unique_default.wav", AudioType.CUBE_CREATED);
                } else { //Play default faction sound if one exists.
                    IntSet factions;
                    try {
                        factions = cubeToPlay.getClass().getDeclaredConstructor().newInstance().getOriginalFactions();
                    } catch(InstantiationException|IllegalAccessException|InvocationTargetException|NoSuchMethodException e) {
                        throw new RuntimeException(e);
                    }
                    if(factions == null || factions.isEmpty()) {
                        audioMan.queueSound("other_default.wav", AudioType.CUBE_CREATED);
                    } else if(factions.contains(1)) {
                        audioMan.queueSound("natural_default.wav", AudioType.CUBE_CREATED);
                    } else if(factions.contains(2)) {
                        audioMan.queueSound("entropy_default.wav", AudioType.CUBE_CREATED);
                    } else if(factions.contains(3)) {
                        audioMan.queueSound("construct_default.wav", AudioType.CUBE_CREATED);
                    } else {
                        audioMan.queueSound("other_default.wav", AudioType.CUBE_CREATED);
                    }
                }
            }
        }
    }

    public boolean isSilentMode() {return silentMode;}

    /**
     * @return A copy of the Spawned set, which tracks all the cubes ever to fall in this world.
     */
    public Set<String> getCraftable() {return new HashSet<>(craftable);}

    public long getTicksElapsed() {return ticksElapsed;}

    public boolean isLookMode() {return lookMode;}

    public void setLookMode(boolean lookMode) {
        this.lookMode = lookMode;
        this.paused = lookMode;
    }

    public long getInitSeed() {return initSeed;}

    /**
     * Returns a String copy the active version the world is running on.
     * @return A copy of the game version's string.
     */
    public String getGameVersion() {return String.copyValueOf(gameVersion.toCharArray());}

    /**
     * Set the active world version. This method will not reload any content and only replaces the version string.
     * @param version The new world version to set.
     */
    public void setGameVersion(String version) {this.gameVersion = version;}

    public List<Ability> getListeners(WorldEvent event) {
        return new ArrayList<>(listeners.get(event));
    }

    public int getTerrainWeight(String id) {
        return weightMapTerrain.getInt(weightMapTerrain.keySet().stream().filter(c->c.id.equals(id)).findFirst().orElse(null));
    }
    public int getFeatureWeight(String id) {
        return weightMapFeature.getInt(weightMapFeature.keySet().stream().filter(c->c.id.equals(id)).findFirst().orElse(null));
    }
    public int getVolatileWeight(String id) {
        return weightMapVolatile.getInt(weightMapVolatile.keySet().stream().filter(c->c.id.equals(id)).findFirst().orElse(null));
    }
    public int getUniqueWeight(String id) {
        return weightMapUnique.getInt(weightMapUnique.keySet().stream().filter(c->c.id.equals(id)).findFirst().orElse(null));
    }

    /** Return false if the cube was already in the pool, or replace was successful. */
    public boolean addToVolatileWeights(String id, int weight, boolean replace) {
        var ref = new Object() {
            boolean notFound = false;
            Cube referenceCube = null;
        };
        weightMapVolatile.keySet().stream().filter(c -> c.id.equals(id)).findFirst().ifPresentOrElse((c) -> {
            ref.notFound = true;
            ref.referenceCube = c;
        }, () -> {
            ref.notFound = false;
            ref.referenceCube = CubeRegistry.getRegistry().fromId(id);
        });
        Cube reference = ref.referenceCube;
        if(replace || ref.notFound) {
            if(weightMapVolatile.getInt(reference) > 0) {
                totalCubeWeightVolatile -= weightMapVolatile.getInt(reference);
            }
            weightMapVolatile.put(reference, weight);
            if(weight > 0) {
                totalCubeWeightVolatile += weight;
            }
            return true;
        } else {return false;}
    }

    public Cube2IntMap getWeightMapTerrain() {return weightMapTerrain;}

    public Cube2IntMap getWeightMapFeature() {return weightMapFeature;}

    public Cube2IntMap getWeightMapVolatile() {return weightMapVolatile;}

    public Cube2IntMap getWeightMapUnique() {return weightMapUnique;}

    public int getTotalCubeWeightTerrain() {return totalCubeWeightTerrain;}

    public int getTotalCubeWeightFeature() {return totalCubeWeightFeature;}

    public int getTotalCubeWeightVolatile() {return totalCubeWeightVolatile;}

    public int getTotalCubeWeightUnique() {return totalCubeWeightUnique;}

    public boolean isOfficialPlayer(Cube cube) {
        return cube instanceof Player && players.values().stream().map(p -> p.player).anyMatch(p->p.pId == ((Player)cube).pId);
    }

    //TODO Actually get id from the CLIENT as the world won't be connected directly to it anymore.
    public long getClientId() {
        return game == null ? 0 : game.getSettings().clientId;
    }

    //TODO Actually get name from the CLIENT as the world won't be connected directly to it anymore.
    public String getClientName() {
        return game == null ? "player" : game.getSettings().displayName;
    }

    public Player playerFromId(long id) {return players.get(id).player;}

    @Nullable public PlayerReference playerRefFromPlayer(Player target) {
        PlayerReference ref = null;

        PlayerReference tempRef;
        for(Long2PlayerReferenceMap.Entry<PlayerReference> entry : players.long2ObjectEntrySet()) {
            tempRef = entry.getValue();
            if(tempRef.player == target) {
                ref = tempRef;
                break;
            }
        }
        return ref;
    }

    public List<Player> allPlayers() {return players.values().stream().map(p -> p.player).toList();}

    public List<Player> allActivePlayers() {
        return players.values().stream().filter(p -> p.isPlaying).map(p -> p.player).toList();
    }

    public long howManyPlaying() {return players.values().stream().filter(p -> p.isPlaying).count();}

    public List<PlayerReference> getPlaying() {return players.values().stream().filter(p -> p.isPlaying).toList();}
}
