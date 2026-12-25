package debris.option;

import debris.assets.Language;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import org.apache.commons.rng.simple.RandomSource;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.ini4j.Ini;
import org.ini4j.Profile;
import org.ini4j.spi.BeanTool;

import java.io.File;
import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.Collection;

public final class GameSettings {
    private transient final File settingsFile;
    public transient final byte MAX_AMBIENCE_CONCURRENT = 8;

    //If adding an option, be SURE to retain and make consistent the order of options and option names.
    @Option public Language language = Language.EN_GB;
    @Option public AbilitySimplification simpleAbilityList = AbilitySimplification.NONE;
    @Option public AbilitySimplification simpleAbilityListCubescreens = AbilitySimplification.NONE;
    @Option public boolean notation = true;
    @Option public boolean shiftIsAttackModifier = false;
    @Option public boolean cacheSounds = true;
    @Option public int tickAbilityCap = 400000;
    @Option public boolean exileLagCulprits = true;
    @Option public byte textSize = 28;
    @Option public float tickRate = 1f;
    @Option public boolean allowPausedMovement = false;
    @Option public boolean hurtAutoPause = false;
    @Option public boolean opacityFade = true;
    @Option public boolean opacityIcons = false;
    @Option public boolean depthNumbers = true;
    @Option public boolean viewLayerBelow = true;
    @Option public boolean autosave = true;
    @Option public boolean mergeAutosave = true;
    @Option public long clientId = RandomSource.ISAAC.create().nextLong();
    @Option public String displayName = "player";
    @Option public byte ambienceConcurrent = 4;
    @Option public byte dynamicScaleMultiplier = 3;
    @Option public byte masterVolume = 10;
    @Option public byte ambientVolume = 10;
    @Option public byte abilityVolume = 10;
    @Option public byte creationVolume = 10;
    @Option public byte menuVolume = 10;
    @Option public byte miscVolume = 10;
    @Option public boolean firstLaunch = true;
    @Option public boolean showDepthInversionTutorial = true;

    //If adding an option name, be SURE to retain and make consistent the order of options and option names.
    @OptionName public final String LANGUAGENAME = "language";
    @OptionName public final String SIMPLEABILITYLISTNAME = "simple ability list";
    @OptionName public final String SIMPLEABILITYLISTCUBESCREENSNAME = "simple ability list (cubescreens)";
    @OptionName public final String NOTATIONNAME = "notation";
    @OptionName public final String SHIFTISATTACKMODIFIERNAME = "shift attack";
    @OptionName public final String CACHESOUNDSNAME = "cache sounds";
    @OptionName public final String TICKABILITYCAPNAME = "tick ability cap";
    @OptionName public final String EXILELAGCULPRITSNAME = "exile lag culprits";
    @OptionName public final String TEXTSIZENAME = "text size";
    @OptionName public final String TICKRATENAME = "tick rate";
    @OptionName public final String ALLOWPAUSEDMOVEMENTNAME = "allow paused movement";
    @OptionName public final String HURTAUTOPAUSENAME = "pause when hurt";
    @OptionName public final String OPACITYFADENAME = "opacity fade";
    @OptionName public final String OPACITYICONSNAME = "opacity icons";
    @OptionName public final String DEPTHNUMBERSNAME = "depth numbers";
    @OptionName public final String VIEWLAYERBELOWNAME = "view multiple layers";
    @OptionName public final String AUTOSAVENAME = "autosave";
    @OptionName public final String MERGEAUTOSAVENAME = "merge autosave";
    @OptionName public final String CLIENTIDNAME = "client id";
    @OptionName public final String DISPLAYNAMENAME = "display name";
    @OptionName public final String AMBIENCECONCURRENTNAME = "concurrent ambience";
    @OptionName public final String DYNAMICSCALEMULTIPLIERNAME = "dynamic scale multiplier";
    @OptionName public final String MASTERVOLUMENAME = "master volume";
    @OptionName public final String AMBIENTVOLUMENAME = "ambient volume";
    @OptionName public final String ABILITYVOLUMENAME = "ability volume";
    @OptionName public final String CREATIONVOLUMENAME = "creation volume";
    @OptionName public final String MENUVOLUMENAME = "menu volume";
    @OptionName public final String MISCVOLUMENAME = "misc volume";
    @OptionName public final String FIRSTLAUNCHNAME = "first launch";
    @OptionName public final String SHOWDEPTHINVERSIONTUTORIAL = "depth inversion tutorial";

