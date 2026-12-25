package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.world.event.WorldEvent;

public class Warn extends Ability {
    public Warn() {
        super("warn", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.hiddenData[0] = caster.getHealth();
                    if(ability.hiddenData[0] < ability.hiddenData[1]) {
                        Cube lastHit = caster.lastToHit;
                        if(caster.lastToHit == null) {lastHit = caster;}
                        world.engageLocalEvent(LocalEvent.BeforeThisDamages, caster, lastHit, caster,
                                ability.hiddenData[1]-ability.hiddenData[0]);
                        world.engageLocalEvent(LocalEvent.BeforeThisDamagesOther, lastHit, lastHit, caster,
                                ability.hiddenData[1]-ability.hiddenData[0]);
                        world.engageLocalEvent(LocalEvent.BeforeThisChangesHealth, caster, lastHit, caster,
                                -(ability.hiddenData[1]-ability.hiddenData[0]));
                        world.engageLocalEvent(LocalEvent.BeforeThisChangesHealthOther, lastHit, lastHit, caster,
                                -(ability.hiddenData[1]-ability.hiddenData[0]));
                        world.engageEvent(WorldEvent.CubeDamaging, lastHit, caster,
                                ability.hiddenData[1]-ability.hiddenData[0]);
                        world.engageEvent(WorldEvent.CubeHealthChanging, lastHit, caster,
                                -(ability.hiddenData[1]-ability.hiddenData[0]));

                        world.engageLocalEvent(LocalEvent.AfterThisDamages, caster, lastHit, caster,
                                ability.hiddenData[1]-ability.hiddenData[0]);
                        world.engageLocalEvent(LocalEvent.AfterThisDamagesOther, lastHit, lastHit, caster,
                                ability.hiddenData[1]-ability.hiddenData[0]);
                        world.engageLocalEvent(LocalEvent.AfterThisChangesHealth, caster, lastHit, caster,
                                -(ability.hiddenData[1]-ability.hiddenData[0]));
                        world.engageLocalEvent(LocalEvent.AfterThisChangesHealthOther, lastHit, lastHit, caster,
                                -(ability.hiddenData[1]-ability.hiddenData[0]));
                    }
                    ability.hiddenData[1] = caster.getHealth();
                    return input;
                });
        hiddenData = new double[]{0, 0}; //Current health/Last health
    }
}
