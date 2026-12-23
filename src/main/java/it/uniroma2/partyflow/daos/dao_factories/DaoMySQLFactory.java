package it.uniroma2.partyflow.daos.dao_factories;

import it.uniroma2.partyflow.daos.dao_interfaces.HangoutDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutOpinionDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.HangoutPlanProposalDaoInterface;
import it.uniroma2.partyflow.daos.dao_interfaces.UserDaoInterface;
import it.uniroma2.partyflow.daos.dao_mysql.HangoutDaoMySQL;
import it.uniroma2.partyflow.daos.dao_mysql.HangoutOpinionDaoMySQL;
import it.uniroma2.partyflow.daos.dao_mysql.HangoutPlanProposalDaoMySQL;
import it.uniroma2.partyflow.daos.dao_mysql.UserDaoMySQL;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;


/**
 * Concrete factory responsible for creating MySQL DAO objects.
 *
 * <p>Extends DaoAbstractFactory according to the GoF Abstract Factory
 * pattern and implements the Singleton pattern to provide a single
 * factory instance.</p>
 */


public class DaoMySQLFactory extends DaoAbstractFactory {
    private static DaoMySQLFactory instance;

    private DaoMySQLFactory(){
        HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
        handlerSystemError.logInfo("Using MySQL persistence as specified in configPersistency.ini");
    }

    public static DaoMySQLFactory getInstance(){
        if(instance == null){
            instance = new DaoMySQLFactory();
        }
        return instance;
    }

    @Override
    public UserDaoInterface getUserDao(){
        return new UserDaoMySQL();
    }

    /*@Override
    public HangoutOpinionDaoInterface getHangoutOpinionDao(){
        return new HangoutOpinionDaoMySQL();
    }


     */
    @Override
    public HangoutPlanProposalDaoInterface getHangoutPlanProposalDao(){return new HangoutPlanProposalDaoMySQL();}

    @Override
    public HangoutDaoInterface getHangoutDao(){return new HangoutDaoMySQL();}
}
