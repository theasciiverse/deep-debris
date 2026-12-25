package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Gathering;
import debris.cube.ability.Weight;
import debris.cube.ability.PlayerTransmission;
import debris.option.GameSettings;

import java.util.ArrayList;
import java.util.List;

public class Player extends Cube {
    public long pId;

    public Player(long pId) {
        super("player", "@", 20f, 20f, CubeCategory.PLAYER, (byte)127, new int[6], new ArrayList<>(List.of(
                new PlayerTransmission(),
                new Gathering(),
                new Weight().setHover((short)2)
        )));
        this.pId = pId;
        factions.add(0);
    }

    public Player() {
        this(-1);
    }

    @Override
    public void damage(double decrement, Cube culprit, boolean silent) {
        double before = getHealth();
        super.damage(decrement, culprit, silent);
        decrement = before - getHealth();


        if(decrement > 0) {doAutoPauseIfEnabled(decrement);}
    }

    @Override
    public void changeHealth(double increment, Cube culprit, boolean silent) {
        double before = getHealth();
        super.changeHealth(increment, culprit, silent);
        increment = before - getHealth();

        if(increment < 0) {doAutoPauseIfEnabled(-increment);}
    }

    private void doAutoPauseIfEnabled(double decrement) {
        Game game = Game.getInstance();
        if(game != null) {
            GameSettings settings = game.getSettings();
            if(settings != null) {
                if(settings.hurtAutoPause && decrement > 0) {
                    world.paused = true;
                }
            }
        }
    }
}
