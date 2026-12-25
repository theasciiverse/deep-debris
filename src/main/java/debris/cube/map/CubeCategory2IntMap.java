package debris.cube.map;

import debris.cube.CubeCategory;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

public class CubeCategory2IntMap extends Object2IntLinkedOpenHashMap<CubeCategory> {
    public String toPrettyString() {
        if(this.isEmpty()) {return "";}

        StringBuilder strBuilder = new StringBuilder();

        int longest = String.valueOf(this.values().intStream().asLongStream().map(i-> i > 0 ? i : Math.abs(i)*10).max().getAsLong()).length();
        int numSpacing = Math.max(6, longest+1);

        CubeCategory key;
        int val;
        for(Object2IntMap.Entry<CubeCategory> entry : this.object2IntEntrySet()) {
            key = entry.getKey();
            val = entry.getIntValue();

            strBuilder.append(String.format("%9s%"+numSpacing+"d\n", key.name(), val));
        }

        return strBuilder.toString();
    }
}
