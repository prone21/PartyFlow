package it.uniroma2.partyflow.daos.dao_csv;

import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.models.Hangout;
import it.uniroma2.partyflow.utilities.daoHelpers.CSVDaoHelper;

import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * CSV implementation of the Hangout DAO interface.
 * Provides access to the hangout data stored in the corresponding CSV file.
 */


public class HangoutDaoCSV implements HangoutDaoInterface {

    private static String filePath = null;
    private static final String FILE_NAME = "hangout.csv";
    private static final CSVDaoHelper csvDaoHelper = CSVDaoHelper.getInstance();

    public HangoutDaoCSV() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        setFileName();
    }

    private static void setFileName() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        filePath = csvDaoHelper.initialize(FILE_NAME);

    }


    /**
     * Counts the hangouts managed by the specified party planner
     * that are awaiting tie resolution.
     *
     * <p>Email addresses are compared in a case-sensitive manner.</p>
     *
     * @param partyPlannerEmail the email address identifying the party planner
     * @return the number of hangouts awaiting tie resolution, or zero if none exist
     * @throws PersistenceConstraintViolationException if a CSV record fails validation
     * @throws PersistenceServiceUnavailableException if an I/O error occurs
     */
    @Override
    public int numOfTiesToResolve(String partyPlannerEmail) throws PersistenceConstraintViolationException, PersistenceServiceUnavailableException {

        // Use CSVReaderHeaderAware to access column values by header name rather than by index.
        try(CSVReaderHeaderAware reader = new CSVReaderHeaderAware(new FileReader(filePath))){
                int numOfTies = 0;

                Map<String, String> row;

                while ((row = reader.readMap()) != null) {

                    if (partyPlannerEmail.equals(row.get("partyPlannerPlanning"))
                            && "WAITING_FOR_TIE_RESOLUTION".equals(row.get("state"))) {

                        numOfTies++;
                    }
                }

                return numOfTies;
        }

        catch (CsvValidationException e){
            csvDaoHelper.logCsvValidationException(e);
            throw new PersistenceConstraintViolationException();
        }
        catch (IOException e){
            csvDaoHelper.logIOException(e);
            throw new PersistenceServiceUnavailableException();
        }


    }

    @Override
    public Map<String, Hangout> listAllCreatedHangout(String partyPlannerUserEmail){
        return Map.of();
    }

    @Override
    public Hangout retriveHangout(String hangoutName){
        return null;
    }

    /**
     * Retrieves the names of all hangouts managed by the specified party planner.
     *
     * <p>Hangout names are normalized to lowercase using {@link Locale#ROOT}
     * to ensure consistent case-insensitive comparisons across CSV DAOs.</p>
     *
     * <p>Email addresses are compared in a case-sensitive manner.</p>
     *
     * @param partyPlannerEmail the email address identifying the party planner
     * @return a set containing the normalized hangout names,
     *         or an empty set if none exist
     * @throws PersistenceServiceUnavailableException if an I/O error occurs
     * @throws PersistenceConstraintViolationException if a CSV record fails validation
     */
    public Set<String> retriveHangoutNames(String partyPlannerEmail) throws PersistenceServiceUnavailableException, PersistenceConstraintViolationException {
        // Use a Set to ensure uniqueness and efficiently check membership.
        Set<String> hangoutNames = new HashSet<>();

        // Use CSVReaderHeaderAware to access column values by header name rather than by index.
        try (CSVReaderHeaderAware reader = new CSVReaderHeaderAware(
                   new FileReader(filePath))) {

               Map<String, String> row;

               while ((row = reader.readMap()) != null) {
                   if (partyPlannerEmail.equals(row.get("partyPlannerPlanning"))) {
                       hangoutNames.add(row.get("name").toLowerCase(Locale.ROOT));
                   }
               }

               return hangoutNames;
        }
        catch (IOException e){
            csvDaoHelper.logIOException(e);
            throw new PersistenceServiceUnavailableException();
        }
        catch (CsvValidationException e){
            csvDaoHelper.logCsvValidationException(e);
            throw new PersistenceConstraintViolationException();
        }


    }

}
