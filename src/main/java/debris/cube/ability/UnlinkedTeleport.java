package debris.cube.ability;

import debris.world.event.WorldEvent;

public class UnlinkedTeleport extends Ability {
    public UnlinkedTeleport() {
        super("unlinked_tele", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube != caster && eventCube.id.equals(caster.id) && AbilityMethods.isAbilityContainedInCube(ability.id, eventCube)) {
                        eventCube.removeAbility(ability.id, caster, false);
                        eventCube.addAbility(new Teleport().setTeleportPosition(world.getCubePos(caster), world),
                                caster, false);
                        world.killCube(caster, caster, true);
                    }
                    return input;
                });
    }
}
