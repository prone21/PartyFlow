package it.uniroma2.partyflow.app_controllers;

import it.uniroma2.partyflow.beans.HangoutDetailsBean;
import it.uniroma2.partyflow.beans.HangoutPlanProposalBean;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.exceptions.uiexception.InvalidFieldFormatException;

public interface PartyPlannerHangoutPlanning {
    void retrieveCreatedHangouts() throws ApplicationException;

    void proposeHangoutPlan(HangoutPlanProposalBean hangoutPlanProposalBean) throws ApplicationException, InvalidFieldFormatException, DomainConstraintViolationException;
    //review da valutare
    HangoutDetailsBean retrieveHangoutDetails(String hangoutName) throws ApplicationException;
}
