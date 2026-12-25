package debris.command.content;

import debris.Game;
import debris.command.Command;
import debris.command.ParameterAction;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.CubeRegistry;
import debris.world.World;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RevealCommand extends Command {

    public RevealCommand() {
        super("reveal", (cmd, game, world) -> {
                    switch((int)cmd.customData.getDouble("scope")) {
                        case 0: //Did not define scope.
                            LOGGER.warn("Command `{}` does not define scope using parameter `--scope`!", cmd.id);
                            return false;
                        case 1: //All
                            if(cmd.customData.getDouble("all") == 1) {
                                world.craftable.addAll(CubeRegistry.getRegistry().getRegistryItems().stream().map(o -> o.id).toList());
                            } else {
                                world.craftable.addAll(CubeRegistry.getRegistry().getRegistryItems().stream()
                                        .filter(c -> c.category != CubeCategory.TOKEN && c.category != CubeCategory.UNIQUE)
                                        .map(o -> o.id).toList());
                            }
                            break;
                        case 2: //World
                            Set<Cube> toImport = new HashSet<>();
                            toImport.addAll(world.getWeightMapTerrain().keySet());
                            toImport.addAll(world.getWeightMapFeature().keySet());
                            toImport.addAll(world.getWeightMapVolatile().keySet());
                            if(cmd.customData.getDouble("all") == 1) { //If importing all cubes regardless of validity. Default is not to do this.
                                toImport.addAll(world.getWeightMapUnique().keySet());
                            }
                            world.craftable.addAll(toImport.stream().map(o -> o.id).toList());
                            break;
                        case 3: //Specific
                            String target = cmd.customStringData.get("specific_cube");
                            if(target == null) {
                                //Warning logged in parameter, so no need to repeat it.
                                return false;
                            }

                            Cube toReveal = CubeRegistry.getRegistry().fromId(target);
                            if(toReveal == null) {
                                LOGGER.warn("Command `{}` received an invalid cube id for scope 3 (specific)!", cmd.id);
                                return false;
                            }
                            world.craftable.add(target);
                            break;
                        default:
                            LOGGER.warn("Command `{}` defines --scope but range is not within 1-3", cmd.id);
                            return false;
                    }
                    return true;
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        if(values.isEmpty()) {
                            LOGGER.warn("Command `{}` defines --scope but a value of 1-3 was not specified!", cmd.id);
                            return false;
                        }
                        switch(values.get(0)) {
                            case "1", "all":
                                cmd.customData.put("scope", 1);
                                break;
                            case "2", "world":
                                cmd.customData.put("scope", 2);
                                break;
                            case "3", "specific":
                                cmd.customData.put("scope", 3);
                                if(values.isEmpty()) {
                                    LOGGER.warn("Command `{}` received scope 3 (specific) but no cube was specified!", cmd.id);
                                    return false;
                                } else {
                                    String id = values.get(1);
                                    cmd.customStringData.put("specific_cube", id);
                                }
                                break;
                        }
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "scope";
                    }
                }, new ParameterAction() {
                    @Override
                    public boolean onTrigger(Command cmd, List<String> values, @Nullable Game game, World world) {
                        cmd.customData.put("all", 1);
                        return true;
                    }

                    @Override
                    public String getName() {
                        return "all";
                    }
                }
        );
    }

}
