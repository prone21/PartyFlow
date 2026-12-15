package it.uniroma2.partyflow.beans;

//NOTE manca il javadoc

public class HangoutOverviewBean {
    private String hangoutName = "";
    private String hangoutDescription = "";

    public HangoutOverviewBean(String hangoutName, String hangoutDescription) {
        this.setHangoutName(hangoutName);
        this.setHangoutDescription(hangoutDescription);
    }

    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }
    public void setHangoutDescription(String hangoutDescription) {
        this.hangoutDescription = hangoutDescription;
    }

    public String getHangoutName() {
        return this.hangoutName;
    }
    public String getHangoutDescription() {
        return this.hangoutDescription;
    }


}
