package it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common;

import it.uniroma2.partyflow.app_controllers.SignUpController;
import it.uniroma2.partyflow.beans.UserBean;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerCLIError;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.exceptions.uiexception.InvalidFieldFormatException;
import it.uniroma2.partyflow.exceptions.uiexception.RequiredFieldException;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.launchers.CLIApplication;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;
import it.uniroma2.partyflow.utilities.console.ConsoleReader;
import it.uniroma2.partyflow.utilities.navigators.CLINavigatorSingleton;

import java.util.Locale;

/**
 * Graphic controller responsible for managing the CLI registration interface.
 *
 * <p>Displays the registration menu, collects user data, and populates
 * a UserBean whose setters perform syntactic checks.
 * Delegates account creation to SignUpController.</p>
 *
 * <p>Manages navigation to the appropriate home page after successful
 * registration and delegates the display of error messages
 * to HandlerCLIError.</p>
 */


public class SignUpGraphicControllerCLI implements GraphicControllerCLI {
    private static final String SELECTION_CHOICE = "Choice";
    private final ConsolePrinter printer = ConsolePrinter.getInstance();
    private final ConsoleReader consoleReader = ConsoleReader.getInstance();


    private static final CLINavigatorSingleton cliNavigatorSingleton =  CLINavigatorSingleton.getInstance();
    private static final CLIApplication cliApplication =  CLIApplication.getInstance();

    /**
     * Displays the CLI registration menu and processes the user's input.
     *
     * <p>Delegates the display of error messages related to invalid
     * menu choices to HandlerCLIError.</p>
     */
    @Override
    public void execute() {
            try {
                printer.println();
                printer.println("=== PARTYFLOW - SIGN UP ===");
                printer.println("1 - Sign up");
                printer.println("0 - Exit");

                String choice = this.readField(SELECTION_CHOICE);

                switch (choice) {
                    case "1" -> this.createAccount();

                    case "0" -> this.exit();

                    default -> throw new ApplicationException("Invalid choice");
                }

            } catch (ApplicationException e) {
                HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
                handlerCLIError.errorMessage(e.getMessage());
            }

    }



    /**
     * Displays a prompt for the specified field and reads the user's input
     * from the standard input stream.
     *
     * @param field the name of the field to display
     * @return the value entered by the user
     */

    private String readField(String field) {
        printer.println(field + ": ");
        return consoleReader.readLine();
    }


    /**
     * Displays a password field prompt and reads the user's password,
     * hiding the entered characters when a system console is available.
     *
     * @return the password entered by the user
     */
    private String readPasswordField() {
        printer.println("Password: ");
        return consoleReader.readPassword();
    }



    /**
     * Displays the available gender options and maps the user's
     * selection to the corresponding Gender enum constant.
     *
     * @return the selected gender, or null if the choice is invalid
     */

    private Gender obtainSelectedGender() {
        printer.println();
        printer.println("Gender:");
        printer.println("1 - Male");
        printer.println("2 - Female");
        printer.println("3 - Prefer not to say");

        String choice = this.readField(SELECTION_CHOICE);

        return switch (choice) {
            case "1" -> Gender.MALE;
            case "2" -> Gender.FEMALE;
            case "3" -> Gender.PNTS;
            default -> null;
        };
    }


    /**
     * Displays the available account types and maps the user's
     * selection to the corresponding AccountType enum constant.
     *
     * @return the selected account type, or null if the choice is invalid
     */

    private AccountType obtainSelectedAccountType() {
        printer.println();
        printer.println("Account type:");
        printer.println("1 - Participant");
        printer.println("2 - Party Planner");

        String choice = this.readField(SELECTION_CHOICE);

        return switch (choice) {
            case "1" -> AccountType.PARTICIPANT;
            case "2" -> AccountType.PARTY_PLANNER;
            default -> null;
        };
    }


    /**
     * Handles the account creation request.
     *
     * <p>Collects user data and populates a UserBean,
     * whose setters perform syntactic checks.</p>
     *
     * <p>Delegates account creation to SignUpController and navigation
     * to the appropriate home page to CLINavigatorSingleton.</p>
     *
     * <p>Handles missing mandatory fields, invalid field formats,
     * and application errors by delegating the display of error
     * messages to HandlerCLIError.</p>
     *
     */

    private void createAccount(){
        try{
            // 1) create the bean where the user data will be stored
            UserBean signUpBean = new UserBean( readField("Name"),readField("Surname"),
                    readField("Date of birth (" + CommonDefinitions.DATA_FORMAT_EXTERNAL.toUpperCase(Locale.ROOT) + ")"), readField("Email"),
                    readPasswordField(), this.obtainSelectedGender(), this.obtainSelectedAccountType() );
            //---------------------------------------------

            // 2) Pass the UserBean to the application controller
            SignUpController signUpController =
                    new SignUpController();

            signUpController.createAccount(signUpBean);
            //---------------------------------------------

            // 3) show the right homepage
            cliNavigatorSingleton.goToHomePage(signUpBean.getAccountType());
            //---------------------------------------------

        }

        catch (RequiredFieldException e) {
            /*
             * Handles missing required fields.
             * Delegates the error message to the CLI error handler.
             */

            HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
            handlerCLIError.printRequiredFieldError(e.getField());
        }

        catch (InvalidFieldFormatException e) {
            /*
             * Handles invalid field formats.
             * Delegates the exception message to the CLI error handler.
             */

            HandlerCLIError handlerCLIError =
                    HandlerCLIError.getInstance();

            handlerCLIError.errorMessage(e.getMessage());

            printer.println();
            printer.println("Please try again.");
            printer.println();
        }

        catch (ApplicationException e){
            HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
            handlerCLIError.errorMessage(e.getMessage());
        }

    }

    /**
     * Requests the termination of the CLI application by stopping
     * allowing resources to be released
     * during shutdown.
     */

    private void exit(){
        cliApplication.stop();
    }
}

