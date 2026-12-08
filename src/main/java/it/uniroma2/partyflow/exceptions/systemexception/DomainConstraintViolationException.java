package it.uniroma2.partyflow.exceptions.systemexception;

/**
 * Exception thrown when an operation violates a constraint
 * defined by the domain model.
 */
public class DomainConstraintViolationException extends Exception {

    public DomainConstraintViolationException(String message) {
        super(message);
    }
}