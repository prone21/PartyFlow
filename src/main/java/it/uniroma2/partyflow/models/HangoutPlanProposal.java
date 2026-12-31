package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;
import it.uniroma2.partyflow.utilities.CommonDefinitions;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Domain model representing a hangout planning proposal.
 *
 * <p>Defines the proposed dates, times, locations, tasks, and the
 * deadline for submitting participants' preferences.</p>
 *
 * <p>Each proposed date can be combined with any proposed time.
 * The submission deadline must be earlier than the earliest
 * possible combination of these dates and times, ensuring that
 * participants can submit their preferences only before any
 * proposed hangout could begin.</p>
 *
 *
 * <p>The relationship between a hangout planning proposal and
 * its tasks is modeled as a composition.
 * To preserve exclusive ownership, task instances are
 * independently copied whenever they are assigned to or
 * retrieved from the proposal.</p>
 *
 */


public class HangoutPlanProposal {

    private String hangoutName;
    private LocalDateTime submissionDeadline;
    private Set<LocalDate> dates;
    private Set<LocalTime> times;
    private Set<String> locations;
    private final Set<Task> tasks = new HashSet<>(); //it represents a composition


    /**
     * Constructs a hangout planning proposal with the specified attributes.
     *
     * <p>The constructor encapsulates the initialization order within
     * the model, preventing temporal coupling between the proposal
     * and its callers.</p>
     *
     * <p>In particular, the proposed dates and times must be initialized
     * before defining the submission deadline, since its validity
     * depends on both collections.</p>
     *
     * @param hangoutName the name of the associated hangout
     * @param submissionDeadline the deadline for submitting participants' preferences
     * @param dates the proposed dates
     * @param times the proposed times
     * @param locations the proposed locations
     * @param tasks the tasks associated with this proposal
     * @throws DomainConstraintViolationException if a domain constraint
     *         is violated while defining the submission deadline or
     *         initializing the tasks
     */
    public HangoutPlanProposal(String hangoutName,  LocalDateTime submissionDeadline, Set<LocalDate> dates,
                               Set<LocalTime> times, Set<String> locations, Set<Task> tasks) throws DomainConstraintViolationException {
        this.setHangoutName(hangoutName);
        this.setDates(dates);
        this.setTimes(times);
        this.setLocations(locations);

        // Dates and times must be initialized before validating the deadline.
        this.defineSubmissionDeadline(submissionDeadline);

        this.setTasks(tasks);
    }


    // ------------------------ getter -----------------------------
    /*
        Collections.unmodifiableSet() prevents callers from modifying
        the internal collection through its getter, ensuring that changes
        can only be made through the dedicated methods of the class.
     */

    public String getHangoutName() {
        return this.hangoutName;
    }
    public LocalDateTime getSubmissionDeadline() {
        return this.submissionDeadline;
    }
    public Set<LocalDate> getDates() {return Collections.unmodifiableSet(this.dates);}
    public Set<LocalTime> getTimes() {return Collections.unmodifiableSet(this.times);}
    public Set<String> getLocations() {return Collections.unmodifiableSet(this.locations);}


    //REVIEW sempre da vedere quando e se serve
    /**
     * Returns independent copies of the tasks owned by this proposal.
     *
     * <p>To preserve the composition relationship, this method never
     * exposes references to the original task instances. Copying the
     * set alone would not be sufficient, since both sets would still
     * contain references to the same tasks.</p>
     *
     * <p>Instead, the method creates a new {@link Task} for each internal
     * task using its participant role and required number of participants.
     * Callers can therefore modify the returned set or its elements
     * without affecting the tasks owned by this proposal.</p>
     *
     * @return a modifiable set of task copies ordered according to
     *         {@link CommonDefinitions#TASK_COMPARATOR}
     */
    public Set<Task> getTasks() {
        Set<Task> copyTasks = new TreeSet<>(CommonDefinitions.TASK_COMPARATOR);
        for (Task t : this.tasks) {
            copyTasks.add(new Task(t.getParticipantRole(), t.getRequiredParticipants()));
        }
        return copyTasks;


    }
    // -------------------------------------------------------------


