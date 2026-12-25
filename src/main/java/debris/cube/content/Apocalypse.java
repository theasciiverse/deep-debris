package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Cascade;
import debris.cube.ability.Spell;
import debris.cube.ability.Splash;

import java.util.ArrayList;
import java.util.List;

public class Apocalypse extends Cube {
    public Apocalypse() {
        super("apocalypse", "▒", 0F, 0F, CubeCategory.VOLATILE, (byte)-46, 99, 20, 40, 20, 9, 30,
                new ArrayList<>(List.of(
                        new Splash().setDamage(5), new Cascade(), new Spell())));
        factions.add(3);
        opaque = false;
    }
}
