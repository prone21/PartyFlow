package it.uniroma2.partyflow.graphic_controllers.gui.graphic_controllers_in_common;

import it.uniroma2.partyflow.app_controllers.ManagePPHangoutNotificationController;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.utilities.UserSession;
import it.uniroma2.partyflow.utilities.navigators.GUINavigatorSingleton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MyNotificationsGraphicControllerGUI{

}

/**
 * Graphical controller responsible for managing user interactions
 * with the notifications page.
 *
 * <p>It handles navigation to the hangout notifications page or
 * public event notifications page, according to the
 * authenticated user's account type.</p>
 */

/*
public class MyNotificationsGraphicControllerGUI {

    @FXML
    private Label hangoutNotifications;

    /**
     * Put the right quantity of notifications not read yet.

    @FXML
    public void initialize() {
        try{
            //REVIEW devo consentire le cose anche per il participant
            ManagePPHangoutNotificationController managePPHangoutNotificationController = new ManagePPHangoutNotificationController();
            String num = managePPHangoutNotificationController.numOfDanglingHangoutNotifications();

            this.hangoutNotifications.setText(num);

        }
        catch (ApplicationException e){
            HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
            handlerJavaFxGUIError.errorMessage(e.getMessage());
            this.hangoutNotifications.setText("N/A");
        }

    }

    /**
     * Navigates to the hangout notifications view corresponding
     * to the authenticated user's account type.
     *
     * <p>If a navigation error occurs, the exception is logged
     * and handled as a fatal system error.</p>

    @FXML
    public void viewHangoutNotifications(){
        try{
            GUINavigatorSingleton nav = GUINavigatorSingleton.getInstance();
            UserSession session = UserSession.getInstance();

            if(session.getUserAccountType() == AccountType.PARTICIPANT){
                nav.goToView("/it/uniroma2/partyflow/view/Participant/participantHangoutNotifications.fxml");
            }
            else if(session.getUserAccountType() == AccountType.PARTY_PLANNER){
                nav.goToView("/it/uniroma2/partyflow/view/Party_Planner/partyPlannerHangoutNotifications.fxml");
            }
        }
        catch (InternalException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to navigate to the hangout notifications page: " + e.getMessage(), e
            );

            handlerSystemError.handleFatalError(e);
        }

    }

    /**
     * Handles the user's request to view public event notifications.

    @FXML
    public void viewPublicEventNotifications(){
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage("Public event notifications have not been implemented yet.");
    }

}

 */
