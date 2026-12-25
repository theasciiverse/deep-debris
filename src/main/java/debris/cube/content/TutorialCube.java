package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;

/**
 * To use a tutorial cube as intended, add a TutorialAbility using appendPreInitAbility(). Note that when the cube is used this way, the world should
 * not
 * be serialized to avoid a potential crash.
 */
public class TutorialCube extends Cube {
    public TutorialCube() {
        super("tutorial_cube", "?", 10000000F, 10000000F, CubeCategory.TOKEN, Byte.MIN_VALUE, 0, 0, 0, 0, 0, 0);
        factions.add(0);
        this.opaque = false;
    }
}
