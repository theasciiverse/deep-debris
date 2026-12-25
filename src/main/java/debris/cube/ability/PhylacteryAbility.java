package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.content.Phylactery;
import debris.cube.content.Player;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;

import java.util.List;

public class PhylacteryAbility extends Ability {
    public PhylacteryAbility() {
        super("phylactery", WorldEvent.AfterPlayerDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    //Get target to possess.
                    int casterPos = world.getCubePos(caster);
                    List<Cube> cubesAtCasterPos = world.cubes.get(casterPos);
                    int firstIndex;
                    Cube firstIndexCube;
                    for(firstIndex = 0; firstIndex < cubesAtCasterPos.size(); firstIndex++) {
                        firstIndexCube = cubesAtCasterPos.get(firstIndex);
                        if(!(firstIndexCube.equals(caster) || firstIndexCube instanceof Phylactery)) {
                            break;
                        }
                    }
                    if(firstIndex >= cubesAtCasterPos.size()) {return input;} //No cube, no life.
                    Cube target = cubesAtCasterPos.get(firstIndex);

                    //Create resurrected player.
                    Player resurrected = new Player();
                    resurrected.appendPreInitAbility(new Withering().setWither(7));
                    if(world.playerTether != null) {resurrected.appendPreInitAbility(new CoreTetherAbility());}
                    resurrected.tile = target.tile;

                    //Get first two abilities of target and add them to new Player.
                    List<Ability> targetAbilities = target.getAbilities();
                    ObjectList<Ability> firstTwo = new ObjectArrayList<>();
                    int increment = 0;
                    for(Ability newAbility : targetAbilities) {
                        if(increment > 1) {break;}
                        if(newAbility.isSpecial()) {continue;}
                        firstTwo.add(newAbility.copy(resurrected));
                        increment++;
                    }
                    resurrected.appendPreInitAbilities(firstTwo);

                    world.killCube(target, caster, false);
                    world.createCube(resurrected, casterPos, false, caster, CreationType.CUBE, false);
                    world.revivePlayer((Player)eventCube, resurrected);

                    world.killCube(caster, caster, true);

                    return input;
                });
        this.special = true;
    }
}
