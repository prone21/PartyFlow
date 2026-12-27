package it.uniroma2.partyflow.launchers;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.enums.PersistenceType;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.systemexception.ApplicationTerminationException;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common.FirstSceneGraphicControllerCLI;
import it.uniroma2.partyflow.utilities.configurators.PersistenceConfigurator;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;

/**
 * Entry point for the CLI application.
 *
 * <p>Manages the CLI application lifecycle, including startup,
 * execution, and resource cleanup during shutdown.</p>
 */

public class CLIApplication implements UIApplication {
    private final ConsolePrinter printer = ConsolePrinter.getInstance();
    private boolean endCLI = false; // a flag to terminate the application
    private GraphicControllerCLI currentGraphicControllerCLI; // the current graphic controller cli in execution

    // -----------------------------------------------------------------------------------
    /**
     * <p>Implements the Singleton pattern to ensure that all CLI
     * graphic controllers share the same application instance.</p>
     *
     * <p>This guarantees a consistent navigation state and
     * centralized management of the CLI lifecycle.</p>
     */
    private static CLIApplication instance = null;

    private CLIApplication(){
        HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
        handlerSystemError.logInfo("Using CLI user interface as specified in configUI.ini");
    }

    public static CLIApplication getInstance(){
        if(instance == null){
            instance = new CLIApplication();
        }
        return instance;
    }
    // -----------------------------------------------------------------------------------

    /**
     * Launches the CLI application and manages its lifecycle.
     *
     * <p>Handles application termination caused by fatal errors
     * and ensures that resources are released upon shutdown.</p>
     */
    @Override
    public void launch() {
        try {
            start();
        } catch (ApplicationTerminationException _) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logWarning(
                    "CLI application terminated due to a fatal error."
            );
        } finally {
            cleanup();
            printer.println("Goodbye!");
        }
    }

    /**
     * Initializes the CLI application with the first scene graphic
     * controller and starts the main execution loop.
     *
     * <p>Executes the current graphic controller at each iteration
     * until application termination is requested.</p>
     */
    public void start() {
        this.currentGraphicControllerCLI = new FirstSceneGraphicControllerCLI();
        while(!this.endCLI){
            this.currentGraphicControllerCLI.execute();
        }
    }

    /**
     * Requests the termination of the CLI application by setting
     * the termination flag and displaying a farewell message.
     *
     * <p>The execution loop terminates once the current graphic
     * controller completes its execution.</p>
     */
    public void stop() {
        this.endCLI = true;
    }

    /**
     * Updates the current CLI graphic controller.
     *
     * <p>The specified graphic controller will be executed during
     * the next iteration of the main execution loop.</p>
     *
     * @param currentGraphicControllerCLI the graphic controller
     *        associated with the destination CLI page
     */
    public void setCurrentGraphicControllerCLI(GraphicControllerCLI currentGraphicControllerCLI) {
        this.currentGraphicControllerCLI = currentGraphicControllerCLI;
    }


    /**
     * Performs cleanup: closes database connection if MySQL.
     */
    private void cleanup() {
        HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();

        try{
            PersistenceConfigurator pc = PersistenceConfigurator.getInstance();
            if(pc.getPersistenceType() == PersistenceType.MY_SQL){
                ConnectionFactory.closeConnection();
                handlerSystemError.logInfo("Database connection closed");
            }
        }

        catch (Exception e){
            handlerSystemError.logError("Error cleaning up", e);
        }

        handlerSystemError.logInfo("CLI application shutdown complete");
    }
}