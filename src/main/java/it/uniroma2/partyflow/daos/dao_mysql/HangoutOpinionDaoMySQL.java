package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutOpinionDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.InfosNotAvailable;
import it.uniroma2.partyflow.exceptions.daoexception.InvalidPersistenceTypeException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceGenericException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceServiceUnavailableException;
import it.uniroma2.partyflow.models.HangoutOpinion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class HangoutOpinionDaoMySQL {
}

/**
 * MySQL implementation of the HangoutOpinion DAO interface.
 *
 * <p>Provides access to the hangout opinions stored in the MySQL database
 * and translates SQL exceptions into application-specific
 * persistence exceptions.</p>
 */

//REVIEW grande review totale
/*
public class HangoutOpinionDaoMySQL implements HangoutOpinionDaoInterface {

    private Connection conn = null;

    private void connect() throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException {

        this.conn = ConnectionFactory.getConnection();
    }

    /**
     * Counts the unviewed hangout opinions associated with the hangouts
     * managed by the specified party planner.
     *
     * <p>Executes an SQL aggregate query using a prepared statement
     * to join hangout opinions, planning proposals and hangouts,
     * counting only opinions whose viewed attribute is false.</p>
     *
     * <p>Logs and translates persistence-related exceptions and releases
     * JDBC resources through the finally block.</p>
     *
     * @param partyPlannerEmail the email address identifying the party planner
     * @return the number of unviewed hangout opinions, or zero if none exist
     * @throws PersistenceServiceUnavailableException if the database is unavailable
     * @throws InvalidPersistenceTypeException if MySQL is not the configured persistence type
     * @throws InfosNotAvailable if the aggregate query returns no result row
     * @throws PersistenceGenericException if an unexpected SQL error occurs

    @Override
    public int numOfDanglingHangoutOpinion(String partyPlannerEmail) throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException, InfosNotAvailable, PersistenceGenericException {
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try{
            this.connect();

            // --- we have dangling hangout opinions if viewed == false in db ---
            String query = """
                    select count(*) as numOfDanglingHangoutOpinion
                    from hangoutopinion as op join hangoutplanproposal as hpp on op.proposal = hpp.hangout
                    join hangout as h on h.name = hpp.hangout
                    where h.partyPlannerPlanning = ? and op.viewed = false;
                    """ ;

            stmt = conn.prepareStatement(query);
            stmt.setString(1,partyPlannerEmail);

            rs = stmt.executeQuery();
            // ------------------------------------------------------------------


            // -------- return the number of dangling hangout opinions ----------
            if(rs.next()){
                return rs.getInt("numOfDanglingHangoutOpinion");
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


    //REVIEW da rivedere
    @Override
    public TreeMap<String, List<HangoutOpinion>> retriveHangoutOpinions(String emailUser) throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException, PersistenceGenericException {

        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            this.connect();
            String query = "select proposal, participant, time, locationName, locationAddress" +
                    ", participantRole, date from hangoutopinion where participant = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, emailUser);
            TreeMap<String, List<HangoutOpinion>> opinions = new TreeMap<>();

            rs = stmt.executeQuery();

            while (rs.next()) {
                HangoutOpinion hangoutOpinion = new HangoutOpinion(
                        rs.getString("proposal"),
                        emailUser,
                        rs.getDate("date").toLocalDate(),
                        rs.getTime("time").toLocalTime(),
                        rs.getString("locationName") + rs.getString("locationAddress"),
                        rs.getString("participantRole")
                );
                opinions.computeIfAbsent(
                        hangoutOpinion.(),
                        key -> new ArrayList<>()
                ).add(hangoutOpinion);
            }

            return opinions;
        }
        catch (PersistenceServiceUnavailableException | InvalidPersistenceTypeException e){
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

 */


