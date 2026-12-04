package it.uniroma2.partyflow.beans;

/*REVIEW
     0) non so nemmeno se va bene, è da rivalutare
     1) manca tutta la parte di controlli sintattici
     2) è da vedere se vanno bene gli attributi o bisogna levare/add qualcosa
 */

public class HangoutOpinionBean {
    private String hangoutName;
    private String participant;
    private String hangoutDate;
    private String hangoutTime;
    private String hangoutLocation;
    private String hangoutParticipationRole;

    public HangoutOpinionBean(String hangoutName, String participant,
                              String hangoutDate, String hangoutTime, String hangoutLocation,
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

    public String getHangoutDate() {
        return this.hangoutDate;
    }

    public void setHangoutDate(String hangoutDate) {
        this.hangoutDate = hangoutDate;
    }

    public String getHangoutTime() {
        return this.hangoutTime;
    }

    public void setHangoutTime(String hangoutTime) {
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
        this.hangoutParticipationRole =
                hangoutParticipationRole;
    }
}
