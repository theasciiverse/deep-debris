package debris.cube.ability;

import debris.Game;
import debris.TextUtil;
import debris.cube.LocalEvent;
import debris.cube.content.Player;
import debris.render.screen.GameScreen;
import debris.render.screen.WorldScreen;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * This ability is NOT and should NOT be registered. It is ONLY to be used for the tutorial and similar niches. Do not save a world that includes
 * this ability as it can possibly crash.
 * descKey is "tutorial."+parameter.`
 */
public class TutorialAbility extends Ability {
    private final CustomDesc desc;

    public TutorialAbility(String descKey, double @Nullable [] charKeys) {
        super("tutorial", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube instanceof Player && Game.getInstance() != null) {
                        Game game = Game.getInstance();
                        GameScreen screen = game.currentScreen;
                        if(screen instanceof WorldScreen) {
                            ((WorldScreen)screen).setInfoCube(caster);
                        }
                    }
                    return input;
                });
        this.desc = () -> descKey;
        this.customData = charKeys == null ? new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0} : charKeys;
        common = false;
        special = true;
    }

    @Override
    public String getDesc() {
        return TextUtil.translateAbility("tutorial."+desc.getDesc(), this);
    }

    public interface CustomDesc {
        String getDesc();
    }
}
