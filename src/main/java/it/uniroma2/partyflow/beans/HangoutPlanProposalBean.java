package it.uniroma2.partyflow.beans;

import java.util.ArrayList;
import java.util.List;

//REVIEW da rivedere non mi convince
public class HangoutPlanProposalBean {
    private String hangoutName;
    private final List<String> dates;
    private final List<String> times;
    private final List<String> locations;
    private final List<String> tasks;
    private String submissionDeadline;
    private String partyPlannerEmail;
    private String sentAt;

    public HangoutPlanProposalBean(String hangoutName) {
        this.setHangoutName(hangoutName);
        this.dates = new ArrayList<>();
        this.times = new ArrayList<>();
        this.locations = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    public HangoutPlanProposalBean(String hangoutName,
                                   String partyPlannerEmail,
                                   String sentAt,
                                   String submissionDeadline) {

        this(hangoutName);

        this.setPartyPlannerEmail(partyPlannerEmail);
        this.setSentAt(sentAt);
        this.defineSubmissionDeadline(submissionDeadline);
    }

    public String getHangoutName() {
        return this.hangoutName;
    }

    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }

    public List<String> getDates() {
        return List.copyOf(this.dates);
    }

    public void addDate(String date) {
        this.dates.add(date);
    }

    public List<String> getTimes() {
        return List.copyOf(this.times);
    }

    public void addTime(String time) {
        this.times.add(time);
    }

    public List<String> getLocations() {
        return List.copyOf(this.locations);
    }

    public void addLocation(String location) {
        this.locations.add(location);
    }

    public List<String> getTasks() {
        return List.copyOf(this.tasks);
    }

    public void addTask(String task) {
        this.tasks.add(task);
    }

    public String getSubmissionDeadline() {
        return this.submissionDeadline;
    }

    public void defineSubmissionDeadline(String deadline) {
        this.submissionDeadline = deadline;
    }

    public String getPartyPlannerEmail() {
        return this.partyPlannerEmail;
    }

    public void setPartyPlannerEmail(String partyPlannerEmail) {
        this.partyPlannerEmail = partyPlannerEmail;
    }

    public String getSentAt() {
        return this.sentAt;
    }

    public void setSentAt(String sentAt) {
        this.sentAt = sentAt;
    }

}
