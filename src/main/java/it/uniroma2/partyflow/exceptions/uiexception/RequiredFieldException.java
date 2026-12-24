package it.uniroma2.partyflow.exceptions.uiexception;

import it.uniroma2.partyflow.enums.USER_FIELD;

/**
 * Thrown when a required field is missing or contains an empty value,
 * regardless of how the value was provided.
 */

public class RequiredFieldException extends Exception{
    private final USER_FIELD userfield;

    public RequiredFieldException(USER_FIELD userfield){
        super();
        this.userfield = userfield;
    }

    public USER_FIELD getField(){
        return this.userfield;
    }

}
