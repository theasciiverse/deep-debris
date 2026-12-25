package debris.render.screen;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import debris.Game;
import debris.TextUtil;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.content.Rock;
import debris.cube.map.CubeCategory2IntMap;
import debris.world.ExtraWorldStats;
import debris.world.World;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

public class WorldStatsScreen extends MenuScreen {
    private final World world;
    private final List<String> statStrings;

    private String catDominance;
    private String facDominance;
    private String lowestWeights;
    private String highestWeights;
    private String totalWeights;
    private String uniques;
    private String uniqueStatus;
    private String fragments;

    public WorldStatsScreen(GameScreen returnScreen, Game game, Screen window) {
        super(returnScreen, game, window, List.of(
                new MenuOption("menu.return", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.copy", (o, g, w, s) -> {
                    try {
                        Path file = Files.createDirectories(Path.of("screenshots")).resolve("stats-"+TextUtil.standardDateFormat()+".txt");
                        Files.writeString(file, ((WorldStatsScreen)s).copyStats());
                        s.currentTooltip = file.toString();
                    } catch(IOException e) {
                        throw new RuntimeException(e);
                    }
                }),
                new MenuOption("menu.world.setting.seed", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.uniques", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.unique_status", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.ticks_elapsed", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.ticks_elapsed_since_start", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.current_fragments", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.current_fragments_total", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.cubes_in_world", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.acc_wisdom", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.total_created", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.total_crafted", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.total_killed", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.total_replicated", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.category_dominance", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.faction_dominance", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.created_categories", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.crafted_categories", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.created_factions", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.killed_categories", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.killed_factions", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.category_falls", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.lowest_skyfall_weight", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.highest_skyfall_weight", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.total_skyfall_weight", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.is_hardcore", (o, g, w, s) -> s.rt()),
                new MenuOption("menu.world.stats.world_length", (o, g, w, s) -> s.rt())
        ));
        if(game.session == null) {
            world = null;
            statStrings = null;
            rt();
            return;
        }
        world = game.session;

        evaluateThroughWorldCubeListIteration(); //Determine category and faction dominance by iterating through every cube in the world.
        evaluateThroughWeightsIteration(); //Determine lowest and highest weights of each category.
        evaluateUniqueStatus();
        evaluateFragments();

