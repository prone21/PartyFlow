package it.uniroma2.partyflow.exceptions.systemexception;

/**
 * Exception thrown when a user attempts to perform an operation
 * for which he does not have the required permissions.
 */
public class UnauthorizedOperationException extends Exception {
    public UnauthorizedOperationException() {
        super();
    }
}
