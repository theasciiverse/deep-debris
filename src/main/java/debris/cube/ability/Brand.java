package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Player;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.List;

public class Brand extends Ability {
    public Brand() {
        super("brand", LocalEvent.AfterThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            RestorableUniformRandomProvider rand = world.rand;
            List<Player> playerSelection = world.allActivePlayers();
            Player randPlayer = playerSelection.get(rand.nextInt(playerSelection.size()));
            for(int i = 0; i < caster.fragments.length; i++) {
                for(int i2 = 0; i2 < caster.fragments[i]; i2++) {
                    randPlayer.fragments[i] += rand.nextInt(3) == 0 ? 1 : 0;
                }
            }
            caster.setFragments(new int[]{0, 0, 0, 0, 0, 0});
            return input;
        });
        playerMayRemove = false;
        common = true;
    }
}
