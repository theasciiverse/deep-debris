package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Player;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.List;

public class Harvesting extends Ability {
    public Harvesting() {
        super("harvesting", LocalEvent.AfterThisKills, (caster, culprit, eventCube, world, ability, input) -> {
            RestorableUniformRandomProvider rand = world.rand;
            List<Player> playerSelection = world.allActivePlayers();
            if(playerSelection.isEmpty()) {return input;}

            Player randPlayer = playerSelection.get(rand.nextInt(playerSelection.size()));
            for(int i = 0; i < eventCube.fragments.length; i++) {
                for(int i2 = 0; i2 < eventCube.fragments[i]; i2++) {
                    randPlayer.fragments[i] += rand.nextInt(4) > 0 ? 1 : 0;
                }
            }
            eventCube.setFragments(new int[]{0, 0, 0, 0, 0, 0});
            return input;
        });
    }
}
