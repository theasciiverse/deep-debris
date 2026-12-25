package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Melting;
import debris.cube.ability.Reflect;

import java.util.ArrayList;
import java.util.List;

public class Obsidian extends Cube {
    public Obsidian() {
        super("obsidian", "ᛞ", 13F, 13F, CubeCategory.TERRAIN, (byte)5, 10, 3, 0, 4, 0, 0,
                new ArrayList<>(List.of(
                        new Melting(),
                        new Reflect().setCapacity(1),
                        new AlwaysFaction().setFaction(16)
                )));
        factions.add(2);
        factions.add(16);
    }
}
