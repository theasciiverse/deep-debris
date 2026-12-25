package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.List;

public class Kamikaze extends Ability {
    public Kamikaze() {
        super("kamikaze", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) { //Every second
                RestorableUniformRandomProvider rand = world.rand;
                int newX = caster.x;
                int newY = caster.y;
                int newZ = caster.z;

                //Get new cardinal or above position.
                int roulette = rand.nextInt(5);
                if(roulette == 0) {newX = caster.x-1;}
                else if(roulette == 1) {newX = caster.x+1;}
                else if(roulette == 2) {newY = caster.y-1;}
                else if(roulette == 3) {newY = caster.y+1;}
                else if(roulette == 4) {newZ = caster.z+1;}


                //Try to move, else possibly explode if the target position is a valid position but doesn't contain ally.
                if(world.canMoveInto((short)(newX), (short)(newY), (short)(newZ))) {
                    //If space it attempts to move is non-opaque.
                    world.setCubePosition(caster, (short)(newX), (short)(newY), (short)(newZ), false, caster);
                } else if((newX > -1 && newX < world.size && newY > -1 && newY < world.size && newZ < Short.MAX_VALUE)
                        && !AbilityMethods.isAllyAtPosition(caster, world.toMap((short)newX, (short)newY, (short)newZ), world)) {
                    //Basically just copy/paste from MineAbility
                    List<Cube>[] adj = AbilityMethods.getAllHorizontalAdjacentCubesAndAbove(world.toMap(caster.x, caster.y, caster.z), world);
                    for(Cube cube : AbilityMethods.extractCubesFromListArray(adj)) {
                        if(cube != null && !AbilityMethods.isAlly(caster, cube)) {
                            cube.damage(ability.customData[2], caster, false);
                            world.killCube(caster, caster, false);
                        }
                    }
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second, 5};
        common = true;
    }

    public Kamikaze setTicksUntilMove(short ticksUntilMove) {
        customData[1] = ticksUntilMove;
        return this;
    }

    public Kamikaze setDamage(double damage) {
        customData[2] = damage;
        return this;
    }
}
