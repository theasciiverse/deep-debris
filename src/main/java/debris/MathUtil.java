package debris;

import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.List;
import java.util.ListIterator;

public class MathUtil {
    public static double round(double value, int precision) {
        int scale = (int)Math.pow(10, precision);
        return (double)Math.round(value*scale)/scale;
    }

    public static List<?> shuffle(List<?> list, RestorableUniformRandomProvider rand) {
        int size = list.size();
        if (size >= 5) {
            Object[] arr = list.toArray();

            for(int i = size; i > 1; --i) {
                swap(arr, i - 1, rand.nextInt(i));
            }

            ListIterator it = list.listIterator();

            for(Object e : arr) {
                it.next();
                it.set(e);
            }
        } else {
            for(int i = size; i > 1; --i) {
                swap(list, i - 1, rand.nextInt(i));
            }
        }
        return list;
    }

    public static void swap(List list, int i, int i2) {
        list.set(i, list.set(i, list.get(i2)));
    }

    private static void swap(Object[] arr, int i1, int i2) {
        Object tmp = arr[i1];
        arr[i1] = arr[i2];
        arr[i2] = tmp;
    }
}
