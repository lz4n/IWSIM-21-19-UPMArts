package org.iwsim21_19.usersManager.logic.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.iwsim21_19.app.session.AuthSession;
import org.iwsim21_19.usersManager.logic.controller.services.nickService.INickService;
import org.iwsim21_19.usersManager.logic.controller.services.passwordService.IPasswordService;
import org.iwsim21_19.usersManager.logic.controller.services.upmAuthenticator.IUPMAuthenticator;
import org.iwsim21_19.usersManager.logic.exceptions.Field;
import org.iwsim21_19.usersManager.logic.exceptions.InvalidUserFieldException;
import org.iwsim21_19.usersManager.logic.exceptions.UserControllerException;
import org.iwsim21_19.usersManager.logic.exceptions.UserNotFoundException;
import org.iwsim21_19.usersManager.logic.model.*;
import org.iwsim21_19.usersManager.persistance.IUserDataAccess;
import org.iwsim21_19.usersManager.persistance.exception.UserNotFoundPersistenceException;
import org.iwsim21_19.usersManager.persistance.exception.UserPersistenceException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserController implements IUserController {
    private static final Logger LOGGER = LogManager.getLogger();

    private static final String USER_NICK_FORMAT = "^[a-zA-Z0-9]{4,12}$", USER_PASSWORD_FORMAT = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{12,}$", USER_EMAIL_FORMAT = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

	private final IUserDataAccess userDataAccess;
    private final IUPMAuthenticator upmAuthenticator;
    private final IPasswordService passwordService;
    private final INickService nickService;

    public UserController(IUserDataAccess userDataAccess, IUPMAuthenticator upmAuthenticator, IPasswordService passwordService, INickService nickService) {
        this.userDataAccess = userDataAccess;
        this.upmAuthenticator = upmAuthenticator;
        this.passwordService = passwordService;
        this.nickService = nickService;
    }

    @Override
    public void createParticipant(Map<String,String> data) {
        if (data == null) {
            throw new UserControllerException("Data cannot be null");
        }

        LOGGER.debug("Creating participant: nick={}", data.get("nick"));

        isNickValid(data.get("nick"));
        isPasswordValid(data.get("password"));
        isEmailValid(data.get("email"));
        isNameValid(data.get("name"));

        Participant participant = new Participant(
                data.get("nick"),
                data.get("name"),
                data.get("email"),
                passwordService.hash(data.get("password")),
                data.get("dni"),
                data.get("creditCard")
        );

        try {
            userDataAccess.create(participant);

            LOGGER.info("Participant created successfully: nick={}, id={}", participant.getNick(), participant.getId());
        } catch (UserPersistenceException exception) {
            throw new UserControllerException("Unable to create participant", exception);
        }
    }

    @Override
    public void createUPMParticipant(Map<String,String> data) {
        if (data == null) {
            throw new UserControllerException("Data cannot be null");
        }

        LOGGER.debug("Creating UPM participant: nick={}", data.get("nick"));

        data.putAll(upmAuthenticator.authenticate());

        isNickValid(data.get("nick"));
        isPasswordValid(data.get("password"));
        isEmailValid(data.get("email"));
        isNameValid(data.get("name"));

        Participant participant = switch (data.get("role")) {
            case "ALUMNO" -> new UPMStudent(
                    data.get("nick"),
                    data.get("name"),
                    data.get("email"),
                    passwordService.hash(data.get("password")),
                    data.get("dni"),
                    data.get("creditCard"),
                    data.get("id")
            );
            case "PDI", "PAS" -> new UPMStaff(
                    data.get("nick"),
                    data.get("name"),
                    data.get("email"),
                    passwordService.hash(data.get("password")),
                    data.get("dni"),
                    data.get("creditCard"),
                    0
            );
            default -> throw new UserControllerException("Unknown upm role");
        };

        try {
            userDataAccess.create(participant);

            LOGGER.info("UPM Participant created successfully: nick={}, id={}", participant.getNick(), participant.getId());
        } catch (UserPersistenceException exception) {
            throw new UserControllerException("Unable to create UPM participant", exception);
        }
    }

    @Override
    public void createInstructor(Map<String,String> data) {
        if (data == null) {
            throw new UserControllerException("Data cannot be null");
        }

        LOGGER.debug("Creating instructor: nick={}", data.get("nick"));

        isNickValid(data.get("nick"));
        isPasswordValid(data.get("password"));
        isEmailValid(data.get("email"));
        isNameValid(data.get("name"));

        Instructor instructor =  new Instructor(
                0,
                data.get("nick"),
                data.get("name"),
                data.get("email"),
                passwordService.hash(data.get("password")),
                data.get("dni"),
                data.get("iban")
        );
        try {
            userDataAccess.create(instructor);

            LOGGER.info("Instructor created successfully: nick={}, id={}", instructor.getNick(), instructor.getId());
        } catch (UserPersistenceException exception) {
            throw new UserControllerException("Unable to create participant", exception);
        }
    }

    @Override
    public User getUser(long id) {
        try {
            User user = userDataAccess.read(id);

            LOGGER.info("User read successfully: id={}, nick={}", user.getId(), user.getNick());

            return user;
        } catch (UserNotFoundPersistenceException exception) {
            throw new UserNotFoundException("User not found", exception);
        } catch (UserPersistenceException exception) {
            throw new UserControllerException("Unable to read user", exception);
        }
    }

    @Override
    public List<User> getAllUsers() {
        try {
            LOGGER.info("Reading all users");

            return userDataAccess.readAll();
        } catch (UserPersistenceException exception) {
            throw new UserControllerException("Unable to read all users", exception);
        }
    }

    @Override
    public void updateUser(Map<String, String> data) {
        if (data == null) {
            throw new UserControllerException("Data cannot be null");
        }

        if (!data.containsKey("id")) {
            throw new UserControllerException("User data does not contains id");
        }

        try {
            LOGGER.debug("Updating user: id={}", data.get("id"));

            User user = userDataAccess.read(Long.parseLong(data.get("id")));

            LOGGER.debug("User read for updating: id={}, nick={}", user.getId(), user.getNick());

            if (data.containsKey("name")) {
                isNameValid(data.get("name"));
                user.setName(data.get("name"));
            }

            if (data.containsKey("nick")) {
                isNickValid(data.get("nick"));
                user.setNick(data.get("nick"));
            }

            if (data.containsKey("email")) {
                isEmailValid(data.get("email"));
                user.setEmail(data.get("email"));
            }

            if (data.containsKey("password")) {
                String password = data.get("password");

                isPasswordValid(password);
                user.setPassword(passwordService.hash(password));
            }

            userDataAccess.update(user);
            LOGGER.info("User updated successfully: id={}, nick={}", user.getId(), user.getNick());
        } catch (UserNotFoundPersistenceException exception) {
            throw new UserNotFoundException("User not found", exception);
        } catch (UserPersistenceException exception) {
            throw new UserControllerException("Unable to update user", exception);
        } catch (NumberFormatException exception) {
            throw new UserControllerException("User id in map is not a long", exception);
        }
    }

    @Override
    public User deleteUser(long id) {
        try {
            LOGGER.debug("Deleting user: id={}", id);

            User user = userDataAccess.read(id);
            LOGGER.debug("User read for deleting: id={}, nick={}", user.getId(), user.getNick());

            userDataAccess.delete(id);

            LOGGER.info("User deleted successfully: id={}, nick={}", user.getId(), user.getNick());

            return user;
        } catch (UserNotFoundPersistenceException exception) {
            throw new UserNotFoundException("User not found", exception);
        } catch (UserPersistenceException exception) {
            throw new UserControllerException("Unable to delete user", exception);
        }
    }

    @Override
    public AuthSession verifyUser(String username, String password) {
        LOGGER.info("Verifying user: username={}", username);

        Optional<User> verifiedUser = getAllUsers().stream()
                .filter(user -> user.getEmail().equals(username) && passwordService.verifyHash(password, user.getPassword()))
                .findFirst();

        if (verifiedUser.isPresent()){
            LOGGER.info("Login success: userId={}, email={}", verifiedUser.get().getId(), username);

            return new AuthSession(verifiedUser.get().getId(), verifiedUser.get().getRole());
        } else {
            LOGGER.warn("Login failed: email={}", username);

            return new AuthSession();
        }
    }

    private void isNickValid(String nick) {
        if (nick == null || !nick.matches(USER_NICK_FORMAT)) {
            throw new InvalidUserFieldException(Field.NICK, "Nick must be 4-12 alphanumeric characters");
        }

        if (nickService.isNickForbidden(nick)) {
            throw new InvalidUserFieldException(Field.NICK, "Nick is forbidden");
        }
    }

    private void isNameValid(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidUserFieldException(Field.NAME, "Name cannot be null or empty");
        }
    }

    private void isEmailValid(String email) {
        if (email == null || !email.matches(USER_EMAIL_FORMAT)) {
            throw new InvalidUserFieldException(Field.EMAIL, "Email format is not valid");
        }

        for (User user : getAllUsers()) {
            if (user.getEmail().equals(email)) {
                throw new InvalidUserFieldException(Field.EMAIL, "Email is already in use");
            }
        }
    }

    private void isPasswordValid(String password) {
        if (password == null || !password.matches(USER_PASSWORD_FORMAT)) {
            throw new InvalidUserFieldException(Field.PASSWORD, "Password must be at least 12 characters and include uppercase, lowercase and number");
        }
    }
}
