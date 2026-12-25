package debris.cube.ability;

import debris.world.event.WorldEvent;

public class UnlinkedDualTeleport extends Ability {
    public UnlinkedDualTeleport() {
        super("unlinked_dual_tele", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube != caster && eventCube.id.equals(caster.id) && AbilityMethods.isAbilityContainedInCube(ability.id, eventCube)) {
                        eventCube.removeAbility(ability.id, caster, false);
                        eventCube.addAbility(new Teleport().setTeleportPosition(world.getCubePos(caster), world),
                                caster, false);
                        caster.addAbility(new Teleport().setTeleportPosition(world.getCubePos(eventCube), world),
                                caster, false);
                        caster.removeAbility(ability.id, caster, false);
                    }
                    return input;
                });
    }
}
