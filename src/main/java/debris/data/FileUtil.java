package debris.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Player;
import debris.cube.map.Cube2IntMap;
import debris.cube.map.CubeCategory2IntMap;
import debris.cube.ability.Ability;
import debris.data.setting.*;
import debris.option.GameSettings;
import debris.world.CubeMap;
import debris.world.Long2PlayerReferenceMap;
import debris.world.World;
import it.unimi.dsi.fastutil.booleans.BooleanList;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.*;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public final class FileUtil {
    public static File gameDir = new File(".");
    public static File saveDir = new File(gameDir+"/session/");

    public static String lastMapScreenshot;

    private static final Gson GSON = new GsonBuilder()
            .enableComplexMapKeySerialization()
            .registerTypeAdapter(String.class, new NonEmptyStringSerializer())
            .registerTypeAdapter(File.class, new FileTypeAdapter())
            .registerTypeAdapter(ObjectList.class, new ObjectListDeserializer())
            .registerTypeAdapter(BooleanList.class, new BooleanListDeserializer())
            .registerTypeAdapter(ObjectSet.class, new ObjectSetDeserializer())
            .registerTypeAdapter(Int2IntMap.class, new Int2IntMapDeserializer())
            .registerTypeAdapter(Object2ObjectMap.class, new Object2ObjectMapDeserializer())
            .registerTypeAdapter(Cube2IntMap.class, new Cube2IntMapDeserializer())
            .registerTypeAdapter(Object2DoubleMap.class, new Object2DoubleMapDeserializer())
            .registerTypeAdapter(CubeMap.class, new CubeMapDeserializer())
            .registerTypeAdapter(CubeCategory2IntMap.class, new CubeCategory2IntMapDeserializer())
            .registerTypeAdapter(Long2PlayerReferenceMap.class, new Long2PlayerReferenceMapDeserializer())
            .registerTypeAdapter(RestorableUniformRandomProvider.class, new RandomTypeAdapter())
            .registerTypeAdapter(Ability.class, new AbilityDeserializer())
            .registerTypeAdapter(Cube.class, new CubeDeserializer())
            .setPrettyPrinting()
            .create();

    private static BufferedReader acquireBufferedReader(File json) {
        try {
            FileInputStream fileInputStream = new FileInputStream(json);
            InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, StandardCharsets.UTF_8);

            return new BufferedReader(inputStreamReader);
        } catch(FileNotFoundException e) {throw new RuntimeException(e);}
    }

    /**
     *
     * @param world  The world to serialize.
     * @param auto If the saving is the result of an autosave.
     * @return If the world successfully saved. This does not represent an error but if the given conditions (such as autosave being disabled) deny
     * the save.
     */
    public static boolean saveWorld(World world, boolean auto) throws IOException {
        Game gameInstance = Game.getInstance();
        GameSettings gameSettings = null;
        if(gameInstance != null) {gameSettings = Game.getInstance().getSettings();}
        //If the world doesn't want to be saved, then simply don't.
        if(world.doNotSave || (auto && (gameSettings == null || !gameSettings.autosave) && !world.hardcore)) {return false;}


        boolean shouldUseBak = auto && !world.hardcore && !gameSettings.mergeAutosave;
        if(!(new File(saveDir+"/"+world.name+"/session.json").exists())) {
            shouldUseBak = false;
        }
        Files.createDirectories(Paths.get(FileUtil.saveDir+"/"+world.name)); //Create save directory if it doesn't exist.

        Object2IntMap<Player> recoverablePlayers = world.savePlayerAndCorePositions();

        String bakTxt = shouldUseBak ? "bak" : "";

        File toWrite =
                new File(saveDir+"/"+world.name+"/session"+(bakTxt)+".json");
        try(
                FileOutputStream stream = new SafeOutputStream(toWrite);
                Writer writer = new OutputStreamWriter(stream, StandardCharsets.UTF_8)
        ) {
            GSON.toJson(world, writer);
        } catch(IOException e) {
            throw new RuntimeException(e);
        }

        //Save map screenshot.
        if(lastMapScreenshot == null) {return true;}
        toWrite =
                new File(saveDir+"/"+world.name+"/preview"+(bakTxt)+".txt");

        try(
                FileOutputStream stream = new SafeOutputStream(toWrite);
                Writer writer = new OutputStreamWriter(stream, StandardCharsets.UTF_8)
        ) {
            writer.write(lastMapScreenshot);
        } catch(IOException e) {
            throw new RuntimeException(e);
        }

        //Autosaves should respawn players as the game doesn't quit.
        if(auto) {
            Player key;
            List<Cube> cubesAtPlayerPos;
            for(Object2IntMap.Entry<Player> playerEntries : recoverablePlayers.object2IntEntrySet()) {
                key = playerEntries.getKey();
                cubesAtPlayerPos = world.cubes.get(world.toMap(key.x, key.y, key.z));

                cubesAtPlayerPos.add(playerEntries.getIntValue(), key);
            }
        }
        return true;
    }

    public static World readWorld(File sessionDir) {
        World session = GSON.fromJson(acquireBufferedReader(new File(sessionDir+"/session.json")), World.class);
        session.postDeserialize();
        return session;
    }

    public static ObjectArrayList<File> getSessionDirs() {
        ObjectArrayList<File> dirs = new ObjectArrayList<>();
        File[] files = saveDir.listFiles();
        if(files == null) {return dirs;} //Return if no sessions exist.

        for(File file : files) {
            File[] rFiles = file.listFiles();
            if(rFiles == null) {continue;}
            if(file.isDirectory() && Arrays.stream(rFiles).anyMatch(o -> o.getName().equals("session.json"))) {
                //Add directory if file is a directory and contains a session.json
                dirs.add(file);
            }
        }

        return dirs;
    }

    public static Gson getGSON() {return GSON;}
}
