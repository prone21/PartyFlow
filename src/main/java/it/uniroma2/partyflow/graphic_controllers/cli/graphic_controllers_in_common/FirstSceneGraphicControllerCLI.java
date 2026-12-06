package it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common;

import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerCLIError;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.launchers.CLIApplication;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;
import it.uniroma2.partyflow.utilities.console.ConsoleReader;
import it.uniroma2.partyflow.utilities.navigators.CLINavigatorSingleton;

import java.sql.ClientInfoStatus;


/**
 * Graphic controller responsible for managing the initial CLI menu.
 *
 * <p>Displays the available options, retrieves the user's input,
 * and delegates the execution of login and registration operations
 * to the corresponding graphic controllers.</p>
 *
 * <p>Handles invalid menu choices and allows the user to exit
 * the application.</p>
 */


public class FirstSceneGraphicControllerCLI implements GraphicControllerCLI {

    private final ConsoleReader consoleReader = ConsoleReader.getInstance();
    private final ConsolePrinter printer = ConsolePrinter.getInstance();

    private static final CLINavigatorSingleton cliNavigatorSingleton =  CLINavigatorSingleton.getInstance();
    private static final CLIApplication cliApplication =  CLIApplication.getInstance();

    /**
     * Displays the initial CLI menu and processes the user's input.
     *
     * <p>Delegates the display of error messages related to invalid
     * menu choices to HandlerCLIError.</p>
     */
    @Override
    public void execute() {
        try {
                printer.println();
                printer.println("===== PARTYFLOW =====");
                printer.println("1 - Log in");
                printer.println("2 - Sign up");
                printer.println("0 - Exit");
                printer.println("Choice: ");

                String choice = consoleReader.readLine();

                switch (choice) {

                    case "1":
                        this.login();
                        break;

                    case "2":
                        this.signUp();
                        break;

                    case "0":
                        this.exit();
                        break;

                    default:
                        throw new ApplicationException("Invalid choice");

                }
        }

        catch (ApplicationException e){
                HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
                handlerCLIError.errorMessage(e.getMessage());
        }
    }


    /**
     * Instantiates and executes the CLI login graphic controller
     * to start the authentication process.
     */

    private void login(){
        LoginGraphicControllerCLI loginController =
                new LoginGraphicControllerCLI();

        printer.println();
        cliNavigatorSingleton.goToView(loginController);
    }


    /**
     * Instantiates and executes the CLI sign-up graphic controller
     * to start the registration process.
     */

    private void signUp(){
        SignUpGraphicControllerCLI signUpController =
                new SignUpGraphicControllerCLI();

        printer.println();
        cliNavigatorSingleton.goToView(signUpController);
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