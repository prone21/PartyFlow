package it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers;

import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.utilities.navigators.GUINavigatorSingleton;
import javafx.fxml.FXML;


//NOTE manca solo il javadoc
//NOTE gli manca il java doc.

public class MyEventsGraphicControllerGUI {

    @FXML
    public void viewCreatedHangouts(){
        try {
            GUINavigatorSingleton nav = GUINavigatorSingleton.getInstance();
            nav.goToView("/it/uniroma2/partyflow/view/Party_Planner/myHangouts.fxml");
        }
        catch (InternalException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError("Failed to display the created hangouts: " + e.getMessage(), e);

            handlerSystemError.handleFatalError(e);
        }
    }

    @FXML
    public void viewCreatedPublicEvents(){
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage(
                "The public events listing feature is not available yet."
        );
    }
}
