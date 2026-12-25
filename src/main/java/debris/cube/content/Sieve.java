package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Sift;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Sieve extends Cube {
    public Sieve() {
        super("sieve", "▩", 0F, 0F, CubeCategory.FEATURE, (byte)-39, 3, 1, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Sift(),
                new Spell()
        )));
        this.opaque = false;
        factions.add(3);
    }
}
