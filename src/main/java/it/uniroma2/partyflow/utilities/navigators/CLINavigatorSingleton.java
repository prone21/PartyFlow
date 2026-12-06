package it.uniroma2.partyflow.utilities.navigators;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.graphic_controllers.cli.interfaces.GraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.p_graphic_controllers.PHomePageGraphicControllerCLI;
import it.uniroma2.partyflow.graphic_controllers.cli.pp_graphic_controllers.PpHomePageGraphicControllerCLI;
import it.uniroma2.partyflow.launchers.CLIApplication;

/**
 * Singleton responsible for managing navigation between CLI pages.
 *
 */

public class CLINavigatorSingleton {
    private static CLINavigatorSingleton instance = null;

    private CLINavigatorSingleton(){}

    // Ensures a single instance
    public static CLINavigatorSingleton getInstance(){
        if(instance == null){
            instance = new CLINavigatorSingleton();
        }
        return instance;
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
                this.goToView(homePage);
            }

            case PARTY_PLANNER -> {
                PpHomePageGraphicControllerCLI homePage = new PpHomePageGraphicControllerCLI();
                this.goToView(homePage);
            }

        }
    }

    /**
     * Navigates to the specified CLI view by updating the current
     * graphic controller of the CLI application.
     *
     * @param graphicController the graphic controller associated
     *        with the destination view
     */
    public void goToView(GraphicControllerCLI graphicController){
        CLIApplication cli = CLIApplication.getInstance();
        cli.setCurrentGraphicControllerCLI(graphicController);
    }
}
