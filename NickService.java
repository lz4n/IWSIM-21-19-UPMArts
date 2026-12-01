package org.iwsim21_19.usersManager.logic.controller.services.nickService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public class NickService implements INickService {
    private final Set<String> forbiddenNicks = new HashSet<>();

    public NickService() {
        loadForbiddenNicks();
    }

    private void loadForbiddenNicks() {
        InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream("forbidden_nicks.txt");

        if (inputStream == null) {
            throw new RuntimeException("forbidden_nicks.txt not found in resources");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;

            while ((line = reader.readLine()) != null) {
                forbiddenNicks.add(line.trim().toLowerCase());
            }

        } catch (IOException exception) {
            throw new RuntimeException("Error reading forbidden nicks file", exception);
        }
    }

    @Override
    public boolean isNickForbidden(String nick) {
        return forbiddenNicks.contains(nick);
    }
}
