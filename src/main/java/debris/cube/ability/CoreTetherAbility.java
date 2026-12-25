package debris.cube.ability;

import debris.Game;
import debris.assets.AudioManager;
import debris.assets.AudioType;
import debris.cube.LocalEvent;

public class CoreTetherAbility extends Ability {
    public CoreTetherAbility() {
        super("core_tether", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Game game = Game.getInstance();
                    if(game == null) {return input;}
                    AudioManager audioMan = game.getAudioManager();
                    if(audioMan == null) {return input;}

                    if(!world.isSilentMode()) {
                        if(caster.getHealth() < 1) {
                            audioMan.queueSound("core_death.wav", AudioType.MISC);
                        } else if(caster.getHealth() < 20) {
                            audioMan.queueSound("core_alert_low.wav", AudioType.MISC);
                        } else {
                            audioMan.queueSound("core_alert.wav", AudioType.MISC);
                        }
                    }
                    return input;
                });
        common = true;
    }
}
