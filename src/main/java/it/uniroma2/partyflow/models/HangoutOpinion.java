package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

// REVIEW credo proprio che necessiti una review.

/**
 * Domain model representing the opinion expressed by a participant
 * regarding a hangout planning proposal.
 *
 * <p>Stores the participant's preferences regarding the date, time,
 * location, and participation role of the hangout.</p>
 */

public class HangoutOpinion {
    private Participant participant;
    private LocalDate hangoutDate;
    private LocalTime hangoutTime;
    private String hangoutLocation;
    private String hangoutParticipationRole;

    public HangoutOpinion(Participant participant,
                          LocalDate hangoutDate,
                          LocalTime hangoutTime,
                          String hangoutLocation,
                          String hangoutParticipationRole) throws DomainConstraintViolationException {

        this.setParticipant(participant);
        this.specifyDate(hangoutDate);
        this.specifyTime(hangoutTime);
        this.specifyLocation(hangoutLocation);
        this.specifyParticipantRole(hangoutParticipationRole);
    }

    private boolean viewed = false;

    // ----------------- GETTER -------------------

    public Participant getParticipant() {
        return this.participant;
    }
    public LocalDate getHangoutDate() {
        return this.hangoutDate;
    }
    public LocalTime getHangoutTime() {
        return this.hangoutTime;
    }
    public String getHangoutLocation() {
        return this.hangoutLocation;
    }
    public String getHangoutParticipationRole() {
        return this.hangoutParticipationRole;
    }

    // --------------------------------------------



    // ----------------- SETTER ------------------

    /**
     * Associates the specified participant with this hangout opinion.
     *
     * <p>Enforces the multiplicity constraint (1), requiring each
     * hangout opinion to be associated with exactly one participant.</p>
     *
     * @param participant the participant expressing the opinion
     * @throws DomainConstraintViolationException if the participant is null
     */
    public void setParticipant(Participant participant) throws DomainConstraintViolationException {

        // Prevents a hangout opinion from existing without
        // an associated participant.
        if(participant == null) {
            throw new DomainConstraintViolationException("A hangout opinion must have a participant.");
        }
        else {
            this.participant = participant;
        }
    }
    public void specifyDate(LocalDate hangoutDate) {
        this.hangoutDate = hangoutDate;
    }
    public void specifyTime(LocalTime hangoutTime) {
        this.hangoutTime = hangoutTime;
    }
    public void specifyLocation(String hangoutLocation) {
        this.hangoutLocation = hangoutLocation;
    }
    public void specifyParticipantRole(String hangoutParticipationRole) {
        this.hangoutParticipationRole = hangoutParticipationRole;
    }

    // --------------------------------------------



    // ------------------------ Set properties ------------------------------
    /**
     * Determines whether the specified object is equal to this hangout opinion.
     *
     * <p>Two HangoutOpinion instances are considered equal if they
     * refer to the same participant, regardless of their preferences.
     * Participant equality is based on the email address, as defined
     * by the equals() implementation inherited from User.</p>
     *
     * @param obj the object to compare with this hangout opinion
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {

        // Checks whether both references point to the same object.
        if (this == obj) {
            return true;
        }

        // Checks whether the specified object is a HangoutOpinion.
        // Pattern matching avoids the need for an explicit cast.
        if (!(obj instanceof HangoutOpinion other)) {
            return false;
        }

        // Compares the participants using the equals() method
        // inherited from User, which identifies users by their email.
        return Objects.equals(this.participant, other.participant);
    }

    /**
     * Computes the hash code of this hangout opinion based exclusively
     * on its associated participant.
     *
     * <p>Ensures consistency with the equals() method by relying
     * on the participant's hash code inherited from User.</p>
     *
     * @return the hash code of this hangout opinion
     */
    @Override
    public int hashCode() {

        // Uses the participant's hash code, which is based on the email
        // address according to the implementation defined in User.
        return Objects.hash(this.participant);
    }
    // ----------------------------------------------------------------------



    public boolean isViewed() {
        return this.viewed;
    }

    public void setViewed(boolean viewed) {
        this.viewed = viewed;
    }
}
