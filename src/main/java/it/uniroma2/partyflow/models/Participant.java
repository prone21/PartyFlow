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

}
