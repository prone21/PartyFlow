package it.uniroma2.partyflow.daos.dao_interfaces;

import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.models.Hangout;

import java.util.LinkedHashMap;
import java.util.Map;

//NOTE manca il javadoc

/**
 * Defines persistence operations related to hangouts,
 * independently of the underlying persistence technology.
 */
public interface HangoutDaoInterface {
    /**
     * Counts the hangouts managed by the specified party planner
     * that are awaiting tie resolution.
     *
     * @param partyPlannerEmail the email address identifying the party planner
     * @return the number of hangouts awaiting tie resolution, or zero if none exist
     * @throws PersistenceServiceUnavailableException if the persistence service is unavailable
     * @throws InvalidPersistenceTypeException if the configured persistence type is invalid
     * @throws PersistenceGenericException if an unexpected persistence error occurs
     * @throws InfosNotAvailable if the requested information cannot be retrieved
     * @throws PersistenceConstraintViolationException if a persistence constraint is violated
     */
    int numOfTiesToResolve(String partyPlannerEmail)
            throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException,
            PersistenceGenericException, InfosNotAvailable,
            PersistenceConstraintViolationException;

    Map<String, Hangout> listAllCreatedHangout(String partyPlannerUserEmail)
            throws PersistenceGenericException, DomainConstraintViolationException,
            EntityNotFound, PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException;

    Hangout retriveHangout(String hangoutName)
            throws EntityNotFound, PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException,
            PersistenceGenericException, DomainConstraintViolationException;

}
