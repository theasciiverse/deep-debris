package debris;

import debris.option.DebugSettings;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

public final class Main {
    public static void main(String[] args) {
        Logger logger = LogManager.getRootLogger();
        //debris.log holds errors only, unless LOG_LEVEL asks for more.
        Configurator.setAllLevels(logger.getName(), DebugSettings.DEBUG_LOGGING_ENABLED ? Level.DEBUG :
                Level.toLevel(System.getenv("LOG_LEVEL"), Level.ERROR));

        VanillaRegisters.doRegisters();
        try {
            new Game();
        } catch(Exception e) { //Log stacktrace if game crashes.
            StringBuilder stackTrace = new StringBuilder(e.toString()).append("\n");
            StackTraceElement[] trace = e.getStackTrace();

            for(StackTraceElement traceElement : trace) {
                stackTrace.append("\tat ").append(traceElement).append("\n");
            }

            for(Throwable se : e.getSuppressed()) {
                stackTrace.append(se);
            }
            stackTrace.append("\n");

            Throwable cause = e.getCause();
            if(cause != null) {
                stackTrace.append(cause);
            }

            logger.error(stackTrace.toString());

            //Give the terminal back.
            try {
                if(Game.getInstance() != null && Game.getInstance().getWindow() != null) {Game.getInstance().getWindow().close();}
            } catch(Exception e2) {logger.error(e2.toString());}
            System.err.println("Deep Debris crashed: "+e+"\nThe details are in "+new java.io.File("debris.log").getAbsolutePath());
            System.exit(1);
        }
    }
}
