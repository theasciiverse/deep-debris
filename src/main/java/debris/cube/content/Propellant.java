package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.PropellantAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Propellant extends Cube {
    public Propellant() {
        super("propellant", "⋎", 0F, 0F, CubeCategory.FEATURE, (byte)1, 3, 2, 0, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Spell(),
                        new PropellantAbility()
                )));
        opaque = false;
        factions.add(3);
    }
}
