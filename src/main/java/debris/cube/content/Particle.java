package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Weight;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

public class Particle extends Cube {
    public Particle() {
        super("particle", "⚛", 1F, 1F, CubeCategory.TERRAIN, (byte)-22, 4, 0, 0, 4, 0, 0, new ArrayList<>(List.of(
                new Weight().setHover((short)16),
                new Mobile().setTicksUntilMove(Game.second),
                new AlwaysFaction().setFaction(2)
        )));
        opaque = false;
        factions.add(2);
    }
}
