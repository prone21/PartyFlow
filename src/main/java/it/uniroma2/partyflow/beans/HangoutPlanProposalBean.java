package it.uniroma2.partyflow.beans;

import it.uniroma2.partyflow.enums.PROPOSAL_FIELDS;
import it.uniroma2.partyflow.exceptions.uiexception.InvalidFieldFormatException;
import it.uniroma2.partyflow.exceptions.uiexception.RequiredProposalFieldException;
import it.uniroma2.partyflow.utilities.CommonDefinitions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

//NOTE manca il javadoc

public class HangoutPlanProposalBean {
    private String hangoutName;
    private List<String> dates = new ArrayList<>();
    private List<String> times = new ArrayList<>();
    private List<String> locations =  new ArrayList<>();
    private List<String> participantRoles =  new ArrayList<>();
    private List<Integer> requiredParticipants =  new ArrayList<>();
    private String submissionDeadline = "";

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
        /*
         * Defines the expected date format:
         * dd   = two-digit day
         * MM   = two-digit month
         * uuuu = four-digit year
         *
         * STRICT mode ensures that the date actually exists.
         */

        // Defines the expected date format and enables strict validation.
        DateTimeFormatter formatter = CommonDefinitions.DATE_FORMATTER;

        try {
            LocalDate.parse(date, formatter);
        } catch (DateTimeParseException _) {
            // Thrown when the date doesn't respect the format
            return false;
        }

        return true;
    }
    public void setDates(List<String> dates) throws InvalidFieldFormatException, RequiredProposalFieldException {
        if(dates == null || dates.isEmpty()){
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.DATE);
        }
        for(String date: dates){
            if(date == null || date.isBlank()){
                throw new RequiredProposalFieldException(PROPOSAL_FIELDS.DATE);
            }
            else if(!this.isValidDate(date)){
                throw new InvalidFieldFormatException("Invalid date. Please enter an existing date in " +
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
        /*
         * Defines the expected time format:
         * HH = two-digit hour (00-23)
         * mm = two-digit minute (00-59)
         *
         * STRICT mode ensures that the time is valid.
         */

        DateTimeFormatter formatter = CommonDefinitions.TIME_FORMATTER;

        try {
            LocalTime.parse(time, formatter);
        } catch (DateTimeParseException _) {
            // Thrown when the time is invalid or does not respect the format.
            return false;
        }

        return true;
    }



    public void setTimes(List<String> times) throws InvalidFieldFormatException, RequiredProposalFieldException {
        if(times == null || times.isEmpty()){
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.TIME);
        }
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
        // decompose the string using like division character dhe pipe.
        // using -1 you said that there isn't an upper bound for the pipes in the string
        // also said that if you have a string like "pippo|" the string will be divided in ("pippo", "").
        String[] parts = location.split("\\|", -1);

        // if after the division we have 2 pieces then we respect 'Name | 'Address'.
        return parts.length == 2
                && !parts[0].isBlank()
                && !parts[1].isBlank();
    }

    public void setLocations(List<String> locations) throws InvalidFieldFormatException, RequiredProposalFieldException {
        if(locations == null || locations.isEmpty()){
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.LOCATION);
        }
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


    //REVIEW OCCHIO
    public void setRoles(List<String> participantRoles,
                         List<Integer> requiredParticipants) throws InvalidFieldFormatException, RequiredProposalFieldException {
        if(participantRoles == null || participantRoles.isEmpty() ||
                requiredParticipants == null || requiredParticipants.isEmpty()){

            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.ROLE);
        }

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
//REVIEW OCCHIO
    public String getSubmissionDeadline() {
        return this.submissionDeadline;
    }


    private boolean isValidSubmissionDeadline(String submissionDeadline) {
        /*
         * Defines the expected date and time format:
         * dd   = two-digit day
         * MM   = two-digit month
         * uuuu = four-digit year
         * HH   = two-digit hour (00-23)
         * mm   = two-digit minute (00-59)
         *
         * STRICT mode ensures that both date and time are valid.
         */

        DateTimeFormatter formatter = CommonDefinitions.DATE_TIME_FORMATTER;

        try {
            LocalDateTime.parse(submissionDeadline, formatter);
        } catch (DateTimeParseException _) {
            return false;
        }

        return true;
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
        if(this.getDates().isEmpty()){
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.DATE);
        }
        else if (this.getTimes().isEmpty()) {
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.TIME);
        }
        else if (this.getLocations().isEmpty()) {
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.LOCATION);
        }
        else if (this.getParticipantRoles().isEmpty() ||
                this.getRequiredParticipants().isEmpty()) {
            throw new RequiredProposalFieldException(PROPOSAL_FIELDS.ROLE);
        }
    }


}