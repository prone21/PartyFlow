package it.uniroma2.partyflow.graphic_controllers.cli.pp_graphic_controllers;

import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerCLIError;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common.NavigationBarGraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;
import it.uniroma2.partyflow.utilities.console.ConsoleReader;
import it.uniroma2.partyflow.utilities.navigators.CLINavigatorSingleton;


/**
 * Graphic controller responsible for managing the Party Planner CLI home page.
 *
 * <p>Displays the available Party Planner operations</p>
 *
 * <p>Manages navigation between CLI menus by instantiating
 * and executing the corresponding graphic controllers</p>
 *
 * <p>Handles invalid menu choices through HandlerCLIError.</p>
 */


public class PpHomePageGraphicControllerCLI implements GraphicControllerCLI {
    private final ConsolePrinter printer = ConsolePrinter.getInstance();
    private final ConsoleReader consoleReader = ConsoleReader.getInstance();

    private static final CLINavigatorSingleton cliNavigatorSingleton =  CLINavigatorSingleton.getInstance();

    /**
     * Displays the Party Planner home menu and processes a user choice.
     *
     * <p>Handles Party Planner-specific operations and delegates common
     * navigation options to the navigation bar graphic controller.</p>
     *
     * <p>Invalid choices are reported through HandlerCLIError
     * when neither the home menu nor the navigation bar can handle them.</p>
     */
    @Override
    public void execute() {
            try {
                printer.println();
                printer.println("=== PARTYFLOW - PARTY PLANNER HOME ===");
                // -------------- main fun -------------------
                printer.println("1 - Create Hangout");
                printer.println("2 - My Events");
                printer.println("3 - Create Public Event");
                // -------------------------------------------

                // ------------- navigation bar -----------------
                NavigationBarGraphicControllerCLI navigationBarGraphicControllerCLI = new NavigationBarGraphicControllerCLI(4);
                cliNavigatorSingleton.goToView(navigationBarGraphicControllerCLI);
                // -------------------------------------------


                printer.println("Choice: ");
                String choice = consoleReader.readLine();

                switch (choice) {
                    case "1" -> this.createHangout();
                    case "2" -> this.myEvents();
                    case "3" -> this.createPublicEvent();
                    default -> {
                        if( !navigationBarGraphicControllerCLI.handleChoice(choice) ){
                            throw new ApplicationException("Invalid choice");
                        }
                    }
                }
            }
            catch (ApplicationException e) {
                HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
                handlerCLIError.errorMessage(e.getMessage());
            }
    }

    /**
     * Handles the user's request to create a new hangout.
     */
    private void createHangout() {
        printer.println(
                "'Create Hangout' feature is not implemented yet."
        );
    }

    /**
     * Navigates to the My Events CLI page.
     *
     * <p>Instantiates and executes MyEventsGraphicControllerCLI,
     * allowing the Party Planner to access their events.</p>
     */
    private void myEvents() {
        // TODO da aggiornare con il meccanismo dell'interfaccia nuovo
        MyEventsGraphicControllerCLI myEventsGraphicControllerCLI = new MyEventsGraphicControllerCLI();
        printer.println();
        myEventsGraphicControllerCLI.execute();
    }

    /**
     * Handles the user's request to create a new public event.
     */
    private void createPublicEvent() {
        printer.println(
                "'Create Public Event' feature is not implemented yet."
        );
    }

}
