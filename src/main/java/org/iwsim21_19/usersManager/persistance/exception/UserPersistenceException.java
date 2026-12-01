package org.iwsim21_19.usersManager.persistance.exception;

public class UserPersistenceException extends RuntimeException {
  public UserPersistenceException(String message) {
    super(message);
  }

  public UserPersistenceException(String message, Throwable cause) {
    super(message, cause);
  }
}
