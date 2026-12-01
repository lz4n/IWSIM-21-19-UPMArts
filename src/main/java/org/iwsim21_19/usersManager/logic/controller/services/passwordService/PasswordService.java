package org.iwsim21_19.usersManager.logic.controller.services.passwordService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mindrot.jbcrypt.BCrypt;

//Mas info: https://dzone.com/articles/hashing-passwords-in-java-with-bcrypt
public class PasswordService implements IPasswordService {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int LOG_ROUNDS = 10;

    @Override
    public String hash(String password) {
        LOGGER.debug("Hashing password");

        return BCrypt.hashpw(password, BCrypt.gensalt(LOG_ROUNDS));
    }

    @Override
    public boolean verifyHash(String password, String hash) {
        LOGGER.debug("Verifying password");

        return BCrypt.checkpw(password, hash);
    }
}
