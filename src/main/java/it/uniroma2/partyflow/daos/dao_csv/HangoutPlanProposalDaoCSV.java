package it.uniroma2.partyflow.daos.dao_csv;

import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutPlanProposalDaoInterface;
import it.uniroma2.partyflow.exceptions.daoexception.InvalidPersistenceTypeException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceConstraintViolationException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceServiceUnavailableException;
import it.uniroma2.partyflow.utilities.daoHelpers.CSVDaoHelper;

import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * CSV DAO for hangout planning proposals.
 * Provides access to the hangout planning proposals stored
 * in the corresponding CSV file.
 */

public class HangoutPlanProposalDaoCSV{

}
/*
public class HangoutPlanProposalDaoCSV implements HangoutPlanProposalDaoInterface {
    private static String filePath = null;
    private static final String FILE_NAME = "hangoutplanproposal.csv";
    private static final CSVDaoHelper csvDaoHelper = CSVDaoHelper.getInstance();

    public HangoutPlanProposalDaoCSV() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        setFileName();
    }

    private static void setFileName() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        filePath = csvDaoHelper.initialize(FILE_NAME);
    }


    /**
     * Retrieves the names of the specified hangouts for which
     * a planning proposal exists.
     *
     * <p>Hangout names are normalized to lowercase using {@link Locale#ROOT}
     * to ensure consistent case-insensitive comparisons across CSV DAOs.
     * The input set must contain already normalized hangout names.</p>
     *
     * @param hangoutNames the set of normalized hangout names to filter
     * @return a set containing the normalized names of hangouts with
     *         a planning proposal, or an empty set if none exist
     * @throws PersistenceServiceUnavailableException if an I/O error occurs
     * @throws PersistenceConstraintViolationException if a CSV record fails validation

    public Set<String> retrieveHangoutNamesWithProposals (Set<String> hangoutNames) throws PersistenceServiceUnavailableException, PersistenceConstraintViolationException {
        // Use a Set to ensure uniqueness and efficiently check membership.
        Set<String> proposalNames = new HashSet<>();

        // Use CSVReaderHeaderAware to access column values by header name rather than by index.
        try (CSVReaderHeaderAware reader =
                     new CSVReaderHeaderAware(new FileReader(filePath))) {

            Map<String, String> row;

            while ((row = reader.readMap()) != null) {

                String hangoutName = row.get("hangout").toLowerCase(Locale.ROOT);

                if (hangoutNames.contains(hangoutName)) {
                    proposalNames.add(hangoutName);
                }
            }

            return proposalNames;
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

 */
