package it.uniroma2.partyflow.graphic_controllers.gui.p_graphic_controllers;

import it.uniroma2.partyflow.enums.PNotificationType;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.utilities.UserSession;
import it.uniroma2.partyflow.utilities.navigators.GUINavigatorSingleton;
import javafx.fxml.FXML;

//REVIEW da vedere tutta da 0

public class PHangoutNotificationsGraphicControllerGUI {
    //REVIEW e ti serve per il conteggio
    @FXML
    public void initialize() {
        /*
        I don't know what do
         */
    }

    @FXML
    public void viewHangoutReminders() {
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage("Hangout reminders have not been implemented yet.");
    }

    @FXML
    public void viewHangoutInvitations() {
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage("Hangout invitation notifications have not been implemented yet.");
    }

    @FXML
    public void viewHangoutManagementNotifications() {
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage("Hangout management notifications have not been implemented yet.");
    }

    //REVIEW da vedere un po' onestamente non mi convince manco un po'
    @FXML
    public void viewHangoutPlanProposalNotifications() {
        try{
            UserSession userSession = UserSession.getInstance();
            userSession.setCurrentPNotificationType(PNotificationType.HANGOUT_PLAN_PROPOSAL);

            GUINavigatorSingleton nav = GUINavigatorSingleton.getInstance();
            nav.goToView("/it/uniroma2/partyflow/view/view_in_common/hangoutNotificationViewer.fxml");
        }
        catch (InternalException e){
            //REVIEW NON VA BENE IL MESSAGIO PER QUANTO MI RIGUARDA
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to navigate to the hangout plan proposal notifications page: " + e.getMessage(), e
            );

            handlerSystemError.handleFatalError(e);
        }
    }


    //REVIEW sempre solito problema delle notifiche
    @FXML
    public void viewHangoutPlanningCompletionNotifications() {
        try {
            UserSession userSession = UserSession.getInstance();
            userSession.setCurrentPNotificationType(PNotificationType.HANGOUT_PLANNING_COMPLETION);

            GUINavigatorSingleton nav = GUINavigatorSingleton.getInstance();
            nav.goToView("/it/uniroma2/partyflow/view/view_in_common/hangoutNotificationViewer.fxml");
        }
        catch (InternalException e){
            //REVIEW NON VA BENE IL MESSAGIO PER QUANTO MI RIGUARDA
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to navigate to the hangout planning completion notifications page: " + e.getMessage(), e
            );

            handlerSystemError.handleFatalError(e);
        }

    }





}
