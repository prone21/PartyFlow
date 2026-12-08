package it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common;

import it.uniroma2.partyflow.app_controllers.ManageProfileController;
import it.uniroma2.partyflow.beans.UserBean;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerCLIError;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.exceptions.uiexception.InvalidFieldFormatException;
import it.uniroma2.partyflow.exceptions.uiexception.RequiredFieldException;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.launchers.CLIApplication;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;
import it.uniroma2.partyflow.utilities.console.ConsoleReader;
import it.uniroma2.partyflow.utilities.navigators.CLINavigatorSingleton;

/**
 * Graphic controller responsible for managing the CLI user profile.
 *
 * <p>Retrieves and displays the authenticated user's personal information
 * through ProfileController.</p>
 *
 * <p>Handles user input and navigation between CLI menus,
 * and delegates error reporting
 * to HandlerCLIError.</p>
 */

public class ProfileGraphicControllerCLI implements GraphicControllerCLI {
    private final ConsolePrinter printer = ConsolePrinter.getInstance();
    private final ConsoleReader consoleReader = ConsoleReader.getInstance();

    private static final CLINavigatorSingleton cliNavigatorSingleton =  CLINavigatorSingleton.getInstance();
    private static final CLIApplication cliApplication =  CLIApplication.getInstance();
    private final ManageProfileController manageProfileController = new ManageProfileController();

    /**
     * Displays the authenticated user's profile and processes user input.
     *
     * <p>Provides options for editing the profile, changing the password,
     * logging out, and displaying personal information.</p>
     *
     * <p>Includes the common navigation bar.</p>
     *
     * <p>Reports invalid user choices through HandlerCLIError.</p>
     */

    public void execute() {
        // -------show my profile information------
        printer.println();
        printer.println("=== PARTYFLOW - MY PROFILE ===");
        this.showProfile();
        // ----------------------------------------

            try {
                printer.println();
                printer.println("1 - Edit Profile");
                printer.println("2 - Change Password");
                printer.println("3 - Log out");
                printer.println("4 - Show Profile");

                // ------------- navigation bar -----------------
                NavigationBarGraphicControllerCLI navigationBarGraphicControllerCLI = new NavigationBarGraphicControllerCLI(5);
                cliNavigatorSingleton.goToView(navigationBarGraphicControllerCLI);
                // -------------------------------------------

                printer.println("Choice: ");
                String choice = consoleReader.readLine();

                switch (choice) {
                    case "1" -> this.editProfile();

                    case "2" -> this.changePassword();

                    // go to FirstPageCli
                    case "3" -> this.logOut();

                    case "4" -> this.showProfile();

                    default -> throw new ApplicationException("Invalid choice");
                }
            }

            catch (ApplicationException e) {
                HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
                handlerCLIError.errorMessage(e.getMessage());
            }
    }

    /**
     * Retrieves and displays the authenticated user's personal information.
     *
     * <p>Delegates profile retrieval to ProfileController and prints
     * the user's name, surname, email, date of birth, gender,
     * and account type.</p>
     *
     * <p>Handles application errors through HandlerCLIError.
     * Invalid or missing data retrieved from the persistence layer
     * is logged through HandlerSystemError, while a generic error
     * message is displayed to the user.</p>
     */
    private void showProfile()  {
        try{
            UserBean user = this.manageProfileController.retriveProfile();

            printer.println();
            printer.println("--- PERSONAL INFORMATION ---");
            printer.println("Name: " + user.getName());
            printer.println("Surname: " + user.getSurname());
            printer.println("Email: " + user.getEmail());
            printer.println("Date of birth: " + user.getDateOfBirth());
            printer.println("Gender: " + user.getGender());
            printer.println("Account type: " + user.getAccountType());
        }
        catch (ApplicationException e) {
            HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
            handlerCLIError.errorMessage(e.getMessage());
        }
        catch (RequiredFieldException | InvalidFieldFormatException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to load profile due to invalid user data: "
                            + e.getMessage(), e
            );
            HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
            handlerCLIError.errorMessage(
                    "We couldn't load your profile due to an unexpected error. " +
                            "Please try again later.");
        }

    }

    /**
     * Handles the user's request to edit their profile.
     */
    private void editProfile() {
        printer.println("'Edit Profile' feature is not implemented yet.");
    }

    /**
     * Handles the user's request to change their password.
     */
    private void changePassword() {
        printer.println("'Change Password' feature is not implemented yet.");
    }


    /**
     * Logs out the currently authenticated user.
     *
     * <p>Delegates session invalidation to ManageProfileController
     * and requests the termination of the CLI application.</p>
     */
    private void logOut() {
        this.manageProfileController.logOut();
        cliNavigatorSingleton.goToView(new FirstSceneGraphicControllerCLI());
    }
}

