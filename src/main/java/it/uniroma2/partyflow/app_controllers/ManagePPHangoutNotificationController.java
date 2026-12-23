package it.uniroma2.partyflow.app_controllers;

import it.uniroma2.partyflow.beans.HangoutOpinionBean;
import it.uniroma2.partyflow.daos.dao_factories.DaoAbstractFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutOpinionDaoInterface;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.systemexception.UnauthorizedOperationException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.models.HangoutOpinion;
import it.uniroma2.partyflow.utilities.UserSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Application controller responsible for managing hangout-related
 * notifications addressed to the party planner.
 */

public class ManagePPHangoutNotificationController{

}

/*
public class ManagePPHangoutNotificationController {
    //REVIEW da vedere
    private static final String HANGOUT_OPINION_ERRSTR = "Hangout opinion visualization failed: ";

    private static final String HANGOUT_NOTIFICATION_ERRSTR = "Hangout notifications retrieval failed: ";


    /**
     * Retrieves the total number of pending hangout notifications
     * for the currently authenticated party planner.
     *
     * <p>The total is calculated by summing the number of unresolved
     * ties and the number of pending hangout opinions associated
     * with the party planner's hangouts.</p>
     *
     * <p>Access is restricted to users with the PARTY_PLANNER account type.
     * Persistence-related errors are logged and handled according
     * to their severity.</p>
     *
     * @return the total number of pending notifications as a String
     * @throws ApplicationException if the user is not authorized,
     *         a persistence operation fails, or the requested
     *         information cannot be retrieved

    public String numOfDanglingHangoutNotifications() throws ApplicationException {

        try{
            UserSession session = UserSession.getInstance();

            if(session.getUserAccountType() == AccountType.PARTY_PLANNER) {
                // obtain the party planner's email
                String partyPlannerEmail = session.getUserEmail();

                // ask to dao the no of relative notifications and sum all of them
                DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
                HangoutDaoInterface hangoutDao = daoAbstractFactory.getHangoutDao();
                HangoutOpinionDaoInterface hangoutOpinionDao = daoAbstractFactory.getHangoutOpinionDao();

                return String.valueOf(hangoutDao.numOfTiesToResolve(partyPlannerEmail) + hangoutOpinionDao.numOfDanglingHangoutOpinion(partyPlannerEmail));
            }
            else{
                throw new UnauthorizedOperationException();
            }
        }

        catch (InvalidPersistenceTypeException | InternalException e){

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_NOTIFICATION_ERRSTR + e.getMessage(),e);

            handlerSystemError.handleFatalError(e);
            return null;
        }

       catch (PersistenceGenericException | PersistenceConstraintViolationException  e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_NOTIFICATION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException( "An unexpected error occurred while loading your hangout notifications. " +
                    "Please try again.");
        }

        catch (PersistenceServiceUnavailableException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_NOTIFICATION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("We couldn't load your hangout notifications because the service is currently unavailable. " +
                    "Please try again later.");
        }

        catch (InfosNotAvailable e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_NOTIFICATION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("We couldn't retrieve your pending hangout notifications. " +
                    "Please try again later.");
        }

        catch(UnauthorizedOperationException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_NOTIFICATION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException(
                    "You don't have permission to access these hangout notifications. " +
                            "This feature is only available to party planners.");
        }

    }

    //REVIEW da rivedere non mi convince
    public void viewTies(){
    }

    //REVIEW secondo me non va bene il nome
    public TreeMap<String, List<HangoutOpinionBean>> viewHangoutOpinion() throws ApplicationException {
        try{
            // ------- retrive the user of the session --------
            UserSession userSession = UserSession.getInstance();
            String userEmail = userSession.getUserEmail();
            // ------------------------------------------------

            // ------- ask to persistence layer to retrive the hangout opinions -------
            DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
            HangoutOpinionDaoInterface hangoutOpinionDao = daoAbstractFactory.getHangoutOpinionDao();
            TreeMap<String, List<HangoutOpinion>> hangoutOpinions =
                    hangoutOpinionDao.retriveHangoutOpinions(userEmail);
            // ------------------------------------------------------------------------

            // ------- convert the HangoutOpinion in HangoutOpinionBean>> -------
            TreeMap<String, List<HangoutOpinionBean>> hangoutOpinionBeans =
                    new TreeMap<>();

            for (Map.Entry<String, List<HangoutOpinion>> entry : hangoutOpinions.entrySet()) {

                List<HangoutOpinionBean> beans = new ArrayList<>();

                for (HangoutOpinion opinion : entry.getValue()) {

                    HangoutOpinionBean bean = new HangoutOpinionBean(
                            opinion.getHangoutName(),
                            opinion.getParticipant(),
                            opinion.getHangoutDate().toString(),
                            opinion.getHangoutTime().toString(),
                            opinion.getHangoutLocation(),
                            opinion.getHangoutParticipationRole()
                    );

                    beans.add(bean);
                }

                hangoutOpinionBeans.put(entry.getKey(), beans);
            }

            return hangoutOpinionBeans;

            // ------------------------------------------------------------------

        }

        catch (PersistenceGenericException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_OPINION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("An unexpected error occurred while visualizing your hangout opions. " +
                    "Please try again.");
        }

        catch (PersistenceServiceUnavailableException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_OPINION_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("We couldn't visualize your hangout opinions" +
                    " because the service is currently unavailable. " +
                    "Please try again later.");
        }
        catch (InvalidPersistenceTypeException | InternalException e){

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(HANGOUT_OPINION_ERRSTR + e.getMessage(),e);

            handlerSystemError.handleFatalError(e);
            return null;
        }
    }
}

 */
