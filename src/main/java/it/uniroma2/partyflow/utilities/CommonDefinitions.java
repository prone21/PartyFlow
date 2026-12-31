package it.uniroma2.partyflow.utilities;

import it.uniroma2.partyflow.beans.HangoutOverviewBean;
import it.uniroma2.partyflow.models.Task;
import it.uniroma2.partyflow.models.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Comparator;

/**
 * <p>Centralizes definitions shared across the application to ensure
 * consistency and avoid duplication.</p>
 *
 * <p>Keeping each definition in one place allows changes to be made
 * without updating every class that uses it.</p>
 *
 * <p>This utility class provides only static members and cannot
 * be instantiated by callers.</p>
 */

public final class CommonDefinitions {

    private CommonDefinitions() {}

    // --------------------- constants ----------------------
    public static final String DATA_FORMAT_INTERNAL = "dd/MM/uuuu";
    public static final String DATA_FORMAT_EXTERNAL = "dd/MM/yyyy";
    public static final String DATA_REGEX = "[0-9]{2}/[0-9]{2}/[0-9]{4}";


    public static final String TIME_REGEX = "[0-9]{2}:[0-9]{2}";
    public static final String TIME_FORMAT_INTERNAL = "HH:mm";
    public static final String TIME_FORMAT_EXTERNAL = "HH:mm";

    public static final String DATE_TIME_REGEX = "[0-9]{2}/[0-9]{2}/[0-9]{4} [0-9]{2}:[0-9]{2}";
    public static final String DATE_TIME_FORMAT_INTERNAL = "dd/MM/uuuu HH:mm";
    public static final String DATE_TIME_FORMAT_EXTERNAL = "dd/MM/yyyy HH:mm";
    // ------------------------------------------------------



    // --------------------- formatters ---------------------
    public static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(DATA_FORMAT_INTERNAL)
                    .withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern(TIME_FORMAT_INTERNAL)
                    .withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_INTERNAL)
                    .withResolverStyle(ResolverStyle.STRICT);
    // ------------------------------------------------------


    // -------------------- comparators ---------------------
    public static final Comparator<String> DATE_COMPARATOR =
            Comparator.comparing(date ->
                    LocalDate.parse(date, DATE_FORMATTER));

    public static final Comparator<String> TIME_COMPARATOR =
            Comparator.comparing(time ->
                    LocalTime.parse(time, TIME_FORMATTER));

    public static final Comparator<Task> TASK_COMPARATOR =
            Comparator.comparing(task -> task.getParticipantRole());

    // String.CASE_INSENSITIVE_ORDER is a comparator that compares strings in lexicographical order, ignoring case.
    public static final Comparator<String> ALPHABETIC_COMPARATOR =
            String.CASE_INSENSITIVE_ORDER;

    public static final Comparator<HangoutOverviewBean> HANGOUT_COMPARATOR =
            Comparator.comparing(hangout -> hangout.getHangoutName(),
                    String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<User> USER_COMPARATOR =
            Comparator.comparing(user -> user.getEmail());
    // ------------------------------------------------------



}