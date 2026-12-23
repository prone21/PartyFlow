package it.uniroma2.partyflow.daos.dao_csv;

import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutOpinionDaoInterface;
import it.uniroma2.partyflow.exceptions.daoexception.InvalidPersistenceTypeException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceConstraintViolationException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceServiceUnavailableException;
import it.uniroma2.partyflow.models.HangoutOpinion;
import it.uniroma2.partyflow.utilities.daoHelpers.CSVDaoHelper;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * CSV implementation of the HangoutOpinion DAO interface.
 * Provides access to the hangout opinions stored in the corresponding CSV file.
 */

public class HangoutOpinionDaoCSV{

}

/*
public class HangoutOpinionDaoCSV implements HangoutOpinionDaoInterface {

    private static String filePath = null;
    private static final String FILE_NAME = "hangoutopinion.csv";
    private static final CSVDaoHelper csvDaoHelper = CSVDaoHelper.getInstance();

    public HangoutOpinionDaoCSV() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        setFileName();
    }

    private static void setFileName() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        filePath = csvDaoHelper.initialize(FILE_NAME);
    }

    //REVIEW da rivedere
    @Override
    public TreeMap<String, List<HangoutOpinion>> retriveHangoutOpinions(String emailUser){
        return null;
    }

    /**
     * Counts the unviewed hangout opinions associated with the hangouts
     * managed by the specified party planner.
     *
     * <p>The retrieval process involves three CSV DAOs because hangout
     * opinions are associated with hangout planning proposals rather than
     * directly with hangouts.</p>
     *
     * <p>First, {@link HangoutDaoCSV} retrieves the hangouts managed by
     * the specified Party Planner, since ownership information is stored
     * exclusively in the hangout records.</p>
     *
     * <p>Then, {@link HangoutPlanProposalDaoCSV} filters these hangouts
     * to identify only those for which a planning proposal exists.
     * This intermediate step is necessary because not every hangout
     * has reached the planning proposal stage and, consequently,
     * not every hangout can have associated opinions.</p>
     *
     * <p>Finally, this DAO counts the unviewed opinions associated
     * with the identified planning proposals.</p>
     *
     * <p>Hangout identifiers are normalized to lowercase using {@link Locale#ROOT}
     * to ensure consistent case-insensitive comparisons across CSV DAOs.</p>
     *
     * <p>The party planner's email address is compared in a case-sensitive
     * manner by the Hangout DAO.</p>
     *
     * @param partyPlannerEmail the email address identifying the party planner
     * @return the number of unviewed hangout opinions, or zero if none exist
     * @throws PersistenceServiceUnavailableException if an I/O error occurs
     *         or the persistence service is unavailable
     * @throws InvalidPersistenceTypeException if the configured persistence type is invalid
     * @throws PersistenceConstraintViolationException if a CSV record fails validation


    @Override
    public int numOfDanglingHangoutOpinion(String partyPlannerEmail) throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException, PersistenceConstraintViolationException {

        try {
            /* --------------------------- Retrieve the required DAOs ----------------------------
               Instantiate the CSV DAOs required to navigate the relationships
               between hangouts, planning proposals and opinions.
             */
/*
            HangoutDaoCSV hangoutDaoCSV = new HangoutDaoCSV();
            HangoutPlanProposalDaoCSV hangoutPlanProposalDaoCSV = new HangoutPlanProposalDaoCSV();

            // -----------------------------------------------------------------------------------


            // ---- Retrieve the names of all hangouts managed by the specified party planner ----
            // Use a Set to ensure uniqueness and efficiently check membership.
            Set<String> hangouts = hangoutDaoCSV.retriveHangoutNames(partyPlannerEmail);

            // --- Filter the retrieved hangouts by checking whether a planning proposal exists ---
            Set<String> proposals = hangoutPlanProposalDaoCSV.retrieveHangoutNamesWithProposals(hangouts);

            // --------------------------- Count unread hangout opinions --------------------------
            int numOfDanglingHangoutOpinion = 0;

            // Use CSVReaderHeaderAware to access column values by header name rather than by index.

            try (CSVReaderHeaderAware reader = new CSVReaderHeaderAware(
                    new FileReader(filePath))) {

                Map<String, String> row;

                while ((row = reader.readMap()) != null) {

                    if (proposals.contains(row.get("proposal").toLowerCase(Locale.ROOT))
                            && "0".equals(row.get("viewed"))) {

                        numOfDanglingHangoutOpinion++;
                    }
                }
            }
            // -----------------------------------------------------------------------------------

            return numOfDanglingHangoutOpinion;

        }
        catch (IOException e){
            csvDaoHelper.logIOException(e);
            throw new PersistenceServiceUnavailableException();
        }
        catch (CsvValidationException e){
            csvDaoHelper.logCsvValidationException(e);
            throw new PersistenceConstraintViolationException();
        }
        catch (InvalidPersistenceTypeException | PersistenceServiceUnavailableException e){
            csvDaoHelper.stdLog(e);
            throw e;
        }


    }



}

 */
