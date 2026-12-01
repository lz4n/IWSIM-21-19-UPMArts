package org.iwsim21_19.usersManager.logic.exceptions;

public class InvalidUserFieldException extends UserControllerException {
    private final Field field;

    public InvalidUserFieldException(Field field, String message) {
        super(message);

        this.field = field;
    }

    public InvalidUserFieldException(Field field, String message, Throwable cause) {
        super(message, cause);

        this.field = field;
    }

    public Field getField() {
        return field;
    }
}
