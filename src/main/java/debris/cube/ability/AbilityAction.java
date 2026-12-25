package debris.cube.ability;

import debris.cube.Cube;
import debris.world.World;

public interface AbilityAction {
    /**
     *
     * @param caster    The cube with this ability.
     * @param culprit   The cube which caused the event, if the ability triggers according to the actions of a cube
     *                  which isn't the caster (e.g. if the caster possesses an ability which triggers whenever another
     *                  cube moves).
     * @param eventCube The cube which is the focus of this event.
     * @param world     The world in which the events were triggered.
     * @param input     Some triggers, such as BeforeCubeTakesDamage, will possess an event value.
     * @param ability   The ability connected to this.
     * @return The modified input. If the input is unmodified, return the original parameter as a standard.
     */
    double onTrigger(Cube caster, Cube culprit, Cube eventCube, World world, Ability ability, double input);
}
