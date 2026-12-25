package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Paper;
import debris.cube.content.Player;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

import java.util.List;

public class Print extends Ability {
    public Print() {
        super("print", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;

            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[0] = 0;

                //Movable directions.
                int cPos = world.toMap(caster.x, caster.y, caster.z);
                int belowPos = cPos-world.area;
                int abovePos = cPos+world.area;
                List<Cube> cubesAbove = world.cubes.get(abovePos);
                if(cubesAbove == null || cubesAbove.isEmpty()) {return input;}
                Cube lastCube = cubesAbove.get(cubesAbove.size()-1);
                if(lastCube instanceof Player) {return input;}

                if(world.canMoveInto(belowPos)) {
                    Paper paper = new Paper();
                    List<Ability> targetAbilities = lastCube.getOriginalAbilities();
                    int increment = 0;
                    for(Ability newAbility : targetAbilities) {
                        if(increment > 0) {break;}
                        if(newAbility.isSpecial()) {continue;}
                        paper.appendPreInitAbility(newAbility.copy(caster));
                        increment++;
                    }

                    world.createCube(paper, belowPos, false, caster, CreationType.CUBE);
                    world.killCube(lastCube, caster, false);
                }
            }

            return input;
        });
        customData = new double[]{0, Game.second*20};
    }
}
