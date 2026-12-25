package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Maturation extends Ability {
    public Maturation() {
        super("maturation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> cubesBelow = world.cubes.get(world.getCubePos(caster)-world.area);
                    if(cubesBelow != null && !cubesBelow.isEmpty()) {
                        ability.customData[0]++;
                        if(ability.customData[0] >= ability.customData[1]) {
                            ability.customData[0] = 0;
                            Ability possibleScrap = AbilityMethods.findAbilityInCube("scrap", caster);
                            Cube next = cubesBelow.get(cubesBelow.size()-1);
                            if(possibleScrap == null || (possibleScrap instanceof Scrap && possibleScrap.customData[0] < ability.customData[3])) {
                                next.damage(ability.customData[2], caster, true);
                                caster.addAbility(new Scrap(), caster, false);
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*60, 1, 6};
    }

    public Maturation setTicksUntilAge(short ticksUntilAge) {
        customData[1] = ticksUntilAge;
        return this;
    }

    public Maturation setDamage(double damage) {
        customData[2] = damage;
        return this;
    }

    public Maturation setScrapCap(double scrapCap) {
        customData[3] = scrapCap;
        return this;
    }
}
