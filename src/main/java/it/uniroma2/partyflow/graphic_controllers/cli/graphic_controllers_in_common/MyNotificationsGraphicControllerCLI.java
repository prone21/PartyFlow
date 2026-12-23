package it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common;

import it.uniroma2.partyflow.app_controllers.ManagePPHangoutNotificationController;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerCLIError;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;
import it.uniroma2.partyflow.utilities.console.ConsoleReader;
import it.uniroma2.partyflow.utilities.navigators.CLINavigatorSingleton;

public class MyNotificationsGraphicControllerCLI{}

/*
public class MyNotificationsGraphicControllerCLI implements GraphicControllerCLI {
    private final ConsolePrinter printer = ConsolePrinter.getInstance();
    private final ConsoleReader consoleReader = ConsoleReader.getInstance();

    private static final CLINavigatorSingleton cliNavigatorSingleton =  CLINavigatorSingleton.getInstance();
    /**
     * Displays the notifications menu and processes user input.
     *
     * <p>Delegates common navigation options to the navigation
     * bar graphic controller and reports invalid choices
     * through HandlerCLIError.</p>

    @Override
    public void execute() {
        try {
            printer.println();
            printer.println("=== PARTYFLOW - MY NOTIFICATIONS ===");

            // ------------- main fun --------------------
            printer.println("1 - Hangouts ("
                    + this.getHangoutNotifications() + ")");
            printer.println("2 - Public Events (0)");
            // -------------------------------------------

            // ------------- navigation bar ---------------
            NavigationBarGraphicControllerCLI navigationBarGraphicControllerCLI =
                    new NavigationBarGraphicControllerCLI(3);

            cliNavigatorSingleton.goToView(navigationBarGraphicControllerCLI);
            // -------------------------------------------

            printer.println("Choice: ");
            String choice = consoleReader.readLine();

            switch (choice) {
                case "1" -> this.viewHangoutNotifications();

                case "2" -> this.viewPublicEventNotifications();

                default -> {
                    if (!navigationBarGraphicControllerCLI.handleChoice(choice)) {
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

    private String getHangoutNotifications() {
        try {
            //REVIEW devo consentire le cose anche per il participant
            ManagePPHangoutNotificationController managePPHangoutNotificationController =
                    new ManagePPHangoutNotificationController();

            return managePPHangoutNotificationController
                    .numOfDanglingHangoutNotifications();
        }
        catch (ApplicationException e) {
            HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
            handlerCLIError.errorMessage(e.getMessage());

            return "N/A";
        }
    }


    private void viewHangoutNotifications() {
        // TODO implement navigation to hangout notification pages
        printer.println("'Hangout Notifications' feature is not implemented yet.");
    }

    /**
     * Handles the user's request to view public event notifications.

    private void viewPublicEventNotifications() {
        printer.println("'Public Event Notifications' feature is not implemented yet.");
    }
}


 */