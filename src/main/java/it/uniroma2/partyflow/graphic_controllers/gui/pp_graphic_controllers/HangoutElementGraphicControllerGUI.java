package it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers;

import it.uniroma2.partyflow.app_controllers.PartyPlannerHangoutPlanning;
import it.uniroma2.partyflow.app_controllers.PlanHangoutController;
import it.uniroma2.partyflow.beans.HangoutDetailsBean;
import it.uniroma2.partyflow.daos.dao_interfaces.UserDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import it.uniroma2.partyflow.utilities.UserSession;
import it.uniroma2.partyflow.utilities.navigators.GUINavigatorSingleton;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

//NOTE manca il javadoc
public class HangoutElementGraphicControllerGUI {

    @FXML
    private Label hangoutNameLabel;


    @FXML
    public void planHangout(){
        try {
            // you want plan the selected hangout so this info will be saved like session information
            UserSession userSession = UserSession.getInstance();
            userSession.setCurrentHangoutPlanning(this.hangoutNameLabel.getText());
            // --------------------------------------------------------------------------------------

            GUINavigatorSingleton nav = GUINavigatorSingleton.getInstance();
            nav.goToView("/it/uniroma2/partyflow/view/Party_Planner/hangoutPlanProposalDefinition.fxml");
        }
        catch (InternalException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to navigate to the hangout plan proposal definition page: "
                            + e.getMessage(), e
            );
            handlerSystemError.handleFatalError(e);
        }
    }

    // --------------------------------------- display hangout details ----------------------------------------------
    @FXML
    public void viewDetails(){
        String POPUPPATH = "/it/uniroma2/partyflow/view/Party_Planner/hangoutDetails.fxml";

        try {
            GUINavigatorSingleton guiNavigatorSingleton = GUINavigatorSingleton.getInstance();
            PartyPlannerHangoutPlanning planHangoutController = new PlanHangoutController();
            // retrieve the details of the selected hangout
            HangoutDetailsBean hangoutDetailsBean =
                    planHangoutController.retrieveHangoutDetails(
                            hangoutNameLabel.getText()
                    );


            // load the popup
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            POPUPPATH
                    )
            );

            VBox root = loader.load();

            // It sets up the pop up with the information of the selected hangout
            this.displayHangoutDetails(hangoutDetailsBean, loader);

            // ---------------------- create the popup window -----------------
            Stage stage = new Stage();
            /*
                the following statement declare that the current stage is the
                parent of the new stage that contains the pop-up.
                This declaration put the new stage always in front of the parent;
                if the parent die also him.
             */
            stage.initOwner(guiNavigatorSingleton.getStage());

            // this statement says that you can't use the principal stage
            // while the pop-up is open.
            stage.initModality(Modality.WINDOW_MODAL);

            stage.setTitle("Hangout details");
            stage.setScene(new Scene(root));

            // Prevents the user from resizing the popup window.
            stage.setResizable(false);
            // ----------------------------------------------------------------


            // show the details
            stage.showAndWait();

        }
        catch (ApplicationException e){
            HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
            handlerJavaFxGUIError.errorMessage(e.getMessage());
        }
        catch (InternalException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to display the selected hangout details: "
                            + e.getMessage(), e
            );
            handlerSystemError.handleFatalError(e);
        }
        catch (IOException _){
            InternalException internalException = new InternalException("Failed to load FXML view" + POPUPPATH);

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(
                    "Failed to display the selected hangout details: "
                            + internalException.getMessage(), internalException
            );
            handlerSystemError.handleFatalError(internalException);
        }
    }


    private void displayHangoutDetails(HangoutDetailsBean hangoutDetailsBean,
                                       FXMLLoader loader){

        // loader.getNamespace() returns a map that contains all the object that composed the
        // pop-up. the key is the fx:id of the object.


        // ------------------------- obtain the widgets from the FXML file -------------------------
        Label nameLabel = (Label) loader.getNamespace().get("hangoutNameLabel");
        Label descriptionLabel = (Label) loader.getNamespace().get("hangoutDescriptionLabel");
        Label stateLabel = (Label) loader.getNamespace().get("hangoutStateLabel");
        Label partyPlannerLabel = (Label) loader.getNamespace().get("partyPlannerEmailLabel");
        Label participantsTitleLabel = (Label) loader.getNamespace().get("participantsTitleLabel");
        VBox participantsVBox = (VBox) loader.getNamespace().get("participantsVBox");
        // ----------------------------------------------------------------------------------------


        // ---------------- display the general information about the hangout -------------------
        nameLabel.setText(hangoutDetailsBean.getHangoutName());
        descriptionLabel.setText(hangoutDetailsBean.getHangoutDescription());
        stateLabel.setText(hangoutDetailsBean.getState().toString());
        partyPlannerLabel.setText(hangoutDetailsBean.getPartyPlannerEmail());

        participantsTitleLabel.setText(
                "Participants (" + hangoutDetailsBean.getParticipants().size() + ")"
        );

        // before populate a vox clear it.
        participantsVBox.getChildren().clear();

        // display the participants of the hangout in alphabetic order
        List<String> sortedParticipants = new ArrayList<>(hangoutDetailsBean.getParticipants());
        sortedParticipants.sort(CommonDefinitions.ALPHABETIC_COMPARATOR);
        // -----------------------------------------------------------

        for (String participantEmail : sortedParticipants) {

            Label participantLabel = new Label(participantEmail);

            // Allows the label text to wrap onto multiple lines when necessary.
            participantLabel.setWrapText(true);
            // Allows the label to expand to the available width of the VBox.
            participantLabel.setMaxWidth(Double.MAX_VALUE);

            participantLabel.setStyle(
                    "-fx-padding: 12 16;" +
                            "-fx-text-fill: #153A5F;" +
                            "-fx-font-size: 15px;" +
                            "-fx-border-color: transparent transparent #E5EBF3 transparent;"
            );

            participantsVBox.getChildren().add(participantLabel);
        }
        // --------------------------------------------------------------------------------------
    }

    // --------------------------------------------------------------------------------------------------------------


    @FXML
    public void manageHangout(){
        HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
        handlerJavaFxGUIError.infoMessage(
                "The hangout management feature is not available yet."
        );
    }
}
