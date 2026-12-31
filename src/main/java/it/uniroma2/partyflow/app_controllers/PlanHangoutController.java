package it.uniroma2.partyflow.app_controllers;

import it.uniroma2.partyflow.beans.HangoutDetailsBean;
import it.uniroma2.partyflow.beans.HangoutOverviewBean;
import it.uniroma2.partyflow.beans.HangoutPlanProposalBean;
import it.uniroma2.partyflow.daos.dao_factories.DaoAbstractFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutPlanProposalDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.UserDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.exceptions.systemexception.InternalException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.exceptions.uiexception.InvalidFieldFormatException;
import it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers.MyHangoutsGraphicControllerGUI;
import it.uniroma2.partyflow.models.*;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import it.uniroma2.partyflow.utilities.UserSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;

/* REVIEW ricordati che qua chiami direttamente il controller gui, non deve essere così, perchè
    se ne deve fregare dell'interfaccia grafica
    E DEVI VEDERE SE ANCHE GLI ALTRI CONTROLLER APPLICATIVI FANNO STA CAZZATA QUA.
 */
//NOTE è finito per ora, devi solo fa il javadoc

public class PlanHangoutController implements ParticipantHangoutPlanning, PartyPlannerHangoutPlanning {
    private static final String PLANNING_ERRSTR = "Failed to plan the hangout: ";
    private MyHangoutsGraphicControllerGUI myHangoutsGraphicControllerGUI = null;

    // ----------------------------- constructors -------------------------------
    //NOTE costruttori work in progress, ma questo fa bene
    public PlanHangoutController(MyHangoutsGraphicControllerGUI myHangoutsGraphicControllerGUI) {
        this.myHangoutsGraphicControllerGUI = myHangoutsGraphicControllerGUI;
    }

    public PlanHangoutController() {}
    // --------------------------------------------------------------------------



    @Override
    public void retrieveCreatedHangouts() throws ApplicationException {
        try{

            UserSession userSession = UserSession.getInstance();

            // -------- obtain the createdHangouts from the PartyPlanner ------------
            DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
            UserDaoInterface userDao = daoAbstractFactory.getUserDao();
            PartyPlanner partyPlanner = new PartyPlanner(userDao.retriveUserByEmail(userSession.getUserEmail()));
            Set<Hangout> createdHangouts = partyPlanner.getCreatedHangouts();
            // ----------------------------------------------------------------------

            // -------- convert the Hangouts in HangoutOverviewBeans ---------
            Set<HangoutOverviewBean> createdHangoutBeans = new HashSet<>();

            for (Hangout hangout : createdHangouts) {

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
        catch (InvalidPersistenceTypeException | InternalException e) {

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

    //REVIEW dovrebbe andare nelle interfacce se non erro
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


    //REVIEW va bene, magari devi terminarlo ma i commenti sono ok. Il javadoc lo fai solo alla fine di tutto il metodo
    @Override
    public void proposeHangoutPlan(HangoutPlanProposalBean hangoutPlanProposalBean)
            throws ApplicationException,
            DomainConstraintViolationException {

        LocalDateTime deadline;
        Set<LocalDate> dates = new HashSet<>();
        Set<LocalTime> times = new HashSet<>();
        Set<String> locations = new HashSet<>();
        Set<Task> tasks = new HashSet<>();

        try{
            UserSession userSession = UserSession.getInstance();

            // ----- 1) converts the HangoutPlanProposalBean in the corresponding model -----
            try {
                for (String date : hangoutPlanProposalBean.getDates()) {
                    dates.add(
                            LocalDate.parse(date, CommonDefinitions.DATE_FORMATTER)
                    );
                }
            } catch (DateTimeParseException _) {
                throw new DomainConstraintViolationException("The date doesn't exist");
            }

            try{
                for(String time: hangoutPlanProposalBean.getTimes()){
                    times.add(LocalTime.parse(time, CommonDefinitions.TIME_FORMATTER));
                }
            }
            catch (DateTimeParseException _) {
                throw new DomainConstraintViolationException("The time doesn't exist");
            }


            locations.addAll(hangoutPlanProposalBean.getLocations());


            for(int i=0; i<hangoutPlanProposalBean.getParticipantRoles().size(); i++){

                tasks.add
                        (
                                new Task (
                                        hangoutPlanProposalBean.getParticipantRoles().get(i),
                                        hangoutPlanProposalBean.getRequiredParticipants().get(i)
                                )
                        );

            }

            try{
                deadline = LocalDateTime.parse(
                        hangoutPlanProposalBean.getSubmissionDeadline(),
                        CommonDefinitions.DATE_TIME_FORMATTER);
            }
            catch(DateTimeParseException _){
                throw new DomainConstraintViolationException(
                        "The submission deadline contains an invalid date or time.");
            }

            HangoutPlanProposal hangoutPlanProposal = new HangoutPlanProposal(
                    userSession.getCurrentHangoutPlanning(),deadline, dates,
                    times, locations, tasks
            );

            // ------------------------------------------------------------------------------

            // ------- 2) insert into the persistence the new hangout plan proposal ---------
            DaoAbstractFactory daoAbstractFactory = DaoAbstractFactory.getFactory();
            HangoutPlanProposalDaoInterface hangoutPlanProposalDao = daoAbstractFactory.getHangoutPlanProposalDao();
            hangoutPlanProposalDao.insertHangoutPlanProposal(hangoutPlanProposal);
            // ------------------------------------------------------------------------------


            // --------- 3) attach the hangoutplanproposal to the relative hangout ----------
            HangoutDaoInterface hangoutDaoInterface = daoAbstractFactory.getHangoutDao();
            Hangout hangout = hangoutDaoInterface.retriveHangout(userSession.getCurrentHangoutPlanning());
            hangout.attachHangoutPlanProposal(hangoutPlanProposal);
            // ------------------------------------------------------------------------------



            // --------- 4) send the notification to all the hangout's participants ---------
            // ------------------------------------------------------------------------------
        }
        catch(PersistenceGenericException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException("An unexpected error occurred while defining your hangout plan proposal. Please try again.");
        }
        catch (PersistenceServiceUnavailableException e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException("The service is temporarily unavailable. " +
                    "Please try again later.");

        }
        catch (InvalidPersistenceTypeException | InternalException e) {

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            handlerSystemError.handleFatalError(e);
            throw new ApplicationException("Unable to complete your hangout plan proposal due to a critical system error. " +
                    "Please try again later.");
        }
        catch (EntityNotFound e) {
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(), e);

            throw new ApplicationException(
                    "The selected hangout could not be found. Please select another hangout."
            );

        }

        catch (DuplicateEntityException | PersistenceConstraintViolationException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(PLANNING_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("A hangout plan proposal already exists for the selected hangout.");
        }


    }



}
