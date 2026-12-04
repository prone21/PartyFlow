package it.uniroma2.partyflow.models;

import java.time.LocalDate;
import java.time.LocalTime;

// REVIEW è da vedere se vanno bene gli attributi o bisogna levare/add qualcosa

public class HangoutOpinion {
    private String hangoutName;
    private String participant;
    private LocalDate hangoutDate;
    private LocalTime hangoutTime;
    private String hangoutLocation;
    private String hangoutParticipationRole;

    public HangoutOpinion(String hangoutName,
                          String participant,
                          LocalDate hangoutDate,
                          LocalTime hangoutTime,
                          String hangoutLocation,
                          String hangoutParticipationRole) {

        this.setHangoutName(hangoutName);
        this.setParticipant(participant);
        this.setHangoutDate(hangoutDate);
        this.setHangoutTime(hangoutTime);
        this.setHangoutLocation(hangoutLocation);
        this.setHangoutParticipationRole(hangoutParticipationRole);
    }

    public String getHangoutName() {
        return this.hangoutName;
    }

    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }

    public String getParticipant() {
        return this.participant;
    }

    public void setParticipant(String participant) {
        this.participant = participant;
    }

    public LocalDate getHangoutDate() {
        return this.hangoutDate;
    }

    public void setHangoutDate(LocalDate hangoutDate) {
        this.hangoutDate = hangoutDate;
    }

    public LocalTime getHangoutTime() {
        return this.hangoutTime;
    }

    public void setHangoutTime(LocalTime hangoutTime) {
        this.hangoutTime = hangoutTime;
    }

    public String getHangoutLocation() {
        return this.hangoutLocation;
    }

    public void setHangoutLocation(String hangoutLocation) {
        this.hangoutLocation = hangoutLocation;
    }

    public String getHangoutParticipationRole() {
        return this.hangoutParticipationRole;
    }

    public void setHangoutParticipationRole(String hangoutParticipationRole) {
        this.hangoutParticipationRole = hangoutParticipationRole;
    }
}
