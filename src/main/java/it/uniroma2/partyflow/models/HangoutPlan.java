package it.uniroma2.partyflow.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

//REVIEW in generale valuta se servono cose mutabili o non e se copiare o non

public class HangoutPlan {
    private LocalDate date;
    private LocalTime time;
    private String location;
    private Set<String> participantRoles;
    private final PartyPlanner partyPlanner;
    private final Hangout hangout;

    public HangoutPlan(PartyPlanner partyPlanner, Hangout hangout) {
        this.partyPlanner = partyPlanner;
        this.hangout = hangout;
    }

    public void defineDate(LocalDate date) {
        this.date = date;
    }

    public void defineTime(LocalTime time) {
        this.time = time;
    }

    public void defineLocation(String location) {
        this.location = location;
    }

    public void defineParticipantRoles(Set<String> participantRoles) {
        this.participantRoles = participantRoles;
    }

    public PartyPlanner identifyPlanner() {
        return this.partyPlanner;
    }
    public Hangout getHangout() {
        return this.hangout;
    }

}
