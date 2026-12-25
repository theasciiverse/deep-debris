package debris.cube;

import org.apache.commons.rng.RestorableUniformRandomProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

public final class CubeRegistry {
    private final Logger LOGGER = LogManager.getLogger();

    private static final CubeRegistry instance = new CubeRegistry();
    private final LinkedHashSet<Cube> cubes = new LinkedHashSet<>();

    public static CubeRegistry getRegistry() {return instance;}

    /**
     * Append a cube to registry.
     * @param cube The cube to append.
     */
    public void registerCube(Cube cube, @NonNull CubeTag... tags) {
        boolean register = true;
        for(Cube toCompare : cubes) {
            if(toCompare.id.equals(cube.id)) {
                LOGGER.warn(cube.id, "{} conflicts with another ID! It will not be registered.");
                register = false;
                break;
            }
        }
        if(register) {
            cubes.add(cube);
            Cube.tags.put(cube.getClass(), tags);
        }
    }

    public Cube fromId(String id) {
        for(Cube cube : cubes) {
            if(id.equals(cube.id)) {
                try {
                    return cube.getClass().getDeclaredConstructor().newInstance();
                } catch(InstantiationException|NoSuchMethodException|InvocationTargetException|
                        IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return null;
    }

    /**
     * Returns a position-sorted set of all objects in this registry.
     * @return Set of all registered objects.
     */
    public Set<Cube> getRegistryItems() {
        return new LinkedHashSet<>(cubes.stream().map(c -> {
            try {
                return c.getClass().getDeclaredConstructor().newInstance();
            } catch(InstantiationException|InvocationTargetException|NoSuchMethodException|IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }).toList());
    }

    public List<Cube> getShuffledRegistryItems(RestorableUniformRandomProvider rand) {
        int size = getSize();
        List<Cube> list = new ArrayList<>(cubes);
        Cube[] array = list.toArray(Cube[]::new);

        for(int i = size; i > 1; --i) {
            swap(array, i-1, rand.nextInt(i));
        }

        ListIterator<Cube> it = list.listIterator();
        for(Cube e : array) {
            it.next();
            it.set(e);
        }

        return list;
    }

    private static void swap(Cube[] array, int i1, int i2) {
        Cube tmp = array[i1];
        array[i1] = array[i2];
        array[i2] = tmp;
    }

    public int getSize() {
        return cubes.size();
    }
}
