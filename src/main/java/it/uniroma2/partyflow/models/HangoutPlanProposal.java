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

//NOTE a meno di mattate e review è tutto ok

public class HangoutPlanProposal {

    private String hangoutName;
    private LocalDateTime submissionDeadline;
    // date and times are just ordered and unique
    private final Set<LocalDate> dates = new HashSet<>();
    private final Set<LocalTime> times = new HashSet<>();
    private final Set<String> locations = new HashSet<>();
    private final Set<Task> tasks = new HashSet<>();  //it represents a composition

    // ------------------------ getter -----------------------------
    public String getHangoutName() {
        return this.hangoutName;
    }
    public LocalDateTime getSubmissionDeadline() {
        return this.submissionDeadline;
    }
    public Set<LocalDate> getDates() {return Collections.unmodifiableSet(this.dates);}
    public Set<LocalTime> getTimes() {return Collections.unmodifiableSet(this.times);}
    public Set<String> getLocations() {return Collections.unmodifiableSet(this.locations);}
    // -------------------------------------------------------------



    // ------------------------ setter -----------------------------
    public void setHangoutName(String hangoutName) {this.hangoutName = hangoutName;}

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
    public void addDate(LocalDate date) throws DomainConstraintViolationException {
        if (this.submissionDeadline != null) {
            checkDeadline(this.submissionDeadline, date, Collections.min(this.times));
        }
        this.dates.add(date);
    }


    public void addTime(LocalTime time) throws DomainConstraintViolationException {
        if (this.submissionDeadline != null) {
            checkDeadline(this.submissionDeadline, Collections.min(this.dates), time);
        }
        this.times.add(time);
    }

    public void addLocation(String location) {
        this.locations.add(location);
    }

    public void addTask(String role, int numOfParticipants) {
        this.tasks.add(new Task(role, numOfParticipants));
    }

    public void defineSubmissionDeadline(LocalDateTime deadline)
            throws DomainConstraintViolationException {

        if (deadline == null || this.dates.isEmpty() || this.times.isEmpty()) {
            throw new DomainConstraintViolationException(
                    "A submission deadline, at least one date and one time are required.");
        }

        checkDeadline(deadline, Collections.min(this.dates), Collections.min(this.times));
        this.submissionDeadline = deadline;
    }

    //REVIEW per ora sta bene, però sarebbe da capire bene le implicazioni
    public Set<Task> getTasks() {
        Set<Task> copyTasks = new TreeSet<>(CommonDefinitions.TASK_COMPARATOR);
        for (Task t : this.tasks) {
            copyTasks.add(new Task(t.getParticipantRole(), t.getRequiredParticipants()));
        }
        return copyTasks;


    }


    private void checkDeadline(LocalDateTime deadline, LocalDate date, LocalTime time)
            throws DomainConstraintViolationException {

        //Quindi entri nell'if quando la deadline è uguale o successiva alla data e all'ora proposte.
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