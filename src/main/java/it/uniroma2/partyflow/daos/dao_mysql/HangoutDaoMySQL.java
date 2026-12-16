package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.enums.HangoutState;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.models.Hangout;
import it.uniroma2.partyflow.models.Participant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;

//NOTE manca javadoc
//NOTE connection per i dao è static?

/**
 * MySQL implementation of the Hangout DAO interface.
 *
 * <p>Provides access to the hangout data stored in the MySQL database
 * and translates SQL exceptions into application-specific
 * persistence exceptions.</p>
 */

public class HangoutDaoMySQL implements HangoutDaoInterface {
    private Connection conn = null;

    private void connect() throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException {

        this.conn = ConnectionFactory.getConnection();
    }

    /**
     * Counts the hangouts managed by the specified party planner
     * that are awaiting tie resolution.
     *
     * <p>Executes an SQL aggregate query using a prepared statement
     * to count hangouts in the WAITING_FOR_TIE_RESOLUTION state.</p>
     *
     * <p>Logs and translates persistence-related exceptions and
     * releases JDBC resources through the finally block.</p>
     *
     * @param partyPlannerEmail the email address identifying the party planner
     * @return the number of hangouts awaiting tie resolution, or zero if none exist
     * @throws PersistenceServiceUnavailableException if the database is unavailable
     * @throws InvalidPersistenceTypeException if MySQL is not the configured persistence type
     * @throws PersistenceGenericException if an unexpected SQL error occurs
     * @throws InfosNotAvailable if the aggregate query returns no result row
     */
    @Override
    public int numOfTiesToResolve(String partyPlannerEmail) throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException, PersistenceGenericException, InfosNotAvailable {
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try{
            this.connect();

            // --- we have ties if the state of hangout is in waiting of ties ---
            String query = """ 
                        select count(name) as numOfTies
                        from hangout
                        where partyPlannerPlanning = ? and state = 'WAITING_FOR_TIE_RESOLUTION'
                        """;

            stmt = conn.prepareStatement(query);
            stmt.setString(1,partyPlannerEmail);

            rs = stmt.executeQuery();
            // ------------------------------------------------------------------



            // ------------------ return the number of ties ---------------------
            if(rs.next()){
                return rs.getInt("numOfTies");
            }
            else{
                throw new InfosNotAvailable();
            }
            // ------------------------------------------------------------------
        }

        catch (PersistenceServiceUnavailableException | InfosNotAvailable | InvalidPersistenceTypeException e){
            // log the error
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            // throw the exception
            throw e;
        }
        catch (SQLException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            throw new PersistenceGenericException();
        }
        finally{
            try {
                if (stmt != null) {
                    stmt.close();
                }

                if(rs != null){
                    rs.close();
                }
            }
            catch (SQLException e2){
                HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
                handlerSystemError.logError(e2);
            }
        }

    }

