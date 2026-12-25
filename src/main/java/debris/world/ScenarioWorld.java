package debris.world;

import debris.cube.Cube;
import debris.cube.ability.*;
import debris.cube.content.*;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;
import java.util.Set;

public abstract class ScenarioWorld extends World {
    public ScenarioWorld(String name, long seed, GameMode gameMode, byte size, int startTick, int poolCubeLimit, @Nullable Set<WorldModifier> modifiers) {
        super(name, seed, gameMode, size, startTick, poolCubeLimit, modifiers);

        if(game != null) {settings = game.getSettings();}

        for(Player player : allPlayers()) {
            setCubePosition(player, 128000, false, worldCube); //Get player out of the way.
        }
    }

    /**Remember to call this after the necessary pre-requisite cubes have been built, using setCubePosition() as the body.*/
    protected abstract void setInitialPlayerPosition();

    protected void buildScenarioWalls() {}

    protected void buildScenarioObjects() {}

    protected Stone makeToughWall() {
        Stone stone = new Stone();
        stone.setMaxHealth(1000);
        stone.setHealth(1000);
        stone.appendPreInitAbility(new Immobile());
        return stone;
    }

    /** All values are inclusive. */
    protected void cutRectangle(int startX, int startY, int startZ, int endX, int endY, int endZ) {
        List<Cube> cubeListAtPosition;
        Cube toKill;
        for(int x = startX; x <= endX; x++) {
            for(int y = startY; y <= endY; y++) {
                for(int z = startZ; z <= endZ; z++) {
                    cubeListAtPosition = cubes.get(toMap((short)x, (short)y, (short)z));
                    toKill = cubeListAtPosition == null || cubeListAtPosition.isEmpty() ? null : cubeListAtPosition.get(0);
                    if(toKill != null) {killCube(toKill, worldCube, true);}
                }
            }
        }
    }

    /** All values are inclusive. */
    protected void toughWallRectangle(int startX, int startY, int startZ, int endX, int endY, int endZ) {
        for(int x = startX; x <= endX; x++) {
            for(int y = startY; y <= endY; y++) {
                for(int z = startZ; z <= endZ; z++) {
                    createScenarioCube(makeToughWall(), toMap((short)x, (short)y, (short)z));
                }
            }
        }
    }

    /** All values are inclusive. */
    protected void debrisRectangle(int startX, int startY, int startZ, int endX, int endY, int endZ) {
        int pos;
        boolean canPlaceGravel = true;
        for(int z = startZ; z <= endZ; z++) {
            for(int y = startY; y <= endY; y++) {
                for(int x = startX; x <= endX; x++) {
                    if(rand.nextInt(11) == 0) {continue;} //Do a skip sometimes for a more natural look.
                    pos = toMap((short)x, (short)y, (short)(z-1));
                    if(AbilityMethods.isCubeIdAtPosition("gravel", pos-area, this) || isPositionEmpty(pos-area)) {canPlaceGravel = false;}
                    createScenarioCube(canPlaceGravel && rand.nextInt(4) == 1 ? new Gravel() : new Rock(), pos);
                    canPlaceGravel = true;
                }
            }
        }
    }

    /**@param faction Faction of -1 will result in no faction.*/
    protected DualTeleporter makeTeleporter(int faction) {
        DualTeleporter teleporter = new DualTeleporter();
        teleporter.setMaxHealth(10000000);
        teleporter.setHealth(10000000);
        teleporter.appendPreInitAbility(new Immobile());
        if(faction!=-1) {
            teleporter.addInitialFaction(faction);
        }
        return teleporter;
    }

    protected void createScenarioCube(Cube cube, int pos) {
        createCube(cube, pos, true, worldCube, CreationType.WORLD);
    }
}
