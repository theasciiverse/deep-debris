package debris.cube.ability;

import debris.Game;
import debris.cube.content.Player;
import debris.world.PlayerReference;
import debris.world.event.WorldEvent;

public class Hunger extends Ability {
    public Hunger() {
        super("hunger", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;

                        Player player;
                        int quota;
                        for(PlayerReference ref : world.players.values()) {
                            if(ref.isPlaying) {
                                player = ref.player;
                                for(quota = (int)ability.customData[2]; quota > 0; quota--) {
                                    if(player.fragments[0] > 0) {
                                        player.fragments[0]--;
                                    } else {
                                        player.damage(1, player, true);
                                    }
                                }
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*60, 4};
        special = true;
    }

    public Hunger setTicksUntilHunger(int ticksUntilHunger) {
        customData[1] = ticksUntilHunger;
        return this;
    }

    public Hunger setQuota(int quota) {
        customData[2] = quota;
        return this;
    }
}
