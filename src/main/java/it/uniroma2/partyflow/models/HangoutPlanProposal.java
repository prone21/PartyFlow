package it.uniroma2.partyflow.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


//REVIEW TOTALMENTE DA RIELABORARE
public class HangoutPlanProposal {

    private String hangoutName;
    private String partyPlannerEmail;
    private final List<LocalDate> dates;
    private final List<LocalTime> times;
    private final List<String> locations;
    private final List<String> tasks;
    private LocalDateTime submissionDeadline;
    private LocalDateTime sentAt;

    public HangoutPlanProposal(String hangoutName) {
        this.setHangoutName(hangoutName);
        this.dates = new ArrayList<>();
        this.times = new ArrayList<>();
        this.locations = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    public String getHangoutName() {
        return this.hangoutName;
    }

    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }

    public String getPartyPlannerEmail() {
        return this.partyPlannerEmail;
    }

    public void setPartyPlannerEmail(String partyPlannerEmail) {
        this.partyPlannerEmail = partyPlannerEmail;
    }

    public List<LocalDate> getDates() {
        return List.copyOf(this.dates);
    }

    public void addDate(LocalDate date) {
        this.dates.add(date);
    }

    public List<LocalTime> getTimes() {
        return List.copyOf(this.times);
    }

    public void addTime(LocalTime time) {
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

    public LocalDateTime getSubmissionDeadline() {
        return this.submissionDeadline;
    }

    public void defineSubmissionDeadline(LocalDateTime deadline) {
        this.submissionDeadline = deadline;
    }

    public boolean hasSubmissionDeadlineExpired() {
        return !LocalDateTime.now().isBefore(this.submissionDeadline);
    }

    public LocalDateTime getSentAt() {
        return this.sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}