    @Override
    public LinkedHashMap<String, Hangout> listAllCreatedHangout(String partyPlannerUserEmail) throws PersistenceGenericException, DomainConstraintViolationException,
            EntityNotFound, PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException {


        ResultSet rs = null;
        PreparedStatement stmt = null;
        LinkedHashMap<String, Hangout> createdHangouts = new LinkedHashMap<>();

        try{
            this.connect();

            // ----------------- obtain all the hangout of the partyPlanner that was passed to the operation -----------------
            String query = """
                            select h.name as hangoutName, h.description as hangoutDescription, h.state as hangoutState,
                                   t.participant as participantEmail, h.partyPlannerPlanning as partyPlanner
                            from hangout as h join takepart as t on t.hangout = h.name
                            where h.partyPlannerPlanning = ?
                            """;

            stmt = this.conn.prepareStatement(query);
            stmt.setString(1, partyPlannerUserEmail);

            rs = stmt.executeQuery();
            // ---------------------------------------------------------------------------------------------------------------


            // ------------------------------- populate createdHangouts ---------------------------------

            // ----- the information of the current hangout for which populate the participants set -----
            String currentName = null;
            String currentDescription = null;
            String currentPartyPlanner = null;
            HangoutState currentHangoutState = null;
            // ------------------------------------------------------------------------------------------

            ParticipantDaoMySQL participantDaoMySQL = new ParticipantDaoMySQL();

            Set<Participant> participants = new HashSet<>(); // list of participants for a single hangout

            while (rs.next()){

                String hangoutName = rs.getString("hangoutName"); // the hangout name for the current tuple

                // A new hangout has been reached.
                if (currentName != null && !currentName.equals(hangoutName)) {

                    Hangout hangout = new Hangout(
                            currentName,
                            currentDescription,
                            currentPartyPlanner,
                            participants
                    );
                    hangout.setState(currentHangoutState);

                    createdHangouts.put(currentName, hangout);

                    participants = new HashSet<>();
                }

                // Initialize the information of the new hangout.
                if (currentName == null || !currentName.equals(hangoutName)) {

                    currentName = hangoutName;
                    currentDescription = rs.getString("hangoutDescription");
                    currentPartyPlanner = rs.getString("partyPlanner");
                    currentHangoutState = HangoutState.valueOf(
                            rs.getString("hangoutState")
                    );
                }

                Participant participant = participantDaoMySQL.retriveParticipant(
                        rs.getString("participantEmail"));

                participants.add(participant);

            }

            // Store the last hangout.
            if (currentName != null) {
                Hangout hangout = new Hangout(
                        currentName,
                        currentDescription,
                        currentPartyPlanner,
                        participants
                );

                hangout.setState(currentHangoutState);
                createdHangouts.put(currentName, hangout);
            }

            return createdHangouts;
        }
        catch (PersistenceServiceUnavailableException | EntityNotFound | InvalidPersistenceTypeException e){
            // log the error
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            // throw the exception
            throw e;
        }
        catch (SQLException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            throw new PersistenceGenericException();
        }
        finally{
            try {
                if (stmt != null) {
                    stmt.close();
                }

                if(rs != null){
                    rs.close();
                }
            }
            catch (SQLException e2){
                HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
                handlerSystemError.logError(e2);
            }
        }


    }

    @Override
    public Hangout retriveHangout(String hangoutName) throws EntityNotFound, PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException, PersistenceGenericException, DomainConstraintViolationException {

        PreparedStatement stmt = null;
        PreparedStatement stmt1 = null;
        ResultSet rs = null;
        ResultSet rs1 = null;

        try{
            this.connect();


            // -------------------- retrive the hangout with the given name -------------------
            String query = """
                select name, description, state, partyPlannerPlanning
                from hangout
                where name = ?
                """;

            stmt = this.conn.prepareStatement(query);
            stmt.setString(1,hangoutName);

            rs = stmt.executeQuery();
            Hangout hangout = null;

            if(rs.next()){
                hangout = new Hangout(rs.getString("name"), rs.getString("description"), rs.getString("partyPlannerPlanning"));
                hangout.setState(HangoutState.valueOf(rs.getString("state")));
            }
            else{
                throw new EntityNotFound();
            }

            // --------------------------------------------------------------------------------


            // ------------ retrive the participants that take parte to the hangout -----------
            String query1 = """
                            select u.email, u.name, u.password, u.surname, u.dateOfBirth, u.gender
                            from takepart as t join participant as p on t.participant = p.email
                                join users as u on u.email = p.email
                            where t.hangout = ?
                            """;
            stmt1 = this.conn.prepareStatement(query1);
            stmt1.setString(1,hangoutName);
            rs1 = stmt1.executeQuery();
            Set<Participant> participants = new HashSet<>();
            LocalDate date;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            while(rs1.next()){
                date = LocalDate.parse(rs1.getString("u.dateOfBirth"), formatter);

                participants.add(
                        new Participant(
                                rs1.getString("u.name"),
                                rs1.getString("u.surname"),
                                rs1.getString("u.email"),
                                rs1.getString("u.password"),
                                date, AccountType.PARTICIPANT,
                                Gender.valueOf(rs1.getString("u.gender"))
                        )
                );
            }

            hangout.setParticipants(participants);
            // -----------------------------------------------------------------------


            return hangout;
        }
        catch(PersistenceServiceUnavailableException | EntityNotFound | InvalidPersistenceTypeException e){
            // log the error
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            // throw the exception
            throw e;
        }
        catch (SQLException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            throw new PersistenceGenericException();
        }
        finally{
            try {
                if (stmt != null) {
                    stmt.close();
                }

                if (stmt1 != null) {
                    stmt1.close();
                }

                if(rs != null){
                    rs.close();
                }

                if(rs1 != null){
                    rs1.close();
                }
            }
            catch (SQLException e2){
                HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
                handlerSystemError.logError(e2);
            }
        }

    }


}
