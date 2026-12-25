import debris.VanillaRegisters;
import debris.cube.CubeRegistry;
import debris.option.DebugSettings;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

public abstract class GameTester {
    public final Logger LOGGER = LogManager.getRootLogger();

    public GameTester() {
        Configurator.setAllLevels(LOGGER.getName(), DebugSettings.DEBUG_LOGGING_ENABLED? Level.DEBUG:Level.INFO);

        if(CubeRegistry.getRegistry().getRegistryItems().isEmpty()) {
            VanillaRegisters.doRegisters();
        }
    }
}