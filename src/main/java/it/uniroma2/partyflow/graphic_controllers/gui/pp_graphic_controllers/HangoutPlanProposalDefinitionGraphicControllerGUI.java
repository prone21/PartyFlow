package it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers;

import it.uniroma2.partyflow.app_controllers.PartyPlannerHangoutPlanning;
import it.uniroma2.partyflow.app_controllers.PlanHangoutController;
import it.uniroma2.partyflow.beans.HangoutPlanProposalBean;
import it.uniroma2.partyflow.enums.PROPOSAL_FIELDS;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.errorhandlers.handlerui.HandlerJavaFxGUIError;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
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

/**
 * Concepts used in this class.
 *
 * <p>
 *     A Comparator it's an interface that defines a method that determines what is the 'bigger'
 *     and the 'smaller'. In particular, we compare two keys that represent the two elements to compare and
 *     the comparison is made among the keys, the keys determine if an element is bigger or smaller that the others.
 * </p>
 *
 * <p>
 *     A lambda function it's a function that hasn't got a name, but has a body ad some parameters.
 *     Behind the arrow you define the param list of the lambda function. In front of the arrow you define
 *     the behaviour of the operation defined by the interface
 * </p>
 */


public class HangoutPlanProposalDefinitionGraphicControllerGUI {
    // this string is used for logging errors
    private static final String PROPOSAL_ERRSTR = "Failed the proposal definition: ";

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
    /**
     * This method is uses to add a label to a vBox.
     *
     * @param vBox the vBox where you want to add a new label
     * @param text the text of the label to add
     */
    private void addLabel(VBox vBox, String text) {

        Label label = new Label(text);

        label.setStyle("-fx-text-fill: #153A5F;");
        // it allows the label's text to go in the following line if the space is terminated.
        label.setWrapText(true);

        // vBox.getChildren() retrives all the widget that are contained in the vbox.
        // with add you can add a new widget, in this case a label.
        vBox.getChildren().add(label);
    }


