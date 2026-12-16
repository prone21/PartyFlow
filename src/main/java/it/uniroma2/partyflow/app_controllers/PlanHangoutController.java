package it.uniroma2.partyflow.app_controllers;

import it.uniroma2.partyflow.beans.HangoutDetailsBean;
import it.uniroma2.partyflow.beans.HangoutOverviewBean;
import it.uniroma2.partyflow.daos.dao_factories.DaoAbstractFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.UserDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers.MyHangoutsGraphicControllerGUI;
import it.uniroma2.partyflow.models.Hangout;
import it.uniroma2.partyflow.models.Participant;
import it.uniroma2.partyflow.models.PartyPlanner;
import it.uniroma2.partyflow.utilities.UserSession;

import java.util.*;


//NOTE è finito per ora, devi solo fa il javadoc

public class PlanHangoutController implements ParticipantHangoutPlanning, PartyPlannerHangoutPlanning {
    private static final String PLANNING_ERRSTR = "Failed to plan the hangout: ";

    private static UserSession userSession = null;

    static {
        try {
            userSession = UserSession.getInstance();
        }
        catch(InternalException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(),e);

            handlerSystemError.handleFatalError(e);
        }
    }

    private MyHangoutsGraphicControllerGUI myHangoutsGraphicControllerGUI = null;

    //NOTE costruttori work in progress, ma questo fa bene
    public PlanHangoutController(MyHangoutsGraphicControllerGUI myHangoutsGraphicControllerGUI) {
        this.myHangoutsGraphicControllerGUI = myHangoutsGraphicControllerGUI;
    }

    public PlanHangoutController() {}

    // order the linkedhasmap by keys in alphabetical order
    // NOTE spiega perchè fai qua l'ordinamento per visualizzare
    private LinkedHashMap <String, Hangout> sortHangoutsByName (LinkedHashMap <String, Hangout> hangouts){
        return new LinkedHashMap<>(new TreeMap<>(hangouts));
    }

    @Override
    public void retrieveCreatedHangouts() throws ApplicationException {
        try{

            // -------- obtain the createdHangouts from the PartyPlanner ------------
            DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
            UserDaoInterface userDao = daoAbstractFactory.getUserDao();
            PartyPlanner partyPlanner = new PartyPlanner(userDao.retriveUserByEmail(userSession.getUserEmail()));
            LinkedHashMap<String, Hangout> createdHangouts = partyPlanner.getCreatedHangouts();
            // ----------------------------------------------------------------------

            createdHangouts = this.sortHangoutsByName(createdHangouts);

            // -------- convert the Hangouts in HangoutOverviewBeans ---------
            List<HangoutOverviewBean> createdHangoutBeans = new ArrayList<>();

            for (Hangout hangout : createdHangouts.values()) {

                HangoutOverviewBean bean = new HangoutOverviewBean(
                        hangout.getHangoutName(), hangout.getDescription() );

                createdHangoutBeans.add(bean);
            }
            // ---------------------------------------------------------------


            this.myHangoutsGraphicControllerGUI.displayCreatedHangouts(createdHangoutBeans);
        }

        catch (PersistenceGenericException | PersistenceConstraintViolationException |
               DomainConstraintViolationException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException("An unexpected error occurred while retrieving your hangouts. " +
                    "Please try again.");
        }
        catch (PersistenceServiceUnavailableException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException("The service is temporarily unavailable. " +
                    "Please try again later.");

        }
        catch (InvalidPersistenceTypeException e) {

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            handlerSystemError.handleFatalError(e);
        }
        catch (EntityNotFound e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException("Some information required to retrieve your hangouts could not be found. " +
                    "Please try again.");

        }

    }

    public HangoutDetailsBean retrieveHangoutDetails(String hangoutName) throws ApplicationException {
        try{
            // ----------------------- obtain the hangout -------------------------------
            DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
            HangoutDaoInterface hangoutDaoInterface = daoAbstractFactory.getHangoutDao();

            Hangout hangout = hangoutDaoInterface.retriveHangout(hangoutName);
            // --------------------------------------------------------------------------

            // ------------ convert the hangout to the hangout details bean -------------
            HangoutDetailsBean hangoutDetailsBean = new HangoutDetailsBean(
                    hangout.getHangoutName(),
                    hangout.getDescription(),
                    hangout.getPartyPlannerPlanning(),
                    hangout.getState()
            );

            Set <String> participantEmails = new HashSet<>();

            for (Participant participant: hangout.getParticipants()){
                participantEmails.add(participant.getEmail());
            }

            hangoutDetailsBean.setParticipants(participantEmails);
            // --------------------------------------------------------------------------

            return hangoutDetailsBean;
        }
        catch(PersistenceGenericException | DomainConstraintViolationException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException("Unable to retrieve the hangout details. Please try again.");
        }
        catch (PersistenceServiceUnavailableException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException("The service is temporarily unavailable. " +
                    "Please try again later.");

        }
        catch (InvalidPersistenceTypeException e) {

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            handlerSystemError.handleFatalError(e);
            throw new ApplicationException("Unable to retrieve the hangout details. Please try again.");
        }
        catch (EntityNotFound e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException(
                    "The selected hangout could not be found."
            );

        }
    }



}
