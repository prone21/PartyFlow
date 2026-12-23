package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.daos.dao_factories.DaoAbstractFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.exceptions.daoexception.EntityNotFound;
import it.uniroma2.partyflow.exceptions.daoexception.InvalidPersistenceTypeException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceGenericException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceServiceUnavailableException;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;

import java.time.LocalDate;
import java.util.*;

//NOTE manca solo il javadoc

public class PartyPlanner extends User {

    public PartyPlanner(String name, String surname, String email, String pwd,
                        LocalDate date, AccountType accountType, Gender gender) {
        super(name, surname, email, pwd, date, accountType, gender);
    }

    public PartyPlanner(User user) {
        super(user.getName(), user.getSurname(), user.getEmail(), user.getPwd(),
               user.getDateOfBirth(), user.getAccountType(), user.getGender());
    }

    private final Set<Hangout> createdHangouts = new HashSet<>();


    // ------------------- domain operations ----------------------------

    // everytime you send the getCreatedHangouts message you obtain the
    // current list of hangouts
    // this model is obviously called by a controller so is its task to manage its exception
    public Set<Hangout> getCreatedHangouts() throws PersistenceGenericException, PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException, EntityNotFound, DomainConstraintViolationException {
        DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
        HangoutDaoInterface hangoutDaoInterface = daoAbstractFactory.getHangoutDao();
        this.createdHangouts.addAll(hangoutDaoInterface.listAllCreatedHangout(this.getEmail()).values());
        return this.createdHangouts;
    }

    // ------------------------------------------------------------------

    //NOTE per il set di created hangout ci sta l'invariante del fatto che hangout ha il nome del party planner
    /*
    private void setCreatedHangouts(LinkedHashMap<String, Hangout> createdHangouts)
        throws DomainConstraintViolationException {

    for (Hangout hangout : createdHangouts.values()) {
        if (!this.getEmail().equals(hangout.getPartyPlannerEmail())) {
            throw new DomainConstraintViolationException();
        }
    }

    this.createdHangouts = new LinkedHashMap<>(createdHangouts);
}
     */

}
