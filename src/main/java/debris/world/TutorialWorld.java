package debris.world;

import debris.cube.Cube;
import debris.cube.ability.*;
import debris.cube.content.*;
import debris.option.AbilitySimplification;
import debris.option.KeyList;
import debris.render.screen.GameScreen;
import debris.render.screen.WorldScreen;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;

public class TutorialWorld extends ScenarioWorld {
    @Nullable protected KeyList keys;
    /**Only show the skyfall position indicator while the current look height exceeds this value.*/
    public short skyfallViewThreshold = 899;
    protected boolean ready2Queue = false;

    public TutorialWorld(long seed) {
        super("tutorial", seed, GameMode.SURVIVAL, (byte)8, 0, 100, null);

        if(settings != null) {
            settings.simpleAbilityList = AbilitySimplification.NONE;
            keys = settings.keys;
        }

        this.doNotSave = true;

        for(PlayerReference ref : players.values()) {
            ref.wisdom += 90000;
            wisdomTotal += 90000;
        }

        buildScenarioWalls();
        setInitialPlayerPosition();
        buildTutorialHelps();
        buildScenarioObjects();
        doAuxiliary();

        ready2Queue = true;

        initFirstDrop();
        accumulateSkyfallQueue(7);
    }

    @Override
    protected void buildInitialWeights(float unused) {
        //We're only adding a preset pool of cubes so not to overwhelm the player immediately at the last stage.
        weightMapTerrain.put(new Rock(), 8);
        weightMapTerrain.put(new Stone(), 8);
        weightMapTerrain.put(new Hypercube(), 2);
        weightMapTerrain.put(new Salvage(), 3);
        weightMapTerrain.put(new Gravel(), 8);
        weightMapTerrain.put(new DenseMatter(), 3);
        weightMapTerrain.put(new Bricks(), 6);
        weightMapTerrain.put(new Cobblestone(), 6);
        weightMapTerrain.put(new Balloon(), 7);
        weightMapTerrain.put(new Bubble(), 8);
        weightMapTerrain.put(new Grass(), 6);
        totalCubeWeightTerrain = 65;

        weightMapFeature.put(new Elevator(), 2);
        weightMapFeature.put(new Blubber(), 1);
        weightMapFeature.put(new Thorn(), 5);
        weightMapFeature.put(new LifeOrb(), -4);
        weightMapFeature.put(new PocketDimension(), -1);
        weightMapFeature.put(new Asteroid(), 1);
        weightMapFeature.put(new Mine(), -3);
        weightMapFeature.put(new Dummy(), 1);
        weightMapFeature.put(new Toadstool(), 3);
        weightMapFeature.put(new Umbrella(), 3);
        weightMapFeature.put(new Drone(), 4);
        totalCubeWeightFeature = 19;

        weightMapVolatile.put(new Sooch(), 3);
        weightMapVolatile.put(new MysteryVile(), 4);
        weightMapVolatile.put(new Yuri(), 1);
        totalCubeWeightVolatile = 8;

        weightMapUnique.put(new OrdealViolence(), Integer.MIN_VALUE);
        totalCubeWeightUnique=0;
    }

    @Override
    protected void initFirstDrop() {
        if(ready2Queue) {super.initFirstDrop();}
    }

    @Override
    protected void accumulateSkyfallQueue(int extraQueue) {
        if(ready2Queue) {super.accumulateSkyfallQueue(extraQueue);}
    }

    protected void unbuildHeavyWeights() {
        //Remove extreme cubes from the spawning pool. This is a tutorial.
        int currentWeight;
        for(Cube cube : new Object2IntLinkedOpenHashMap<>(weightMapFeature).keySet()) {
            if(cube == null) {continue;} //Patches a rare bug I don't understand.
            if(cube.baseWeight < 18) {
                currentWeight = weightMapFeature.getInt(cube);
                weightMapFeature.removeInt(cube);
                if(currentWeight > 0) {totalCubeWeightFeature -= currentWeight;}
            }
        }
        weightMapVolatile.clear();
        weightMapUnique.clear();
        //Re-add Sooch as the game crashes without a volatile and Sooch is nice.
        weightMapVolatile.put(new Sooch(), 1);
        totalCubeWeightVolatile = 1;
        //Re-add Ordeal of Violence and set weight to something abyssmal, otherwise game crashes.
        weightMapUnique.put(new OrdealViolence(), Integer.MIN_VALUE);
        totalCubeWeightUnique=0;
    }

