package debris.data.setting;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import debris.cube.Cube;
import debris.data.FileUtil;
import debris.world.CubeMap;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CubeMapDeserializer implements JsonDeserializer<CubeMap> { //Probably broken.
    @Override
    public CubeMap deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        Map<String, List<Cube>> map = FileUtil.getGSON().fromJson(json, LinkedHashMap.class);
        CubeMap map2 = new CubeMap();
        Cube fixed;
        int key;
        for(Map.Entry<String, List<Cube>> entry : map.entrySet()) {
            key = Integer.parseInt(entry.getKey());
            map2.put(key, new ArrayList<>());
            for(Object str : entry.getValue()) {
                fixed = FileUtil.getGSON().fromJson(str.toString(), Cube.class);
                map2.get(key).add(fixed);
            }
        }
        return map2;
    }
}
