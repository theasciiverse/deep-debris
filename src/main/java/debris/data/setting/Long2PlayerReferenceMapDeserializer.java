package debris.data.setting;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import debris.data.FileUtil;
import debris.world.Long2PlayerReferenceMap;
import debris.world.PlayerReference;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

public class Long2PlayerReferenceMapDeserializer implements JsonDeserializer<Long2PlayerReferenceMap> { //Probably broken.
    @Override
    public Long2PlayerReferenceMap deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        Map<String, Object> map = FileUtil.getGSON().fromJson(json, LinkedHashMap.class);
        Long2PlayerReferenceMap map2 = new Long2PlayerReferenceMap();
        for(Map.Entry<String, Object> entry : map.entrySet()) {
            map2.put(Long.parseLong(entry.getKey()), FileUtil.getGSON().fromJson(entry.getValue().toString(), PlayerReference.class));
        }
        return map2;
    }
}
