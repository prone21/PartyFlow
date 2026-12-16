package it.uniroma2.partyflow.beans;

import it.uniroma2.partyflow.enums.HangoutState;


import java.util.Set;

//NOTE manga il javadoc


public class HangoutDetailsBean {
    private String hangoutName = "";
    private String hangoutDescription = "";
    private HangoutState hangoutState = null;
    private String partyPlannerEmail = "";
    private Set<String> participants;


    public HangoutDetailsBean(String hangoutName, String hangoutDescription, String partyPlannerEmail, HangoutState state,
                              Set<String> participants) {
        this.setHangoutName(hangoutName);
        this.setHangoutDescription(hangoutDescription);
        this.setPartyPlannerEmail(partyPlannerEmail);
        this.setState(state);
        this.setParticipants(participants);
    }
    public HangoutDetailsBean(String hangoutName, String hangoutDescription, String partyPlannerEmail, HangoutState state){
        this.setHangoutName(hangoutName);
        this.setHangoutDescription(hangoutDescription);
        this.setPartyPlannerEmail(partyPlannerEmail);
        this.setState(state);
    }



    // ----------- SETTER --------------
    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }
    public void setHangoutDescription(String hangoutDescription) {
        this.hangoutDescription = hangoutDescription;
    }
    public void setPartyPlannerEmail(String partyPlannerEmail) {this.partyPlannerEmail = partyPlannerEmail;}
    public void setState(HangoutState hangoutState) {this.hangoutState = hangoutState;}
    public void setParticipants(Set<String> participants) {
        this.participants = participants;
    }
    // ---------------------------------

    // ----------- GETTER --------------
    public String getHangoutName() {
        return this.hangoutName;
    }
    public String getHangoutDescription() {
        return this.hangoutDescription;
    }
    public String getPartyPlannerEmail() {return this.partyPlannerEmail;}
    public HangoutState getState() {return this.hangoutState;}
    public Set<String> getParticipants() {return this.participants;}
    // ---------------------------------



}
