package org.iwsim21_19.usersManager.persistance.exception;

public class UserNotFoundPersistenceException extends UserPersistenceException {
    public UserNotFoundPersistenceException(String message) {
        super(message);
    }

    public UserNotFoundPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
