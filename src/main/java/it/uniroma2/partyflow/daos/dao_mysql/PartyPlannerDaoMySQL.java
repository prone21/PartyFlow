package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.models.PartyPlanner;
import it.uniroma2.partyflow.models.User;
import it.uniroma2.partyflow.utilities.daoHelpers.QueryMySQLManager;

import java.sql.Connection;

/**
 * MySQL implementation of the Data Access Object (DAO) responsible
 * for managing party planner persistence.
 */

public class PartyPlannerDaoMySQL {

    private Connection conn = null;

    private void connect() throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException {

        this.conn = ConnectionFactory.getConnection();
    }



    /**
     * Persists a user as a party planner by delegating the insertion
     * of their email into the partyplanner table to QueryMySQLManager.
     *
     * @param user the user to persist as a party planner
     * @throws PersistenceServiceUnavailableException  if the database is unavailable
     * @throws PersistenceConstraintViolationException if a database constraint is violated
     * @throws DuplicateEntityException                if the party planner already exists
     * @throws PersistenceGenericException             if an unexpected SQL error occurs
     * @throws InvalidPersistenceTypeException         if MySQL is not the configured persistence type
     */

    public void insertPartyPlanner(User user) throws PersistenceServiceUnavailableException,
            PersistenceConstraintViolationException, DuplicateEntityException, PersistenceGenericException, InvalidPersistenceTypeException {

        QueryMySQLManager.persistAccountType(user.getEmail(), AccountType.PARTY_PLANNER);

    }

    /**
     * Checks whether a party planner with the specified email exists
     * in the MySQL database.
     *
     * <p>Delegates the existence check to QueryMySQLManager.</p>
     *
     * @param email the email address identifying the party planner
     * @return true if the party planner exists, false otherwise
     * @throws PersistenceGenericException if an unexpected SQL error occurs
     * @throws PersistenceServiceUnavailableException if the database is unavailable
     * @throws InvalidPersistenceTypeException if MySQL is not the configured persistence type
     */
    public boolean existsPartyPlanner(String email) throws PersistenceGenericException, PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        return QueryMySQLManager.exists(email, AccountType.PARTY_PLANNER);
    }

    public PartyPlanner retrivePartyPlanner(String email) throws PersistenceGenericException, EntityNotFound, PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        UserDaoMySQL userDaoMySQL = new UserDaoMySQL();
        User partyPlanner = userDaoMySQL.retriveUserByEmail(email);
        return new PartyPlanner(partyPlanner.getName(), partyPlanner.getSurname(),
                partyPlanner.getEmail(), partyPlanner.getPwd(),
                partyPlanner.getDateOfBirth(), partyPlanner.getAccountType(),
                partyPlanner.getGender());
    }


}