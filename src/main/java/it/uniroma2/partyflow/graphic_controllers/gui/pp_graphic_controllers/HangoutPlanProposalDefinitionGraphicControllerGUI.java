package it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers;

import it.uniroma2.partyflow.app_controllers.PartyPlannerHangoutPlanning;
import it.uniroma2.partyflow.app_controllers.PlanHangoutController;
import it.uniroma2.partyflow.beans.HangoutPlanProposalBean;
import it.uniroma2.partyflow.enums.PROPOSAL_FIELDS;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerCLIError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.exceptions.uiexception.InvalidFieldFormatException;
import it.uniroma2.partyflow.exceptions.uiexception.RequiredProposalFieldException;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import it.uniroma2.partyflow.utilities.navigators.GUINavigatorSingleton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HangoutPlanProposalDefinitionGraphicControllerGUI {
    private static final String PROPOSAL_ERRSTR = "Failed the proposal definition: ";

    // review vedi il navigator se mettere come static

    // -------------------- GUI widget ---------------------
    @FXML
    private VBox datesVBox;

    @FXML
    private VBox timesVBox;

    @FXML
    private VBox locationsVBox;

    @FXML
    private VBox rolesVBox;

    @FXML
    private TextField submissionDeadlineTextField;
    // -----------------------------------------------------


    private final List<String> dates = new ArrayList<>();
    private final List<String> times = new ArrayList<>();
    private final List<String> locations = new ArrayList<>();
    private final List<String> participantRoles = new ArrayList<>();
    private final List<Integer> requiredParticipants = new ArrayList<>();


    private final HangoutPlanProposalBean hangoutPlanProposalBean = new HangoutPlanProposalBean();

    // -------------------------- add a new date/time/location --------------------------

    private void addLabel(VBox vBox, String text) {

        Label label = new Label(text);

        label.setStyle("-fx-text-fill: #153A5F;");
        label.setWrapText(true);

        vBox.getChildren().add(label);
    }


    private void handleOptionConfirmation(TextInputDialog dialog,
                                          ActionEvent event,
                                          VBox vBox,
                                          List<String> options,
                                          Comparator<String> comparator,
                                          PROPOSAL_FIELDS optionUSERFIELD) {

        try {
            // value.trim() deletes all the spaces in 'value' if present at the start and the end of the string.
            String value = dialog.getEditor().getText().trim();

            // Create a temporary copy of the original list. In that way you don't modify the original one.
            List<String> updatedOptions = new ArrayList<>(options);
            updatedOptions.add(value);

            // Validate and store the updated options in the bean.
            switch (optionUSERFIELD) {
                case DATE -> this.hangoutPlanProposalBean.setDates(updatedOptions);
                case TIME -> this.hangoutPlanProposalBean.setTimes(updatedOptions);
                case LOCATION -> this.hangoutPlanProposalBean.setLocations(updatedOptions);
            }

            // Update the original list only if validation succeeds.
            options.add(value);
            options.sort(comparator);
            // -----------------------------------------------------


            /*
                Remove the existing labels without removing the Add button.
                removeIf deletes widget if the specified condition is true.
                In our case he removes a widget if it's a label, because of "Add option" is a button,
                it will not be removed.
             */
            vBox.getChildren().removeIf(node -> node instanceof Label);

            // Repopulate the VBox according to the sorted list.
            for (String option : options) {
                addLabel(vBox, option);
            }

        } catch (RequiredProposalFieldException _) {
            /*
             * Handles missing required fields in the pop-up used to insert new option.
             * Delegates the highlighting of the TextField to the JavaFxGUI error handler.
             */

            /*
                By default, after the selection of a button the dialog will be
                closed. With 'event.consume()' the dialog stayed open.
             */
            event.consume();

            HandlerJavaFxGUIError handlerJavaError =
                    HandlerJavaFxGUIError.getInstance();

            handlerJavaError.highlightMissingFormElement(dialog.getEditor());

        } catch (InvalidFieldFormatException e) {
            /*
             * Handles invalid field formats in the pop-up used to insert new option.
             * Delegates the display of the exception message
             * to the JavaFX GUI error handler.
             */

            event.consume();

            HandlerJavaFxGUIError handlerJavaError =
                    HandlerJavaFxGUIError.getInstance();

            handlerJavaError.errorMessage(e.getMessage());
        }
    }



    private void addOption(VBox vBox, List<String> options,
                           String title, String prompt,
                           Comparator<String> comparator, PROPOSAL_FIELDS optionUSERFIELD) {

        // REVIEW unico problema potrebbe essere lo stile della finestra perchè in questo momento mi è sconosciuto.


            GUINavigatorSingleton guiNavigatorSingleton = null;
            try {
                guiNavigatorSingleton = GUINavigatorSingleton.getInstance();
            }
            catch (InternalException e) {
                HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
                handlerSystemError.logError(PROPOSAL_ERRSTR + e.getMessage(),e);

                handlerSystemError.handleFatalError(e);
            }


            // TextInputDialog it's a javafx class that represent a pop-up where the user can put a string, an input.
            TextInputDialog dialog = new TextInputDialog();
            dialog.initOwner(guiNavigatorSingleton.getStage());

            dialog.setTitle("Add " + title);
            dialog.setHeaderText(null);
            dialog.setContentText(prompt);

            // Intercepts the OK button action before the dialog is closed.
            dialog.getDialogPane().lookupButton(ButtonType.OK)
                    .addEventFilter(ActionEvent.ACTION, event ->
                            handleOptionConfirmation(dialog, event, vBox,
                                    options, comparator, optionUSERFIELD));

            dialog.showAndWait();

    }

    /*
        A Comparator it's an interface that defines a method that determines what is the 'bigger'
        and the 'smaller'. In particular, we compare two keys that represent the two elements to compare and
        the comparison is made among the keys, the keys determine if an element is bigger or smaller that the others.

        A lambda function it's a function that hasn't got a name, but has a body ad some parameters.
        Behind the arrow you define the param list of the lambda function. In front of the arrow you define
        the behaviour of the operation defined by the interface.

        Comparator.comparing() returns an object that implements the Comparator interface.
        The parameter of this method is a function that extracts a comparison key from each element.
        The returned comparator compares the extracted keys according to their natural ordering.

     */

    @FXML
    public void addDate() {
        addOption(this.datesVBox, this.dates, "Date", CommonDefinitions.DATA_FORMAT_EXTERNAL,
                CommonDefinitions.DATE_COMPARATOR, PROPOSAL_FIELDS.DATE);
    }

    @FXML
    public void addTime() {
        addOption(this.timesVBox, this.times, "Time", CommonDefinitions.TIME_FORMAT_EXTERNAL,
                CommonDefinitions.TIME_COMPARATOR,  PROPOSAL_FIELDS.TIME);
    }


    // String.CASE_INSENSITIVE_ORDER is a comparator that compares
    // strings in lexicographical order, ignoring case.
    @FXML
    public void addLocation() {
        addOption(this.locationsVBox, this.locations, "Location", "Name | Address",
                CommonDefinitions.ALPHABETIC_COMPARATOR, PROPOSAL_FIELDS.LOCATION);
    }

    // ----------------------------------------------------------------------------------


    // -------------------------- add a new role ----------------------------------------


    private void handleRoleConfirmation(TextField roleTextField,
                                        Spinner<Integer> participantsSpinner,
                                        ActionEvent event) {

        try {
            String role = roleTextField.getText().trim();
            int participants = participantsSpinner.getValue();

            // Create temporary copies of the original lists.
            List<String> updatedRoles =
                    new ArrayList<>(this.participantRoles);

            List<Integer> updatedParticipants =
                    new ArrayList<>(this.requiredParticipants);

            updatedRoles.add(role);
            updatedParticipants.add(participants);

            // Validate and store both lists in the bean.
            this.hangoutPlanProposalBean.setRoles(
                    updatedRoles, updatedParticipants);

            // Update the original lists only if validation succeeds.
            this.participantRoles.add(role);
            this.requiredParticipants.add(participants);

            addLabel(this.rolesVBox, role + " (" + participants + ")");

        } catch (RequiredProposalFieldException _) {
            event.consume();

            HandlerJavaFxGUIError handlerJavaError =
                    HandlerJavaFxGUIError.getInstance();

            handlerJavaError.highlightMissingFormElement(roleTextField);
        }

        catch (InvalidFieldFormatException e) {

        event.consume();

        HandlerJavaFxGUIError handlerJavaError =
                HandlerJavaFxGUIError.getInstance();

        handlerJavaError.errorMessage(e.getMessage());
        }
    }



    @FXML
    public void addRole() {
        // REVIEW unico problema potrebbe essere lo stile della finestra perchè in questo momento mi è sconosciuto.

        GUINavigatorSingleton guiNavigatorSingleton = null;
        try {
            guiNavigatorSingleton = GUINavigatorSingleton.getInstance();
        } catch (InternalException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PROPOSAL_ERRSTR + e.getMessage(),e);

            handlerSystemError.handleFatalError(e);
        }

        // Dialog is a generic pop-up, it's the father of TextInputDialog.
        // The element surround by angular brackets it's the type that 'showAndWait' method returns,
        // so in this case it will return a button.
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add hangout role");
        dialog.initOwner(guiNavigatorSingleton.getStage());

        // ---------- Customization of the pop-up -------------
        TextField roleTextField = new TextField();
        roleTextField.setPromptText("Role name");

        // Spinner is a widget that allows the user to select a number using up and down arrows.
        Spinner<Integer> participantsSpinner =
                new Spinner<>(1, Integer.MAX_VALUE, 1);

        VBox content = new VBox(10,
                new Label("Role:"),
                roleTextField,
                new Label("Required participants:"),
                participantsSpinner
        );

        // Before we define the content of the pop-up, but the VBox isn't showed.
        // using '.setContent.' we show it.
        dialog.getDialogPane().setContent(content);

        // .getButtonTypes() returns all the current buttons that are in the pop-up.
        // .addAll adding all the button that you specify.
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );
        // ----------------------------------------------------

        dialog.getDialogPane().lookupButton(ButtonType.OK)
                .addEventFilter(ActionEvent.ACTION, event ->
                        handleRoleConfirmation(roleTextField,
                                participantsSpinner, event));

        dialog.showAndWait();

    }

    // ----------------------------------------------------------------------------------


    // ------------------------------ 'send' the proposal -------------------------------
    @FXML
    private void planHangout() {
        boolean goHomePage = true;

        try{
            /*
            We have to fill the HangoutPlanProposalBean object. Dates, Times, Locations and Roles
            are managed in the adding methods because we need the syntax check of the bean and manage
            the evenutal violation when the pop-up is open.
            So the only one information that we have to manage in 'propose' is the submissionedeadline.
         */

            if(this.hangoutPlanProposalBean.getDates().isEmpty()){
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.DATE);
            } else if (this.hangoutPlanProposalBean.getTimes().isEmpty()) {
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.TIME);
            } else if (this.hangoutPlanProposalBean.getLocations().isEmpty()) {
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.LOCATION);
            } else if (this.hangoutPlanProposalBean.getParticipantRoles().isEmpty() ||
                            this.requiredParticipants.isEmpty()) {
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.ROLE);
            }

            this.hangoutPlanProposalBean.setSubmissionDeadline(
                    submissionDeadlineTextField.getText().trim()
            );

            // propose the plan for the hangout
            PartyPlannerHangoutPlanning planHangoutController = new PlanHangoutController();
            planHangoutController.proposeHangoutPlan(this.hangoutPlanProposalBean) ;
        }
        catch (ApplicationException e){
            //REVIEW PROBLEMI NON è GUI
            HandlerCLIError handlerCLIError = HandlerCLIError.getInstance();
            handlerCLIError.errorMessage(e.getMessage());
        }
        catch (RequiredProposalFieldException e){
            HandlerJavaFxGUIError handlerJavaError =
                    HandlerJavaFxGUIError.getInstance();

            switch (e.getField()){
                case DATE -> handlerJavaError.highlightMissingFormElement(this.datesVBox);
                case TIME -> handlerJavaError.highlightMissingFormElement(this.timesVBox);
                case LOCATION -> handlerJavaError.highlightMissingFormElement(this.locationsVBox);
                case ROLE -> handlerJavaError.highlightMissingFormElement(this.rolesVBox);
                case SUBMISSION_DEADLINE -> handlerJavaError.highlightMissingFormElement(this.submissionDeadlineTextField);
            }


            // you have to stay in the proposal definition page
            goHomePage = false;
        }
        catch (InvalidFieldFormatException e) {
            HandlerJavaFxGUIError handlerJavaError =
                    HandlerJavaFxGUIError.getInstance();

            handlerJavaError.errorMessage(e.getMessage());

            // you have to stay in the proposal definition page
            goHomePage = false;
        }
        finally {
            if (goHomePage) {
                // REVIEW probabilmente va bene. in ogni caso devi metterla nel finally mi sa
                GUINavigatorSingleton guiNavigatorSingleton;
                try {
                    guiNavigatorSingleton = GUINavigatorSingleton.getInstance();
                    guiNavigatorSingleton.goToView("/it/uniroma2/partyflow/view/Party_Planner/partyPlannerHomePage.fxml");
                }
                catch (InternalException e) {
                    HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
                    handlerSystemError.logError("Failed to navigate to the home page: " + e.getMessage(), e);

                    handlerSystemError.handleFatalError(e);
                }
            }

        }


    }

    // ----------------------------------------------------------------------------------




}