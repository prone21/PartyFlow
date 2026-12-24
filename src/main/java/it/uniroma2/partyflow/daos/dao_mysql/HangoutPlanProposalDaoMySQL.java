package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutPlanProposalDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.*;
import it.uniroma2.partyflow.models.HangoutPlanProposal;
import it.uniroma2.partyflow.models.Task;
import it.uniroma2.partyflow.utilities.daohelpers.QueryMySQLManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

//TODO DEVI FA SOLO IL JAVADOC


public class HangoutPlanProposalDaoMySQL implements HangoutPlanProposalDaoInterface {

    private Connection conn;

    private void connect() throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException {

        /*
            Reset the previous connection reference to prevent
            the finally block from using it if the acquisition
            of a connection fails.
         */
        this.conn = null;
        this.conn = ConnectionFactory.getConnection();
    }

    @Override
    public void insertHangoutPlanProposal(HangoutPlanProposal hangoutPlanProposal)
            throws PersistenceServiceUnavailableException,
            InvalidPersistenceTypeException, PersistenceGenericException,
            DuplicateEntityException, PersistenceConstraintViolationException {

        PreparedStatement preparedStatement = null;

        /*
            1) setAutoCommit(false) can fail, but there isn't problems with the following
            jdbc instruction, because the SQLException is immediately caught.

            2) the explication of commit is the previous one.

            3) we have to roll back the transaction if there is something wrong.
            In java 'something wrong' means that a method threw an exception, so
            everytime an exception happened we have to roll back.

         */


        /*
            The rollback flag is initially set to true.
            It is set to false only after a successful commit.

            This ensures that the finally block attempts a
            rollback even if an uncaught exception occurs
            before the commit completes.
         */
        boolean transactionRollback = true; // Rollback required unless commit succeeds

        try{
            this.connect();

            this.conn.setAutoCommit(false);// START TRANSACTION

            // ------------------------ insert the hangout plan proposal -------------------------
            String query = """
                insert into hangoutplanproposal (hangout, submissionDeadline)
                values (?, ?)
                """;

            preparedStatement = this.conn.prepareStatement(query);


            preparedStatement.setString(1,hangoutPlanProposal.getHangoutName());

            preparedStatement.setTimestamp(
                    2,
                    java.sql.Timestamp.valueOf(hangoutPlanProposal.getSubmissionDeadline())
            );

            preparedStatement.executeUpdate();
            // -----------------------------------------------------------------------------------

            // ------------------ insert dates -------------------
            this.insertProposalDates(hangoutPlanProposal);
            // ---------------------------------------------------


            // ------------------ insert times -------------------
            this.insertProposalTimes(hangoutPlanProposal);
            // ---------------------------------------------------


            // ------------------ insert locations -------------------
            this.insertProposalLocations(hangoutPlanProposal);
            // ---------------------------------------------------


            // ------------------ insert roles -------------------
            this.insertProposalRoles(hangoutPlanProposal);
            // ---------------------------------------------------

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
        finally{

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

            QueryMySQLManager.closeStatement(preparedStatement);
        }



    }


    private void insertProposalDates(HangoutPlanProposal hangoutPlanProposal) throws SQLException{

        PreparedStatement preparedStatementDates = null;
        PreparedStatement preparedStatementFK = null;

        try{

            String queryDates = """
                    insert into proposaldate (date) values (?);
                    """;
            String queryFK = """
                    insert into composeddate (proposal, date) values (?, ?);
                    """;

            preparedStatementDates = this.conn.prepareStatement(queryDates);
            preparedStatementFK = this.conn.prepareStatement(queryFK);

            preparedStatementFK.setString(1,hangoutPlanProposal.getHangoutName());

            /*
                batch is a list of arguments to pass to the query.
                when invokes executeBatch the query will be executed with
                all these arguments.
                In our case it means that it's like if you do x insert in the
                same query.
             */

            for (LocalDate date : hangoutPlanProposal.getDates()) {
                preparedStatementDates.setDate(1, java.sql.Date.valueOf(date));
                preparedStatementFK.setDate(2,java.sql.Date.valueOf(date));

                preparedStatementDates.addBatch();
                preparedStatementFK.addBatch();
            }

            preparedStatementDates.executeBatch();
            preparedStatementFK.executeBatch();

        }
        finally{
            QueryMySQLManager.closeStatement(preparedStatementFK);
            QueryMySQLManager.closeStatement(preparedStatementDates);
        }


    }


    private void insertProposalTimes(HangoutPlanProposal hangoutPlanProposal) throws SQLException{
        PreparedStatement preparedStatementTimes = null;
        PreparedStatement preparedStatementFK = null;

        try{

            String queryTimes = """
                insert into proposaltime (time) values (?);
                """;
            String queryFK = """
                insert into composedtime (proposal, time) values (?, ?);
                """;

            preparedStatementTimes = this.conn.prepareStatement(queryTimes);
            preparedStatementFK = this.conn.prepareStatement(queryFK);

            preparedStatementFK.setString(1,hangoutPlanProposal.getHangoutName());

            for (LocalTime time : hangoutPlanProposal.getTimes()) {
                preparedStatementTimes.setTime(1, java.sql.Time.valueOf(time));
                preparedStatementFK.setTime(2, java.sql.Time.valueOf(time));

                preparedStatementTimes.addBatch();
                preparedStatementFK.addBatch();
            }
            preparedStatementTimes.executeBatch();
            preparedStatementFK.executeBatch();

        }
        finally{
            QueryMySQLManager.closeStatement(preparedStatementFK);
            QueryMySQLManager.closeStatement(preparedStatementTimes);
        }

    }


    private void insertProposalLocations(HangoutPlanProposal hangoutPlanProposal) throws  SQLException{

        PreparedStatement preparedStatementLocations = null;
        PreparedStatement preparedStatementFK = null;

        try{

            String queryLocations = """
                insert into proposallocation (name, address) values (?,?);
                """;
            String queryFK = """
                insert into composedlocation (proposal, locationName, locationAddress) values (?, ?, ?);
                """;

            preparedStatementLocations = this.conn.prepareStatement(queryLocations);
            preparedStatementFK = this.conn.prepareStatement(queryFK);

            preparedStatementFK.setString(1,hangoutPlanProposal.getHangoutName());

            for (String location : hangoutPlanProposal.getLocations()) {
                String[] parts = location.split("\\|");

                preparedStatementLocations.setString(1,parts[0]);
                preparedStatementLocations.setString(2,parts[1]);

                preparedStatementFK.setString(2,parts[0]);
                preparedStatementFK.setString(3,parts[1]);

                preparedStatementLocations.addBatch();
                preparedStatementFK.addBatch();
            }

            preparedStatementLocations.executeBatch();
            preparedStatementFK.executeBatch();

        }
        finally{
            QueryMySQLManager.closeStatement(preparedStatementFK);
            QueryMySQLManager.closeStatement(preparedStatementLocations);
        }


    }


    private void insertProposalRoles(HangoutPlanProposal hangoutPlanProposal) throws SQLException{

        PreparedStatement preparedStatementRoles = null;
        PreparedStatement preparedStatementFK = null;

       try{

           String queryRoles = """
                insert into role (name) values (?);
                """;
           String queryFK = """
                insert into task (participantRole, proposal, requiredParticipants) values (?,?,?);
                """;

           preparedStatementRoles = this.conn.prepareStatement(queryRoles);
           preparedStatementFK = this.conn.prepareStatement(queryFK);

           preparedStatementFK.setString(2,hangoutPlanProposal.getHangoutName());

           for (Task task: hangoutPlanProposal.getTasks()) {
               preparedStatementRoles.setString(1,task.getParticipantRole());

               preparedStatementFK.setString(1,task.getParticipantRole());
               preparedStatementFK.setInt(3,task.getRequiredParticipants());

               preparedStatementRoles.addBatch();
               preparedStatementFK.addBatch();
           }

           preparedStatementFK.executeBatch();
           preparedStatementRoles.executeBatch();


       }
       finally{
           QueryMySQLManager.closeStatement(preparedStatementFK);
           QueryMySQLManager.closeStatement(preparedStatementRoles);
       }

    }



}
