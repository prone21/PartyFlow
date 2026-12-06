package it.uniroma2.partyflow.graphic_controllers.cli.interfaces;

/**
 * Defines the common contract for CLI graphic controllers.
 *
 * <p>Allows CLI components to be executed through a common
 * interface, independently of their specific implementation.</p>
 */
public interface GraphicControllerCLI {
    /**
     * Executes the operations associated with the CLI component,
     * including content display and user input handling, where applicable.
     */
    void execute();
}
