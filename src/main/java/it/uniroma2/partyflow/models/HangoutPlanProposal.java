package it.uniroma2.partyflow.models;

import it.uniroma2.partyflow.exceptions.systemexception.DomainConstraintViolationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Domain model representing a hangout planning proposal.
 *
 * <p>Defines proposed dates, times, locations, tasks, and the
 * deadline for submitting participants' preferences.</p>
 *
 * <p>Collection getters return unmodifiable snapshots of the
 * internal sets to preserve encapsulation. These snapshots do
 * not reflect subsequent modifications to the original collections.</p>
 *
 * <p>Elements must be added through the dedicated add methods.
 * To retrieve an updated collection, callers must invoke the
 * corresponding getter again.</p>
 *
 * <p>Snapshots are shallow copies: the contained objects
 * are not duplicated.</p>
 */

public class HangoutPlanProposal {

    private String hangoutName;
    private LocalDateTime submissionDeadline;


    private final Set<LocalDate> dates = new HashSet<>();
    private final Set<LocalTime> times = new HashSet<>();
    private final Set<String> locations = new HashSet<>();

    private final Set<HangoutOpinion> opinions = new HashSet<>();
    private Set<Task> tasks; //it represents a composition


    public HangoutPlanProposal(String hangoutName, LocalDateTime submissionDeadline, Set<Task> tasks) throws DomainConstraintViolationException {
        this.setHangoutName(hangoutName);
        this.defineSubmissionDeadline(submissionDeadline);

        this.setTasks(tasks);

    }

    // ------------------------ getter -----------------------------


    public String getHangoutName() {
        return this.hangoutName;
    }
    public LocalDateTime getSubmissionDeadline() {
        return this.submissionDeadline;
    }

    public Set<LocalDate> getDates() {return Set.copyOf(this.dates);}
    public Set<LocalTime> getTimes() {return Set.copyOf(this.times);}
    public Set<String> getLocations() {
        return Set.copyOf(this.locations);
    }
    public Set<HangoutOpinion> getHangoutOpinions() {return Set.copyOf(this.opinions);}


    /**
     * Returns an unmodifiable set containing independent copies
     * of the tasks associated with this planning proposal.
     *
     * <p>Preserves the composition relationship by preventing
     * the original Task references from being exposed externally.</p>
     *
     * <p>Although the returned set is unmodifiable, its Task
     * instances remain mutable. Modifications to these copies
     * do not affect the original tasks, and subsequent modifications
     * to the original tasks are not reflected in the returned copies.</p>
     *
     * <p>To retrieve the updated state of the tasks, the caller
     * must invoke this method again.</p>
     *
     * @return an unmodifiable set containing independent copies
     *         of the current tasks
     */
    public Set<Task> getTasks() {
        Set<Task> copyTasks = new HashSet<>();
        for (Task t : this.tasks) {
            copyTasks.add(Task.createCopy(t));
        }
        return Set.copyOf(copyTasks);
    }


    // -------------------------------------------------------------



    // ------------------------ setter -----------------------------
    public void setHangoutName(String hangoutName) {
        this.hangoutName = hangoutName;
    }
    public void defineSubmissionDeadline(LocalDateTime deadline) {
        this.submissionDeadline = deadline;
    }


    public void addDate(LocalDate date) {
        this.dates.add(date);
    }
    public void addTime(LocalTime time) {
        this.times.add(time);
    }
    public void addLocation(String location) {
        this.locations.add(location);
    }
    public void addHangoutOpinion(HangoutOpinion opinion) {
        this.opinions.add(opinion);
    }
    public void addTask(Task task) {
        this.tasks.add(task);
    }


    /**
     * Assigns the tasks associated with the planning proposal.
     *
     * <p>Creates a mutable defensive copy of the provided set,
     * preventing external modifications to the original collection
     * from affecting the internal collection while allowing new
     * tasks to be added through addTask().</p>
     *
     * <p>Validates the lower bound of the composition multiplicity
     * (1...*), requiring at least one task.</p>
     *
     * @param tasks the tasks associated with the planning proposal
     * @throws DomainConstraintViolationException if the provided
     *         set is null or empty
     */
    public void setTasks(Set<Task> tasks) throws DomainConstraintViolationException {
        if(tasks == null || tasks.isEmpty()) {
            throw new DomainConstraintViolationException("A hangout plan proposal " +
                    "must have at least one task.");
        }
        else{
            this.tasks = new HashSet<>(tasks); // it creates a copy, but it's mutable.
        }
    }


    // -------------------------------------------------------------



    public boolean hasSubmissionDeadlineExpired() {
        // LocalDateTime.now(): retrieves the current local date and time.
        //
        // isBefore(this.submissionDeadline): compares the current date and
        // time with the submission deadline, returning true if the current
        // date and time precede the deadline.
        //
        // The negation operator (!) reverses the result, returning true
        // when the current date and time are equal to or after the deadline.
        return !LocalDateTime.now().isBefore(this.submissionDeadline);
    }




}