package it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers;

import it.uniroma2.partyflow.enums.PPNotificationType;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.utilities.UserSession;
import it.uniroma2.partyflow.utilities.navigators.GUINavigatorSingleton;
import javafx.fxml.FXML;

//REVIEW da vedere tutta da 0

public class PpHangoutNotificationsGraphicControllerGUI {
    //REVIEW e ti serve per il conteggio
    @FXML
    public void initialize() {
        /*
        actually I dont' know what do
         */
    }


    @FXML
    public void viewTieResolutionNotifications(){
        //REVIEW da capire se stiamo seguendo la straga giusta
        try{
            UserSession userSession = UserSession.getInstance();
            userSession.setCurrentPPNotificationType(PPNotificationType.TIES);

            GUINavigatorSingleton nav = GUINavigatorSingleton.getInstance();
            nav.goToView("/it/uniroma2/partyflow/view/view_in_common/hangoutNotificationViewer.fxml");
        }
        catch (InternalException e){
            //REVIEW NON VA BENE IL MESSAGIO PER QUANTO MI RIGUARDA
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to navigate to the tie resolution notifications page: " + e.getMessage(), e
            );

            handlerSystemError.handleFatalError(e);
        }


    }

    @FXML
    public void viewHangoutOpinionNotifications(){
        //REVIEW da capire se stiamo seguendo la strada giusta
        try{
            UserSession userSession = UserSession.getInstance();
            userSession.setCurrentPPNotificationType(PPNotificationType.HANGOUT_OPINION);

            GUINavigatorSingleton nav = GUINavigatorSingleton.getInstance();
            nav.goToView("/it/uniroma2/partyflow/view/view_in_common/hangoutNotificationViewer.fxml");
        }
        catch (InternalException e){
            //REVIEW NON VA BENE IL MESSAGIO PER QUANTO MI RIGUARDA
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to navigate to the hangout opinion notifications page: " + e.getMessage(), e
            );

            handlerSystemError.handleFatalError(e);
        }

    }

    /**
     * Handles the user's request to view invitation response notifications.
     *
     * <p>These notifications inform the Party Planner whether invited
     * participants have accepted or declined their hangout invitations.</p>
     *
     */
    @FXML
    public void viewInvitationResponseNotifications() {
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage("Invitation response notifications have not been implemented yet.");
    }

    /**
     * Handles the user's request to view participation management notifications.
     *
     * <p>These notifications inform the Party Planner about changes
     *  concerning participants' involvement in a hangout, such as
     *  participants leaving the hangout or sending additional
     *  communications regarding their participation.</p>
     *
     */
    @FXML
    public void viewParticipationManagementNotifications() {
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage("Participation management notifications have not been implemented yet.");
    }
}
