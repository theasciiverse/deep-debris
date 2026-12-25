import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.ability.Ability;
import debris.cube.ability.AbilityMethods;
import debris.cube.ability.AbilityRegistry;
import debris.cube.ability.Warn;
import debris.cube.content.Asbestos;
import debris.cube.content.Facilitator;
import debris.cube.content.Rock;
import debris.cube.content.Stone;
import debris.world.CreationType;
import debris.world.GameMode;
import debris.world.TutorialWorld;
import debris.world.World;
import it.unimi.dsi.fastutil.ints.IntList;
import org.apache.commons.rng.RestorableUniformRandomProvider;
import org.apache.commons.rng.core.RandomProviderDefaultState;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Base64;

public class WorldStabilityTests extends GameTester {
    @Test
    public void isRandomConsistent() {
        long seed = 5L;
        World world1 = new World("TEST1", seed, GameMode.SANDBOX, (byte)8, 0, CubeRegistry.getRegistry().getSize(), null);
        World world2 = new World("TEST2", seed, GameMode.SANDBOX, (byte)8, 0, CubeRegistry.getRegistry().getSize(), null);

        Base64.Encoder encoder = Base64.getEncoder();

        Assertions.assertEquals(encoder.encodeToString(((RandomProviderDefaultState)world1.rand.saveState()).getState()),
                encoder.encodeToString(((RandomProviderDefaultState)world2.rand.saveState()).getState()));

        int iterationsPerLog = 10000;
        int totalIterations = 300000;
        int totalLogs = totalIterations/iterationsPerLog;
        for(int i2 = 0; i2 < totalLogs; i2++) {
            for(int i = 0; i < iterationsPerLog; i++) {
                world1.tick();
                world2.tick();
            }
            LOGGER.info("{}/{} ticks iterated.",i2*iterationsPerLog,totalIterations);
        }

        Assertions.assertEquals(encoder.encodeToString(((RandomProviderDefaultState)world1.rand.saveState()).getState()),
                encoder.encodeToString(((RandomProviderDefaultState)world2.rand.saveState()).getState())); //Confirm world.rand is equal.

        //Confirm world.skyRand is equal.
        RestorableUniformRandomProvider skyRand1;
        RestorableUniformRandomProvider skyRand2;
        try {
            Field f = world1.getClass().getDeclaredField("skyRand");
            f.setAccessible(true);
            Field f2 = world2.getClass().getDeclaredField("skyRand");
            f2.setAccessible(true);

            skyRand1 = (RestorableUniformRandomProvider)f.get(world1);
            skyRand2 = (RestorableUniformRandomProvider)f2.get(world2);
        } catch(NoSuchFieldException|IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        Assertions.assertNotNull(skyRand1);
        Assertions.assertNotNull(skyRand2);

        Assertions.assertEquals(encoder.encodeToString(((RandomProviderDefaultState)skyRand1.saveState()).getState()),
                encoder.encodeToString(((RandomProviderDefaultState)skyRand2.saveState()).getState()));
    }

    @Test
    public void canTutorialRunLong() {
        for(int worldIterator = 0; worldIterator < 5; worldIterator++) {
            TutorialWorld tutorialWorld = new TutorialWorld(worldIterator);

            //Run for an hour.
            for(int i = 0; i < Game.second*3600; i++) {
                tutorialWorld.tick();
            }

            int lastTeleporterEntrancePos = 3887;
            int lastTeleporterExitPos = 64032;

            //Test if last teleporter entrance remains.
            Assertions.assertTrue(AbilityMethods.isCubeIdAtPosition("dual_teleporter", lastTeleporterEntrancePos, tutorialWorld));
            //Test if last teleporter exit remains.
            Assertions.assertTrue(AbilityMethods.isCubeIdAtPosition("dual_teleporter", lastTeleporterExitPos, tutorialWorld));
            //Test if last tutorial cube remains.
            Assertions.assertTrue(AbilityMethods.isCubeIdAtPosition("tutorial_cube", lastTeleporterExitPos+8, tutorialWorld));
            //Test if player is alive.
            Assertions.assertTrue(tutorialWorld.players.get(0).player.living);
        }
    }

    @Test
    public void warnAbilityTest() {
        final int warnCubePos = 672;

        World testingWorld;
        Stone testingStone;
        for(Ability ability : AbilityRegistry.getRegistry().getRegistryItems()) {
            testingWorld = new World("WARNTEST",10L, GameMode.SANDBOX_NO_FALL, (byte)8, 0, CubeRegistry.getRegistry().getSize(), null);

            testingStone = new Stone();
            testingStone.setMaxHealth(100);
            testingStone.setHealth(100);
            testingStone.appendPreInitAbility(new Warn());
            testingStone.appendPreInitAbility(ability);
            testingWorld.createCube(testingStone, warnCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            testingWorld.tick();
            for(int i = 0; i < 10; i++) {
                testingStone.damage(1, testingWorld.worldCube, false);
                testingWorld.tick();
            }
            for(int i = 0; i < Game.second*300 && testingStone.living; i++) {
                testingWorld.tick();
            }
        }
    }

    @Test
    public void warnAbilityTestSurrounded() {
        final int warnCubePos = 672;

        World testingWorld;
        Stone testingStone;
        IntList positions;
        for(Ability ability : AbilityRegistry.getRegistry().getRegistryItems()) {
            testingWorld = new World("WARNTEST2",10L, GameMode.SANDBOX_NO_FALL, (byte)8, 0, CubeRegistry.getRegistry().getSize(), null);

            //Surround with cubes.
            positions = AbilityMethods.getAllAdjacentPositions(warnCubePos, testingWorld);
            for(int i : positions) {
                testingWorld.createCube(new Rock(), i, false, testingWorld.worldCube, CreationType.WORLD);
            }

            testingStone = new Stone();
            testingStone.setMaxHealth(100);
            testingStone.setHealth(100);
            testingStone.appendPreInitAbility(new Warn());
            testingStone.appendPreInitAbility(ability);
            testingWorld.createCube(testingStone, warnCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            testingWorld.tick();
            for(int i = 0; i < 10; i++) {
                testingStone.damage(1, testingWorld.worldCube, false);
                testingWorld.tick();
            }
            for(int i = 0; i < Game.second*300 && testingStone.living; i++) {
                testingWorld.tick();
            }
        }
    }

    @Test
    public void oopsAllAsbestosWarnCMEAbilitiesTest() {
        final int warnCubePos = 672;

        World testingWorld;
        Stone testingStone;
        IntList positions;
        for(Ability ability : AbilityRegistry.getRegistry().getRegistryItems()) {
            testingWorld = new World("WARNTEST2",10L, GameMode.SANDBOX_NO_FALL, (byte)8, 0, CubeRegistry.getRegistry().getSize(), null);

            //Surround with cubes.
            positions = AbilityMethods.getAllAdjacentPositions(warnCubePos, testingWorld);
            for(int i : positions) {
                testingWorld.createCube(new Asbestos(), i, false, testingWorld.worldCube, CreationType.WORLD);
            }
            testingWorld.createCube(new Asbestos(), warnCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            testingStone = new Stone();
            testingStone.setMaxHealth(100);
            testingStone.setHealth(100);
            testingStone.appendPreInitAbility(new Warn());
            testingStone.appendPreInitAbility(ability);
            testingWorld.createCube(testingStone, warnCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            testingWorld.tick();
            for(int i = 0; i < 10; i++) {
                testingStone.damage(1, testingWorld.worldCube, false);
                testingWorld.tick();
            }
            for(int i = 0; i < Game.second*300 && testingStone.living; i++) {
                testingWorld.tick();
            }
        }
    }

    @Test
    public void oopsAllAsbestosWarnCMECubesTest() {
        final int mainCubePos = 672;

        World testingWorld;
        IntList positions;
        for(Cube cube : CubeRegistry.getRegistry().getRegistryItems()) {
            testingWorld = new World("WARNTEST2",10L, GameMode.SANDBOX_NO_FALL, (byte)8, 0, CubeRegistry.getRegistry().getSize(), null);

            //Surround with cubes.
            positions = AbilityMethods.getAllAdjacentPositions(mainCubePos, testingWorld);
            for(int i : positions) {
                testingWorld.createCube(new Asbestos(), i, false, testingWorld.worldCube, CreationType.WORLD);
            }
            testingWorld.createCube(new Asbestos(), mainCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            cube.appendPreInitAbility(new Warn());
            testingWorld.createCube(cube, mainCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            testingWorld.tick();
            for(int i = 0; i < 10; i++) {
                cube.damage(1, testingWorld.worldCube, false);
                testingWorld.tick();
            }
            for(int i = 0; i < Game.second*300 && cube.living; i++) {
                testingWorld.tick();
            }
        }
    }

    @Test
    public void oopsAllAsbestosWarnFacilitatorCubesTest() {
        final int mainCubePos = 672;

        World testingWorld;
        IntList positions;
        for(Cube cube : CubeRegistry.getRegistry().getRegistryItems()) {
            testingWorld = new World("WARNTEST2",10L, GameMode.SANDBOX_NO_FALL, (byte)8, 0, CubeRegistry.getRegistry().getSize(), null);

            //Surround with cubes.
            positions = AbilityMethods.getAllAdjacentPositions(mainCubePos, testingWorld);
            for(int i : positions) {
                testingWorld.createCube(new Asbestos(), i, false, testingWorld.worldCube, CreationType.WORLD);
                testingWorld.createCube(new Facilitator(), i, false, testingWorld.worldCube, CreationType.WORLD);
            }
            testingWorld.createCube(new Asbestos(), mainCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            cube.appendPreInitAbility(new Warn());
            testingWorld.createCube(cube, mainCubePos, false, testingWorld.worldCube, CreationType.WORLD);

            testingWorld.tick();
            for(int i = 0; i < 10; i++) {
                cube.damage(1, testingWorld.worldCube, false);
                testingWorld.tick();
            }
            for(int i = 0; i < Game.second*300 && cube.living; i++) {
                testingWorld.tick();
            }
        }
    }
}
