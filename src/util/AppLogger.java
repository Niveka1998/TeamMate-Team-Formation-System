
package util;

import java.util.logging.*;
import java.io.IOException;

public class AppLogger {
    private static java.util.logging.FileHandler fileHandler;

    static {
        try {
            // Create logs directory
            new java.io.File("logs").mkdirs();

            // Create file handler - USE FULL PATH
            fileHandler = new java.util.logging.FileHandler("logs/system.log", true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new SimpleFormatter());

            // Configure root logger to remove console output
            Logger rootLogger = Logger.getLogger("");
            rootLogger.setLevel(Level.ALL);

            // Remove all default handlers (console)
            for (Handler handler : rootLogger.getHandlers()) {
                rootLogger.removeHandler(handler);
            }

        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    // Get logger for specific class and attach file handler
    public static Logger getLogger(Class<?> clazz) {
        Logger logger = Logger.getLogger(clazz.getName());

        // Attach file handler if not already attached
        if (fileHandler != null) {
            boolean hasFileHandler = false;
            for (Handler handler : logger.getHandlers()) {
                if (handler instanceof java.util.logging.FileHandler) {  // FULLY QUALIFIED
                    hasFileHandler = true;
                    break;
                }
            }
            if (!hasFileHandler) {
                logger.addHandler(fileHandler);
            }
        }

        logger.setLevel(Level.ALL);
        logger.setUseParentHandlers(false); // Prevent console output

        return logger;
    }

    // Convenience methods (these use root logger)
    public static void info(String message) {
        Logger.getLogger("TeamMate").info(message);
    }

    public static void warning(String message) {
        Logger.getLogger("TeamMate").warning(message);
    }

    public static void severe(String message) {
        Logger.getLogger("TeamMate").severe(message);
    }

    public static void fine(String message) {
        Logger.getLogger("TeamMate").fine(message);
    }
}