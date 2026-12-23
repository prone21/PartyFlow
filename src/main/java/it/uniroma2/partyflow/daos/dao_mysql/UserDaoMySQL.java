package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.UserDaoInterface;
import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.models.LoginCredential;
import it.uniroma2.partyflow.models.Participant;
import it.uniroma2.partyflow.models.User;
import it.uniroma2.partyflow.utilities.PasswordProtector;
import it.uniroma2.partyflow.utilities.daoHelpers.QueryMySQLManager;

import java.sql.*;

/**
 * MySQL implementation of the Data Access Object (DAO) responsible
 * for managing user persistence.
 *
 * <p>Manages database transactions during account creation
 * and translates SQL exceptions into application-specific
 * persistence exceptions.</p>
 */


public class UserDaoMySQL implements UserDaoInterface {

    private Connection conn = null;

    /**
     * Retrieves the shared JDBC connection through ConnectionFactory.
     *
     * @throws PersistenceServiceUnavailableException if the database
     * connection cannot be established
     * @throws InvalidPersistenceTypeException if MySQL is not the
     * configured persistence type
     */

    private void connect() throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException {

            this.conn = ConnectionFactory.getConnection();
    }


    /**
     * Rolls back all uncommitted operations within the current transaction.
     *
     * <p>Any SQLException occurring during the rollback is logged
     * through HandlerSystemError without being propagated to the caller.</p>
     */

