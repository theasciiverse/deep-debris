package debris.command.content;

import debris.Game;
import debris.command.Command;
import debris.command.ParameterAction;
import debris.world.World;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;

public class XpCommand extends Command {

    public XpCommand() {
        super("xp", (cmd, game, world) -> {
                    long clientId = game == null ? 0 : game.getSettings().clientId;
                    switch((int)cmd.customData.getDouble("action")) {
                        case 0:
                            LOGGER.warn("Command `{}` does not define action using parameters `--set` or `--add`!", cmd.id);
                            break;
                        case 1: //Set
                            world.players.get(clientId).wisdom = (int)cmd.customData.getDouble("xp_value");
                            break;
                        case 2: //Add
                            int toAdd = (int)cmd.customData.getDouble("xp_value");
                            world.players.get(clientId).wisdom += toAdd;
                            world.wisdomTotal += toAdd;
                            break;
                        default:
                            LOGGER.warn("Command `{}` received an unidentified non-user error.", cmd.id);
                            break;
                    }
                    return true;
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        cmd.customData.put("action", 1);
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` defined `--set` but no value was provided!", cmd.id);
                            return false;
                        } else {
                            cmd.customData.put("xp_value", Double.parseDouble(values.get(0)));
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
                            double val = Double.parseDouble(values.get(0));
                            if(val > 0) {
                                cmd.customData.put("xp_value", val);
                            } else {
                                LOGGER.warn(
                                        "Command `{}` defined `--add` but the value was negative! Perhaps `--set` should be used instead?",
                                        cmd.id);
                                return false;
                            }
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
