package it.uniroma2.partyflow.daos.dao_interfaces;

import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.models.HangoutPlanProposal;


public interface HangoutPlanProposalDaoInterface {
    void insertHangoutPlanProposal(HangoutPlanProposal hangoutPlanProposal)
            throws PersistenceServiceUnavailableException,
                   InvalidPersistenceTypeException, PersistenceGenericException,
                   DuplicateEntityException, PersistenceConstraintViolationException;
}
