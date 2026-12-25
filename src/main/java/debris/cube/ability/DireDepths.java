package debris.cube.ability;

import debris.cube.content.Stone;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class DireDepths extends Ability {
    public DireDepths() {
        super("dire_depths", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(world.lowestLayer > -32767) { //Heights do not exceed the short limit, for sanity.
                        boolean breach = false;

                        short layer = world.lowestLayer; //Layer to check.
                        short worldSize = world.area;
                        int cubeToCheck;
                        for(int i = 0; i < worldSize; i++) {
                            cubeToCheck = layer*worldSize+i;
                            if(world.isPositionEmpty(cubeToCheck)) {
                                breach = true;
                                break;
                            }
                        }

                        if(breach) {
                            layer = (short)(world.lowestLayer-1); //Layer to fill
                            for(int i = 0; i < worldSize; i++) {
                                Stone stone = new Stone();
                                stone.appendPreInitAbility(new Armour().setArmour(Math.abs(world.lowestLayer)*2-3));
                                if(layer < -10) {stone.appendPreInitAbility(new ExtraLife().setLives((short)((layer/-50)+1)));}
                                if(layer < -25) {stone.appendPreInitAbility(new Thorns().setThorns(Math.abs(layer+25)));}
                                if(layer < -50) {
                                    stone.appendPreInitAbility(new Immobile());
                                    stone.appendPreInitAbility(new Reflect().setCapacity(Math.abs(layer+45)));
                                }
                                if(layer < -100) {stone.appendPreInitAbility(new Retribution().setCurse(Math.abs(layer+90)));}
                                world.createCube(stone, layer*worldSize+i, true, caster, CreationType.WORLD);
                            }
                            world.lowestLayer = layer;
                        }
                    }
                    return 0;
                });
        special = true;
        common = true;
    }
}
