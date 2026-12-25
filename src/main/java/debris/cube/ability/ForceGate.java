package debris.cube.ability;

import debris.cube.LocalEvent;

public class ForceGate extends Ability {
    public ForceGate() {
        super("force_gate", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        if(caster.getOriginalFactions().isEmpty()) { //If this lacks a faction, gain the faction of
                            // the first cube to enter.
                            if(eventCube.getOriginalFactions().isEmpty()) { //If cube to enter lacks a faction, it
                                // gains 55.
                                eventCube.addFaction(55, caster, false);
                                caster.addFaction(55, caster, false);
                            } else { //If cube to enter bears a faction, caster gains one of its factions.
                                caster.addFaction(eventCube.getOriginalFactions().toArray(new int[]{})[0], caster,
                                        false);
                            }
                        } else { //Damage non-allies.
                            eventCube.damage(ability.customData[0], caster, false);
                            world.setCubePosition(eventCube, (int)input, true, caster);
                        }
                        return input;
                    }
                    return input;
                });
        customData = new double[]{1};
    }

    public ForceGate setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
