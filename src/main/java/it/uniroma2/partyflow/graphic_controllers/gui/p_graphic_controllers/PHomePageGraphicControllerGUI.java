package it.uniroma2.partyflow.graphic_controllers.gui.p_graphic_controllers;

import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import javafx.fxml.FXML;

/**
 * Graphic controller responsible for managing the Participant home page.
 *
 * <p>Handles user interactions related to event joining
 * and participations management.</p>
 *
 * <p>For features that are not yet implemented, informs the user
 * through HandlerJavaFxGUIError.</p>
 */


public class PHomePageGraphicControllerGUI {

    /**
     * Handles the Participant's request to join a public event.
     *
     * <p>This feature allows the Participant to search for public events
     * and submit participation requests to the corresponding Party Planners.</p>
     *
     */
    @FXML
    public void joinPublicEvent() {
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage(
                "The public event joining feature has not been implemented yet."
        );
    }

    /**
     * Handles the Participant's request to manage his event participations.
     *
     * <p>This feature allows the Participant to leave events,
     * send communications regarding their participation, and
     * request the addition of other participants.</p>
     *
     */
    @FXML
    public void myParticipations() {
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage(
                "The participation management feature has not been implemented yet."
        );
    }


}