    protected void setInitialPlayerPosition() {
        for(Player player : allPlayers()) {
            setCubePosition(player, 201, false, worldCube);
        }
    }

    @Override
    protected void buildScenarioWalls() {
        //Foundation.
        for(int i = area; i < area*3; i++) {
            createScenarioCube(makeToughWall(), i);
        }

        //World Ceiling (where skycubes will fall)
        for(int i = area*995; i < area*1000; i++) {
            createScenarioCube(makeToughWall(), i);
        }

        //World Ceiling Bedrock
        Cube wall;
        for(int i = area*994; i < area*995; i++) {
            wall = makeToughWall();
            wall.appendPreInitAbility(new Armour().setArmour(1000));
            wall.appendPreInitAbility(new Thorns().setThorns(6));
            createScenarioCube(wall, i);
        }

        //Phylactery room setup.
        killCube(cubes.get(137).get(0), worldCube, true); //Will become breakable position above the Phylactery.
        setCubeIndexZero(cubes.get(73).get(0)); //Be sure the stone is in the correct position to be target for the Phylactery.
        //Cube below the Phylactery should be strong stone.
        Cube belowPhylactery = cubes.get(9).get(0);
        belowPhylactery.addAbility(new Immobile(), worldCube, true);
        belowPhylactery.setMaxHealth(1000);
        belowPhylactery.setHealth(1000);

        //FIRST LAYER
        //Lay foundation to cut rectangles in.
        for(int i = area*3; i < area*8; i++) {
            createScenarioCube(makeToughWall(), i);
        }

        //FIRST ROOM
        cutRectangle(0, 0, 3, 2, 2, 3); //Cut a 3x3 for player to start in.
        cutRectangle(1, 3, 3, 1, 5, 3); //Corridor.
        killCube(cubes.get(240).get(0), worldCube, true); //Northwest challenge.
        cutRectangle(1, 7, 3, 3, 7, 3); //Northeast challenge corridor.
        killCube(cubes.get(244).get(0), worldCube, true); //Southeast challenge.
        killCube(cubes.get(235).get(0), worldCube, true); //Southwest challenge.
        cutRectangle(4, 2, 3, 6, 4, 5); //Up challenge 3x3.
        killCube(cubes.get(268).get(0), worldCube, true); //Up challenge corridor vertical extension (hurdle).
        createScenarioCube(makeToughWall(), 324); //Prevent player from going up, above the down tutorial help.
        createScenarioCube(makeToughWall(), 262); //Conceal the tutorial help below to avoid confusion.
        cutRectangle(4, 0, 3, 7, 0, 9); //Down challenge vertical room.
        killCube(cubes.get(135).get(0), worldCube, true); //Elevator will go here.
        createScenarioCube(makeToughWall(), 325); //Prevent player from going up without the Elevator.

        //SECOND ROOM
        for(int i = area*11; i < area*12; i++) { //Make ceiling
            createScenarioCube(makeToughWall(), i);
        }
        toughWallRectangle(0, 0, 8, 2, 7, 10); //Wall

        //SECOND LAYER
        for(int i = area*698; i < area*700; i++) { //Make floor
            createScenarioCube(makeToughWall(), i);
        }

        for(int i = area*700+32; i < area*700+40; i++) { //Make wall.
            createScenarioCube(makeToughWall(), i);
        }
        for(int i = area*701+32; i < area*702+40; i++) { //Make ceiling
            createScenarioCube(makeToughWall(), i);
        }
        //Wall Division
        createScenarioCube(makeToughWall(), 44860);
        createScenarioCube(makeToughWall(), 44844);

        //Free up space for doors and elevator.
        killCube(cubes.get(44832).get(0), worldCube, true);
        killCube(cubes.get(44834).get(0), worldCube, true);
        killCube(cubes.get(44750).get(0), worldCube, true);

        //LAYER 2 ROOM 2
        for(int i = area*696; i < area*697; i++) { //Make floor
            createScenarioCube(makeToughWall(), i);
        }

        //Free space for elevator to land seamlessly.
        cutRectangle(5, 0, 697, 7, 2, 698);
        killCube(cubes.get(44558).get(0), worldCube, true);
        createScenarioCube(makeToughWall(), 44494); //Ensure the elevator has somewhere to land.

        //LAYER 2 ROOM 3
        for(int i = area*689; i < area*690; i++) { //Make floor
            createScenarioCube(makeToughWall(), i);
        }

        //LAYER 3
        for(int i = area*99; i < area*100; i++) { //Make floor.
            createScenarioCube(makeToughWall(), i);
        }
        for(int i = area*103; i < area*104; i++) { //Make ceiling.
            createScenarioCube(makeToughWall(), i);
        }

        //Layer 4
        for(int i = area*59; i < area*60; i++) { //Make floor.
            createScenarioCube(makeToughWall(), i);
        }
        for(int i = area*61; i < area*62; i++) { //Make ceiling.
            createScenarioCube(makeToughWall(), i);
        }

        //Decorational walls.
        createScenarioCube(makeToughWall(), 3879);
        createScenarioCube(makeToughWall(), 3880);
        createScenarioCube(makeToughWall(), 3882);
        createScenarioCube(makeToughWall(), 3884);
        createScenarioCube(makeToughWall(), 3886);

        for(int i = area*60+48; i < area*61; i++) { //Make walls where there aren't going to be portals.
            createScenarioCube(makeToughWall(), i);
        }

        //Ensure nothing will fall atop the next tutorial help.
        createScenarioCube(makeToughWall(), 64102);
    }

