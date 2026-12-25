package debris.data.setting;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import debris.cube.LocalEvent;
import debris.cube.ability.Ability;
import debris.cube.ability.AbilityRegistry;
import debris.data.FileUtil;
import org.apache.logging.log4j.LogManager;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class AbilityDeserializer implements JsonDeserializer<Ability> { //Probably broken.
    @Override
    public Ability deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject obj = json.getAsJsonObject(); //Acquire the object we're deserializing.

        String id = obj.get("id").getAsString();

        Ability newAbility = AbilityRegistry.getRegistry().fromId(id);
        if(newAbility != null) {
            newAbility.getComplements().clear();
            newAbility.addComplements(FileUtil.getGSON().fromJson(obj.get("complements"),
                    new TypeToken<ArrayList<Ability>>() {}.getType()));
            newAbility.customData = FileUtil.getGSON().fromJson(obj.get("customData"), double[].class);
            newAbility.hiddenData = FileUtil.getGSON().fromJson(obj.get("hiddenData"), double[].class);
        } else {
            newAbility = new Ability(id, LocalEvent.Nothing, (a,b,c,d,e,input)-> input);
            LogManager.getRootLogger().error("The ability id {} could not be deserialized as it does not exist in registry.", id);
        }

        return newAbility;
    }
}
