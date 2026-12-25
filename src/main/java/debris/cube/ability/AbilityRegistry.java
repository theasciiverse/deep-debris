package debris.cube.ability;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.InvocationTargetException;
import java.util.LinkedHashSet;
import java.util.Set;

public final class AbilityRegistry {
    private final Logger LOGGER = LogManager.getLogger();
    private static final AbilityRegistry instance = new AbilityRegistry();
    private final LinkedHashSet<Ability> abilities = new LinkedHashSet<>();

    public static AbilityRegistry getRegistry() {return instance;}

    /**
     * Append an ability to registry.
     * @param ability The ability to append.
     */
    public void registerAbility(Ability ability) {
        boolean register = true;
        for(Ability toCompare : abilities) {
            if(toCompare.id.equals(ability.id)) {
                LOGGER.warn(ability.id, "{} conflicts with another ID! It will not be registered.");
                register = false;
                break;
            }
        }
        if(register) {abilities.add(ability);}
    }

    public Ability fromId(String id) {
        for(Ability ability : abilities) {
            if(id.equals(ability.id)) {
                try {
                    return ability.getClass().getDeclaredConstructor().newInstance();
                } catch(InstantiationException|NoSuchMethodException|InvocationTargetException|
                        IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return null;
    }

    /**
     * Returns a position-sorted list of all objects in this registry.
     * @return List of all registered objects.
     */
    public Set<Ability> getRegistryItems() {
        return new LinkedHashSet<>(abilities.stream().map(c -> {
            try {
                return c.getClass().getDeclaredConstructor().newInstance();
            } catch(InstantiationException|InvocationTargetException|NoSuchMethodException|IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }).toList());
    }
}
