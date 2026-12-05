package it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common;

import it.uniroma2.partyflow.utilities.console.ConsolePrinter;
import it.uniroma2.partyflow.utilities.console.ConsoleReader;

public class NavigationBarGraphicControllerCLI {
    private final ConsolePrinter printer = ConsolePrinter.getInstance();
    private final ConsoleReader consoleReader = ConsoleReader.getInstance();

    public void showMenu(int startIndex) {
        printer.println("------------------------------");
        printer.println(startIndex + " - Home");
        printer.println((startIndex + 1) + " - My Notifications");
        printer.println((startIndex + 2) + " - My Profile");
        printer.println("------------------------------");
    }

    public void goHome() {
    }

    public void goMyNotifications() {
    }

    public void goMyProfile() {

    }

}
