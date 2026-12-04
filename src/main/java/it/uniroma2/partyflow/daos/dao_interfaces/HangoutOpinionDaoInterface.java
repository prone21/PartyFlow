package it.uniroma2.partyflow.daos.dao_interfaces;

import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.models.HangoutOpinion;

import java.util.List;
import java.util.TreeMap;

/**
 * Defines persistence operations related to the hangout opinions,
 * independently of the underlying persistence technology.
 */

public interface HangoutOpinionDaoInterface {
    //REVIEW da rivedere
    TreeMap<String, List<HangoutOpinion>> retriveHangoutOpinions(String emailUser) throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException, PersistenceGenericException;


    /**
     * Counts the unviewed hangout opinions associated with the hangouts
     * managed by the specified party planner.
     *
     * @param partyPlannerEmail the email address identifying the party planner
     * @return the number of unviewed hangout opinions, or zero if none exist
     * @throws PersistenceServiceUnavailableException if the persistence service is unavailable
     * @throws InvalidPersistenceTypeException if the configured persistence type is invalid
     * @throws InfosNotAvailable if the requested information cannot be retrieved
     * @throws PersistenceGenericException if an unexpected persistence error occurs
     * @throws PersistenceConstraintViolationException if a persistence constraint is violated
     */
    int numOfDanglingHangoutOpinion(String partyPlannerEmail) throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException, InfosNotAvailable,
            PersistenceGenericException, PersistenceConstraintViolationException;


}
