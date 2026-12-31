package it.uniroma2.partyflow.beans;

import it.uniroma2.partyflow.enums.PROPOSAL_FIELDS;
import it.uniroma2.partyflow.exceptions.uiexception.InvalidFieldFormatException;
import it.uniroma2.partyflow.exceptions.uiexception.RequiredProposalFieldException;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import java.util.List;

/**
 * Collects the data entered by the party planner.
 *
 * <p>The setters check for missing values and validate the format
 * of the supplied input.</p>
 *
 * <p>The setters validate the supplied values but cannot detect
 * missing fields if the corresponding setters are never called.</p>
 *
 * <p>Once the proposal has been filled in, call
 * {@link #validateRequiredLists()} to verify that each required
 * list contains at least one element. This method checks only the
 * lists; {@link #setSubmissionDeadline(String)} validates the
 * submission deadline separately.</p>
 */

public class HangoutPlanProposalBean {
    private String hangoutName;
    private List<String> dates;
    private List<String> times;
    private List<String> locations;
    private List<String> participantRoles;
    private List<Integer> requiredParticipants;
    private String submissionDeadline;



    // --------- Manage hangout name ---------
    public String getHangoutName() {
        return hangoutName;
    }
    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }
    // ---------------------------------------


    // ------------------------- Manage dates ----------------------------
    public List<String> getDates() {
        return this.dates;
    }

    private boolean isValidDate(String date) {
        return date.matches(CommonDefinitions.DATA_REGEX);
    }

    public void setDates(List<String> dates) throws InvalidFieldFormatException, RequiredProposalFieldException {
        for(String date: dates){
            if(date == null || date.isBlank()){
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.DATE);
            }
            else if(!this.isValidDate(date)){
                throw new InvalidFieldFormatException("Invalid date. Please enter a date in " +
                        CommonDefinitions.DATA_FORMAT_EXTERNAL + " format.");
            }
        }

        this.dates = dates;
    }
    // -------------------------------------------------------------------



    // ------------------------- Manage times ----------------------------
    public List<String> getTimes() {
        return this.times;
    }

    private boolean isValidTime(String time) {
        return time.matches(CommonDefinitions.TIME_REGEX);
    }

    public void setTimes(List<String> times) throws InvalidFieldFormatException, RequiredProposalFieldException {
        for(String time: times){
            if(time == null || time.isBlank()){
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.TIME);
            }
            else if(!this.isValidTime(time)){
                throw new InvalidFieldFormatException("Invalid time format. Please use " + CommonDefinitions.TIME_FORMAT_EXTERNAL);
            }
        }

        this.times = times;
    }
    // -------------------------------------------------------------------




    // ---------------------- Manage locations ---------------------------
    public List<String> getLocations() {
        return this.locations;
    }

    private boolean isValidLocation(String location) {
        // decompose the string using like division character the pipe.
        // using -1 you said that there isn't an upper bound for the pipes in the string
        // also said that if you have a string like "pippo|" the string will be divided in ("pippo", "").
        String[] parts = location.split("\\|", -1);

        // if after the division we have 2 pieces then we respect 'Name | 'Address'.
        return parts.length == 2
                && !parts[0].isBlank()
                && !parts[1].isBlank();
    }

    public void setLocations(List<String> locations) throws InvalidFieldFormatException, RequiredProposalFieldException {
        for(String location: locations){
            if (location == null || location.isBlank()) {
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.LOCATION);
            }
            else if(!this.isValidLocation(location)){
                throw new InvalidFieldFormatException("Invalid location format. Please use Name | " +
                        "Address (e.g., Pizzeria Roma | Via Roma 10).");
            }
        }

        this.locations = locations;
    }
    // -------------------------------------------------------------------




    // ------------------------- Manage Roles ----------------------------
    public List<String> getParticipantRoles() {
        return this.participantRoles;
    }
    public List<Integer> getRequiredParticipants() {
        return this.requiredParticipants;
    }


    public void setRoles(List<String> participantRoles,
                         List<Integer> requiredParticipants) throws InvalidFieldFormatException, RequiredProposalFieldException {

        if (participantRoles.size() != requiredParticipants.size()) {
            throw new InvalidFieldFormatException(
                    "Participant roles and required participants must have the same size."
            );
        }

        for (String role : participantRoles) {
            if (role == null || role.isBlank()) {
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.ROLE);
            }
        }

        this.participantRoles = participantRoles;
        this.requiredParticipants = requiredParticipants;
    }

    // -------------------------------------------------------------------




    // ------------------- Manage submission deadline --------------------
    public String getSubmissionDeadline() {
        return this.submissionDeadline;
    }


    private boolean isValidSubmissionDeadline(String submissionDeadline) {
        return submissionDeadline.matches(CommonDefinitions.DATE_TIME_REGEX);
    }


    public void setSubmissionDeadline(String submissionDeadline) throws InvalidFieldFormatException, RequiredProposalFieldException {
        if(submissionDeadline == null || submissionDeadline.isBlank()){
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.SUBMISSION_DEADLINE);
        }
        else if(!this.isValidSubmissionDeadline(submissionDeadline)){
            throw new InvalidFieldFormatException(
                    "Invalid submission deadline format. Please use " + CommonDefinitions.DATE_TIME_FORMAT_EXTERNAL);
        }
        this.submissionDeadline = submissionDeadline;
    }
    // -------------------------------------------------------------------


    public void validateRequiredLists() throws RequiredProposalFieldException {
        if(this.getDates() == null || this.getDates().isEmpty()){
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.DATE);
        }
        else if (this.getTimes() == null || this.getTimes().isEmpty()) {
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.TIME);
        }
        else if (this.getLocations() == null || this.getLocations().isEmpty()) {
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.LOCATION);
        }
        else if (this.getParticipantRoles().isEmpty() ||
                this.getRequiredParticipants().isEmpty() ||
                this.getParticipantRoles() == null ||
                this.getRequiredParticipants() == null) {

            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.ROLE);
        }
    }


}