    protected void buildTutorialHelps() {
        //If we're not actually in a Game (such as when performing tests), all keybinds listed in the tutorial become nothing (the TutorialAbility
        // will set this if the parameter is null).
        boolean useDefaultNums = game == null || keys == null;

        TutorialCube firstTutorial;
        for(int i = 0; i < 202; i += 201) {
            firstTutorial = new TutorialCube();
            firstTutorial.getOriginalAbilities().add(0, new TutorialAbility("intro", useDefaultNums ? null : new double[]{
                    (int)keys.scrollLeft1,
                    (int)keys.scrollRight1
            }));
            createScenarioCube(firstTutorial, i);
        }

        TutorialCube walls;
        walls = new TutorialCube();
        walls.getOriginalAbilities().add(0, new TutorialAbility("walls", useDefaultNums ? null : new double[]{
                (int)keys.scrollLeft1,
                (int)keys.scrollRight1
        }));
        createScenarioCube(walls, 210);


        TutorialCube youDied = new TutorialCube();
        youDied.getOriginalAbilities().add(0, new TutorialAbility("death", useDefaultNums ? null : new double[]{
                (int)keys.auxAttackUp,
                (int)keys.moveUpKey
        }));
        createScenarioCube(youDied, 73);

        //Phylactery room walls should also receive the death text as an noob-proofing failsafe.
        cubes.get(72).get(0).addAbility(new TutorialAbility("death", useDefaultNums ? null : new double[]{
                (int)keys.auxAttackUp,
                (int)keys.moveUpKey
        }), worldCube, true);
        cubes.get(74).get(0).addAbility(new TutorialAbility("death", useDefaultNums ? null : new double[]{
                (int)keys.auxAttackUp,
                (int)keys.moveUpKey
        }), worldCube, true);
        cubes.get(65).get(0).addAbility(new TutorialAbility("death", useDefaultNums ? null : new double[]{
                (int)keys.auxAttackUp,
                (int)keys.moveUpKey
        }), worldCube, true);
        cubes.get(81).get(0).addAbility(new TutorialAbility("death", useDefaultNums ? null : new double[]{
                (int)keys.auxAttackUp,
                (int)keys.moveUpKey
        }), worldCube, true);

        TutorialCube numpad = new TutorialCube();
        numpad.getOriginalAbilities().add(0, new TutorialAbility("numpad", useDefaultNums ? null : new double[]{
                (int)keys.southwestKey,
                (int)keys.southeastKey,
                (int)keys.northwestKey,
                (int)keys.northeastKey
        }));
        createScenarioCube(numpad, 233);

        TutorialCube upKey = new TutorialCube();
        upKey.getOriginalAbilities().add(0, new TutorialAbility("up", useDefaultNums ? null : new double[]{
                (int)keys.moveUpKey
        }));
        createScenarioCube(upKey, 221);


        TutorialCube downKey = new TutorialCube();
        downKey.getOriginalAbilities().add(0, new TutorialAbility("down", useDefaultNums ? null : new double[]{
                (int)keys.moveDownKey
        }));
        createScenarioCube(downKey, 260);

        TutorialCube downKey2 = new TutorialCube(); //This one appears again, so let's make another.
        downKey2.getOriginalAbilities().add(0, new TutorialAbility("down", useDefaultNums ? null : new double[]{
                (int)keys.moveDownKey
        }));
        createScenarioCube(downKey, 349);

        TutorialCube lookKey = new TutorialCube();
        lookKey.getOriginalAbilities().add(0, new TutorialAbility("look", useDefaultNums ? null : new double[]{
                (int)keys.lookKey
        }));
        createScenarioCube(lookKey, 198);

        TutorialCube attacking = new TutorialCube();
        attacking.getOriginalAbilities().add(0, new TutorialAbility("attacking", null));
        createScenarioCube(attacking, 525);

        TutorialCube health = new TutorialCube();
        health.getOriginalAbilities().add(0, new TutorialAbility("health", null));
        createScenarioCube(health, 573);

        TutorialCube opacityTutorial = new TutorialCube();
        opacityTutorial.getOriginalAbilities().add(0, new TutorialAbility("opacity", null));
        createScenarioCube(opacityTutorial, 44846);

        TutorialCube fourthDimension = new TutorialCube();
        fourthDimension.getOriginalAbilities().add(0, new TutorialAbility("four_dimensions", useDefaultNums ? null : new double[]{
                (int)keys.lookKey,
                (int)keys.scrollLeft2,
                (int)keys.scrollRight2
        }));
        createScenarioCube(fourthDimension, 44850);

        TutorialCube elevatorPuzzle = new TutorialCube();
        elevatorPuzzle.getOriginalAbilities().add(0, new TutorialAbility("elevator_puzzle", null));
        createScenarioCube(elevatorPuzzle, 44811);

        TutorialCube viewmodes = new TutorialCube();
        viewmodes.getOriginalAbilities().add(0, new TutorialAbility("viewmodes", useDefaultNums ? null : new double[]{
                (int)keys.viewModeRecentKey,
                (int)keys.viewModeRareKey,
                (int)keys.viewModeHighCatKey
        }));
        createScenarioCube(viewmodes, 44614);

        TutorialCube volatility = new TutorialCube();
        volatility.getOriginalAbilities().add(0, new TutorialAbility("volatility", null));
        createScenarioCube(volatility, 44169);

        TutorialCube terrain = new TutorialCube();
        terrain.getOriginalAbilities().add(0, new TutorialAbility("terrain", null));
        createScenarioCube(terrain, 44185);

        TutorialCube features = new TutorialCube();
        features.getOriginalAbilities().add(0, new TutorialAbility("features", null));
        features.appendPreInitAbility(new Immobile());
        createScenarioCube(features, 44187);

        TutorialCube volatiles = new TutorialCube();
        volatiles.getOriginalAbilities().add(0, new TutorialAbility("volatiles", null));
        createScenarioCube(volatiles, 44189);

        TutorialCube uniques = new TutorialCube();
        uniques.getOriginalAbilities().add(0, new TutorialAbility("uniques", null));
        createScenarioCube(uniques, 44213);

        TutorialCube uniques2 = new TutorialCube();
        uniques2.getOriginalAbilities().add(0, new TutorialAbility("uniques_ordeals", null));
        createScenarioCube(uniques2, 44214);

        TutorialCube tokens = new TutorialCube();
        tokens.getOriginalAbilities().add(0, new TutorialAbility("tokens", null));
        createScenarioCube(tokens, 44211);

        TutorialCube tokens2 = new TutorialCube();
        tokens2.getOriginalAbilities().add(0, new TutorialAbility("tokens_flamethrower", null));
        createScenarioCube(tokens2, 44219);

        TutorialCube craftOnly = new TutorialCube();
        craftOnly.getOriginalAbilities().add(0, new TutorialAbility("craft_only", null));
        createScenarioCube(craftOnly, 44209);

        TutorialCube worldSearching = new TutorialCube();
        worldSearching.getOriginalAbilities().add(0, new TutorialAbility("search", useDefaultNums ? null : new double[]{
                (int)keys.searchKey,
                (int)keys.scrollLeft3,
                (int)keys.scrollRight3
        }));
        createScenarioCube(worldSearching, 6432);

        TutorialCube vertAtk = new TutorialCube();
        vertAtk.getOriginalAbilities().add(0, new TutorialAbility("attack_vertical", useDefaultNums ? null : new double[]{
                (int)keys.auxAttackUp,
                (int)keys.auxAttackDown
        }));
        createScenarioCube(vertAtk, 6416);

        TutorialCube crafting = new TutorialCube();
        crafting.getOriginalAbilities().add(0, new TutorialAbility("craft", useDefaultNums ? null : new double[]{
                (int)keys.craftKey
        }));
        createScenarioCube(crafting, 6428);

        TutorialCube menuHelp = new TutorialCube();
        menuHelp.getOriginalAbilities().add(0, new TutorialAbility("help", useDefaultNums ? null : new double[]{
                (int)keys.help,
                (int)keys.scrollLeft1,
                (int)keys.scrollRight1
        }));
        createScenarioCube(menuHelp, 6410);

        TutorialCube fragments = new TutorialCube();
        fragments.getOriginalAbilities().add(0, new TutorialAbility("fragments", null));
        createScenarioCube(fragments, 3850);

        TutorialCube factions = new TutorialCube();
        factions.getOriginalAbilities().add(0, new TutorialAbility("factions", null));
        createScenarioCube(factions, 3868);

        TutorialCube craftFactions = new TutorialCube();
        craftFactions.getOriginalAbilities().add(0, new TutorialAbility("craft_factions", null));
        createScenarioCube(craftFactions, 3869);

        TutorialCube victory = new TutorialCube();
        victory.getOriginalAbilities().add(0, new TutorialAbility("win", useDefaultNums ? null : new double[]{
                (int)keys.fallViewKey,
                (int)keys.viewHighestCubeKey
        }));
        victory.appendPreInitAbility(new Immobile());
        victory.appendPreInitAbility(new Conceal());
        createScenarioCube(victory, 64040);

        TutorialCube library = new TutorialCube();
        library.getOriginalAbilities().add(0, new TutorialAbility("library", useDefaultNums ? null : new double[]{
                (int)keys.libraryKey,
                (int)keys.searchKey
        }));
        library.appendPreInitAbility(new Immobile());
        library.appendPreInitAbility(new Asphyxiate().setDamage((short)10));
        library.addInitialFaction(0);
        createScenarioCube(library, 64038);
    }