    // ------------------------ setter -----------------------------
    private void setDates(Set<LocalDate> dates){
        this.dates = new HashSet<>(dates);
    }
    private void setTimes(Set<LocalTime> times){
        this.times = new HashSet<>(times);
    }
    private void setLocations(Set<String> locations){
        this.locations = new HashSet<>(locations);
    }

    public void setHangoutName(String hangoutName) {this.hangoutName = hangoutName;}

    /**
     * Associates the specified tasks with this hangout planning proposal.
     *
     * <p>To preserve composition semantics, the proposal creates its own
     * copy of each task rather than storing references to the instances
     * supplied by the caller.</p>
     *
     * @param tasks the tasks to associate with this proposal
     * @throws DomainConstraintViolationException if the supplied set is
     *         null or empty, or if a task violates a domain constraint
     * @throws NullPointerException if the supplied set contains a null element
     */
    public void setTasks(Set<Task> tasks) throws DomainConstraintViolationException {
        if(tasks == null || tasks.isEmpty()) {
            throw new DomainConstraintViolationException(
                    "An hangout plan proposal must have at least one task.");
        }

        Set<Task> copyTasks = new TreeSet<>(CommonDefinitions.TASK_COMPARATOR);
        for (Task t : tasks) {
            copyTasks.add(new Task(t.getParticipantRole(), t.getRequiredParticipants()));
        }

        this.tasks.clear();
        this.tasks.addAll(copyTasks);
    }
    // -------------------------------------------------------------



    // -------------------------- domain operations --------------------------

    /**
     * Sets the deadline for submitting participants' preferences.
     *
     * <p>At least one date and one time must have been proposed.
     * Since each proposed date can be combined with any proposed time,
     * the earliest possible start of the hangout is the earliest date
     * combined with the earliest time. A deadline that precedes this
     * combination also precedes all other proposed combinations.</p>
     *
     * @param deadline the proposed submission deadline
     * @throws DomainConstraintViolationException if the deadline is null,
     *         either the date or time set is empty, or the deadline is
     *         equal to or later than the earliest possible start of the hangout
     */
    public void defineSubmissionDeadline(LocalDateTime deadline)
            throws DomainConstraintViolationException {

        if (deadline == null) {
            throw new DomainConstraintViolationException(
                    "A submission deadline is required.");
        }

        /*
         * Without at least one proposed date and one proposed time,
         * it is impossible to determine the earliest possible start
         * of the hangout and verify that the deadline precedes it.
         */
        if (this.dates.isEmpty() || this.times.isEmpty()) {
            throw new DomainConstraintViolationException(
                    "Cannot verify the submission deadline: the proposal must "
                            + "include at least one date and one time.");
        }

        checkDeadline(deadline, Collections.min(this.dates), Collections.min(this.times));
        this.submissionDeadline = deadline;
    }
    private void checkDeadline(LocalDateTime deadline, LocalDate date, LocalTime time)
            throws DomainConstraintViolationException {
        /*
         * Participants must submit their preferences before the hangout
         * can take place. Therefore, a submission deadline that coincides
         * with or follows a proposed start date and time is not allowed.
         */
        if (!deadline.isBefore(LocalDateTime.of(date, time))) {
            throw new DomainConstraintViolationException(
                    "The submission deadline must precede all proposed dates and times.");
        }
    }


    //REVIEW va bene, però è capire come e quando usare
    public boolean hasSubmissionDeadlineExpired() {
        // LocalDateTime.now(): retrieves the current local date and time.
        //
        // isBefore(this.submissionDeadline): compares the current date and
        // time with the submission deadline, returning true if the current
        // date and time precede the deadline.
        //
        // The negation operator (!) reverses the result, returning true
        // when the current date and time are equal to or after the deadline.
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Rome"));
        return !now.isBefore(this.submissionDeadline);
    }
    // ------------------------------------------------------------------

    //REVIEW bisogna definire quando due sono uguali se usiamo dei HashSet



}