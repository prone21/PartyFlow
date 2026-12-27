package it.uniroma2.partyflow.beans;

import it.uniroma2.partyflow.enums.HangoutState;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;


import java.util.HashSet;
import java.util.Set;

//NOTE manga il javadoc


public class HangoutDetailsBean {
    private String hangoutName = "";
    private String hangoutDescription = "";
    private HangoutState hangoutState = null;
    private String partyPlannerEmail = "";
    private final Set<String> participants = new HashSet<>();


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
    public void setParticipants(Set<String> participants) throws DomainConstraintViolationException {
        if(participants == null || participants.isEmpty()){
            throw new DomainConstraintViolationException(
                    "Hangout details must include at least one participant.");
        }
        this.participants.clear();
        this.participants.addAll(participants);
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
    public String getState() {
        return switch (this.hangoutState) {
            case CREATED, PLANNED -> this.hangoutState.toString();
            case IN_PLANNING -> "Planning in progress";
            case WAITING_FOR_TIE_RESOLUTION -> "Tie resolution required";
        };
    }
    public Set<String> getParticipants() {return this.participants;}
    // ---------------------------------



}
