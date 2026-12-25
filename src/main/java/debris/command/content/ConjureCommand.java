package debris.command.content;

import debris.Game;
import debris.command.Command;
import debris.command.ParameterAction;
import debris.world.World;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Arrays;
import java.util.List;

public class ConjureCommand extends Command {

    public ConjureCommand() {
        super("conjure", (cmd, game, world) -> {
                    int type = (int)cmd.customData.getDouble("type");
                    int adjustment = (int)cmd.customData.getDouble("frag_value");
                    int[] fragments = world.playerFromId(world.getClientId()).fragments;
                    switch((int)cmd.customData.getDouble("action")) {
                        case 0:
                            LOGGER.warn("Command `{}` does not define action using parameters `--set` or `--add`!", cmd.id);
                            break;
                        case 1: //Set
                            if(type == 0) {
                                Arrays.fill(fragments, adjustment);
                            } else {
                                fragments[type] = adjustment;
                            }
                            break;
                        case 2: //Add
                            if(type == 0) {
                                for(int i = 0; i < fragments.length; i++) {
                                    fragments[i] += adjustment;
                                }
                            } else {
                                fragments[type] += adjustment;
                            }
                            break;
                        default:
                            LOGGER.warn("Command `{}` received an unidentified non-user error.", cmd.id);
                            break;
                    }
                    return true;
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` defined `--type` but no value was provided!", cmd.id);
                            return false;
                        } else {
                            int val = -1;
                            val = switch(values.get(0)) {
                                case "1", "r", "resource" -> 0;
                                case "2", "s", "struct" -> 1;
                                case "3", "l", "life" -> 2;
                                case "4", "e", "energy" -> 3;
                                case "5", "m", "mind" -> 4;
                                case "6", "c", "chaos" -> 5;
                                default -> val;
                            };
                            if(val == -1) {
                                LOGGER.warn("Command `{}` defined an invalid value (`{}`) for `--type` parameter.", cmd.id, values.get(0));
                                return false;
                            } else {
                                cmd.customData.put("type", val);
                            }
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "type";
                    }
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        cmd.customData.put("action", 1);
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` defined `--set` but no value was provided!", cmd.id);
                            return false;
                        } else {
                            cmd.customData.put("frag_value", Double.parseDouble(values.get(0)));
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "set";
                    }
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        cmd.customData.put("action", 2);
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` defined `--add` but no value was provided!", cmd.id);
                            return false;
                        } else {
                            cmd.customData.put("frag_value", Double.parseDouble(values.get(0)));
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "add";
                    }
                }
        );
    }

}
