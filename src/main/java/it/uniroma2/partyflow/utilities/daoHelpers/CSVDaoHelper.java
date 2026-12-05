package it.uniroma2.partyflow.utilities.daoHelpers;

import com.opencsv.exceptions.CsvValidationException;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.InvalidPersistenceTypeException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceServiceUnavailableException;
import it.uniroma2.partyflow.utilities.configurators.PersistenceConfigurator;

import java.io.IOException;

/**
 * Singleton utility class providing common operations for CSV DAOs.
 *
 * <p>Centralizes CSV file path initialization and exception logging
 * to reduce code duplication across CSV DAO implementations.</p>
 */
public class CSVDaoHelper {

    // ------------------singleton------------------------
    private static CSVDaoHelper instance = null;

    private CSVDaoHelper(){}

    public static CSVDaoHelper getInstance(){
        if(instance == null){
            instance = new CSVDaoHelper();
        }
        return instance;
    }
    // ---------------------------------------------------

    // --------------------------------loggers----------------------------------------------
    /**
     * Logs an exception through HandlerSystemError.
     *
     * @param e the exception to log
     */

    public void stdLog(Exception e) {
        // log the error
        HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
        handlerSystemError.logError(e);
    }


    /**
     * Logs an IOException through HandlerSystemError.
     *
     * @param e the IOException to log
     */

    public void logIOException(IOException e){
        HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
        handlerSystemError.logError("Failed to access CSV file.",e);
    }


    /**
     * Logs a CSV validation exception through HandlerSystemError.
     *
     * @param e the CsvValidationException to log
     */

    public void logCsvValidationException(CsvValidationException e){
        // CsvValidationException is thrown when a CSV record fails
        // validation, for example when a configured row or line validator detects invalid data during file reading.

        HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
        handlerSystemError.logError(e);
    }

    // ------------------------------------------------------------------------------------


    /**
     * Resolves the file path associated with a CSV DAO.
     *
     * <p>Retrieves the CSV database directory from
     * {@link PersistenceConfigurator} and combines it with
     * the specified file name.</p>
     *
     * @param file the name of the CSV file
     * @return the resolved path of the CSV file
     * @throws InvalidPersistenceTypeException if CSV is not the
     *         configured persistence type
     * @throws PersistenceServiceUnavailableException if an I/O error
     *         occurs while loading the persistence configuration
     */

    public String initialize(String file) throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        try{
            // obtain the db directory
            PersistenceConfigurator pc = PersistenceConfigurator.getInstance();
            String dbCSV = pc.getDirectoryCSVDB();
            // set the file which the dao is associated
            return dbCSV + "//" + file;
        }
        catch(IOException e){
            this.logIOException(e);
            throw new PersistenceServiceUnavailableException();
        }
        catch (InvalidPersistenceTypeException e){
            this.stdLog(e);
            throw e;
        }

    }

}
