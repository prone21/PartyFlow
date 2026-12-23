package it.uniroma2.partyflow.app_controllers;

import it.uniroma2.partyflow.beans.HangoutDetailsBean;
import it.uniroma2.partyflow.beans.HangoutPlanProposalBean;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;

public interface PartyPlannerHangoutPlanning {
    void retrieveCreatedHangouts() throws ApplicationException;

    void proposeHangoutPlan(HangoutPlanProposalBean hangoutPlanProposalBean) throws ApplicationException;
    //review da valutare
    HangoutDetailsBean retrieveHangoutDetails(String hangoutName) throws ApplicationException;
/*
    boolean proposeHangoutPlan(HangoutPlanProposalBean proposal, HangoutBean hangout,
                               PartyPlannerBean partyPlanner);
    boolean retriveHangoutOpinions(PartyPlannerBean partyPlanner,  HangoutBean hangout);
    void sendHangoutPlan(HangoutPlanBean plan);

 */
}
