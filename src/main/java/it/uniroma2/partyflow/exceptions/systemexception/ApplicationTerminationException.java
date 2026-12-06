package it.uniroma2.partyflow.exceptions.systemexception;


/**
 * Unchecked exception used to interrupt the application execution
 * flow when an unrecoverable fatal error occurs.
 *
 * <p>Thrown by the terminateApplication() method of the active
 * UI error handler after requesting application termination.</p>
 *
 * <p>In the CLI application, the execution loop is stopped and
 * the exception propagates to CLIApplication.launch(), where
 * resource cleanup is performed in the finally block.</p>
 *
 * <p>In the GUI application, the exception interrupts the current
 * execution flow after Platform.exit() requests the shutdown
 * of the JavaFX runtime. Resource cleanup is performed by
 * GUIApplication.stop().</p>
 *
 * <p>Extending RuntimeException allows the exception to propagate
 * without requiring explicit throws declarations in intermediate
 * methods.</p>
 */

public class ApplicationTerminationException extends RuntimeException {
    public ApplicationTerminationException() {
        super("Application terminated due to a fatal error.");
    }
}
