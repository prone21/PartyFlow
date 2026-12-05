package it.uniroma2.partyflow.graphic_controllers.gui.graphic_controllers_in_common;

//REVIEW da vedere se l'idea è sensata
//TODO lui dipende da accounttype e da che tipo di notifica.

import it.uniroma2.partyflow.app_controllers.ManagePPHangoutNotificationController;
import it.uniroma2.partyflow.beans.HangoutOpinionBean;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.utilities.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class HangoutNotificationViewerGUI {
    @FXML
    private VBox notificationsContainer;


    private

    @FXML
    public void initialize(){
        try{
            UserSession userSession = UserSession.getInstance();
            switch (userSession.getUserAccountType()){
                case PARTY_PLANNER -> {
                    switch (userSession.getCurrentPPNotificationType()){
                        case HANGOUT_OPINION -> {
                            ManagePPHangoutNotificationController controller =
                                    new ManagePPHangoutNotificationController();

                            TreeMap<String, List<HangoutOpinionBean>> opinions =
                                    controller.viewHangoutOpinion();

                            this.displayHangoutOpinions(opinions);
                        }
                        case TIES -> {}
                    }
                }
                case PARTICIPANT -> {
                    switch (userSession.getCurrentPNotificationType()){
                        case HANGOUT_PLAN_PROPOSAL -> {}
                        case HANGOUT_PLANNING_COMPLETION -> {}
                    }
                }
            }
        }
        catch (ApplicationException e){
            HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
            handlerJavaFxGUIError.errorMessage(e.getMessage());
        }
        catch (InternalException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError("boh" + e.getMessage(),e);

            handlerSystemError.handleFatalError(e);
        }
    }

    private void displayHangoutOpinions(
            TreeMap<String, List<HangoutOpinionBean>> opinions) {

        this.notificationsContainer.getChildren().clear();

        for (Map.Entry<String, List<HangoutOpinionBean>> entry
                : opinions.entrySet()) {

            Label hangoutLabel = new Label(entry.getKey());

            hangoutLabel.setStyle(
                    "-fx-font-size: 24px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: #153A5F;"
            );

            notificationsContainer.getChildren().add(hangoutLabel);

            for (HangoutOpinionBean opinion : entry.getValue()) {

                try {
                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource(
                                    "/fxml/Notification.fxml"
                            )
                    );

                    HBox notification = loader.load();

                    Label label = (Label) loader.getNamespace()
                            .get("notificationLabel");

                    Button button = (Button) loader.getNamespace()
                            .get("notificationButton");

                    label.setText(opinion.getParticipant());
                    button.setText("View");

                   /* button.setOnAction(event ->
                            viewHangoutOpinionDetails(opinion)
                    );

                    */

                    notificationsContainer.getChildren()
                            .add(notification);

                } catch (IOException e) {
                    throw new UncheckedIOException(
                            "Unable to load notification", e
                    );
                }
            }
        }
    }


}
