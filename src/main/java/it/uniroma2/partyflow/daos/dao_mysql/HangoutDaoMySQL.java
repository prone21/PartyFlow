package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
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
                                   t.participant as participantEmail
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


}
