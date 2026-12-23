package it.uniroma2.partyflow.daos.dao_csv;

import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import it.uniroma2.partyflow.daos.dao_interfaces.UserDaoInterface;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.models.LoginCredential;
import it.uniroma2.partyflow.models.User;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import it.uniroma2.partyflow.utilities.daoHelpers.CSVDaoHelper;
import it.uniroma2.partyflow.utilities.PasswordProtector;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;


/**
 * CSV implementation of the User DAO interface.
 *
 * <p>Provides operations for user registration, authentication
 * and retrieval using a CSV file as a persistent data store.</p>
 *
 */


public class UserDaoCSV implements UserDaoInterface {

    private static String filePath = null;
    private static final String FILE_NAME = "user.csv";
    private static final CSVDaoHelper csvDaoHelper = CSVDaoHelper.getInstance();

    public UserDaoCSV() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        setFileName();
    }

    private static void setFileName() throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException {
        filePath = csvDaoHelper.initialize(FILE_NAME);
    }



    /**
     * Searches for a stored user by email address.
     *
     * <p>Reads the CSV file sequentially using {@link CSVReaderHeaderAware},
     * which represents each record as a map associating column headers
     * with their corresponding values.</p>
     *
     * <p>Email addresses are compared in a case-sensitive manner.</p>
     *
     * <p>Uses try-with-resources to automatically close the reader.</p>
     *
     * @param userEmail the email address identifying the user
     * @return the map containing the user's data, or an empty map
     *         if no matching user is found
     * @throws IOException if an I/O error occurs
     * @throws CsvValidationException if a CSV record fails validation
     */

    private Map<String, String> findUserByEmail(String userEmail) throws IOException, CsvValidationException {
        try (CSVReaderHeaderAware reader = new CSVReaderHeaderAware(new FileReader(filePath))){

            Map<String, String> row;

            while ((row = reader.readMap()) != null) {

                if (userEmail.equals(row.get("email"))) {
                    return row;
                }
            }

            return Map.of(); // returns an empty map
        }
    }


    /**
     * Checks whether a user with the specified email address
     * already exists in the CSV database.
     *
     * <p>Delegates the search to {@link #findUserByEmail(String)},
     * performing a case-sensitive email comparison.</p>
     *
     * @param userEmail the email address to check
     * @return true if the user exists, false otherwise
     * @throws IOException if an I/O error occurs
     * @throws CsvValidationException if a CSV record fails validation
     */

    private boolean exists(String userEmail)
            throws IOException, CsvValidationException {
        return !this.findUserByEmail(userEmail).isEmpty();
    }


    /**
     * Persists a new user in the CSV database.
     *
     * <p>Converts the user's data into an array of strings
     * and formats the date of birth using the dd/MM/uuuu pattern.</p>
     *
     * <p>Checks whether a user with the same email address already
     * exists before appending the new record to the CSV file.
     * Email addresses are compared in a case-sensitive manner.</p>
     *
     * <p>Uses try-with-resources to automatically close the writer.
     * Logs and translates I/O and CSV validation exceptions
     * into application-specific persistence exceptions.</p>
     *
     * @param user the user to persist
     * @throws DuplicateEntityException if the user already exists
     * @throws PersistenceServiceUnavailableException if an I/O error occurs
     * @throws PersistenceConstraintViolationException if a CSV record fails validation
     */
    @Override
    public void signUp(User user) throws DuplicateEntityException, PersistenceServiceUnavailableException, PersistenceConstraintViolationException {

        try{
            // convert user to list of string
            String [] newUser = {
                    user.getEmail(),
                    user.getName(),
                    user.getSurname(),
                    user.getPwd(),
                    user.getDateOfBirth().format(
                          CommonDefinitions.DATE_FORMATTER
                    ),
                    user.getGender().name(),
                    user.getAccountType().name()
            };

            // check if the user already exists
            if (this.exists(user.getEmail())){
                throw new DuplicateEntityException();
            }

            // true activate append mode
            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath, true)) ){
                writer.writeNext(newUser);
            }

        }

        catch (DuplicateEntityException e) {
            csvDaoHelper.stdLog(e);
            throw e;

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



    /**
     * Authenticates a user against the CSV database.
     *
     * <p>Retrieves the user's record through a case-sensitive email
     * comparison and verifies the provided password against the
     * stored password hash using {@link PasswordProtector}.</p>
     *
     * <p>If authentication succeeds, returns the corresponding account type.
     * Logs and translates I/O and CSV validation exceptions
     * into application-specific persistence exceptions.</p>
     *
     * @param cred the login credentials provided by the user
     * @return the account type of the authenticated user
     * @throws EntityNotFound if the user does not exist or the password is incorrect
     * @throws PersistenceServiceUnavailableException if an I/O error occurs
     * @throws PersistenceConstraintViolationException if a CSV record fails validation
     */

    @Override
    public AccountType login(LoginCredential cred) throws EntityNotFound, PersistenceServiceUnavailableException, PersistenceConstraintViolationException {

        try{

            Map<String, String> row = this.findUserByEmail(cred.getEmail());

            if ( (row.isEmpty()) || !(PasswordProtector.checkPassword(cred.getPassword(), row.get("password"))) ){
                throw new EntityNotFound();
            }
            else{
                return AccountType.valueOf(row.get("account_type"));
            }
        }

        catch (EntityNotFound e) {
            csvDaoHelper.stdLog(e);
            throw e;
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


    /**
     * Retrieves the user identified by the specified email address.
     *
     * <p>Searches for the corresponding CSV record through a
     * case-sensitive email comparison.</p>
     *
     * <p>Converts the stored data into a {@link User} object,
     * parsing the date of birth using the dd/MM/uuuu pattern
     * and reconstructing the corresponding {@link AccountType}
     * and {@link Gender} enumeration values.</p>
     *
     * @param email the email address identifying the user
     * @return the user corresponding to the specified email address
     * @throws EntityNotFound if no matching user exists
     * @throws PersistenceServiceUnavailableException if an I/O error occurs
     * @throws PersistenceConstraintViolationException if a CSV record fails validation
     */
    @Override
    public User retriveUserByEmail(String email) throws EntityNotFound, PersistenceServiceUnavailableException, PersistenceConstraintViolationException {
        try{
            Map<String, String> csvUser = this.findUserByEmail(email);
            if(csvUser.isEmpty()){
                throw new EntityNotFound();
            }

            // ------------- converts the date --------------
            // defines the pattern
            DateTimeFormatter formatter = CommonDefinitions.DATE_FORMATTER;

            LocalDate date =
                    LocalDate.parse(csvUser.get("dateOfBirth"), formatter);
            // -----------------------------------------------


            return new User(csvUser.get("name"), csvUser.get("surname"),
                    csvUser.get("email"), csvUser.get("password"), date,
                    AccountType.valueOf(csvUser.get("account_type")),
                    Gender.valueOf(csvUser.get("gender"))
            );
        }
        catch (EntityNotFound e) {

            csvDaoHelper.stdLog(e);
            throw e;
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