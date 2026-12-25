package debris.data.setting;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import debris.cube.CubeCategory;
import debris.cube.map.CubeCategory2IntMap;
import debris.data.FileUtil;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

public class CubeCategory2IntMapDeserializer implements JsonDeserializer<CubeCategory2IntMap> { //Probably broken.
    @Override
    public CubeCategory2IntMap deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        Map<String, Double> map = FileUtil.getGSON().fromJson(json, LinkedHashMap.class);
        CubeCategory2IntMap map2 = new CubeCategory2IntMap();
        CubeCategory key;
        double value;
        for(Map.Entry<String, Double> entry : map.entrySet()) {
            key = getCategoryFromName(entry.getKey());
            value = entry.getValue();
            map2.put(key, (int)value);
        }
        return map2;
    }

    @Nullable private CubeCategory getCategoryFromName(String name) {
        for(CubeCategory cat : CubeCategory.values()) {
            if(cat.name().equals(name)) {return cat;}
        }
        return null;
    }
}
