package debris.command.content;

import debris.Game;
import debris.command.Command;
import debris.command.ParameterAction;
import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.world.CreationType;
import debris.world.World;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;

public class FillCommand extends Command {

    public FillCommand() {
        super("fill", (cmd, game, world) -> {
                    long clientId = game == null ? 0 : game.getSettings().clientId;
                    String id = cmd.customStringData.get("id");
                    boolean preserveFaction = cmd.customData.containsKey("preserve-faction");
                    boolean loud = cmd.customData.containsKey("loud");
                    short start = (short)cmd.customData.getDouble("start");
                    short end = (short)cmd.customData.getDouble("end");
                    short count = (short)Math.max(1,cmd.customData.getDouble("count"));
                    double chance = cmd.customData.getDouble("chance")/100;
                    if(chance == 0) {chance = 1;}

                    //Error logging and corrections
                    if(id == null) {
                        //Warning logged in parameter, so no need to repeat it.
                        return false;
                    }

                    Cube testCube = CubeRegistry.getRegistry().fromId(id);
                    if(testCube == null) {
                        LOGGER.warn("Command `{}` received an invalid cube id!", cmd.id);
                        return false;
                    }
                    if(start > end) {
                        short temp = start;
                        start = end;
                        end = temp;
                    }

                    //Actually spawning the cubes.
                    for(int i = start*world.area; i < (end+1)*world.area; i++) {
                        for(int c = 0; c < count; c++) {
                            if(Math.random() > chance) {continue;}
                            testCube = CubeRegistry.getRegistry().fromId(id);
                            if(!preserveFaction) {
                                assert testCube != null;
                                testCube.eraseFactionData();
                            }
                            world.createCube(testCube, i, !loud, world.worldCube, CreationType.WORLD);
                        }
                    }
                    return true;
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` received --id parameter but no cube was specified!", cmd.id);
                            return false;
                        } else {
                            String id = values.get(0);
                            cmd.customStringData.put("id", id);
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "id";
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
                        cmd.customData.put("preserve-faction", 1);
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "preserve-faction";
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
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` received --count parameter but no value was specified!", cmd.id);
                            return false;
                        } else if (values.size() > 1) {
                            LOGGER.warn("Command `{}` received too many values ({}>1) for --count parameter!", cmd.id, values.size());
                            return false;
                        } else {
                            short count = Short.parseShort(values.get(0));
                            try {
                                if(count > world.MAXIMUM_4D) {
                                    throw new NumberFormatException();
                                } else {cmd.customData.put("count", count);}
                            } catch(NumberFormatException e) {
                                LOGGER.warn("Command `{}` received a value for --count ({}) outside the MAXIMUM_4D or short limit ({})!",
                                        cmd.id,
                                        count,
                                        Math.min(Short.MAX_VALUE,world.MAXIMUM_4D));
                                return false;
                            }
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "count";
                    }
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` received --chance parameter but no value was specified!", cmd.id);
                            return false;
                        } else if (values.size() > 1) {
                            LOGGER.warn("Command `{}` received too many values ({}>1) for --chance parameter!", cmd.id, values.size());
                            return false;
                        } else {
                            double chance = Double.parseDouble(values.get(0));
                            try {
                                if(chance > 100 || chance < 0) {
                                    throw new NumberFormatException();
                                } else {cmd.customData.put("chance", chance);}
                            } catch(NumberFormatException e) {
                                LOGGER.warn("Command `{}` received a value for --count ({}) outside 0 or 100 ({})!",
                                        cmd.id,
                                        chance,
                                        Math.min(Short.MAX_VALUE,world.MAXIMUM_4D));
                                return false;
                            }
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "chance";
                    }
                }
        );
    }

}
