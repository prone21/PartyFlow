package it.uniroma2.partyflow.beans;

public class HangoutPlanProposalBean {

    private String[] dates;
    private String[] times;
    private String[] locations;
    private String[] participantRoles;
    private int[] requiredParticipants;
    private String submissionDeadline;

    public HangoutPlanProposalBean() {
    }

    public String[] getDates() {
        return dates;
    }

    public void setDates(String[] dates) {
        this.dates = dates;
    }

    public String[] getTimes() {
        return times;
    }

    public void setTimes(String[] times) {
        this.times = times;
    }

    public String[] getLocations() {
        return locations;
    }

    public void setLocations(String[] locations) {
        this.locations = locations;
    }

    public String[] getParticipantRoles() {
        return participantRoles;
    }

    public void setParticipantRoles(String[] participantRoles) {
        this.participantRoles = participantRoles;
    }

    public int[] getRequiredParticipants() {
        return requiredParticipants;
    }

    public void setRequiredParticipants(int[] requiredParticipants) {
        this.requiredParticipants = requiredParticipants;
    }

    public String getSubmissionDeadline() {
        return submissionDeadline;
    }

    public void setSubmissionDeadline(String submissionDeadline) {
        this.submissionDeadline = submissionDeadline;
    }
}