    private void rollBack() {
        try{
            if(this.conn != null){
                this.conn.rollback();
            }
        }
        catch (SQLException e1){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e1);
        }
    }



    /**
     * Persists a new user in the MySQL database.
     *
     * <p>Disables auto-commit to manage the database transaction explicitly.
     * Inserts the user's data into the users table and delegates the insertion
     * of the account type to the corresponding DAO.</p>
     *
     * <p>Commits the transaction upon successful completion and attempts
     * a rollback if a persistence or SQL error occurs, except in the case
     * of an InvalidPersistenceTypeException.</p>
     *
     * <p>The finally block restores auto-commit and closes the prepared
     * statement, logging any errors occurring during these operations.</p>
     *
     * @param user the user to persist
     * @throws PersistenceServiceUnavailableException if the database is unavailable
     * @throws DuplicateEntityException if the user already exists
     * @throws PersistenceGenericException if an unexpected SQL error occurs
     * @throws PersistenceConstraintViolationException if a foreign key constraint is violated
     * @throws InvalidPersistenceTypeException if MySQL is not the configured persistence type
     */




    @Override
    public void signUp(User user) throws PersistenceGenericException, DuplicateEntityException,
            PersistenceConstraintViolationException, PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException {

        PreparedStatement stmt = null;
        PreparedStatement accountTypeStmt = null;


        boolean transactionRollback = true; // Rollback required unless commit succeeds

        try{
            this.connect();
            this.conn.setAutoCommit(false); // START TRANSACTION

            // ------------- insert the new account in the 'users' table --------
            String query = "insert into users (email, name, surname, password, dateOfBirth" +
                    ", gender) value (?,?,?,?,?,?)";

            stmt = this.conn.prepareStatement(query);

            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getName());
            stmt.setString(3, user.getSurname());
            stmt.setString(4, user.getPwd());
            stmt.setDate(5, Date.valueOf(user.getDateOfBirth()));
            stmt.setString(6, user.getGender().name());

            stmt.executeUpdate();
            // ------------------------------------------------------------------


            // Insert the user into the table corresponding to their account type.
            String queryAccountType = switch (user.getAccountType()) {
                case PARTY_PLANNER -> "INSERT INTO partyplanner (email) VALUES (?)";
                case PARTICIPANT -> "INSERT INTO participant (email) VALUES (?)";
            };
            accountTypeStmt = this.conn.prepareStatement(queryAccountType);
            accountTypeStmt.setString(1, user.getEmail());
            accountTypeStmt.executeUpdate();
            // ------------------------------------------------------------------


            this.conn.commit(); // END TRANSACTION
            transactionRollback = false;
        }

        catch (InvalidPersistenceTypeException | PersistenceServiceUnavailableException e){
            // log the error
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            // throw the exception
            throw e;
        }


        catch (SQLException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);

            QueryMySQLManager.insertErrorManaging(e);
        }

        finally {
            /*
                If a rollback failed or setAutoCommit we haven't got options
                We have to discard the connection if the rollback fails,
                since we cannot guarantee that the changes made during the transaction have been undone.

                Also, if we don't re-active the autocommit we can't persist more data without
                explicit commit.

                SUMMARY: DEVI SBRAGA' TUTTO
             */


            try{
                if(this.conn != null){
                    if(transactionRollback){
                        this.conn.rollback();
                    }
                    this.conn.setAutoCommit(true); // active the auto-commit
                }

            }
            catch (SQLException e1){
                HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
                handlerSystemError.logError("It's impossible to use this connection: " + e1);

                ConnectionFactory.closeConnection();
            }

            QueryMySQLManager.closeStatement(stmt);
            QueryMySQLManager.closeStatement(accountTypeStmt);
        }
    }



    /**
     * Authenticates a user against the MySQL database.
     *
     * <p>Retrieves the stored password and account type associated
     * with the provided email address using a prepared statement.
     * Verifies the password through PasswordProtector and returns
     * the corresponding account type if authentication succeeds.</p>
     *
     * <p>Translates SQL exceptions into persistence exceptions
     * and releases JDBC resources through the finally block.</p>
     *
     * @param cred the login credentials provided by the user
     * @return the account type of the authenticated user
     * @throws PersistenceGenericException if an SQL error occurs
     * @throws EntityNotFound if the user does not exist or the password is incorrect
     * @throws PersistenceServiceUnavailableException if the database is unavailable
     * @throws InvalidPersistenceTypeException if MySQL is not the configured persistence type
     * @throws EntityNotFound if no matching account is found
     */

    @Override
    public AccountType login(LoginCredential cred) throws PersistenceGenericException,
            EntityNotFound, PersistenceServiceUnavailableException, InvalidPersistenceTypeException {

        PreparedStatement stmt = null;
        ResultSet rs = null;

        try{
            this.connect();
            String password = cred.getPassword();

            // check if the user is a participant or a party planner
            String query = "select u.password as password, COALESCE(p.email,'PartyPlanner') as account_type\n" +
                    "from users as u left join participant as p on u.email = p.email " +
                    "where u.email = ?";

            stmt = this.conn.prepareStatement(query);
            stmt.setString(1,cred.getEmail());

            rs = stmt.executeQuery();

            if (rs.next() && PasswordProtector.checkPassword(password, rs.getString("password"))){
                if (rs.getString("account_type").equals("PartyPlanner")){
                    return AccountType.PARTY_PLANNER;
                }
                else{
                    return AccountType.PARTICIPANT;
                }

            }
            else{
                throw new EntityNotFound();
            }
        }

        catch (SQLException e){
            QueryMySQLManager.selectErrorManaging(e);
        }

        catch (PersistenceServiceUnavailableException | EntityNotFound | InvalidPersistenceTypeException e){
            // log the error
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            // throw the exception
            throw e;
        }

        finally{
            QueryMySQLManager.closeStatement(stmt);
            QueryMySQLManager.closeResultSet(rs);
        }
    }


    /**
     * Retrieves a user from the MySQL database using their email address.
     *
     * <p>Retrieves the user's personal information and determines their
     * account type through the corresponding DAOs. Constructs and
     * returns the User domain model.</p>
     *
     * @param email the email address identifying the user
     * @return the corresponding User, or null if no user is found
     * @throws PersistenceGenericException if an unexpected SQL error occurs
     * @throws PersistenceServiceUnavailableException if the database is unavailable
     * @throws InvalidPersistenceTypeException if MySQL is not the configured persistence type
     */
    @Override
    public User retriveUserByEmail(String email) throws EntityNotFound,
            PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException, PersistenceGenericException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        User user;

        try{
            this.connect();

            // ---- obtain email, name, surname, dateOfBirth, password, gender and account_type ----
            String query = """
                            select u.email as email, name, surname, dateOfBirth, password, gender, 
                                case when p.email is not null then 'PARTICIPANT'
                                     when pp.email is not null then 'PARTY_PLANNER' end as account_type
                            from users as u left join participant as p on u.email = p.email
                                           left join partyplanner  as pp on u.email = pp.email
                            where u.email = ?
                    """;


            stmt = this.conn.prepareStatement(query);

            stmt.setString(1,email);

            rs = stmt.executeQuery();
            // ----------------------------------------------------------

            // --------------- define the model user --------------------
            if(rs.next()){
                user = new User( rs.getString("name"),rs.getString("surname"),
                        rs.getString("email"),
                        rs.getString("password"), rs.getDate("dateOfBirth").toLocalDate(),
                        AccountType.valueOf(rs.getString("account_type")),
                        Gender.valueOf(rs.getString("gender")) );

                return user;
            }
            else{
                throw new EntityNotFound();
            }

        }

        catch (PersistenceServiceUnavailableException | EntityNotFound | InvalidPersistenceTypeException e){
            // log the error
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            // throw the exception
            throw e;
        }

        catch (SQLException e){
            QueryMySQLManager.selectErrorManaging(e);
        }

        finally{
            QueryMySQLManager.closeStatement(stmt);
            QueryMySQLManager.closeResultSet(rs);
        }

    }


    public Participant retriveParticipant(String email) throws PersistenceGenericException, EntityNotFound,
            PersistenceServiceUnavailableException, InvalidPersistenceTypeException {

        User participant = this.retriveUserByEmail(email);
        return new Participant(participant.getName(), participant.getSurname(),
                participant.getEmail(), participant.getPwd(),
                participant.getDateOfBirth(), participant.getAccountType(),
                participant.getGender());
    }

}