    /**
     * <p>This method manage the interaction with a TextInputDialog.
     * In particular:
     * 1) add the new option
     * 2) it ensures that the options will be display in a certain sort
     * 3) if the option doesn't respect the format he informs the user
     * 4) if there is a required option it informs the user</p>
     *
     * <p>
     *     The options that manages are only dates, times and locations.
     * </p>
     *
     *
     * @param dialog is the 'pop-up' used to insert the new option
     * @param event in our case, event, represent the user action that press the button 'OK' of 'dialog'
     * @param vBox is the vBox where display all the options
     * @param options are the options to display
     * @param comparator is the comparator used to sort 'options'
     * @param optionUSERFIELD in this context identifies the kid of option that dhe TextInputDialog manages
     */
    private void handleOptionConfirmation(TextInputDialog dialog,
                                          ActionEvent event,
                                          VBox vBox,
                                          List<String> options,
                                          Comparator<String> comparator,
                                          PROPOSAL_FIELDS optionUSERFIELD) {

        try {
            /*
                A dialog has a TextField and 'dialog.getEditor()' retrieves that TextField.
                .getText() retrieves the text insert by the user into the TextField.
                value.trim() deletes all the spaces in 'value' if present at the start and the end of the string.
             */
            String value = dialog.getEditor().getText().trim();

            // Create a temporary copy of the original list. In that way you don't modify the original one.
            List<String> updatedOptions = new ArrayList<>(options);
            // add to the temporary copy the inserted value
            updatedOptions.add(value);

            // Validate and store the updated options in the bean.
            if (optionUSERFIELD == PROPOSAL_FIELDS.DATE) {
                this.hangoutPlanProposalBean.setDates(updatedOptions);
            }
            else if(optionUSERFIELD == PROPOSAL_FIELDS.TIME) {
                this.hangoutPlanProposalBean.setTimes(updatedOptions);
            }
            else if(optionUSERFIELD == PROPOSAL_FIELDS.LOCATION) {
                this.hangoutPlanProposalBean.setLocations(updatedOptions);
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


    /**
     * It's the method invocate when it's press the button 'add Date' or 'add Time' or 'add Location'.
     * This method opens a pop-up to insert the new option.
     * Uses handleOptionConfirmation method to manage the 'OK-button press' event.
     *
     * @param vBox it's the vBox where it will display the new option.
     * @param options the current options displayed on the 'vBox'.
     * @param title the title of the pop-up.
     * @param prompt the text displayed next to the dialog's TextField.
     * @param comparator the comparator used to display the options in the specified order in the 'vBox'.
     * @param optionUSERFIELD the kind of option that you currently add.
     */
    private void addOption(VBox vBox, List<String> options,
                           String title, String prompt,
                           Comparator<String> comparator, PROPOSAL_FIELDS optionUSERFIELD) {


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

            /*
                With the following statement we declare that the currentStange it's the 'parent'
                of the TextInputDialog. In this way the dialog stay in front of the stage until is open.
             */
            dialog.initOwner(guiNavigatorSingleton.getStage());

            dialog.setTitle("Add " + title);
            dialog.setHeaderText(null);
            // define the text displayed next to the dialog's TextField.
            dialog.setContentText(prompt);

            // Intercepts the OK button action before the dialog is closed.
            dialog.getDialogPane().lookupButton(ButtonType.OK)
                    .addEventFilter(ActionEvent.ACTION, event ->
                            handleOptionConfirmation(dialog, event, vBox,
                                    options, comparator, optionUSERFIELD));

            dialog.showAndWait();

    }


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


    @FXML
    public void addLocation() {
        addOption(this.locationsVBox, this.locations, "Location", "Name | Address",
                CommonDefinitions.ALPHABETIC_COMPARATOR, PROPOSAL_FIELDS.LOCATION);
    }

    // ----------------------------------------------------------------------------------


    // -------------------------- add a new role ----------------------------------------
    /**
     * <p>This method manage the interaction with the TextInputDialog that insert the role option
     * In particular:
     * 1) add the new role
     * 2) it ensures that the options will be display in a certain sort
     * 3) if the role doesn't respect the format he informs the user
     * 4) If the role name is missing the method highlights the role
     *    text field.</p>
     *
     *
     * @param roleTextField the TextField that contains the name of the role.
     * @param participantsSpinner the Spinner that contains the required number of participant for the role.
     * @param event in our case, event, represent the user action that press the button 'OK' of 'dialog'.
     */
    private void handleRoleConfirmation(TextField roleTextField,
                                        Spinner<Integer> participantsSpinner,
                                        ActionEvent event) {

        try {
            String role = roleTextField.getText().trim();
            int num_participants = participantsSpinner.getValue();

            // Create temporary copies of the original lists.
            List<String> updatedParticipantRoles =
                    new ArrayList<>(this.participantRoles);

            List<Integer> updatedRequiredParticipants =
                    new ArrayList<>(this.requiredParticipants);

            updatedParticipantRoles.add(role);
            updatedRequiredParticipants.add(num_participants);

            // Validate and store both lists in the bean.
            this.hangoutPlanProposalBean.setRoles(
                    updatedParticipantRoles, updatedRequiredParticipants);

            // Update the original lists only if validation succeeds.
            this.participantRoles.add(role);
            this.requiredParticipants.add(num_participants);

            // Remove the existing labels without removing the Add button.
            this.rolesVBox.getChildren().removeIf(node -> node instanceof Label);

            // Create a list of indices.
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < this.participantRoles.size(); i++) {
                indices.add(i);
            }

            // Sort the indices according to the corresponding role names.
            indices.sort(Comparator.comparing(i -> this.participantRoles.get(i)));

            // Display the roles in alphabetical order.
            for (int i : indices) {
                addLabel(this.rolesVBox, this.participantRoles.get(i)
                        + " (" + this.requiredParticipants.get(i) + ")");
            }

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

    /**
     * It's the method invocate when it's press the button 'add HangoutRole'.
     * This method opens a pop-up to insert the new hangout role.
     * Uses handleRoleConfirmation method to manage the 'OK-button press' event.
     */
    @FXML
    public void addRole() {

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
        dialog.initOwner(guiNavigatorSingleton.getStage());

        // ---------- Customization of the pop-up -------------
        dialog.setTitle("Add hangout role");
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

        // .getButtonTypes() returns all the current buttons that are in the pop-up.
        // .addAll adding all the button that you specify.
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        // Sets the VBox as the content of the dialog.
        dialog.getDialogPane().setContent(content);

        // ----------------------------------------------------

        dialog.getDialogPane().lookupButton(ButtonType.OK)
                .addEventFilter(ActionEvent.ACTION, event ->
                        handleRoleConfirmation(roleTextField,
                                participantsSpinner, event));

        dialog.showAndWait();

    }

    // ----------------------------------------------------------------------------------




    // ------------------------------ 'send' the proposal -------------------------------

    /**
     * <p>
     *     Invokes the controller to execute the planning process and pass to him the fill HangoutPlanProposalBean.
     *     If it will be raised RequiredProposalFieldException the relative vbox will be highlights.
     *     If it will be raised InvalidFieldFormatException | DomainConstraintViolationException | ApplicationException
     *     a pop-up with a message that explain the error is created.
     * </p>
     *
     * <p>
     *      When you complete the planning successfully you will be redirected to the homepage.
     *      If RequiredProposalFieldException | InvalidFieldFormatException | DomainConstraintViolationException
     *      is raised you have to stay at the current view in order to manage the error that the exception represent.
     *      If ApplicationException is raised you returned to the homepage because is happened something that you can't manage
     *      and that thing is explained in a pop-up, before you are redirected to the homepage.
     *      In order to implement that thing we define the 'goHomePage' variable:
     *          1) true = redirected
     *          2) false = not redirected
     * </p>
     */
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


            /*
                Before to set the deadline we have to check if all the vbox are full, otherwise
                we want to highlight the box that is not full.
                If we first set the deadline, if the deadline is not specified the firs widget
                highlight will be the deadline, and we don't want this for GUI-motivations.
             */
            this.hangoutPlanProposalBean.validateRequiredLists();


            this.hangoutPlanProposalBean.setSubmissionDeadline(
                    submissionDeadlineTextField.getText().trim()
            );


            // propose the plan for the hangout
            PartyPlannerHangoutPlanning planHangoutController = new PlanHangoutController();
            planHangoutController.proposeHangoutPlan(this.hangoutPlanProposalBean) ;
        }
        catch (ApplicationException e){
            HandlerJavaFxGUIError handlerJavaFxGUIError = HandlerJavaFxGUIError.getInstance();
            handlerJavaFxGUIError.errorMessage(e.getMessage());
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

            goHomePage = false;
        }
        catch (InvalidFieldFormatException | DomainConstraintViolationException e) {
            HandlerJavaFxGUIError handlerJavaError =
                    HandlerJavaFxGUIError.getInstance();

            handlerJavaError.errorMessage(e.getMessage());

            goHomePage = false;
        }

        if (goHomePage) {
            try {
                GUINavigatorSingleton guiNavigatorSingleton = GUINavigatorSingleton.getInstance();
                guiNavigatorSingleton.goToView("/it/uniroma2/partyflow/view/Party_Planner/partyPlannerHomePage.fxml");
            }
            catch (InternalException e) {
                HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
                handlerSystemError.logError("Failed to navigate to the home page: " + e.getMessage(), e);

                handlerSystemError.handleFatalError(e);
                }
        }


    }

    // ----------------------------------------------------------------------------------




}