package it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers;

import it.uniroma2.partyflow.app_controllers.PartyPlannerHangoutPlanning;
import it.uniroma2.partyflow.app_controllers.PlanHangoutController;
import it.uniroma2.partyflow.beans.HangoutOverviewBean;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


//NOTE è praticamente corretto a meno di vopc.
//NOTE gli manca il java doc.


public class MyHangoutsGraphicControllerGUI {
    @FXML
    private VBox createdHangoutsVBox;


    @FXML
    public void initialize(){
        PartyPlannerHangoutPlanning planHangoutController;
        try {
            // ask to retrive the hangouts for the logged party planner
            planHangoutController = new PlanHangoutController(this);
            planHangoutController.retrieveCreatedHangouts();
        }
        catch (ApplicationException e){
            HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
            handlerJavaFxGUIError.errorMessage(e.getMessage());
        }

    }



    public void displayCreatedHangouts(Set<HangoutOverviewBean> listOfHangouts) {

        createdHangoutsVBox.getChildren().clear(); // deletes the old hangout list and replace it with the new one.

        // sort the given list in order to view tha hangouts in an alphabetic order
        // based on the hangout name
        List<HangoutOverviewBean> sortedHangouts = new ArrayList<>(listOfHangouts);
        sortedHangouts.sort(CommonDefinitions.HANGOUT_COMPARATOR);
        // ------------------------------------------------------------------------

        for (HangoutOverviewBean hangoutOverviewBean : sortedHangouts) {

            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/it/uniroma2/partyflow/view/Party_Planner/hangoutElement.fxml")
                );

                /*
                    Hbox is a 'Parent' subclass, so it's like if 'hangoutItem' contains
                    all the fxml file, it's the hangoutElement.
                    Technically it contains the root node of the .fxml file.
                 */
                HBox hangoutItem = loader.load();

                /*
                    1) loader.getNamespace() returns a map that contains all the object that are in the specified .fxml file
                    2) .get(String elementId) return the element with the fx:id 'elementId'
                 */
                Label hangoutNameLabel =
                        (Label) loader.getNamespace().get("hangoutNameLabel");
                Label hangoutNameDescriptionLabel = (Label) loader.getNamespace().get("hangoutNameDescriptionLabel");


                // modify the labels of the previous element
                hangoutNameLabel.setText(hangoutOverviewBean.getHangoutName());
                hangoutNameDescriptionLabel.setText(hangoutOverviewBean.getHangoutDescription());


                // show a new hangoutElement. In order to do that add at the children list of VBox a new child.
                createdHangoutsVBox.getChildren().add(hangoutItem);

            } catch (IOException _) {
                HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
                handlerJavaFxGUIError.errorMessage("Unable to display your created hangouts. Please try again later.");
            }
        }
    }


}
