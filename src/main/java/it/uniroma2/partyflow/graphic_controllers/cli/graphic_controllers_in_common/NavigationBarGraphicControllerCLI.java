package it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.p_graphic_controllers.PHomePageGraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.pp_graphic_controllers.PpHomePageGraphicControllerCLI;
import it.uniroma2.partyflow.utilities.UserSession;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;
import it.uniroma2.partyflow.utilities.navigators.CLINavigatorSingleton;


/**
 * Graphic controller responsible for displaying and managing
 * the common CLI navigation bar.
 *
 * <p>Provides reusable navigation options across CLI pages,
 * including Home, My Notifications, and My Profile.</p>
 *
 * <p>Supports dynamic menu numbering through a configurable
 * starting index and delegates page navigation to CLINavigatorSingleton.</p>
 */

public class NavigationBarGraphicControllerCLI implements GraphicControllerCLI {
    private final ConsolePrinter printer = ConsolePrinter.getInstance();
    private final int startIndex;

    private static final CLINavigatorSingleton cliNavigatorSingleton =  CLINavigatorSingleton.getInstance();

    public NavigationBarGraphicControllerCLI(int startIndex) {
        this.startIndex = startIndex;
    }

    /**
     * Displays the navigation bar options, numbering them
     * sequentially from the configured starting index.
     */
    @Override
    public void execute() {
        printer.println("------------------------------");
        printer.println(startIndex + " - Home");
        printer.println((startIndex + 1) + " - My Notifications");
        printer.println((startIndex + 2) + " - My Profile");
        printer.println("------------------------------");
    }

    /**
     * Processes the user's choice and executes the corresponding
     * navigation operation if it belongs to the navigation bar.
     *
     * @param choice the menu option selected by the user
     * @return true if the choice matches a navigation bar option,
     *         false otherwise
     */
    public boolean handleChoice(String choice) {
        if (choice.equals(String.valueOf(startIndex))) {
            this.goHome();
            return true;
        }

        /*
        if (choice.equals(String.valueOf(startIndex + 1))) {
            this.goMyNotifications();
            return true;
        }

         */

        if (choice.equals(String.valueOf(startIndex + 2))) {
            this.goMyProfile();
            return true;
        }

        return false;
    }

    /**
     * Navigates to the appropriate home page based on the account type
     * of the currently authenticated user.
     *
     * <p>Delegates navigation to the CLI navigator, selecting either
     * the Participant or the Party Planner home page.</p>
     *
     * <p>If an internal error occurs, it is logged and handled as
     * a fatal error through HandlerSystemError.</p>
     */
    private void goHome() {
        try {
            UserSession session = UserSession.getInstance();
            if (session.getUserAccountType() == AccountType.PARTICIPANT) {
                cliNavigatorSingleton.goToView(new PHomePageGraphicControllerCLI());
            }
            else if (session.getUserAccountType() == AccountType.PARTY_PLANNER) {
                cliNavigatorSingleton.goToView(new PpHomePageGraphicControllerCLI());
            }
        } catch (InternalException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError("Failed to navigate to the home page: " + e.getMessage(), e);

            handlerSystemError.handleFatalError(e);
        }
    }

    /*
    /**
     * Navigates to the My Notifications CLI page.
     *
     * <p>Instantiates and executes MyNotificationsGraphicControllerCLI
     * to display the user's notifications interface.</p>

    private void goMyNotifications() {
        MyNotificationsGraphicControllerCLI myNotificationsGraphicControllerCLI = new MyNotificationsGraphicControllerCLI();
        printer.println();
        cliNavigatorSingleton.goToView(myNotificationsGraphicControllerCLI);
    }

     */


    /**
     * Navigates to the My Profile CLI page.
     *
     * <p>Instantiates and executes ProfileGraphicControllerCLI,
     * allowing the authenticated Party Planner to access
     * their personal information and profile-related operations.</p>
     *
     */
    private void goMyProfile() {
        ProfileGraphicControllerCLI profileGraphicControllerCLI = new ProfileGraphicControllerCLI();
        printer.println();
        cliNavigatorSingleton.goToView(profileGraphicControllerCLI);

    }


}
