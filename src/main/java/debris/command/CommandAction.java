package debris.command;

import debris.Game;
import debris.world.World;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface CommandAction {
    boolean onTrigger(Command command, @Nullable Game game, World world);
}
