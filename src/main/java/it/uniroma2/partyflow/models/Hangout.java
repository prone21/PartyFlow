package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.HangoutState;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


/**
 * Domain model representing a hangout in the PartyFlow application.
 *
 * <p>Stores the hangout's name, description, current state,
 * associated participants, and planning proposal.</p>
 *
 * <p>According to the VOPC, this entity is involved in the
 * following relationships:</p>
 *
 * <p>Hangouts are uniquely identified by their names.</p>
 */

public class Hangout {
    private String hangoutName = "";
    private String description = "";
    private String partyPlannerPlanning = "";
    private HangoutState state = null;

    // REVIEW da rivedere più in avanti quando servierà
    // Composition (0..1): the proposal's lifecycle depends on the hangout.
    private HangoutPlanProposal hangoutPlanProposal = null;

    // Aggregation (1...*): participants can exist independently of the hangout.
    // The set prevents duplicate participants based on their email addresses.
    private Set<Participant> participants;

    /**
     * Initializes a hangout with the specified information,
     * initial state, and participants.
     *
     * <p>A planning proposal is not required during initialization,
     * according to the composition multiplicity (0..1).</p>
     *
     * @param hangoutName the name identifying the hangout
     * @param description the description of the hangout
     * @param participants the participants associated with the hangout
     * @throws DomainConstraintViolationException if the specified
     *         set of participants is null or empty
     */
    public Hangout(String hangoutName, String description, String partyPlannerPlanning,
                   Set<Participant> participants) throws DomainConstraintViolationException {
        this.setHangoutName(hangoutName);
        this.setDescription(description);
        this.setPartyPlannerPlanning(partyPlannerPlanning);
        this.setState(HangoutState.CREATED);
        this.setParticipants(participants);
    }
    public Hangout(String hangoutName, String description, String partyPlannerPlanning) throws DomainConstraintViolationException {
        this.setHangoutName(hangoutName);
        this.setDescription(description);
        this.setPartyPlannerPlanning(partyPlannerPlanning);
        this.setState(HangoutState.CREATED);
        this.setParticipants(new HashSet<>());
    }



    // ---------------------------- GETTER -----------------------------------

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
    public Set<Participant> getParticipants() {
        /*
            Returns an unmodifiable copy of the set to prevent external
            modifications from violating the 1...* multiplicity constraint.
            The original set and the set that this method returns are composed by the same
            object instance, same reference.
            So, if you modify a participant using the set copied, the mod it will be visible also with the original.
         */

        return Set.copyOf(this.participants);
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

    /**
     * Assigns the participants to this hangout.
     *
     * <p>Validates the lower bound of the aggregation multiplicity
     * (1...*), requiring at least one participant.</p>
     *
     * @param participants the participants to associate with the hangout
     * @throws DomainConstraintViolationException if the specified
     *         set is null or empty
     */
    public void setParticipants(Set<Participant> participants) throws DomainConstraintViolationException {
        if(participants == null || participants.isEmpty()) {
            throw new DomainConstraintViolationException("A hangout must have at least one participant.");
        }
        else{
            // Creates a mutable defensive copy of the provided set.
            // This allows internal modifications while preventing changes
            // to the original set from affecting the internal collection
            // and violating the 1...* multiplicity constraint.
            // It's ok for the aggregation because is between hangout and participants
            // and this statement doesn't create new participants.
            this.participants = new HashSet<>(participants);
        }
    }

    // -----------------------------------------------------------------------



    // REVIEW DA VEDERE QUANDO SERVONO SE SONO FATTE BENE

    // ----------------------- domain operations -----------------------------
    /**
     * Attaches a planning proposal to this hangout by creating
     * an independent copy of its state.
     *
     * <p>Preserves the composition relationship by ensuring that
     * the internal proposal does not share its reference with
     * external objects.</p>
     *
     * <p>Immutable values are safely shared, while tasks and
     * hangout opinions are copied into independent instances.
     * References to participants are preserved.</p>
     *
     * <p>Subsequent modifications to the original proposal are
     * not reflected in the attached proposal, and vice versa.</p>
     *
     * @param proposal the planning proposal whose state is copied
     * @throws DomainConstraintViolationException if a domain constraint
     *         is violated during the creation of the copy
     */
    public void attachHangoutPlanProposal(HangoutPlanProposal proposal) throws DomainConstraintViolationException {
        try{
            // Creates a new proposal instance to preserve exclusive ownership.
            HangoutPlanProposal copy = new HangoutPlanProposal(
                    proposal.getHangoutName(),
                    proposal.getSubmissionDeadline(),
                    proposal.getTasks()
            );

            // LocalDate is immutable, so its references can be safely shared.
            for (LocalDate date : proposal.getDates()) {
                copy.addDate(date);
            }

            // LocalTime is immutable.
            for (LocalTime time : proposal.getTimes()) {
                copy.addTime(time);
            }

            // String is immutable.
            for (String location : proposal.getLocations()) {
                copy.addLocation(location);
            }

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

            // Assigns the copied proposal instead of the original reference.
            this.hangoutPlanProposal = copy;
            this.setState(HangoutState.IN_PLANNING);
        }
        catch(DomainConstraintViolationException e){
            HandlerSystemError handlerSystemError = HandlerSystemError.getInstance();
            handlerSystemError.logError(e);
            throw e;
        }
    }
    public Set<HangoutOpinion> getHangoutOpinions() {
        if (this.hangoutPlanProposal == null) {
            return Set.of();
        }

        return this.hangoutPlanProposal.getHangoutOpinions();
    }

    // ------------------------------------------------------------------







    // ------------------------ Set properties ------------------------------
    /**
     * Determines whether the specified object is equal to this hangout.
     *
     * <p>Two Hangout instances are considered equal if they have
     * the same hangout name, regardless of their other attributes.</p>
     *
     * @param obj the object to compare with this hangout
     * @return true if the objects are equal, false otherwise
     */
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

    /**
     * Computes the hash code of this hangout based exclusively on its name.
     *
     * <p>Ensures consistency with the equals() method by guaranteeing
     * that hangouts considered equal produce the same hash code.</p>
     *
     * @return the hash code of this hangout
     */
    @Override
    public int hashCode() {

        // Computes the hash code using the same attribute involved in equals().
        // This ensures that equal hangouts are assigned to the same bucket
        // when stored in a hash-based collection, such as HashSet.
        return Objects.hash(this.hangoutName);
    }
    // ----------------------------------------------------------------------
}
