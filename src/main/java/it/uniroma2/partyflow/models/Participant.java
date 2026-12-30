package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;

import java.time.LocalDate;


public class Participant extends User{
    public Participant(String name, String surname, String email, String pwd,
                        LocalDate date, AccountType accountType, Gender gender) throws DomainConstraintViolationException {
        super(name, surname, email, pwd, date, accountType, gender);
    }

}