        ExtraWorldStats eS = world.exStats;
        statStrings = new ArrayList<>(List.of(
                String.valueOf(world.getInitSeed()),
                uniques,
                uniqueStatus,
                String.valueOf(world.getTicksElapsed()),
                String.valueOf((world.getTicksElapsed()-world.exStats.startTick)),
                fragments,
                String.valueOf(world.players.values().stream().mapToInt(p-> Arrays.stream(p.player.fragments).sum()).sum()),
                String.valueOf(world.getAllPhysicalCubes().size()),
                String.valueOf(world.wisdomTotal),
                String.valueOf(world.exStats.allCreated),
                String.valueOf(world.exStats.categoryPlacements.values().intStream().sum()),
                String.valueOf(world.exStats.categoryDeaths.values().intStream().sum()),
                String.valueOf(world.players.values().stream().map(ref -> ref.replicated).mapToLong(Collection::size).sum()),
                catDominance,
                facDominance,
                eS.categoryCreations.toPrettyString(),
                eS.categoryPlacements.toPrettyString(),
                TextUtil.faction2IntMapToPrettyString(world.exStats.factionCreations),
                eS.categoryDeaths.toPrettyString(),
                TextUtil.faction2IntMapToPrettyString(eS.factionDeaths),
                eS.skyfallsAcc.toPrettyString(),
                lowestWeights,
                highestWeights,
                totalWeights,
                TextUtil.translate("word."+world.hardcore),
                String.valueOf(world.size)
        ));
    }

    @Override
    public void display(TextGraphics textG) {
        super.display(textG);
        textG.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);

        //Draw header.
        String headerTranslation = TextUtil.translate("menu.world.stats");
        textG.putString(boxLength/2-1-headerTranslation.length()/2, boxStartY-1, headerTranslation);

        if(cursorIndex > 1) { //The actual stats start at index 2, after 'return' and 'copy' options.
            String value = statStrings.get(cursorIndex-2);
            if(value.isBlank()) {return;}

            List<String> lines = value.lines().toList();
            short valueYPosition = (short)(boxStartX+boxHeight/2-lines.size()/2);
            short longestLine = (short)lines.stream().max(Comparator.comparingInt(String::length)).get().length();

            for(int i = 0; i < lines.size(); i++) {
                textG.putString(boxStartX+boxLength-longestLine, valueYPosition+i, lines.get(i));
            }
        }
    }

    protected void evaluateUniqueStatus() {
        int expended = 0;
        int all = 0;
        StringBuilder uniquePresence = new StringBuilder();

        String keyString;
        int val;
        for(Object2IntMap.Entry<Cube> entry : world.getWeightMapUnique().object2IntEntrySet()) {
            all++;

            keyString = TextUtil.translate("cube."+entry.getKey().id);
            uniquePresence.append(keyString).append("\n");

            val = entry.getIntValue();
            if(val < Integer.MIN_VALUE/2) {expended++;}
        }

        uniques = uniquePresence.toString();
        uniqueStatus = expended+"/"+all;
    }

    protected void evaluateThroughWorldCubeListIteration() {
        Int2IntMap facMap = new Int2IntLinkedOpenHashMap();
        CubeCategory2IntMap catMap = new CubeCategory2IntMap();

        CubeCategory cat;
        for(Cube cube : world.getAllPhysicalCubes()) {
            for(int f : cube.getOriginalFactions()) {
                facMap.put(f, facMap.get(f)+1);
            }

            cat = cube.category;
            catMap.put(cat, catMap.getInt(cat)+1);
        }

        facDominance = TextUtil.faction2IntMapToPrettyString(facMap);
        catDominance = catMap.toPrettyString();
    }

    protected void evaluateThroughWeightsIteration() {
        CubeCategory2IntMap lowest = new CubeCategory2IntMap();
        lowest.defaultReturnValue(Integer.MAX_VALUE);
        CubeCategory2IntMap highest = new CubeCategory2IntMap();
        highest.defaultReturnValue(Integer.MIN_VALUE);

        for(int weightVal : world.getWeightMapTerrain().values()) {
            if(weightVal < lowest.getInt(CubeCategory.TERRAIN)) {lowest.put(CubeCategory.TERRAIN, weightVal);}
            if(weightVal > highest.getInt(CubeCategory.TERRAIN)) {highest.put(CubeCategory.TERRAIN, weightVal);}
        }
        for(int weightVal : world.getWeightMapFeature().values()) {
            if(weightVal < lowest.getInt(CubeCategory.FEATURE)) {lowest.put(CubeCategory.FEATURE, weightVal);}
            if(weightVal > highest.getInt(CubeCategory.FEATURE)) {highest.put(CubeCategory.FEATURE, weightVal);}
        }
        for(int weightVal : world.getWeightMapVolatile().values()) {
            if(weightVal < lowest.getInt(CubeCategory.VOLATILE)) {lowest.put(CubeCategory.VOLATILE, weightVal);}
            if(weightVal > highest.getInt(CubeCategory.VOLATILE)) {highest.put(CubeCategory.VOLATILE, weightVal);}
        }
        for(int weightVal : world.getWeightMapUnique().values()) {
            if(weightVal < lowest.getInt(CubeCategory.UNIQUE)) {lowest.put(CubeCategory.UNIQUE, weightVal);}
            if(weightVal > highest.getInt(CubeCategory.UNIQUE)) {highest.put(CubeCategory.UNIQUE, weightVal);}
        }

        lowestWeights = lowest.toPrettyString();
        highestWeights = highest.toPrettyString();

        CubeCategory2IntMap totals = new CubeCategory2IntMap();
        totals.put(CubeCategory.TERRAIN, world.getTotalCubeWeightTerrain());
        totals.put(CubeCategory.FEATURE, world.getTotalCubeWeightFeature());
        totals.put(CubeCategory.VOLATILE, world.getTotalCubeWeightVolatile());
        totals.put(CubeCategory.UNIQUE, world.getTotalCubeWeightUnique());

        totalWeights = totals.toPrettyString();
    }

    public void evaluateFragments() {
        Rock rock = new Rock(); //Rock for emotional support.

        List<int[]> fragArrays = world.players.values().stream().map(p->p.player.fragments).toList();
        int[] sums = new int[new Rock().fragments.length];
        for(int[] ints : fragArrays) {
            for(int i = 0; i < ints.length; i++) {
                sums[i] += ints[i];
            }
        }
        rock.setFragments(sums);
        fragments = rock.fragmentsToString(false);
    }

    public String copyStats() {
        StringBuilder strBuilder = new StringBuilder();

        String optionName;
        String current;
        List<String> lines;
        short longestLine;
        int formatLength;
        for(int i = 0; i < statStrings.size(); i++) {
            optionName = TextUtil.translate(options.get(i+2).textKey);
            strBuilder.append(optionName);

            current = statStrings.get(i);
            if(current.isBlank()) {current = "N/A";}
            lines = new ArrayList<>(current.lines().toList());
            longestLine = (short)lines.stream().max(Comparator.comparingInt(String::length)).get().length();

            //First line contains option name so is special.
            formatLength = longestLine+8;
            strBuilder.append(String.format("%"+formatLength+"s\n", lines.get(0)));
            //Rest of the lines (if any).
            for(int line = 1; line < lines.size(); line++) {
                formatLength = optionName.length()+longestLine+8;
                strBuilder.append(String.format("%"+formatLength+"s\n", lines.get(line)));
            }
            strBuilder.append("\n\n");
        }

        return strBuilder.toString();
    }
}
