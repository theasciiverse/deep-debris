package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.PriceOfPowerAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class PriceOfPower extends Cube {
    public PriceOfPower() {
        super("price_of_power", "ᚳ", 0F, 0F, CubeCategory.CRAFTONLY, (byte)-48, 15, 10, 0, 5, 0, 0,
                new ArrayList<>(List.of(
                        new Spell(), new PriceOfPowerAbility()
                )));
    }
}
