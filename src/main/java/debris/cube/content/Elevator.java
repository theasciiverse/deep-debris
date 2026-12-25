package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.ElevatorAbility;
import debris.cube.ability.ElevatorAnimation;

import java.util.ArrayList;
import java.util.List;

public class Elevator extends Cube {
    public Elevator() {
        super("elevator", "«", 10F, 10F, CubeCategory.FEATURE, (byte)70, 10, 5, 0, 5, 0, 0, new ArrayList<>(List.of(
                new ElevatorAbility().setMax((short)8).setDelay(Game.second).addComplementReturnThis(new ElevatorAnimation())
        )));
        factions.add(3);
    }
}
