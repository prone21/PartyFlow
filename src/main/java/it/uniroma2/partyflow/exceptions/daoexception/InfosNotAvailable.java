package it.uniroma2.partyflow.exceptions.daoexception;

/**
 * Exception thrown when the persistence layer is unable to retrieve
 * the requested information.
 *
 * <p>Unlike {@link EntityNotFound}, this exception does not necessarily
 * indicate that an entity does not exist, but that the expected
 * information could not be obtained.</p>
 */
public class InfosNotAvailable extends Exception {
    public InfosNotAvailable() {
        super();
    }
}