    @Override
    protected void buildScenarioObjects() {
        //Phylactery
        Phylactery respawn = new Phylactery();
        respawn.setMaxHealth(100);
        respawn.setHealth(100);
        createCube(respawn, 73, true, worldCube, CreationType.WORLD);

        cubes.get(73).get(0).removeAbility(0, worldCube, true);
        cubes.get(73).get(0).addAbilities(List.of(new Gathering(), new Regen().setRegen(5)), worldCube, true);

        createScenarioCube(new Rock(), 137); //Breakable position for Phylactery.

        //First Elevator
        createScenarioCube(new Elevator(), 135);

        //First teleporter.
        createCube(makeTeleporter(-1), 565, false, worldCube, CreationType.WORLD);

        //Debris blocking first teleporter.
        debrisRectangle(3, 2, 9, 7, 5, 11);

        //World cube
        worldCube.setMaxHealth(100000);
        worldCube.setHealth(100000);
        setCubePosition(worldCube, 571, true, worldCube);

        //Fake tether
        TetherCore tutorialTether = new TetherCore();
        tutorialTether.appendPreInitAbility(new TutorialAbility("core_defence", null));
        createScenarioCube(tutorialTether, 575);

        //First teleporter link
        createCube(makeTeleporter(-1), 44854, false, worldCube, CreationType.WORLD);

        //Bubble (Opacity Tutorial)
        createCube(new Bubble(), 44852, true, worldCube, CreationType.WORLD);

        //Door Puzzle
        int orbPosition = 44832;
        int thornPosition = 44834;
        if(rand.nextInt(2) == 0) {
            orbPosition = 44834;
            thornPosition = 44832;
        }

        createScenarioCube(new LifeOrb(), orbPosition);
        createScenarioCube(new Thorn(), thornPosition);

        createScenarioCube(new Bubble(), 44832);
        createScenarioCube(new Bubble(), 44834);

        //Stuck Elevator and Gravel
        Elevator elevator = new Elevator();
        elevator.setMaxHealth(100);
        elevator.setHealth(100);
        createScenarioCube(elevator, 44750);
        createScenarioCube(new Gravel(), 44814);

        //Second teleporter
        createCube(makeTeleporter(-1), 44625, false, worldCube, CreationType.WORLD);

        //Bubble Maze
        List<Cube> cubeListAtPos;
        for(int i = area*697; i < area*698; i++) { //Make Bubbles and fill some with Thorns
            if(rand.nextInt(3) == 0) {
                cubeListAtPos = cubes.get(i);
                if(cubeListAtPos == null || cubeListAtPos.isEmpty()) { //Only create Thorn where there isn't another cube (like the room teleporter).
                    createScenarioCube(new Thorn(), i);
                }
            }
            createScenarioCube(new Bubble(), i);
            createScenarioCube(new Bubble(), i);
        }
        //Kill cube at entrance and inside tutorial cube.
        killCube(cubes.get(44622).get(0), worldCube, true);
        killCube(cubes.get(44622).get(0), worldCube, true);
        if(cubes.get(44622) != null && !cubes.get(44622).isEmpty()) { //Sometimes a Thorn might spawn beneath the elevator, causing pain.
            killCube(cubes.get(44622).get(0), worldCube, true);
        }
        killCube(cubes.get(44614).get(1), worldCube, true);
        killCube(cubes.get(44614).get(1), worldCube, true);

        //Volatility Display Room

        //Second teleporter link
        createCube(makeTeleporter(-1), 44161, false, worldCube, CreationType.WORLD);

        //Display cubes
        createScenarioCube(new Grass(), 44193);
        createScenarioCube(new PocketDimension(), 44195);
        createScenarioCube(new Sooch(), 44197);

        Cube unique = new OrdealFrost();
        unique.setMaxHealth(1000);
        unique.setHealth(1000);
        createScenarioCube(unique, 44221);
        createScenarioCube(new Flamethrower(), 44167);
        createScenarioCube(new PoweredGate(), 44217);
        createScenarioCube(new EngineMuscle(), 44216);

        //Third teleporter
        createCube(makeTeleporter(-1), 44182, false, worldCube, CreationType.WORLD);

        //Crafting Room
        //Third teleporter link
        createCube(makeTeleporter(-1), 6441, false, worldCube, CreationType.WORLD);

        for(int i = area*102; i < area*103; i++) { //Make Balloons
            createScenarioCube(new Balloon(), i);
        }
        int specialBalloon = rand.nextInt(64);
        cubes.get(area*102+specialBalloon).get(0).addAbility(new Scrap().setScrap(1000), worldCube, true);

        //Faction teleporters
        createScenarioCube(makeTeleporter(1), 3881);
        createCube(makeTeleporter(2), 3883, false, worldCube, CreationType.WORLD);
        createScenarioCube(makeTeleporter(3), 3885);
        createCube(makeTeleporter(56), 3871, false, worldCube, CreationType.WORLD);

        //Correct Teleporters
        //Player faction teleporter entrance.
        DualTeleporter pTeleporter = makeTeleporter(0);
        pTeleporter.appendPreInitAbility(new Asphyxiate().setDamage((short)10));
        createScenarioCube(pTeleporter, 3887);

        //Player faction teleporter exit.
        DualTeleporter pTeleporterExit = makeTeleporter(0);
        pTeleporterExit.appendPreInitAbility(new Reflect());
        pTeleporterExit.appendPreInitAbility(new ForceGate().setDamage(0));
        createCube(pTeleporterExit, 64032, false, worldCube, CreationType.WORLD);
        createScenarioCube(new Stone(), 64032); //Block portal exit with a Stone to prevent MOST things from coming through.

        //Craft-section Exit Teleporter (must be last in world so it doesn't link)
        createCube(makeTeleporter(-1), 3849, false, worldCube, CreationType.WORLD);
    }

    protected void doAuxiliary() {
        Ability setInfoCubeToDeathInfoCube = new Ability("tutorial_death", WorldEvent.AfterCubeDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube instanceof Player && game != null && ability.customData==null) {
                        GameScreen screen = game.currentScreen;
                        if(screen instanceof WorldScreen) {
                            Cube newPlayer = cubes.get(73).get(1);
                            newPlayer.customData.put("LastHitPos", Integer.MIN_VALUE);
                            ((WorldScreen)screen).setInfoCube(newPlayer);
                        }
                    }
                    ability.customData = new double[]{0};
                    return input;
                });
        worldCube.addAbility(setInfoCubeToDeathInfoCube, worldCube, true);
    }

    @Override
    protected void requestCreationSound(Cube cubeToPlay, CreationType source) {
        //Only play sounds if player is above a certain position.
        if(source != CreationType.SKY || allPlayers().stream().anyMatch(p -> p.z > skyfallViewThreshold)) {
            super.requestCreationSound(cubeToPlay, source);
        }
    }
}
