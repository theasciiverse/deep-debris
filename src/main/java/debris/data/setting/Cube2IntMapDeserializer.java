package debris.data.setting;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import debris.cube.Cube;
import debris.cube.map.Cube2IntMap;
import debris.data.FileUtil;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cube2IntMapDeserializer implements JsonDeserializer<Cube2IntMap> { //Probably broken.
    @Override
    public Cube2IntMap deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        Map<Object, Double> map = FileUtil.getGSON().fromJson(json, LinkedHashMap.class);
        Cube2IntMap map2 = new Cube2IntMap();
        for(Map.Entry<Object, Double> entry : map.entrySet()) {
            map2.put(FileUtil.getGSON().fromJson(entry.getKey().toString(), Cube.class), entry.getValue().intValue());
        }
        return map2;
    }
}
