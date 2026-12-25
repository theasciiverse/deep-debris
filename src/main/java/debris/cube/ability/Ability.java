package debris.cube.ability;

import debris.Game;
import debris.TextUtil;
import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.render.screen.GameScreen;
import debris.render.screen.WorldScreen;
import debris.world.World;
import debris.world.event.WorldEvent;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Abilities represent the personality of cubes. Whenever their trigger is activated, the code within AbilityAction will
 * be run.
 */

public class Ability {
    public transient Ability parent;
    /**
     * Compositional abilities within this ability. This list should not be updated except by the ability itself.
     * When adding complements, use addComplement() or addComplements() to set their parent; do NOT use the base method
     * in list.
     */
    protected final List<Ability> complements = new ArrayList<>();
    public final WorldEvent worldTrigger;
    public final LocalEvent localTrigger;
    public final AbilityAction action;
    public final String id;

    /**
     * Cube this ability belongs to. Set by the cube when it acquires the ability.
     * The specified AbilityAction lambda should use its provided variable for this instead, for consistency.
     */
    public transient Cube cubeCaster;

    /**
     * Write local custom persistent variables in use by the ability into this array.
     * If the data would be required for other abilities to function, add the variables to the cube itself.
     */
    public double[] hiddenData;

    /**
     * Write local custom persistent variables in use by the ability into this array.
     * If the data would be required for other abilities to function, add the variables to the cube itself.
     * Data written to this array is displayed next to the ability
     */
    public double[] customData;

    /**
     * If this is set to true, when a cube with this ability gains another instance of it, it's instead accumulated into
     * one ability as part of the first index of customData[].
     */
    protected boolean stacking = false;
    protected boolean playerMayRemove = true;
    /**
     * Abilities marked as 'common' will be shortened if simple ability list setting is set to 'Common.'
     */
    public boolean common = false;
    /**
     * Abilities labelled special will be acknowledged as essentially unique by other abilities for balance-purposes.
     */
    protected boolean special = false;

    protected transient long lastSoundTick = 0;

    public Ability(String id, WorldEvent trigger, AbilityAction action) {
        this.id = id;

        this.worldTrigger = trigger;
        this.localTrigger = null;
        this.action = action;
    }

    public Ability(String id, WorldEvent trigger, AbilityAction action, List<Ability> complements) {
        this(id, trigger, action);
        addComplements(complements);
    }

    public Ability(String id, LocalEvent localTrigger, AbilityAction action) {
        this.id = id;

        this.worldTrigger = null;
        this.localTrigger = localTrigger;
        this.action = action;
    }

    public Ability(String id, LocalEvent localTrigger, AbilityAction action, List<Ability> complements) {
        this(id, localTrigger, action);
        addComplements(complements);
    }

    public void makeAbilitySoundRequest(World world) {
        long ticks = world.getTicksElapsed();
        if(ticks > lastSoundTick+((int)Game.second*1.25)) {
            lastSoundTick = world.getTicksElapsed();
            Game game = Game.getInstance();
            if(game != null) {
                GameScreen worldScreenMaybe = game.currentScreen;
                if(worldScreenMaybe instanceof WorldScreen) {
                    ((WorldScreen)worldScreenMaybe).requestAbilitySound(cubeCaster, this);
                }
            }
        }
    }

    /**
     * Copy method for creating new instances of an existing ability in-world, with independent data.
     * @param newCaster The new caster of this ability (may or may not differ).
     */
    public Ability copy(Cube newCaster) {
        Class<? extends Ability> newAbilityClass = this.getClass();
        Ability newAbility = null;
        try {
            newAbility = newAbilityClass.getDeclaredConstructor().newInstance();
        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|NoSuchMethodException e) {
            throw new RuntimeException(e);
        }

        if(this.customData != null) {newAbility.customData = Arrays.copyOf(this.customData, this.customData.length);}
        if(this.hiddenData != null) {newAbility.hiddenData = Arrays.copyOf(this.hiddenData, this.hiddenData.length);}
        newAbility.stacking = this.stacking;
        newAbility.special = this.special;
        newAbility.playerMayRemove = this.playerMayRemove;
        newAbility.common = this.common;

        newAbility.cubeCaster = newCaster;

        return newAbility;
    }

    /**
     * This method is mostly intended for applying animations to cubes, via their constructor, by allowing assignation
     * of them through use of the complements system.
     * If an ability has an effect towards gameplay, do not add the ability through this method.
     * @param complement The complement to apply to this ability.
     * @return The ability to which the complement is added.
     */
    public Ability addComplementReturnThis(Ability complement) {
        addComplement(complement);
        return this;
    }

    public void addComplement(Ability complement) {
        complement.parent = this;
        complement.cubeCaster = this.cubeCaster;
        this.complements.add(complement);
    }

    public void addComplements(List<Ability> complements) {
        complements.forEach(this::addComplement);
    }

    /**
     * Returns the list of complements for this ability. Use when performing a list-related operation not supported
     * here, or otherwise not modifying the list.
     * @return The original, unmodified list of complements for this ability.
     */
    public List<Ability> getComplements() {return complements;}

    public String getAlias() {
        return TextUtil.translate("ability."+id);
    }

    public String getDesc() {
        return TextUtil.translateAbility("ability."+id+".desc", this);
    }

    protected Ability enableStacking() {
        stacking = true;
        return this;
    }

    public boolean isStacking() {return stacking;}

    protected Ability revokePlayerRemovability() {
        playerMayRemove = false;
        return this;
    }

    public boolean isPlayerRemovable() {return playerMayRemove;}

    public boolean isSpecial() {return special;}

    public String toString() {
        return getAlias();
    }
}
