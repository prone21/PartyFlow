package it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers;

import it.uniroma2.partyflow.beans.HangoutPlanProposalBean;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.utilities.navigators.GUINavigatorSingleton;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class HangoutPlanProposalDefinitionGraphicControllerGUI {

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

    private final List<String> dates = new ArrayList<>();
    private final List<String> times = new ArrayList<>();
    private final List<String> locations = new ArrayList<>();
    private final List<String> participantRoles = new ArrayList<>();
    private final List<Integer> requiredParticipants = new ArrayList<>();

    private HangoutPlanProposalBean proposalBean;

    private final String PROPOSAL_ERRSTR = "Failed the proposal definition";

    // -------------------------- add a new date/time/location --------------------------

    private void addLabel(VBox vBox, String text) {

        Label label = new Label(text);

        label.setStyle("-fx-text-fill: #153A5F;");
        label.setWrapText(true);

        vBox.getChildren().add(
                vBox.getChildren().size() - 1,
                label
        );
    }


    private void addOption(VBox vBox, List<String> options,
                           String title, String prompt,
                           Comparator<String> comparator) {

        // REVIEW unico problema potrebbe essere lo stile della finestra perchè in questo momento mi è sconosciuto.

        GUINavigatorSingleton guiNavigatorSingleton = null;
        try {
            guiNavigatorSingleton = GUINavigatorSingleton.getInstance();
        } catch (InternalException e) {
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

        // if the user click 'confirm' (that is a button defined by javafx) the code it will be executed.
        // if the user click 'confirm' and put a string that isn't empty either it's made of only character like
        // tabs or spaces, then the if-statement will be executed.

        dialog.showAndWait().ifPresent(value -> {
            if (!value.isBlank()) {

                // Add the new option to the list. value.trim() deletes all the spaces in 'value' if present at
                // the start and the end of the string.
                options.add(value.trim());

                // Sort the list according to the given comparator.
                options.sort(comparator);

                // Remove all the graphical elements from the VBox.
                vBox.getChildren().clear();

                // Repopulate the VBox according to the sorted list.
                for (String option : options) {
                    addLabel(vBox, option);
                }
            }
        });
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
    private void addDate() {
        Comparator<String> DATE_COMPARATOR =
                Comparator.comparing(date -> LocalDate.parse(date,
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        addOption(datesVBox, dates, "Date", "dd/MM/yyyy", DATE_COMPARATOR);
    }

    @FXML
    private void addTime() {
        Comparator<String> TIME_COMPARATOR =
                Comparator.comparing(time -> LocalTime.parse(time,
                        DateTimeFormatter.ofPattern("HH:mm")));

        addOption(timesVBox, times, "Time", "HH:mm", TIME_COMPARATOR);
    }


    // String.CASE_INSENSITIVE_ORDER is a comparator that compares
    // strings in lexicographical order, ignoring case.
    @FXML
    private void addLocation() {
        Comparator<String> LOCATION_COMPARATOR =
                String.CASE_INSENSITIVE_ORDER;

        addOption(locationsVBox, locations, "Location", "Location name", LOCATION_COMPARATOR);
    }

    // ----------------------------------------------------------------------------------


    // -------------------------- add a new role ----------------------------------------
    @FXML
    private void addRole() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add hangout role");

        TextField roleTextField = new TextField();
        roleTextField.setPromptText("Role name");

        Spinner<Integer> participantsSpinner =
                new Spinner<>(1, Integer.MAX_VALUE, 1);

        VBox content = new VBox(10,
                new Label("Role:"),
                roleTextField,
                new Label("Required participants:"),
                participantsSpinner
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK
                && !roleTextField.getText().isBlank()) {

            String role = roleTextField.getText().trim();
            int participants = participantsSpinner.getValue();

            participantRoles.add(role);
            requiredParticipants.add(participants);

            addLabel(rolesVBox, role + " (" + participants + ")");
        }
    }

    // ----------------------------------------------------------------------------------


    // ------------------------------ 'send' the proposal -------------------------------
    @FXML
    private void propose() {

        proposalBean = new HangoutPlanProposalBean();

        proposalBean.setDates(dates.toArray(new String[0]));
        proposalBean.setTimes(times.toArray(new String[0]));
        proposalBean.setLocations(locations.toArray(new String[0]));

        proposalBean.setParticipantRoles(
                participantRoles.toArray(new String[0])
        );

        proposalBean.setRequiredParticipants(
                requiredParticipants.stream()
                        .mapToInt(Integer::intValue)
                        .toArray()
        );

        proposalBean.setSubmissionDeadline(
                submissionDeadlineTextField.getText().trim()
        );

        // Invocazione del controller applicativo
        // passando il proposalBean appena creato.
    }

    // ----------------------------------------------------------------------------------




}