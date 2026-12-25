package debris.cube;

import debris.Game;
import debris.TextUtil;
import debris.cube.ability.Ability;
import debris.cube.ability.AbilityMethods;
import debris.world.World;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Cube {
    public final static Object2ObjectMap<Class<? extends Cube>, @MonotonicNonNull CubeTag[]> tags = new Object2ObjectOpenHashMap<>();

    public final String id;
    public String tile;
    public transient String alias;

    private float health;
    private float maxHealth;
    public final int[] fragments = new int[6];
    private final List<Ability> abilities = new ArrayList<>();

    public final CubeCategory category;
    /**
     * Base weight determines the initial spawning weight of a cube and its wisdom price according to getUnlockCost() in class CraftScreen. To
     * ensure a mostly-unique distribution each run, no cube max exceed byte limits here.
     */
    public final byte baseWeight;


    protected transient World world;
    public transient short x, y, z;
    public boolean opaque = true;
    /**
     * Empty for no faction, 0 for player faction. Faction cubes will typically avoid harming cubes of the same
     * factions.
     * To set a cube's faction from the cube's constructor, use factions.add(), otherwise use addFactions(). Do not use
     * -1 as a faction as this is used in handling world and local ability events.
     * For new cubes, a random value greater than 1,000 is recommended to avoid overlaps, unless the overlap is
     * intended.
     * Cubes created by the world will receive the factions initially specified. Otherwise, will inherit the parent's
     * factions if there are any.
     */
    protected final IntLinkedOpenHashSet factions = new IntLinkedOpenHashSet();
    /**
     * The last cube to damage this cube.
     */
    public transient Cube lastToHit;
    /**
     * If the cube is currently alive and should act. Normally, cubes no longer in the world aren't ticked, but some
     * abilities may need to check this regardless.
     */
    public boolean living = true;

    /**
     * Write all custom persistent variables in use by the ability into this map.
     */
    public final Object2DoubleMap<String> customData = new Object2DoubleOpenHashMap<>();

    /** Set when gaining an ability, to be used by BeforeThisGainsAbility and AfterThisGainsAbility events to determine what ability was gained.*/
    @Nullable public transient Ability pendingAbility = null;

    //Constructor hell start.

    /**
     * This constructor exists solely to ensure stability in the event a method attempts to create a new generic cube
     * from an empty constructor, for whatever reason.
     * It will probably crash regardless, and will absolutely not serialize/deserialize. Don't use this.
     */
    public Cube() {
        this.id = "Cursed";
        this.alias = "TEST";
        this.tile = "?";
        this.health = 1;
        this.maxHealth = 1;
        this.category = CubeCategory.TOKEN;
        this.baseWeight = -127;
    }

    /**
     * ONLY TO BE USED FOR DUMMY CUBES. DO NOT ATTEMPT TO SERIALIZE WITH THIS IN A WORLD.
     */
    public Cube(String id, String tile, float health, float maxHealth, CubeCategory category, byte baseWeight) {
        this.id = id;
        this.alias = TextUtil.translate("cube."+id);
        this.tile = tile;
        this.health = health;
        this.maxHealth = maxHealth;
        this.category = category;
        this.baseWeight = baseWeight;
    }

    public Cube(Cube cube) {
        this.id = cube.id;
        this.alias = TextUtil.translate("cube."+id);
        this.tile = cube.tile;
        this.abilities.addAll(cube.abilities);
        this.health = cube.health;
        this.maxHealth = cube.maxHealth;
        this.category = cube.category;
        this.baseWeight = cube.baseWeight;
        this.fragments[0] = cube.fragments[0];
        this.fragments[1] = cube.fragments[1];
        this.fragments[2] = cube.fragments[2];
        this.fragments[3] = cube.fragments[3];
        this.fragments[4] = cube.fragments[4];
        this.fragments[5] = cube.fragments[5];

        this.opaque = cube.opaque;
        this.factions.addAll(cube.factions);
        this.customData.putAll(cube.customData);

        living = true;
        lastToHit = null;
    }

    public Cube(String id, String tile, float health, float maxHealth, CubeCategory category, byte baseWeight,
                int resource, int struct, int life, int energy, int mind, int chaos) { //Will create a cube without abilities
        this(id, tile, health, maxHealth, category, baseWeight);

        this.fragments[0] = resource;
        this.fragments[1] = struct;
        this.fragments[2] = life;
        this.fragments[3] = energy;
        this.fragments[4] = mind;
        this.fragments[5] = chaos;
    }

    public Cube(String id, String tile, float health, float maxHealth, CubeCategory category, byte baseWeight,
                int[] fragments) { //Will create a cube without abilities.
        this(id, tile, health, maxHealth, category, baseWeight);

        this.fragments[0] = fragments[0];
        this.fragments[1] = fragments[1];
        this.fragments[2] = fragments[2];
        this.fragments[3] = fragments[3];
        this.fragments[4] = fragments[4];
        this.fragments[5] = fragments[5];
    }

    public Cube(String id, String tile, float health, float maxHealth, CubeCategory category, byte baseWeight,
                int resource, int struct, int life, int energy, int mind, int chaos, Ability ability) {
        this(id, tile, health, maxHealth, category, baseWeight, resource, struct, life, energy, mind, chaos);
        this.abilities.add(ability);
    }

    public Cube(String id, String tile, float health, float maxHealth, CubeCategory category, byte baseWeight,
                int[] fragments, Ability ability) {
        this(id, tile, health, maxHealth, category, baseWeight, fragments);
        this.abilities.add(ability);
    }

    public Cube(String id, String tile, float health, float maxHealth, CubeCategory category, byte baseWeight,
                int resource, int struct, int life, int energy, int mind, int chaos, List<Ability> abilities) {
        this(id, tile, health, maxHealth, category, baseWeight, resource, struct, life, energy, mind, chaos);
        this.abilities.addAll(abilities);
    }

    public Cube(String id, String tile, float health, float maxHealth, CubeCategory category, byte baseWeight,
                int[] fragments, List<Ability> abilities) {
        this(id, tile, health, maxHealth, category, baseWeight, fragments);
        this.abilities.addAll(abilities);
    }
    //Constructor hell end.

    /**
     * Physical cubes must be initialized each time the world loads, and when created. This is not called for cubes
     * without an active presence (such as in the library or registry).
     * @param x     The X position of the cube.
     * @param y     The Y position of the cube.
     * @param z     The Z (vertical) position of the cube.
     * @param world The world in which the cube resides.
     * @param able  If the cube is ready to add its listeners to the world. This should only be called once, ever, and
     *              only when the cube is actively in the world.
     */
    public void worldInit(short x, short y, short z, World world, boolean able) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.world = world;
        if(able) {initAbilities();}
        init();
    }

    public void init() {
        //Re-apply translations.
        this.alias = TextUtil.translate("cube."+id.toLowerCase());
    }

    private void initAbilities() {
        for(Ability ability : abilities) { //Add abilities to worldEvent listener.
            if(ability.worldTrigger != null) {
                world.addAbilityListener(ability);
            } else { //Still check if the complements have worldTrigger.
                for(Ability comp : ability.getComplements()) {
                    if(comp.worldTrigger != null) {
                        world.addAbilityListener(comp);
                    }
                }
            }
            //Abilities should know their parent cube.
            ability.cubeCaster = this;
            for(Ability comp : ability.getComplements()) {
                comp.cubeCaster = this;
            }
        }
    }

    public double getHealth() {return health;}

    /**
     * For deserialization and preinit only.
     */
    public void setHealth(float health) {
        this.health = health;
    }

    /**
     * Damage this cube by the specified amount. Values of 0 will still trigger events.
     * If cube health descends below 0, it is erased from the map next tick.
     * @param decrement The positive value of damage to inflict to this cube. If less than 0 at any point, will become
     *                  0.
     * @param culprit   The perpetrator of this action.
     * @param silent    If this action will trigger events. Events may modify the increment value.
     */
    public void damage(double decrement, Cube culprit, boolean silent) {
        if(!silent) {
            decrement = world.engageLocalEvent(LocalEvent.BeforeThisDamagesOther, culprit, culprit, this, decrement);
            decrement = -world.engageLocalEvent(LocalEvent.BeforeThisChangesHealthOther, culprit, culprit, this,
                    -decrement);

            decrement = world.engageLocalEvent(LocalEvent.BeforeThisDamages, this, culprit, this, decrement);
            decrement = -world.engageLocalEvent(LocalEvent.BeforeThisChangesHealth, this, culprit, this, -decrement);

            decrement = world.engageEvent(WorldEvent.CubeDamaging, culprit, this, decrement);
            decrement = -world.engageEvent(WorldEvent.CubeHealthChanging, culprit, this, -decrement);

            int newPosBelow = world.toMap(x, y, z)-world.area;
            List<Cube> cubesBelow = world.cubes.get(newPosBelow);
            if(cubesBelow != null && !cubesBelow.isEmpty()) {//If created above another cube.
                for(Cube eCube : world.cubes.get(newPosBelow).toArray(Cube[]::new)) {
                    if(eCube != this) { //Don't trigger for the moving cube (weird circumstances may cause this maybe).
                        decrement = -world.engageLocalEvent(LocalEvent.BeforeCubeAboveChangesHealth, eCube, culprit, this, -decrement);
                    }
                }
            }
        }
        if(decrement < 0) {decrement = 0;}

        lastToHit = culprit;
        health -= decrement;

        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisDamagesOther, culprit, culprit, this, decrement);
            world.engageLocalEvent(LocalEvent.AfterThisChangesHealthOther, culprit, culprit, this, -decrement);

            world.engageLocalEvent(LocalEvent.AfterThisDamages, this, culprit, this, decrement);
            world.engageLocalEvent(LocalEvent.AfterThisChangesHealth, this, culprit, this, -decrement);
        }

        if(health <= 0) {
            world.queueKillCube(this, this.lastToHit, false);
        }
    }

    /**
     * Heal this cube by the specified amount. Values of 0 will trigger events.
     * @param increment The positive value by which to heal this cube. If less than 0, will become 0.
     * @param culprit   The perpetrator of this action.
     * @param silent    If this action will trigger events. Events may modify the increment value.
     */
    public void heal(double increment, Cube culprit, boolean silent) {
        if(!silent) {
            increment = world.engageLocalEvent(LocalEvent.BeforeThisHealsOther, culprit, culprit, this, increment);
            increment = world.engageLocalEvent(LocalEvent.BeforeThisChangesHealthOther, culprit, culprit, this, increment);

            increment = world.engageLocalEvent(LocalEvent.BeforeThisHeals, this, culprit, this, increment);
            increment = world.engageLocalEvent(LocalEvent.BeforeThisChangesHealth, this, culprit, this, increment);

            increment = world.engageEvent(WorldEvent.CubeHealed, culprit, this, increment);
            increment = world.engageEvent(WorldEvent.CubeHealthChanging, culprit, this, increment);

            int newPosBelow = world.toMap(x, y, z)-world.area;
            List<Cube> cubesBelow = world.cubes.get(newPosBelow);
            if(cubesBelow != null && !cubesBelow.isEmpty()) {//If created above another cube.
                for(Cube eCube : world.cubes.get(newPosBelow).toArray(Cube[]::new)) {
                    if(eCube != this) { //Don't trigger for the moving cube (weird circumstances may cause this maybe).
                        increment = world.engageLocalEvent(LocalEvent.BeforeCubeAboveChangesHealth, eCube, culprit, this, increment);
                    }
                }
            }
        }
        if(increment < 0) {increment = 0;}

        this.health += increment;
        if(health > maxHealth) {
            this.health = maxHealth;
        }

        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisHealsOther, culprit, culprit, this, increment);
            world.engageLocalEvent(LocalEvent.AfterThisChangesHealthOther, culprit, culprit, this, increment);

            world.engageLocalEvent(LocalEvent.AfterThisHeals, this, culprit, this, increment);
            world.engageLocalEvent(LocalEvent.AfterThisChangesHealth, this, culprit, this, increment);
        }
    }

    /**
     * Modify this cube's health. This should only be utilized if heal() or damage() are not applicable to this action
     * (you're doing something weird).
     * @param increment The initial increment by which the cube's health is to be modified, up to its maximum. If
     *                  `silent` is true, this can be manipulated by local and world events.
     * @param culprit   The perpetrator of this action.
     * @param silent    If this action will engage world and local events. Events may modify the increment value.
     */
    public void changeHealth(double increment, Cube culprit, boolean silent) {
        if(!silent) {
            if(increment > 0) { //Healing
                increment = world.engageLocalEvent(LocalEvent.BeforeThisHealsOther, culprit, culprit, this, increment);
                increment = world.engageLocalEvent(LocalEvent.BeforeThisHeals, this, culprit, this, increment);
                increment = world.engageEvent(WorldEvent.CubeHealed, culprit, this, increment);
            } else if(increment < 0) { //Damage (will need to invert as most abilities which parse these events
                // expect to be raising a decrement)
                increment = -world.engageLocalEvent(LocalEvent.BeforeThisDamagesOther, culprit, culprit, this, Math.abs(increment));
                increment = -world.engageLocalEvent(LocalEvent.BeforeThisDamages, this, culprit, this, Math.abs(increment));
                increment = -world.engageEvent(WorldEvent.CubeDamaging, culprit, this, Math.abs(increment));
            }

            increment = world.engageLocalEvent(LocalEvent.BeforeThisChangesHealthOther, culprit, culprit, this, increment);
            increment = world.engageLocalEvent(LocalEvent.BeforeThisChangesHealth, this, culprit, this, increment);

            int newPosBelow = world.toMap(x, y, z)-world.area;
            List<Cube> cubesBelow = world.cubes.get(newPosBelow);
            if(cubesBelow != null && !cubesBelow.isEmpty()) {//If created above another cube.
                for(Cube eCube : world.cubes.get(newPosBelow).toArray(Cube[]::new)) {
                    if(eCube != this) { //Don't trigger for the moving cube (weird circumstances may cause this maybe).
                        increment = world.engageLocalEvent(LocalEvent.BeforeCubeAboveChangesHealth, eCube, culprit, this, increment);
                    }
                }
            }

            increment = world.engageEvent(WorldEvent.CubeHealthChanging, culprit, this, increment);
        }

        this.health += increment;
        if(increment < 0) {lastToHit = culprit;}
        if(health > maxHealth) {
            this.health = maxHealth;
        }

        if(!silent) {
            if(increment > 0) { //Healing
                world.engageLocalEvent(LocalEvent.AfterThisHealsOther, culprit, culprit, this, increment);
                world.engageLocalEvent(LocalEvent.AfterThisHeals, this, culprit, this, increment);
            } else if(increment < 0) { //Damaging (will need to invert as most abilities which parse these events
                // expect to be raising a decrement)
                world.engageLocalEvent(LocalEvent.AfterThisDamagesOther, culprit, culprit, this, Math.abs(increment));
                world.engageLocalEvent(LocalEvent.AfterThisDamages, this, culprit, this, Math.abs(increment));
            }
            world.engageLocalEvent(LocalEvent.AfterThisChangesHealthOther, culprit, culprit, this, increment);
            world.engageLocalEvent(LocalEvent.AfterThisChangesHealth, this, culprit, this, increment);
        }

        if(health <= 0) {
            world.queueKillCube(this, this.lastToHit, false);
        }
    }

    public double getMaxHealth() {return maxHealth;}

    /**
     * For deserialization and preinit only.
     */
    public void setMaxHealth(float maxHealth) {
        this.maxHealth = maxHealth;
    }

    public void changeMaxHealth(double increment, Cube culprit, boolean silent) {
        if(!silent) {
            increment = world.engageLocalEvent(LocalEvent.BeforeThisChangesMaxHealthOther, culprit, culprit, this,
                    increment);
            increment = world.engageLocalEvent(LocalEvent.BeforeThisChangesMaxHealth, this, culprit, this, increment);

            increment = world.engageEvent(WorldEvent.CubeMaxHealthChanged, culprit, this, increment);
        }

        this.maxHealth += increment;
        if(increment < 0) {lastToHit = culprit;}
        if(health > maxHealth) {
            health = maxHealth;
        }

        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisChangesMaxHealthOther, culprit, culprit, this, increment);
            world.engageLocalEvent(LocalEvent.AfterThisChangesMaxHealth, this, culprit, this, increment);
        }

        if(health <= 0) {
            world.queueKillCube(this, this.lastToHit, false);
        }
    }

    /**
     * @return A distinct ArrayList containing all the abilities of the cube.
     */
    public List<Ability> getAbilities() {
        return new ArrayList<>(abilities);
    }

    /**
     * @return A distinct array containing all the abilities of the cube.
     */
    public Ability[] getAbilityArray() {
        return abilities.toArray(Ability[]::new);
    }

    /**
     * Returns the original, uncloned arraylist of this cube's abilities. Use this method *only* for the purposes of
     * access; do not modify this list directly unless in pre-init and you know what you're doing; adding abilities through this will obviously
     * bypass stacking, events, and listeners.
     * @return The original ArrayList containing all abilities of this cube.
     */
    public List<Ability> getOriginalAbilities() {
        return abilities;
    }

    public void addAbility(Ability ability, Cube culprit, boolean silent) {
        pendingAbility = ability;
        int willAdd = 1;
        if(!silent) {
            willAdd = (int)world.engageLocalEvent(LocalEvent.BeforeThisGainsAbility, this, culprit, this, willAdd);
            willAdd = (int)world.engageEvent(WorldEvent.BeforeCubeGainsAbility, culprit, this, willAdd);
        }
        if(willAdd != 1) {return;}

        Ability stackAbility = null;
        if(ability.isStacking()) { //If the ability stacks, add to stack instead, and discard the new ability.
            stackAbility = AbilityMethods.findAbilityInCube(ability.id, this);
            if(stackAbility != null) {
                if(stackAbility.customData == null) {stackAbility.customData = new double[]{0};}
                stackAbility.customData[0] += ability.customData[0];
            }
        }
        if(stackAbility == null) {
            if(abilities.size() < 101) { //Abilities capped at 100.
                ability.cubeCaster = this;
                abilities.add(ability);
                world.addAbilityListener(ability);
            } else {
                world.removeAbilityListener(abilities.get(abilities.size()-1));
                ability.cubeCaster = this;
                abilities.set(abilities.size()-1, ability); //Set the last ability to this ability, if the cube
                // already bears 100 abilities.
                world.addAbilityListener(ability);
            }
        }
        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisGainsAbility, this, culprit, this, 0);
            world.engageEvent(WorldEvent.AfterCubeGainsAbility, culprit, this, 0);
        }
        pendingAbility = null;
    }

    public void addAbilities(List<Ability> newAbilities, Cube culprit, boolean silent) {
        int willAdd;
        for(Ability newAbility : newAbilities) {
            pendingAbility = newAbility;
            willAdd = 1;
            if(!silent) {
                willAdd = (int)world.engageLocalEvent(LocalEvent.BeforeThisGainsAbility, this, culprit, this, willAdd);
                willAdd = (int)world.engageEvent(WorldEvent.BeforeCubeGainsAbility, culprit, this, willAdd);
            }
            if(willAdd != 1) {continue;}

            Ability stackAbility = null;
            if(newAbility.isStacking()) { //If the ability stacks, add to stack instead, and discard the new ability.
                stackAbility = AbilityMethods.findAbilityInCube(newAbility.id, this);
                if(stackAbility != null) {
                    if(stackAbility.customData == null) {stackAbility.customData = new double[]{0};}
                    stackAbility.customData[0] += newAbility.customData[0];
                }
            }
            if(stackAbility == null) {
                if(abilities.size() < 101) {
                    newAbility.cubeCaster = this;
                    abilities.add(newAbility);
                    world.addAbilityListener(newAbility);
                } else {
                    world.removeAbilityListener(abilities.get(abilities.size()-1));
                    newAbility.cubeCaster = this;
                    abilities.set(abilities.size()-1, newAbility); //Set the last ability to this ability, if the
                    // cube already bears 100 abilities.
                    world.addAbilityListener(newAbility);
                }
            }
            if(!silent) {
                world.engageLocalEvent(LocalEvent.AfterThisGainsAbility, this, culprit, this, 0);
                world.engageEvent(WorldEvent.AfterCubeGainsAbility, culprit, this, 0);
            }
        }
        pendingAbility = null;
    }

    public void removeAbility(int toRemove, Cube culprit, boolean silent) {
        int willRemove = 1;
        if(!silent) {
            willRemove = (int)world.engageLocalEvent(LocalEvent.BeforeThisDropsAbility, this, culprit, this,
                    willRemove);
            willRemove = (int)world.engageEvent(WorldEvent.BeforeCubeDropsAbility, culprit, this, willRemove);
        }
        if(willRemove == 1) {
            world.removeAbilityListener(abilities.get(toRemove));
            abilities.remove(toRemove);

        }
        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisDropsAbility, this, culprit, this, 0);
            world.engageEvent(WorldEvent.AfterCubeDropsAbility, culprit, this, 0);
        }
    }

    public void removeAbility(Ability ability, Cube culprit, boolean silent) {
        int willRemove = 1;
        if(!silent) {
            willRemove = (int)world.engageLocalEvent(LocalEvent.BeforeThisDropsAbility, this, culprit, this,
                    willRemove);
            willRemove = (int)world.engageEvent(WorldEvent.BeforeCubeDropsAbility, culprit, this, willRemove);
        }
        if(willRemove == 1) {
            world.removeAbilityListener(ability);
            abilities.remove(ability);
        }
        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisDropsAbility, this, culprit, this, 0);
            world.engageEvent(WorldEvent.AfterCubeDropsAbility, culprit, this, 0);
        }
    }

    public void removeAbility(String id, Cube culprit, boolean silent) {
        int willRemove = 1;
        if(!silent) {
            willRemove = (int)world.engageLocalEvent(LocalEvent.BeforeThisDropsAbility, this, culprit, this,
                    willRemove);
            willRemove = (int)world.engageEvent(WorldEvent.BeforeCubeDropsAbility, culprit, this, willRemove);
        }
        if(willRemove == 1) {
            for(Ability ability : new ArrayList<>(abilities)) {
                if(ability.id.equals(id)) {
                    world.removeAbilityListener(ability);
                    abilities.remove(ability);
                    if(!silent) {
                        world.engageLocalEvent(LocalEvent.AfterThisDropsAbility, this, culprit, this, 0);
                        world.engageEvent(WorldEvent.AfterCubeDropsAbility, culprit, this, 0);
                    }
                    break;
                }
            }
        }
    }

    public void removeAllAbility(String id, Cube culprit, boolean silent) {
        List<Ability> toRemove = new ArrayList<>();
        int willRemove;
        for(Ability ability : abilities) {
            willRemove = 1;
            if(ability.id.equals(id)) {
                if(!silent) {
                    willRemove = (int)world.engageLocalEvent(LocalEvent.BeforeThisDropsAbility, this, culprit, this,
                            willRemove);
                    willRemove = (int)world.engageEvent(WorldEvent.BeforeCubeDropsAbility, culprit, this, willRemove);
                }
                if(willRemove == 1) {
                    toRemove.add(ability);
                }
            }
        }
        for(Ability ab : toRemove) {
            world.removeAbilityListener(ab);
            abilities.remove(ab);
            if(!silent) {
                world.engageLocalEvent(LocalEvent.AfterThisDropsAbility, this, culprit, this, 0);
                world.engageEvent(WorldEvent.AfterCubeDropsAbility, culprit, this, 0);
            }
        }
    }

    public void clearAbilities(Cube culprit, boolean silent) {
        for(Ability ability : new ArrayList<>(abilities)) {
            removeAbility(ability, culprit, silent);
        }
    }

    /**
     * @return A distinct array containing all fragment information of the cube. As this variable is public, this method
     * is mostly redundant.
     */
    public int[] getFragments() {
        return fragments.clone();
    }

    /**
     * For deserialiation and preinit only.
     */
    public void setFragments(int[] fragments) {
        this.fragments[0] = fragments[0];
        this.fragments[1] = fragments[1];
        this.fragments[2] = fragments[2];
        this.fragments[3] = fragments[3];
        this.fragments[4] = fragments[4];
        this.fragments[5] = fragments[5];
    }

    public String toString() {
        return String.format("%-20s", alias)+" ("+String.format("%-7.1f", health)+"/"+String.format("%7.1f",
                maxHealth)+") - "+x+", "+y+", "+z+": "+Arrays.toString(abilities.stream().map(Ability::getAlias).toArray());
    }

    /**
     * Used during compact instantiation of a cube object, if it should contain a faction. This will never trigger
     * events.
     * A use case of this would be when a cube creates another cube that immediately begins with its faction.
     * Not necessary in subclass constructors; use factions.add() instead.
     * @param faction The additional faction which this cube will follow.
     * @return The cube which this method was called from.
     */
    public Cube addInitialFaction(int faction) {
        this.factions.add(faction);
        return this;
    }

    /**
     * Used during compact instantiation of a cube object, if it should contain a faction. This will never trigger
     * events.
     * A use case of this would be when a cube creates another cube that immediately begins with its faction.
     * Not necessary in subclass constructors; use factions.add() instead.
     * @param factions The factions which this cube will follow.
     * @return The cube which this method was called from.
     */
    public Cube setInitialFactions(int[] factions) {
        this.factions.addAll(IntSet.of(factions));
        return this;
    }

    /**
     * Used during compact instantiation of a cube object, if it should contain a faction. This will never trigger
     * events.
     * A use case of this would be when a cube creates another cube that immediately begins with its faction.
     * Not necessary in subclass constructors; use factions.add() instead.
     * @param factions The factions which this cube will follow.
     * @return The cube which this method was called from.
     */
    public Cube setInitialFactions(IntSet factions) {
        this.factions.clear();
        this.factions.addAll(factions);
        return this;
    }

    public void addFaction(int faction, Cube culprit, boolean silent) {
        if(!silent) {
            faction = (int)world.engageLocalEvent(LocalEvent.BeforeThisGainsFaction, this, culprit, this, faction);
            faction = (int)world.engageEvent(WorldEvent.BeforeCubeGainsFaction, culprit, this, faction);
        }
        if(faction != -1) {
            this.factions.add(faction);
        }
        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisGainsFaction, this, culprit, this, faction);
            world.engageEvent(WorldEvent.AfterCubeGainsFaction, culprit, this, faction);
        }
    }

    public void addFactions(IntSet factions, Cube culprit, boolean silent) {
        for(int faction : factions) {
            if(!silent) {
                faction = (int)world.engageLocalEvent(LocalEvent.BeforeThisGainsFaction, this, culprit, this, faction);
                faction = (int)world.engageEvent(WorldEvent.BeforeCubeGainsFaction, culprit, this, faction);
            }
            if(faction != -1) {
                this.factions.add(faction);
            }
            if(!silent) {
                world.engageLocalEvent(LocalEvent.AfterThisGainsFaction, this, culprit, this, faction);
                world.engageEvent(WorldEvent.AfterCubeGainsFaction, culprit, this, faction);
            }
        }
    }

    public void dropFaction(int faction, Cube culprit, boolean silent) {
        if(!silent) {
            faction = (int)world.engageLocalEvent(LocalEvent.BeforeThisDropsFaction, this, culprit, this, faction);
            faction = (int)world.engageEvent(WorldEvent.BeforeCubeDropsFaction, culprit, this, faction);
        }
        if(faction != -1) {
            factions.remove(faction);
        }
        if(!silent) {
            world.engageLocalEvent(LocalEvent.AfterThisDropsFaction, this, culprit, this, faction);
            world.engageEvent(WorldEvent.AfterCubeDropsFaction, culprit, this, faction);
        }
    }

    public Cube eraseFactionData() {
        factions.clear();
        return this;
    }

    public Cube addInitialFactions(IntSet newFactions) {
        this.factions.addAll(newFactions);
        return this;
    }

    /**
     * Erase all faction data from this cube. The list will become empty, and, if not silent, events will be called for
     * every individual faction dropped.
     * @param culprit The cube to impose this action.
     * @param silent  If this action should trigger events.
     */
    public void clearFactions(Cube culprit, boolean silent) {
        for(int f : factions) {
            dropFaction(f, culprit, silent);
        }
    }

    /**
     * Returns a copy of the cube's faction list.
     * To modify the variable outside a subclass, utilize addFaction(), clearFactions(), and dropFaction().
     * @return A clone of the faction list.
     */
    public IntSet getFactions() {
        return new IntOpenHashSet(factions);
    }

    /**
     * Returns the cube's faction list.
     * To modify the variable outside a subclass, utilize addFaction(), clearFactions(), and dropFaction(). Do NOT
     * modify this list directly unless in pre-init and you know what you're doing.
     * @return The list of factions which this cube adheres to.
     */
    public IntSet getOriginalFactions() {return factions;}

    /**
     * For deserialization only. Clears the current list of abilities and appends all elements in the provided list in
     * their place.
     */
    public void loadAbilities(List<Ability> newAbilities) {
        this.abilities.clear();
        this.abilities.addAll(newAbilities);
    }

    public void appendPreInitAbility(Ability newAbility) {
        Ability stackAbility = null;
        if(newAbility.isStacking()) { //If the ability stacks, add to stack instead, and discard the new ability.
            stackAbility = AbilityMethods.findAbilityInCube(newAbility.id, this);
            if(stackAbility != null) {
                if(stackAbility.customData == null) {stackAbility.customData = new double[]{0};}
                stackAbility.customData[0] += newAbility.customData[0];
            }
        }
        if(stackAbility == null) {
            if(abilities.size() < 101) { //Abilities capped at 100.
                newAbility.cubeCaster = this;
                abilities.add(newAbility);
            } else {
                newAbility.cubeCaster = this;
                abilities.set(abilities.size()-1, newAbility); //Set the last ability to this ability, if the cube
                // already bears 100 abilities.
            }
        }
    }

    public void appendPreInitAbilities(List<Ability> newAbilities) {
        for(Ability newAbility : newAbilities) {
            Ability stackAbility = null;
            if(newAbility.isStacking()) { //If the ability stacks, add to stack instead, and discard the new ability.
                stackAbility = AbilityMethods.findAbilityInCube(newAbility.id, this);
                if(stackAbility != null) {
                    if(stackAbility.customData == null) {stackAbility.customData = new double[]{0};}
                    stackAbility.customData[0] += newAbility.customData[0];
                }
            }
            if(stackAbility == null) {
                if(abilities.size() < 101) {
                    newAbility.cubeCaster = this;
                    abilities.add(newAbility);
                } else {
                    newAbility.cubeCaster = this;
                    abilities.set(abilities.size()-1, newAbility); //Set the last ability to this ability, if the
                    // cube already bears 100 abilities.
                }
            }
        }
    }

    public void removePreInitAbility(int index) {
        this.abilities.remove(index);
    }

    public void removePreInitAbility(Ability ability) {
        this.abilities.remove(ability);
    }

    public void removePreInitAbility(String abilityId) {
        for(Ability ability : new ArrayList<>(abilities)) {
            if(ability.id.equals(abilityId)) {
                abilities.remove(ability);
                break;
            }
        }
    }

    public void removePreInitAbilityStacks(String abilityId, int stacksToDecrement, boolean removeIfNoStacks) {
        for(Ability ability : new ArrayList<>(abilities)) {
            if(ability.id.equals(abilityId)) {
                ability.customData[0] -= stacksToDecrement;
                if(removeIfNoStacks && ability.customData[0] < 1) {
                    abilities.remove(ability);
                }
                break;
            }
        }
    }

    public Cube copy() {
        Class<? extends Cube> newCubeClass = this.getClass();
        Cube newCube = null;
        try {
            newCube = newCubeClass.getDeclaredConstructor().newInstance();
            newCube.setFragments(this.fragments);
            newCube.tile = this.tile;
            newCube.opaque = this.opaque;
            newCube.maxHealth = this.maxHealth;
            newCube.health = this.health;
            newCube.setInitialFactions(this.factions);
            newCube.customData.putAll(this.customData);

            newCube.abilities.clear();
            for(Ability ab : getOriginalAbilities()) {
                newCube.appendPreInitAbility(ab.copy(newCube));
            }

        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
        return newCube;
    }

    /**
     * @param notation If notation is true, then a limited scientific notation will be applied if the value is over 999.
     * @return An RSLEMC list of fragments, formatted with fragment letter names.
     */
    public String fragmentsToString(boolean notation) {
        //First, verify if notation is enabled.
        Game game = Game.getInstance();
        if(game != null) {
            if(game.getSettings() != null) {
                notation = game.getSettings().notation && notation;
            }
        }

        StringBuilder fragmentList = new StringBuilder();
        FragmentInfo[] values = FragmentInfo.values();
        int fragment;
        for(int i = 0; i < values.length; i++) {
            fragment = fragments[i];
            if(notation && (fragment > 999 || fragment < -999)) {
                fragmentList.append(TextUtil.applyCrippledScientificNotation(fragment));
            } else {
                fragmentList.append(fragment);
            }
            fragmentList.append(values[i].name());
            fragmentList.append(" ");
        }
        fragmentList.deleteCharAt(fragmentList.length()-1);

        return fragmentList.toString();
    }
}
