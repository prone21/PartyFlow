package it.uniroma2.partyflow.models;

import java.util.Objects;

public class Task {

    private String participantRole;
    private int requiredParticipants;

    public Task(String participantRole, int requiredParticipants){
        this.defineParticipantRole(participantRole);
        this.defineRequiredParticipants(requiredParticipants);
    }

    // ------------ GETTER ----------------

    public String getParticipantRole() {
        return this.participantRole;
    }
    public int getRequiredParticipants() {
        return this.requiredParticipants;
    }

    // ------------------------------------


    // ------------- SETTER ---------------

    public void defineParticipantRole(String participantRole) {
        this.participantRole = participantRole;
    }
    public void defineRequiredParticipants(int numberOfParticipants) {
        this.requiredParticipants = numberOfParticipants;
    }

    // ------------------------------------

    /**
     * Creates an independent copy of the specified task,
     * preserving its current state.
     *
     * @param t the task to copy
     * @return a new Task instance with the same attribute values
     */
    public static Task createCopy(Task t) {
        return new Task(t.getParticipantRole(), t.getRequiredParticipants());
    }


    // ------------------------ Set properties ------------------------------
    /**
     * Determines whether the specified object is equal to this task.
     *
     * <p>Two Task instances are considered equal if they define
     * the same participant role, regardless of the number of
     * required participants.</p>
     *
     * @param obj the object to compare with this task
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {

        // Checks whether both references point to the same object.
        if (this == obj) {
            return true;
        }

        // Checks whether the specified object is a Task.
        // Pattern matching avoids the need for an explicit cast.
        if (!(obj instanceof Task other)) {
            return false;
        }

        // Compares the participant roles, independently of the
        // number of required participants.
        return Objects.equals(this.participantRole, other.participantRole);
    }

    /**
     * Computes the hash code of this task based exclusively
     * on its participant role.
     *
     * <p>Ensures consistency with the equals() method.</p>
     *
     * @return the hash code of this task
     */
    @Override
    public int hashCode() {

        // Uses the same attribute involved in equals() to ensure
        // consistent behavior in hash-based collections.
        return Objects.hash(this.participantRole);
    }
    // ----------------------------------------------------------------------


}
