package debris.cube.ability;

import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class Possession extends Ability {
    public Possession() {
        super("possession", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube != caster && (input == 1 || input == 3)) {
                        //Gather then remove all abilities from the event cube.
                        List<Ability> tempEventCubeAbilities = new ArrayList<>();
                        for(Ability newAbility : eventCube.getAbilities()) {
                            if(newAbility != ability && !newAbility.id.equals(ability.id)) {
                                tempEventCubeAbilities.add(newAbility.copy(caster));
                            }
                        }
                        eventCube.clearAbilities(caster, true);

                        //Send all caster abilites to the event cube, then remove them from the caster.
                        for(Ability newAbility : caster.getAbilities()) {
                            if(newAbility != ability && !newAbility.id.equals(ability.id)) {
                                eventCube.addAbility(newAbility.copy(eventCube), caster, true);
                            }
                        }
                        caster.clearAbilities(caster, true);

                        //Add stored event cube abilities to caster.
                        for(Ability newAbility : tempEventCubeAbilities) {
                            if(!newAbility.special && newAbility != ability && !newAbility.id.equals(ability.id)) {
                               caster.addAbilities(tempEventCubeAbilities, caster, true);
                            }
                        }

                        //Switch health/Max Health
                        double tempCasterMaxHealth = caster.getMaxHealth();
                        double tempCasterHealth = caster.getHealth();


                        caster.changeMaxHealth(-caster.getMaxHealth()+eventCube.getMaxHealth(), caster, true);
                        caster.changeHealth(-caster.getHealth()+eventCube.getHealth(), caster, true);

                        eventCube.changeMaxHealth(-eventCube.getMaxHealth()+tempCasterMaxHealth, caster, true);
                        eventCube.changeHealth(-eventCube.getHealth()+tempCasterHealth, caster, true);
                    }
                    return input;
                });
    }
}
