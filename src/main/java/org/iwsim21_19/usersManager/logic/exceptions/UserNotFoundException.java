package org.iwsim21_19.usersManager.logic.exceptions;

public class UserNotFoundException extends UserControllerException {
    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
