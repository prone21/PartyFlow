package it.uniroma2.partyflow.app_controllers;

import it.uniroma2.partyflow.beans.HangoutOpinionBean;
import it.uniroma2.partyflow.beans.HangoutPlanProposalBean;
import it.uniroma2.partyflow.daos.dao_factories.DaoAbstractFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutOpinionDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutPlanProposalDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.InvalidPersistenceTypeException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceGenericException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceServiceUnavailableException;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.models.HangoutOpinion;
import it.uniroma2.partyflow.models.HangoutPlanProposal;
import it.uniroma2.partyflow.utilities.UserSession;

import java.util.ArrayList;
import java.util.List;

// REVIEW controller totalmente da rivedere

public class ManagePNotificationController {
    private static final String HANGOUT_OPINION_ERRSTR = "Hangout Plan Proposal visualization failed: ";

  /*  public List<HangoutPlanProposalBean> viewHangoutPlanProposal() throws ApplicationException {
        try{
            // ------- retrive the user of the session --------
            UserSession userSession = UserSession.getInstance();
            String userEmail = userSession.getUserEmail();
            // ------------------------------------------------

            // ------- ask to persistence layer to retrive the hangout opinions -------
            DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
            HangoutPlanProposalDaoInterface hangoutPlanProposalDao = daoAbstractFactory.getHangoutPlanProposalDao();
           /* List<HangoutPlanProposal> hangoutPlanProposals =
                    hangoutPlanProposalDao(userEmail);


            // ------------------------------------------------------------------------

            // ------- convert the HangoutPlanProposal in HangoutPlanProposalBean -------
            List<HangoutPlanProposalBean> proposals = new ArrayList<>();

            for (HangoutPlanProposal proposal : hangoutPlanProposals) {

                HangoutPlanProposalBean bean = new HangoutPlanProposalBean(
                        proposal.getHangoutName(),
                        proposal.getPartyPlannerEmail(),
                        proposal.getSentAt().toString(),
                        proposal.getSubmissionDeadline().toString()
                );

                proposals.add(bean);
            }

            return proposals;
            // --------------------------------------------------------------------------



        }

        catch (PersistenceGenericException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_OPINION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("An unexpected error occurred while visualizing your hangout plan proposals. " +
                    "Please try again.");
        }

        /*catch (PersistenceServiceUnavailableException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_OPINION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("We couldn't visualize your hangout plan proposals" +
                    " because the service is currently unavailable. " +
                    "Please try again later.");
        }

         */
       /* catch (InvalidPersistenceTypeException | InternalException e){

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_OPINION_ERRSTR + e.getMessage(),e);

            handlerSystemError.handleFatalError(e);
            return null;
        }


    }

        */
}
