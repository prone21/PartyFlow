package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


public class PartyPlanner extends User {

    public PartyPlanner(String name, String surname, String email, String pwd,
                        LocalDate date, AccountType accountType, Gender gender) {
        super(name, surname, email, pwd, date, accountType, gender);
    }

    private  Map<String, Hangout> createdHangouts = new HashMap<>();


    public Set<Hangout> getCreatedHangouts() {
        return Set.copyOf(this.createdHangouts.values());
    }

    public void addNewHangout(Hangout newHangout){
        this.createdHangouts.putIfAbsent(
                newHangout.getHangoutName(), newHangout);
    }


    // ------------------- domain operations ----------------------------
    public Set<HangoutOpinion> obtainHangoutOpinion(Hangout hangout) {

        Hangout storedHangout = this.createdHangouts.get(
                hangout.getHangoutName()
        );

        if (storedHangout == null) {
            return Set.of();
        }

        return storedHangout.getHangoutOpinions();
    }

    public void propose(){
        //TODO
    }

    // ------------------------------------------------------------------

}
