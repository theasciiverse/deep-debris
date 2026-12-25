package debris.data.setting;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import debris.TextUtil;
import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.ability.Ability;
import debris.cube.content.Player;
import debris.data.FileUtil;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Set;

public class CubeDeserializer implements JsonDeserializer<Cube> { //Probably broken.
    @Override
    public Cube deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject obj = json.getAsJsonObject(); //Acquire the object we're deserializing.

        Cube newCube = Objects.requireNonNull(CubeRegistry.getRegistry().fromId(obj.get("id").getAsString()));
        Gson GSON = FileUtil.getGSON();



        newCube.tile = GSON.fromJson(obj.get("tile"), String.class);
        newCube.setMaxHealth(GSON.fromJson(obj.get("maxHealth"), float.class));
        newCube.setHealth(GSON.fromJson(obj.get("health"), float.class));
        newCube.setFragments(GSON.fromJson(obj.get("fragments"), int[].class));

        if(obj.get("opaque") != null) {
            newCube.opaque = GSON.fromJson(obj.get("opaque"), boolean.class);
        }

        newCube.eraseFactionData();
        Set<Double> f1 = GSON.fromJson(obj.get("factions"), Set.class);
        newCube.addInitialFactions(new IntLinkedOpenHashSet(f1.stream().map(Double::intValue).toList()));

        //TODO lastToHit must become a position. For now, it simply won't be serialized.
        if(obj.get("living") != null) {
            newCube.living = GSON.fromJson(obj.get("living"), boolean.class);
        }

        newCube.customData.clear();
        newCube.customData.putAll(GSON.fromJson(obj.get("customData"),
                new TypeToken<Object2DoubleMap<String>>() {}.getType()));

        newCube.alias = TextUtil.translate("cube."+newCube.id.toLowerCase());

        newCube.loadAbilities(FileUtil.getGSON().fromJson(obj.get("abilities"),
                new TypeToken<ArrayList<Ability>>() {}.getType()));

        if(obj.get("pId") != null) {
            ((Player)newCube).pId = GSON.fromJson(obj.get("pId"), long.class);
        }

        return newCube;
    }
}
