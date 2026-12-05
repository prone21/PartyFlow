package it.uniroma2.partyflow.utilities.navigators;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Page;
import it.uniroma2.partyflow.graphic_controllers.cli.GraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.graphic_controllers_in_common.FirstSceneGraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.p_graphic_controllers.PHomePageGraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.pp_graphic_controllers.PpHomePageGraphicControllerCLI;
import it.uniroma2.partyflow.utilities.console.ConsolePrinter;

/**
 * Singleton responsible for managing navigation between CLI pages.
 *
 */

public class CLINavigatorSingleton {
    private static CLINavigatorSingleton instance;
    private static final ConsolePrinter printer = ConsolePrinter.getInstance();
    private static GraphicControllerCLI currentGraphicController;
    private static boolean ednCLI = false;

    private CLINavigatorSingleton(){}

    // Ensures a single instance
    public static CLINavigatorSingleton getInstance(){
        if(instance == null){
            instance = new CLINavigatorSingleton();
            currentGraphicController = new FirstSceneGraphicControllerCLI();
        }
        return instance;
    }

    public static void startCLI() {
        while(!ednCLI){
            currentGraphicController.execute();
            printer.println();
        }
    }

    public static void stopCLI() {
        ednCLI = true;
    }

    public static void setCurrentGraphicController(GraphicControllerCLI currentGraphicController) {
        CLINavigatorSingleton.currentGraphicController = currentGraphicController;
    }

    /**
     * Navigates to the appropriate CLI home page based on the user's account type.
     *
     * <p>Instantiates and executes the corresponding graphic controller
     * for either a Participant or a Party Planner.</p>
     *
     * @param accountType the account type used to determine the destination page
     */

    public void goToHomePage(AccountType accountType){
        switch (accountType) {
            case PARTICIPANT -> {
                PHomePageGraphicControllerCLI homePage = new PHomePageGraphicControllerCLI();
                setCurrentGraphicController(homePage);
            }

            case PARTY_PLANNER -> {
                PpHomePageGraphicControllerCLI homePage = new PpHomePageGraphicControllerCLI();
                setCurrentGraphicController(homePage);
            }

        }
    }
}
