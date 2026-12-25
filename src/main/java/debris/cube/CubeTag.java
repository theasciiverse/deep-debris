package debris.cube;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Arrays;
import java.util.stream.Stream;

/**
 * Most cubes should have tags to provide a brief summary of what actions they perform, and to aid in finding them in search. Search will always
 * check if the query is contained within one of any cube's aliases. Do not provide abilities an id which is the same or a constituent of a tag.
 */
public enum CubeTag {
    /**Heals self through hp recovery methods; this does not apply to resurrection methods.*/
    RECOVERY(),
    /**Heals other cubes.*/
    HEALTH(),
    /**Attacks cubes outside its tile unprovoked using either direct damage or effects such as Poison. Use DEFEND if a cube attacks but only cubes
     * within its own tile.*/
    ATTACK("damage", "kill"),
    /**Attacks but only in retaliation, such as through Thorns, Reflect, or Asphyxiation.*/
    DEFEND(),
    /**Moves self.*/
    MOVEMENT(),
    /**Moves other cubes*/
    TRANSPORT(),
    /**Has abilities directly related to fragment manipulation. Salvage, Sunflower, etc.*/
    FARMING("farm", "fragments"),
    /**
     * Uses values that base their potential on other variable values, like ability count, vertical position, how many cubes are here,
     * etc. Alternatively, this has abilities which allow this cube to buff itself or other cubes repeatedly but with a non-exponential limit, like
     * Mimic (limited by ability cap). However, many cubes 'scale' but do not fall under this tag, such as Flamethrower creating more flame over
     * time; for this tag to apply there must be a *significant* limit to the scaling that is either infinite or in the dozens, and it cannot
     * require placing more of the cube (like Antigrav Core or addons).
     */
    SCALING("scales"),
    /**
     * Has potential to scale almost endlessly, and upon itself, generally through means such as self-replication or variables that scale endlessly.
     * This would apply to cubes such as Wildfire, Mould, and Apocalypse, but not Bloodstalk, which does not (normally!) self-replicate exponentially.
     * */
    EXPONENTIAL("exponent"),
    /**Listens to keyboard input. Wraith, Shadow, and Player, etc.*/
    KEYBOARD("player", "track", "input"),
    /**Has no abilities, or only the following: movement abilities, abilities that damage/kill it, resurrection, abilities that reduce damage, or
     * abilities that apply on creation without immediately killing it.*/
    MUNDANE("boring"),
    /**Creates other cubes, but restrained in how many times this may occur. Cobblestone, Storm, etc.*/
    CREATING("creates"),
    /**Creates without limitation, like Toy Factory, Volcano, Apocalypse, and Water Portal.*/
    FACTORY(),
    /**Consumes Charge.*/
    CHARGING("wirable", "charge", "powers"),
    /**Produces Charge.*/
    ENGINE("generators"),
    /**Manipulates the flow of Charge. Pressure Plates, Player Detectors, and Wires fall under this.*/
    LOGIC(),
    /**Relies heavily on randomization for its effects outside of movement, fragment leach, and environmental happenstance. Some examples would be
     * Evil Eye, Debris, Asteroid, Salvage, and Mystery Vile.*/
    RANDOM(),
    /**Applies a general buff to another cube, such as extra damage, but not healing effects such as Healing. If the effect is neutral, use BUFF
     * instead of DEBUFF. This also applies to situational buffs, such as from Hourglass when standing above it.*/
    BUFF(),
    /**Applies a general debuff to another cube, such as reduced damage, but not damaging effects such as Poison.*/
    DEBUFF(),
    UTILITY("misc")
    ;

    @NonNull public final String[] aliases;

    CubeTag(String... aliases) {
        Stream<String> baseStream = Stream.of(this.name().toLowerCase());
        this.aliases = Stream.concat(baseStream, Arrays.stream(aliases)).toArray(String[]::new);
    }
}
