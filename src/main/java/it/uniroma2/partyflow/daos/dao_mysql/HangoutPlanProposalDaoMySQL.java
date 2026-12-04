package it.uniroma2.partyflow.daos.dao_mysql;

import it.uniroma2.partyflow.daos.ConnectionFactory;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutPlanProposalDaoInterface;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.daoexception.InvalidPersistenceTypeException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceGenericException;
import it.uniroma2.partyflow.exceptions.daoexception.PersistenceServiceUnavailableException;
import it.uniroma2.partyflow.models.HangoutOpinion;
import it.uniroma2.partyflow.models.HangoutPlanProposal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class HangoutPlanProposalDaoMySQL implements HangoutPlanProposalDaoInterface {

    // REVIEW da vedere proprio da zero
    public List<HangoutPlanProposal> retriveHangoutPlanProposal(String emailUser) throws PersistenceServiceUnavailableException, InvalidPersistenceTypeException, PersistenceGenericException {
        List<HangoutPlanProposal> proposals = new ArrayList<>();
        ResultSet rs = null;
        PreparedStatement stmt = null;

        try{
            Connection conn = ConnectionFactory.getConnection();
            String query = """
                    select hpp.hangout,hpp.sendDate, hpp.sendTime, hpp.partyPlanner, hpp.submissionDeadline
                        from hangoutplanproposal as hpp join receiver as r on r.proposal = hpp.hangout
                             join participant as p on r.participant = p.email
                        where p.email = ?""";


            stmt = conn.prepareStatement(query);
            stmt.setString(1, emailUser);

            rs = stmt.executeQuery();

            while (rs.next()) {

                HangoutPlanProposal proposal =
                        new HangoutPlanProposal(
                                rs.getString("hangout")
                        );

                proposal.defineSubmissionDeadline(
                        rs.getObject("submissionDeadline",
                                LocalDateTime.class)
                );

                proposal.setSentAt(
                        LocalDateTime.of(
                                rs.getDate("sendDate").toLocalDate(),
                                rs.getTime("sendTime").toLocalTime()
                        )
                );

                proposal.setPartyPlannerEmail(rs.getString("partyplanner"));

                proposals.add(proposal);
            }

            return proposals;
        }
        catch(PersistenceServiceUnavailableException | InvalidPersistenceTypeException e){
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