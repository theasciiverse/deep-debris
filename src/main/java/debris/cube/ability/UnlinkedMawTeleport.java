package debris.cube.ability;

import debris.world.event.WorldEvent;

public class UnlinkedMawTeleport extends Ability {
    public UnlinkedMawTeleport() {
        super("unlinked_maw_tele", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube != caster && eventCube.id.equals("maw") && AbilityMethods.isAbilityContainedInCube(ability.id, eventCube)) {
                        eventCube.clearAbilities(caster, false);
                        eventCube.addAbility(new Vacuum(), caster, true);

                        eventCube.addAbility(new MawTeleport().setTeleportPosition(world.getCubePos(caster), world),
                                caster, false);
                        eventCube.changeMaxHealth(caster.getMaxHealth(), caster, false);
                        eventCube.heal(caster.getHealth(), caster, false);
                        world.killCube(caster, caster, true);
                    }
                    return input;
                });
    }
}
