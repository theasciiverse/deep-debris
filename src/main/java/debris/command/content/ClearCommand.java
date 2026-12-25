package debris.command.content;

import debris.Game;
import debris.command.Command;
import debris.command.ParameterAction;
import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.ability.AbilityMethods;
import debris.world.CreationType;
import debris.world.World;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ClearCommand extends Command {

    public ClearCommand() {
        super("clear", (cmd, game, world) -> {
                    long clientId = game == null ? 0 : game.getSettings().clientId;

                    List<String> ids = new ArrayList<>();
                    List<String> safetyIds = new ArrayList<>(List.of("player", "tether_core"));

                    Cube testCube;
                    String tempId;
                    for(int i = 0; i < cmd.customData.getDouble("id-count"); i++) {
                        tempId = cmd.customStringData.get("id"+i);
                        testCube = CubeRegistry.getRegistry().fromId(tempId); //Test if this is a real cube.
                        if(testCube != null) {
                            ids.add(tempId);
                        } else {
                            LOGGER.warn("Command `{}` received an invalid cube id {}!", cmd.id, tempId);
                            return false;
                        }
                    }
                    boolean all = ids.isEmpty();

                    boolean loud = cmd.customData.containsKey("loud");
                    short start = (short)cmd.customData.getDouble("start");
                    short end = (short)cmd.customData.getDouble("end");
                    boolean unsafe = cmd.customData.containsKey("unsafe");

                    if(start > end) {
                        short temp = start;
                        start = end;
                        end = temp;
                    }

                    //Get the relevant cubes that should be id-checked.
                    List<Cube> toCheck = new ArrayList<>();
                    for(int i = start; i < (end+1); i++) {
                        toCheck.addAll(AbilityMethods.extractCubesFromCubeLists(AbilityMethods.getCubeListsAtLayer(world, i)));
                    }

                    //Actually check and do the exiling.
                    if(all) { //All cubes are exiled if no id values are specified.
                        for(Cube cube : toCheck) {
                            if(unsafe || !safetyIds.contains(cube.id)) {
                                world.killCube(cube, world.worldCube, !loud);
                            }
                        }
                    } else {
                        for(Cube cube : toCheck) {
                            if(ids.contains(cube.id)) {
                                world.killCube(cube, world.worldCube, !loud);
                            }
                        }
                    }

                    return true;
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` received --ids parameter but no cubes were specified!", cmd.id);
                            return false;
                        } else {
                            int i = 0;
                            for(String val : values) {
                                cmd.customStringData.put("id"+i,val);
                                i++;
                            }
                            cmd.customData.put("id-count", i);
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "ids";
                    }
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` received --range parameter but no value was specified!", cmd.id);
                            return false;
                        } else if (values.size() > 2) {
                            LOGGER.warn("Command `{}` received too many values ({}>2) for --range parameter!", cmd.id, values.size());
                            return false;
                        } else {
                            String start = values.get(0);
                            String end = values.get(0);
                            try {
                                cmd.customData.put("start", Short.parseShort(start));

                                if(values.size() > 1) { //End only gets its own value if its specified.
                                    end = values.get(1);
                                }
                                cmd.customData.put("end", Short.parseShort(end));
                            } catch(NumberFormatException e) {
                                LOGGER.warn("Command `{}` received a value for --range ({}, {}) outside the short limit!", cmd.id, start, end);
                                return false;
                            }
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "range";
                    }
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        cmd.customData.put("loud", 1);
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "loud";
                    }
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        cmd.customData.put("unsafe", 1);
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "unsafe";
                    }
                }
        );
    }

}