    public KeyList keys = new KeyList();

    @OptionCategory public final String ACCESSIBILITY = "accessibility";
    @OptionCategory public final String PERFORMANCE = "performance";
    @OptionCategory public final String AUTOSAVING = "autosaving";
    @OptionCategory public final String AUDIO = "audio";
    @OptionCategory public final String KEYBINDS = "keybinds";
    @OptionCategory public final String NETWORK = "network";
    @OptionCategory public final String TUTORIAL = "tutorial";

    @OptionCategory public final String TEMP = "temp";

    public GameSettings() {
        this.settingsFile = new File("options.ini");

        try {
            load();
            save();
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
    }

    public GameSettings(long preservedId, boolean retainFirstLaunched) {
        this.clientId = preservedId;
        this.firstLaunch = retainFirstLaunched;
        this.settingsFile = new File("options.ini");


        try {
            load();
            save();
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void save() throws IOException {
        Ini ini = new Ini(settingsFile);

        ini.remove(TEMP); //We no longer need this.

        ini.put(ACCESSIBILITY, LANGUAGENAME, language);
        ini.put(ACCESSIBILITY, SIMPLEABILITYLISTNAME, simpleAbilityList);
        ini.put(ACCESSIBILITY, SIMPLEABILITYLISTCUBESCREENSNAME, simpleAbilityListCubescreens);
        ini.put(ACCESSIBILITY, NOTATIONNAME, notation);
        ini.put(ACCESSIBILITY, SHIFTISATTACKMODIFIERNAME, shiftIsAttackModifier);

        ini.put(PERFORMANCE, CACHESOUNDSNAME, cacheSounds);
        ini.put(PERFORMANCE, TICKABILITYCAPNAME, tickAbilityCap);
        ini.put(PERFORMANCE, EXILELAGCULPRITSNAME, exileLagCulprits);

        ini.put(ACCESSIBILITY, TEXTSIZENAME, textSize);
        ini.put(ACCESSIBILITY, TICKRATENAME, tickRate);
        ini.put(ACCESSIBILITY, ALLOWPAUSEDMOVEMENTNAME, allowPausedMovement);
        ini.put(ACCESSIBILITY, HURTAUTOPAUSENAME, hurtAutoPause);
        ini.put(ACCESSIBILITY, OPACITYFADENAME, opacityFade);
        ini.put(ACCESSIBILITY, OPACITYICONSNAME, opacityIcons);
        ini.put(ACCESSIBILITY, DEPTHNUMBERSNAME, depthNumbers);
        ini.put(ACCESSIBILITY, VIEWLAYERBELOWNAME, viewLayerBelow);

        ini.put(AUTOSAVING, AUTOSAVENAME, autosave);
        ini.put(AUTOSAVING, MERGEAUTOSAVENAME, mergeAutosave);

        ini.put(NETWORK, CLIENTIDNAME, clientId);
        ini.put(NETWORK, DISPLAYNAMENAME, displayName);

        ini.put(AUDIO, AMBIENCECONCURRENTNAME, ambienceConcurrent);
        ini.put(AUDIO, DYNAMICSCALEMULTIPLIERNAME, dynamicScaleMultiplier);
        ini.put(AUDIO, MASTERVOLUMENAME, masterVolume);
        ini.put(AUDIO, AMBIENTVOLUMENAME, ambientVolume);
        ini.put(AUDIO, ABILITYVOLUMENAME, abilityVolume);
        ini.put(AUDIO, CREATIONVOLUMENAME, creationVolume);
        ini.put(AUDIO, MENUVOLUMENAME, menuVolume);
        ini.put(AUDIO, MISCVOLUMENAME, miscVolume);

        ini.put(TUTORIAL, FIRSTLAUNCHNAME, firstLaunch);
        ini.put(TUTORIAL, SHOWDEPTHINVERSIONTUTORIAL, showDepthInversionTutorial);

        //Write all the keybinds
        try {
            char bind;
            for(Field field : keys.getClass().getFields()) {
                bind = (char)field.get(keys);
                ini.put(KEYBINDS, field.getName().toLowerCase(), bind == ' ' ? "SPACE" : bind);
                //Ini4j hates spaces, so we need an escape character written if it's a space.
            }
        } catch(IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        ini.store(); //Store values in file.
    }

    public void load() throws IOException {
        if(Files.notExists(settingsFile.toPath())) {
            //noinspection ResultOfMethodCallIgnored
            settingsFile.createNewFile();
            save();
            return;
        }

        @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
        Ini ini = new Ini(settingsFile);

        //Before we actually load settings, we need to be sure all the options are properly in the .ini. If not, set them to default.
        fillInMissing(ini);

        language = getSetting(ini, ACCESSIBILITY, LANGUAGENAME, Language.class);
        simpleAbilityList = getSetting(ini, ACCESSIBILITY, SIMPLEABILITYLISTNAME, AbilitySimplification.class);
        simpleAbilityListCubescreens = getSetting(ini, ACCESSIBILITY, SIMPLEABILITYLISTCUBESCREENSNAME, AbilitySimplification.class);
        notation = getSetting(ini, ACCESSIBILITY, NOTATIONNAME, boolean.class);
        shiftIsAttackModifier = getSetting(ini, ACCESSIBILITY, SHIFTISATTACKMODIFIERNAME, boolean.class);

        cacheSounds = getSetting(ini, PERFORMANCE, CACHESOUNDSNAME, boolean.class);
        tickAbilityCap = getSetting(ini, PERFORMANCE, TICKABILITYCAPNAME, int.class);
        exileLagCulprits = getSetting(ini, PERFORMANCE, EXILELAGCULPRITSNAME, boolean.class);

        textSize = getSetting(ini, ACCESSIBILITY, TEXTSIZENAME, byte.class);
        tickRate = getSetting(ini, ACCESSIBILITY, TICKRATENAME, float.class);
        allowPausedMovement = getSetting(ini, ACCESSIBILITY, ALLOWPAUSEDMOVEMENTNAME, boolean.class);
        hurtAutoPause = getSetting(ini, ACCESSIBILITY, HURTAUTOPAUSENAME, boolean.class);
        opacityFade = getSetting(ini, ACCESSIBILITY, OPACITYFADENAME, boolean.class);
        opacityIcons = getSetting(ini, ACCESSIBILITY, OPACITYICONSNAME, boolean.class);
        depthNumbers = getSetting(ini, ACCESSIBILITY, DEPTHNUMBERSNAME, boolean.class);
        viewLayerBelow = getSetting(ini, ACCESSIBILITY, VIEWLAYERBELOWNAME, boolean.class);

        autosave = getSetting(ini, AUTOSAVING, AUTOSAVENAME, boolean.class);
        mergeAutosave = getSetting(ini, AUTOSAVING, MERGEAUTOSAVENAME, boolean.class);

        clientId = getSetting(ini, NETWORK, CLIENTIDNAME, long.class);
        displayName = getSetting(ini, NETWORK, DISPLAYNAMENAME, String.class);

        ambienceConcurrent = (byte)Math.min(MAX_AMBIENCE_CONCURRENT, getSetting(ini, AUDIO, AMBIENCECONCURRENTNAME, byte.class));
        dynamicScaleMultiplier = getSetting(ini, AUDIO, DYNAMICSCALEMULTIPLIERNAME, byte.class);

        masterVolume = getSetting(ini, AUDIO, MASTERVOLUMENAME, byte.class);
        ambientVolume = getSetting(ini, AUDIO, AMBIENTVOLUMENAME, byte.class);
        abilityVolume = getSetting(ini, AUDIO, ABILITYVOLUMENAME, byte.class);
        creationVolume = getSetting(ini, AUDIO, CREATIONVOLUMENAME, byte.class);
        menuVolume = getSetting(ini, AUDIO, MENUVOLUMENAME, byte.class);
        miscVolume = getSetting(ini, AUDIO, MISCVOLUMENAME, byte.class);

        firstLaunch = getSetting(ini, TUTORIAL, FIRSTLAUNCHNAME, boolean.class);
        showDepthInversionTutorial = getSetting(ini, TUTORIAL, SHOWDEPTHINVERSIONTUTORIAL, boolean.class);

        try { //Get the keybinds.
            for(Field field : keys.getClass().getFields()) {
                char val = ini.get(KEYBINDS, field.getName().toLowerCase(), char.class);
                if(val != BeanTool.getInstance().zero(char.class)) { //If the keybind is written in options.ini. Otherwise, do not overwrite default.
                    String bind = String.valueOf(ini.get(KEYBINDS, field.getName().toLowerCase(), String.class));
                    field.set(keys, bind.equals("SPACE") ? ' ' : bind.charAt(0));
                }
            }
        } catch(IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private void fillInMissing(Ini ini) {
        //Get all the options and option names.
        final ObjectList<Field> OPTIONS = new ObjectArrayList<>();
        final ObjectList<Field> OPTIONNAMES = new ObjectArrayList<>();
        for(Field field : this.getClass().getDeclaredFields()) {
            if(field.isAnnotationPresent(Option.class)) {
                OPTIONS.add(field);
            } else if(field.isAnnotationPresent(OptionName.class)) {
                OPTIONNAMES.add(field);
            }
        }
        if(OPTIONS.size() != OPTIONNAMES.size()) { //Be sure option and option names are equal.
            LogManager.getRootLogger().log(Level.ERROR, "More or less options than option names? {} != {}", OPTIONS.size(), OPTIONNAMES.size());
        }

        //Put the default options in the ini if they don't exist.
        Field optionName;
        Field option;
        String optionNameString;
        Collection<Profile.Section> values = ini.values();
        boolean contained = false;
        for(int i = 0; i < OPTIONS.size(); i++) {
            try {
                optionName = OPTIONNAMES.get(i);
                optionName.setAccessible(true);
                optionNameString = (String)optionName.get(this);
                for(Profile.Section value : values) {
                    if(value.get(optionNameString) != null) {
                        contained = true;
                        break;
                    }
                }
                if(!contained) {
                    option = OPTIONS.get(i);
                    option.setAccessible(true);
                    ini.put(TEMP, optionNameString, option.get(this));
                }
                contained = false;
            } catch(IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        try {
            ini.store();
        } catch(IOException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T getSetting(Ini ini, String sectionName, String optionName, Class<T> clazz) {
        if(!ini.containsKey(TEMP)) { //No temps, no problem.
            return ini.get(sectionName, optionName, clazz);
        }
        Profile.Section sec = ini.get(sectionName);
        if(sec != null && sec.get(optionName) != null) {
            if(sec.get(optionName) != null) {
                return ini.get(sectionName, optionName, clazz);
            }
        }
        return ini.get(TEMP, optionName, clazz); //If cannot find, return from the TEMP category.
    }

    public void reset() throws IOException {
        long keptId = clientId;
        if(settingsFile.isDirectory() || !settingsFile.delete()) {
            throw new RuntimeException("Fatal. Illegal deletion attempted.");
        }

        GameSettings defaultSettings = new GameSettings(keptId, firstLaunch);
        load();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    private @interface OptionCategory {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    private @interface OptionName {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    private @interface Option {}
}
