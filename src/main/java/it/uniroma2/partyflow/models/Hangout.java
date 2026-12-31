package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.HangoutState;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import java.util.*;

//REVIEW quando risolvi tutti i review allora fai il javadoc
public class Hangout {
    private String hangoutName = "";
    private String description = "";
    private String partyPlannerPlanning = "";
    private HangoutState state = null;

    // Composition (0..1)
    private HangoutPlanProposal hangoutPlanProposal;

    // Aggregation (1...*)
    private final Set<Participant> participants = new HashSet<>();

    public Hangout(String hangoutName, String description, String partyPlannerPlanning,
                   Set<Participant> participants) throws DomainConstraintViolationException {
        this.setHangoutName(hangoutName);
        this.setDescription(description);
        this.setPartyPlannerPlanning(partyPlannerPlanning);
        this.setState(HangoutState.CREATED);
        this.setParticipants(participants);
    }
    public Hangout(String hangoutName, String description, String partyPlannerPlanning) {
        this.setHangoutName(hangoutName);
        this.setDescription(description);
        this.setPartyPlannerPlanning(partyPlannerPlanning);
        this.setState(HangoutState.CREATED);
    }



    // ---------------------------- GETTER -----------------------------------

    //REVIEW manca l'eventuale get della proposta

    public String getHangoutName() {
        return this.hangoutName;
    }
    public String getDescription() {
        return this.description;
    }
    public String getPartyPlannerPlanning() {
        return this.partyPlannerPlanning;
    }
    public HangoutState getState() {
        return this.state;
    }

    // -----------------------------------------------------------------------


    // ---------------------------- SETTER -----------------------------------
    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setPartyPlannerPlanning(String partyPlannerPlanning) {this.partyPlannerPlanning = partyPlannerPlanning;}
    public void setState(HangoutState state) {
        this.state = state;
    }


    public void setParticipants(Set<Participant> participants)
            throws DomainConstraintViolationException {

        // This if-statement is important because of the Aggregation (1...*) specified in the class diagram
        if (participants == null || participants.isEmpty()) {
            throw new DomainConstraintViolationException(
                    "A hangout must have at least one participant.");
        }

        this.participants.clear();
        this.participants.addAll(participants);
    }

    // -----------------------------------------------------------------------


    // -------------------------- domain operations --------------------------

    /*
        Collections.unmodifiableSet() prevents callers from modifying
        the internal collection through its getter, ensuring that changes
        can only be made through the dedicated methods of the class.
     */
    public Set<Participant> getParticipants() {
        return Collections.unmodifiableSet(this.participants);
    }


    // REVIEW da rivedere quando abbiamo a che fare con le opinioni e quindi poi fai il javadoc
    public void attachHangoutPlanProposal(HangoutPlanProposal proposal) throws DomainConstraintViolationException {
        try{
            /*
            // Creates independent copies of the opinions,
            // preserving references to the associated participants.
            for (HangoutOpinion opinion : proposal.getHangoutOpinions()) {
                HangoutOpinion opinionCopy = new HangoutOpinion(
                        opinion.getParticipant(),
                        opinion.getHangoutDate(),
                        opinion.getHangoutTime(),
                        opinion.getHangoutLocation(),
                        opinion.getHangoutParticipationRole()
                );

                opinionCopy.setViewed(opinion.isViewed());
                copy.addHangoutOpinion(opinionCopy);

            }

             */

            // Assigns the copied proposal instead of the original reference because of the
            // Composition (0..1) defined in the class diagram.

            // Creates a new proposal instance to preserve exclusive ownership.
            this.hangoutPlanProposal = new HangoutPlanProposal(
                    proposal.getHangoutName(),
                    proposal.getSubmissionDeadline(),
                    proposal.getDates(),
                    proposal.getTimes(),
                    proposal.getLocations(),
                    proposal.getTasks()
            );
            this.setState(HangoutState.IN_PLANNING);
        }
        catch(DomainConstraintViolationException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            throw e;
        }
    }

   /*
           public Set<HangoutOpinion> getHangoutOpinions() {
        if (this.hangoutPlanProposal == null) {
            return Set.of();
        }

        return this.hangoutPlanProposal.getHangoutOpinions();
    }

    */

    // ------------------------------------------------------------------



    // ------------------------ Set properties ------------------------------
    @Override
    public boolean equals(Object obj) {

        // Checks whether both references point to the same object in memory.
        // If so, no further comparison is required.
        if (this == obj) {
            return true;
        }

        // Checks whether the specified object is an instance of Hangout.
        // Returns false if the object is null or belongs to an incompatible type.
        // Otherwise, pattern matching creates a Hangout reference named 'other',
        // avoiding an explicit cast.
        if (!(obj instanceof Hangout other)) {
            return false;
        }

        // Compares the names of the two hangouts, defining equality
        // independently of their other attributes.
        // Objects.equals() also safely handles null values.
        return Objects.equals(this.hangoutName, other.hangoutName);
    }

    @Override
    public int hashCode() {

        // Computes the hash code using the same attribute involved in equals().
        // This ensures that equal hangouts are assigned to the same bucket
        // when stored in a hash-based collection, such as HashSet.
        return Objects.hash(this.hangoutName);
    }
    // ----------------------------------------------------------------------
}
