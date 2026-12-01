package org.iwsim21_19.usersManager.logic.controller.services.passwordService;

public interface IPasswordService {
    String hash(String password);
    boolean verifyHash(String password, String hash);
}
