package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;


public class Participant extends User{
    public Participant(String name, String surname, String email, String pwd,
                        LocalDate date, AccountType accountType, Gender gender) {
        super(name, surname, email, pwd, date, accountType, gender);
    }

    // The set prevents the insertion of hangouts with the same name.
    private final Set<Hangout> joinedHangouts = new HashSet<>();

    // TODO da definire come identificare un plans, quando sono uguali o diversi, ecc...
    private final Set<HangoutPlan> hangoutPlans = new HashSet<>();
}
