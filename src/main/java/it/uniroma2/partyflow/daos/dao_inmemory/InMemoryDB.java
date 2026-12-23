package it.uniroma2.partyflow.daos.dao_inmemory;

import it.uniroma2.partyflow.enums.AccountType;
import it.uniroma2.partyflow.enums.Gender;
import it.uniroma2.partyflow.enums.HangoutState;
import it.uniroma2.partyflow.exceptions.daoexception.DuplicateEntityException;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.models.*;
import it.uniroma2.partyflow.utilities.PasswordProtector;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Centralized in-memory data store implementing Singleton pattern (GoF).
 *
 * <p>Acts as a "RAM database" for the IN_MEMORY persistence type.
 * All InMemory DAOs read/write to this shared store.</p>
 *
 * <p><b>Data Lifecycle</b></p>
 *
 * <p>Data exists only during application runtime. On application exit,
 * all data is lost. This is intentional for demo purposes.</p>
 */

public class InMemoryDB {
}

/*

public class InMemoryDB {

    // -----------------Singleton----------------------
    private static InMemoryDB instance = null;

    private InMemoryDB(){}

    public static InMemoryDB getInstance(){
        if(instance == null){
            instance = new InMemoryDB();
        }

        return instance;
    }
    // ------------------------------------------------



   /* // ------------------- Demo data initialization ----------------------

    static {
        InMemoryDB db = getInstance();

        String password = PasswordProtector.hashPassword("Demo123!");

        // ----------------- USERS -----------------

        PartyPlanner planner = new PartyPlanner(
                "Mario", "Rossi", "planner@demo.it", password,
                LocalDate.of(1995, 5, 10),
                AccountType.PARTY_PLANNER, Gender.MALE
        );

        Participant p1 = new Participant(
                "Luca", "Verdi", "luca@demo.it", password,
                LocalDate.of(2000, 3, 15),
                AccountType.PARTICIPANT, Gender.MALE
        );

        Participant p2 = new Participant(
                "Anna", "Bianchi", "anna@demo.it", password,
                LocalDate.of(2001, 8, 20),
                AccountType.PARTICIPANT, Gender.FEMALE
        );

        db.writeUser(planner);
        db.writeUser(p1);
        db.writeUser(p2);

        // --------------------------------------------


        // ----------------- HANGOUTS -----------------

      /*  Hangout h1 = new Hangout(
                "Pizza Night",
                "Dinner with friends",
                Set.of(p1, p2)
        );
        Hangout h2 = new Hangout(
                "Bowling Night",
                "Bowling with friends",
                Set.of(p1, p2)
        );

        // Associate hangouts with their party planner.
        planner.addNewHangout(h1);
        planner.addNewHangout(h2);
        // ---------------------------------------------


        // ----------- Hangout Plan Proposals ----------
        LocalDate date = LocalDate.now().plusDays(7);
        LocalTime time = LocalTime.of(20, 0);

        HangoutPlanProposal proposal1 = new HangoutPlanProposal(
                h1.getHangoutName(),
                LocalDateTime.now().plusDays(2),
                Set.of(new Task("Guest", 2))
        );

        proposal1.addDate(date);
        proposal1.addTime(time);
        proposal1.addLocation("Rome");
        h1.attachHangoutPlanProposal(proposal1);


        HangoutPlanProposal proposal2 = new HangoutPlanProposal(
                h2.getHangoutName(),
                LocalDateTime.now().minusDays(1),
                Set.of(new Task("Player", 2))
        );

        proposal2.addDate(date);
        proposal2.addDate(date.plusDays(1));
        proposal2.addTime(time);
        proposal2.addLocation("Rome");
        h2.attachHangoutPlanProposal(proposal2);
        // ---------------------------------------------


        // ------------ Hangout Opinions ---------------

        HangoutOpinion opinion1 = new HangoutOpinion(
                p1, date, time, "Rome", "Guest"
        );

        HangoutOpinion opinion2 = new HangoutOpinion(
                p2, date, time, "Rome", "Guest"
        );
        proposal1.addHangoutOpinion(opinion1);
        proposal1.addHangoutOpinion(opinion2);


        proposal2.addHangoutOpinion(new HangoutOpinion(
                p1, date, time, "Rome", "Player"
        ));

        proposal2.addHangoutOpinion(new HangoutOpinion(
                p2, date.plusDays(1), time, "Rome", "Player"
        ));
        // ---------------------------------------------


        // ---------------------------------------------

        // Simulate an already viewed hangout opinion and a hangout
        // awaiting tie resolution for demonstration purposes.

        opinion2.setViewed(true);
        h2.setState(HangoutState.WAITING_FOR_TIE_RESOLUTION);
        // ---------------------------------------------



// ------------------------------------------------------------------














    // -------------------Users----------------------
    private final List<User> users = new ArrayList<>();


    /**
     * Stores a new user in the in-memory database.
     *
     * <p>Checks whether a user with the same email address
     * already exists before adding the new user to the list.</p>
     *
     * <p>If a duplicate email is detected, a DuplicateEntityException
     * is thrown and the user is not stored.</p>
     *
     * @param user the user to store
     * @throws DuplicateEntityException if a user with the same email already exists

    public void writeUser(User user) throws DuplicateEntityException {
        if(this.readUser(user.getEmail()) == null){
            this.users.add(user);
        }

        else{
            throw new DuplicateEntityException();
        }
    }


    /**
     * Retrieves a user from the in-memory database using their email address.
     *
     * <p>Searches the stored users and returns a new User instance
     * containing the same data as the matching user.</p>
     *
     * <p>Returning a copy prevents modifications to the retrieved
     * object from directly affecting the stored user.</p>
     *
     * @param email the email address identifying the user
     * @return a copy of the matching User, or null if no user is found

    public User readUser(String email) {
        for (User u : this.users){
            if (u.getEmail().equals(email)){
                return new User(
                        u.getName(),
                        u.getSurname(),
                        u.getEmail(),
                        u.getPwd(),
                        u.getDateOfBirth(),
                        u.getAccountType(),
                        u.getGender());
            }
        }

        return null;
    }

    // ----------------------------------------------




}

 */
