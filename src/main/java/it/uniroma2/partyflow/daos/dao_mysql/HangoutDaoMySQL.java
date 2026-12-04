package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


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


}
