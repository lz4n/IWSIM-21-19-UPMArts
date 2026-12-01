package org.iwsim21_19.usersManager.logic.exceptions;

public class UserControllerException extends RuntimeException {
    public UserControllerException(String message) {
        super(message);
    }

    public UserControllerException(String message, Throwable cause) {
        super(message, cause);
    }
}
