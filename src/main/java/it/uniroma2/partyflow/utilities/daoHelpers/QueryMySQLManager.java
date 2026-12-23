package it.uniroma2.partyflow.utilities.daoHelpers;

import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;

import java.sql.*;

/**
 * Utility class responsible for executing MySQL operations
 * shared by multiple dao_mysql.
 */

public class QueryMySQLManager {

    private QueryMySQLManager() {}

    public static void insertErrorManaging(SQLException e) throws DuplicateEntityException, PersistenceConstraintViolationException, PersistenceGenericException {
        switch (e.getErrorCode()) {
            case 1062:
                // Primary key or UNIQUE duplicated
                throw new DuplicateEntityException();

            case 1451, 1452:
                // Break Foreign Key constraint
                throw new PersistenceConstraintViolationException();

            default:
                throw new PersistenceGenericException();
        }
    }

    public static void selectErrorManaging(SQLException e) throws PersistenceGenericException {
        HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
        handlerSystemError.logError(e);
        throw new PersistenceGenericException();
    }


    public static void closeStatement(Statement stmt){
        try{
            if(stmt != null){
                stmt.close();
            }
        }

        catch (SQLException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
        }
    }

    public static void closeResultSet(ResultSet rs){
        try{
            if(rs != null){
                rs.close();
            }
        }

        catch (SQLException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
        }
    }



}
