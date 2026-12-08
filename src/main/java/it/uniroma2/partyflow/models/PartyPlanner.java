package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;


public class PartyPlanner extends User {

    public PartyPlanner(String name, String surname, String email, String pwd,
                        LocalDate date, AccountType accountType, Gender gender) {
        super(name, surname, email, pwd, date, accountType, gender);
    }

    // The set prevents the insertion of hangouts with the same name.
    private final Set<Hangout> createdHangouts = new HashSet<>();


    public Set<Hangout> getCreatedHangouts() {return Set.copyOf(this.createdHangouts);}

}
