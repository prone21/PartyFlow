package it.uniroma2.partyflow.app_controllers;

import it.uniroma2.partyflow.beans.UserBean;
import it.uniroma2.partyflow.daos.dao_interfaces.UserDaoInterface;
import it.uniroma2.partyflow.daos.dao_factories.DaoAbstractFactory;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.exceptions.uiexception.ApplicationException;
import it.uniroma2.partyflow.models.User;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import it.uniroma2.partyflow.utilities.PasswordProtector;
import it.uniroma2.partyflow.utilities.UserSession;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


/**
 * Application controller responsible for handling the user registration process.
 *
 * <p>Converts user data from a Bean into a domain model, including date parsing
 * and password hashing, and delegates account creation to the persistence layer
 * through the DAO. It also handles persistence-related exceptions by logging
 * errors and translating them into application-level exceptions.</p>
 */


public class SignUpController {
    private static final String SIGN_UP_ERRSTR = "SignUp failed: ";


    /**
     * Creates a new user account using the provided registration data.
     *
     * <p>Converts the UserBean into a domain model by parsing the date
     * of birth and hashing the password through PasswordProtector.
     * Delegates account persistence to the appropriate DAO, independently
     * of the configured persistence technology.</p>
     *
     * <p>Handles persistence-related exceptions by logging errors
     * and translating recoverable failures into application-level
     * exceptions. Fatal errors are delegated to HandlerSystemError,
     * which coordinates application termination.</p>
     *
     * @param signUpBean the bean containing the user's registration data
     * @throws ApplicationException if the account already exists,
     * a persistence constraint is violated, the persistence service
     * is unavailable, or an unexpected persistence error occurs
     */
    public void createAccount(UserBean signUpBean) throws ApplicationException, DomainConstraintViolationException {
        LocalDate date = null;

        try{
            // --------convert the bean to the model---------

            // ------------- converts the date --------------
            // defines the pattern
            try{
                DateTimeFormatter formatter = CommonDefinitions.DATE_FORMATTER;
                date = LocalDate.parse(signUpBean.getDateOfBirth(), formatter);
            }
            catch (DateTimeParseException _){
                throw new DomainConstraintViolationException(
                        "Date of birth doesn't exist");
            }


            // -----------------------------------------------

            // ---------- makes the password secure ----------
            String hashedPassword = PasswordProtector.hashPassword(signUpBean.getPassword());
            // -----------------------------------------------

            // ----------- convert bean in model --------------
            User user = new User(signUpBean.getName(), signUpBean.getSurname(),
                    signUpBean.getEmail(), hashedPassword,
                    date, signUpBean.getAccountType(),
                    signUpBean.getGender());

            // ------------------------------------------------


            // pass the model to the persistence layer
            DaoAbstractFactory factory = DaoAbstractFactory.getFactory();
            UserDaoInterface signUpDao = factory.getUserDao();
            signUpDao.signUp(user);
            // ------------------------------------------------

            // instance the user session
            UserSession.initializeSession(user.getEmail(),user.getAccountType());
        }

        catch (PersistenceGenericException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(SIGN_UP_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("An unexpected error occurred while creating your account. " +
                    "Please try again.");
        }

        catch (PersistenceServiceUnavailableException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(SIGN_UP_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("We couldn't complete your registration because the service is currently unavailable. " +
                    "Please try again later.");
        }

        catch (DuplicateEntityException | PersistenceConstraintViolationException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(SIGN_UP_ERRSTR + e.getMessage(),e);

            throw new ApplicationException("This account already exists.");
        }

        catch (InvalidPersistenceTypeException e){

            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(SIGN_UP_ERRSTR + e.getMessage(),e);

            handlerSystemError.handleFatalError(e);
        }

    }

}
