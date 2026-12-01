package org.iwsim21_19.usersManager.logic.controller.services.upmAuthenticator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import servidor.ExternalLDAP;
import servidor.IUPMUserData;

import java.util.HashMap;
import java.util.Map;

public class UPMAuthenticator implements IUPMAuthenticator {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public Map<String, String> authenticate() {
        LOGGER.debug("Conneting to UPM authenticator");

        IUPMUserData userData = ExternalLDAP.LoginLDAP();

        Map<String, String> data = new HashMap<>();

        data.put("upm_id", userData.getId());
        data.put("email", userData.getEmail());
        data.put("role", userData.getRol().toString());

        LOGGER.info("UPM user authenticated successfully: upm_id={}", userData.getId());

        return data;
    }
}
