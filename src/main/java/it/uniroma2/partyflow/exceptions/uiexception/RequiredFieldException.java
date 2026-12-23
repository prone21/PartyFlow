package it.uniroma2.partyflow.exceptions.uiexception;

import it.uniroma2.partyflow.enums.Field;

/**
 * Thrown when a required field is missing or contains an empty value,
 * regardless of how the value was provided.
 */

public class RequiredFieldException extends Exception{
    private final Field field;
    public RequiredFieldException(Field field){
        super();
        this.field = field;
    }

    public Field getField(){
        return this.field;
    }
}
