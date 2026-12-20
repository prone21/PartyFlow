package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.enums.HangoutState;
import it.uniroma2.partyflow.errorhandlers.HandlerSystemError;
import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.utilities.CommonDefinitions;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;


public class Hangout {
    private String hangoutName = "";
    private String description = "";
    private String partyPlannerPlanning = "";
    private HangoutState state = null;

    // Composition (0..1): the proposal's lifecycle depends on the hangout.
    private HangoutPlanProposal hangoutPlanProposal = null;

    // Aggregation (1...*): participants can exist independently of the hangout.
    // garantisce ordine ed unicità secondo la stessa chiave: l'email
    private final Set<Participant> participants =
            new TreeSet<>(CommonDefinitions.USER_COMPARATOR);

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


    private void setParticipants(Set<Participant> participants)
            throws DomainConstraintViolationException {

        if (participants == null || participants.isEmpty()) {
            throw new DomainConstraintViolationException(
                    "An hangout must have at least one participant.");
        }

        this.participants.clear();
        // L'ordinamento e l'unicità per email vengono applicati dal TreeSet interno durante addAll().
        this.participants.addAll(participants);
    }

    // -----------------------------------------------------------------------


    // -------------------------- domain operations --------------------------

    public Set<Participant> getParticipants() {
        return Collections.unmodifiableSet(this.participants);
    }

    public void attachHangoutPlanProposal(HangoutPlanProposal proposal) throws DomainConstraintViolationException {
        try{
            // Creates a new proposal instance to preserve exclusive ownership.
            HangoutPlanProposal proposalCopy = new HangoutPlanProposal();

            proposalCopy.setHangoutName(proposal.getHangoutName());
            proposalCopy.defineSubmissionDeadline(proposal.getSubmissionDeadline());

            // LocalDate is immutable, so its references can be safely shared.
            for (LocalDate date : proposal.getDates()) {
                proposalCopy.addDate(date);
            }

            // LocalTime is immutable.
            for (LocalTime time : proposal.getTimes()) {
                proposalCopy.addTime(time);
            }

            // String is immutable.
            for (String location : proposal.getLocations()) {
                proposalCopy.addLocation(location);
            }

            proposalCopy.setTasks(proposal.getTasks());

            /*
            REVIEW da rivedere quando abbiamo a che fare con le opinioni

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

            // Assigns the copied proposal instead of the original reference.
            this.hangoutPlanProposal = proposalCopy;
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



    // REVIEW possibili metodi da eliminare, devi vedere se nel progetto vengono utilizzati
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
