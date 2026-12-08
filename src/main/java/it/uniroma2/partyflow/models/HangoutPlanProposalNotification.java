package it.uniroma2.partyflow.models;

public class HangoutPlanProposalNotification {

    private final PartyPlanner sender;
    private final Hangout hangout;

    public HangoutPlanProposalNotification(PartyPlanner partyPlanner, Hangout hangout) {
        this.sender = partyPlanner;
        this.hangout = hangout;
    }

    public PartyPlanner identifySender() {
        return this.sender;
    }

    public Hangout getHangout() {
        return this.hangout;
    }

}
