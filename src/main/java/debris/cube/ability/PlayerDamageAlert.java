package debris.cube.ability;

import debris.Game;
import debris.assets.AudioManager;
import debris.assets.AudioType;
import debris.cube.LocalEvent;

public class PlayerDamageAlert extends Ability {
    public PlayerDamageAlert() {
        super("player_damage_alert", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Game game = Game.getInstance();
                    if(game == null) {return input;}
                    AudioManager audioMan = game.getAudioManager();
                    if(audioMan == null) {return input;}

                    if(!world.isSilentMode()) {
                        if(input > 0) { //Player damaged.
                            if(caster.getHealth() > 0) {
                                audioMan.queueSound("player_alert.wav", AudioType.MISC);
                            } else { //Player died.
                                audioMan.queueSound("player_death.wav", AudioType.MISC);
                            }
                        }
                    }
                    return input;
                });
        common = true;
        playerMayRemove = false;
    }
}
