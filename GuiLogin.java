package org.iwsim21_19.usersManager.presentation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.iwsim21_19.app.App;
import org.iwsim21_19.app.gui.GuiId;
import org.iwsim21_19.app.session.AuthSession;
import org.iwsim21_19.app.session.SessionRole;
import org.iwsim21_19.usersManager.logic.controller.IUserController;
import org.iwsim21_19.usersManager.logic.exceptions.InvalidUserFieldException;
import org.iwsim21_19.usersManager.logic.exceptions.UserControllerException;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class GuiLogin implements IUserGui {
    private static final Logger LOGGER = LogManager.getLogger();

    private final Scanner scanner;
    private final IUserController userController;

    public GuiLogin(Scanner scanner, IUserController  userController) {
        this.scanner = scanner;
        this.userController = userController;
    }

    public void show() {
        System.out.println("Welcome to UPM Arts! Please log in or register to continue.");
        System.out.println("1. Log In");
        System.out.println("2. Register With UPM account");
        System.out.println("3. Register Without UPM Account");
        System.out.println("4. Exit");
        System.out.print("Please select an option: ");
    }

    public void input() {
        switch (String.valueOf(scanner.nextLine())) {
            case "1":
                login();
                break;
            case "2":
                registerUPMAuthenticator();
                break;
            case "3":
                register();
                break;
            case "4":
                System.out.println("Thank you for using UPM Arts. Goodbye!");
                App.getInstance().closeApp();
                break;
            default:
                System.out.println("Invalid input. Please try again.");
        }
    }

    private void login() {
        System.out.println("Please enter your email:");
        String email = scanner.nextLine();

        System.out.println("Please enter your password:");
        String password = scanner.nextLine();

        try {
            AuthSession authSession = userController.verifyUser(email, password);
            App.getInstance().setAuthSession(authSession);

            if (!authSession.isValid()) {
                System.out.println("Invalid username or password. Please try again.");
            } else {
                System.out.println("Login successful! Welcome to UPM Arts!");
                if (App.getInstance().getAuthSession().getSessionrRole().equals(SessionRole.ADMINISTRATOR)) {
                    App.getInstance().changeGui(GuiId.ADMIN_USER);
                }
            }
        } catch (UserControllerException exception) {
            LOGGER.error("Error login user", exception);
            System.out.println("Error validating user. Try again later.");
        }
    }

    private void register() {
        Map<String, String> userData = new HashMap<>();

        askNickname(userData);
        askFullname(userData);
        askEmail(userData);
        askAndConfirmPassword(userData);
        askDNI(userData);
        askCreditCard(userData);

        try {
            userController.createParticipant(userData);

            System.out.println("Participant registered successfully.");
        } catch (InvalidUserFieldException exception) {
            LOGGER.error("Error registering non-UPM user", exception);
            switch (exception.getField()) {
                case NICK -> System.out.println("Nick format is invalid or forbidden: must be 4-12 alphanumeric characters long.");
                case PASSWORD -> System.out.println("Password format is invalid: must be at least 12 characters and include uppercase, lowercase and number");
                case NAME -> System.out.println("Name format is invalid: cannot be empty or null");
                case EMAIL -> System.out.println("Email format is invalid or is null");
            }
        } catch (UserControllerException exception) {
            LOGGER.error("Error registering non-UPM user", exception);
            System.out.println("Error registering participant. Try again later.");
        }
    }

    private void registerUPMAuthenticator() {
        Map<String, String> userData = new HashMap<>();

        askNickname(userData);
        askFullname(userData);
        askAndConfirmPassword(userData);
        askDNI(userData);
        askCreditCard(userData);

        try {
            userController.createUPMParticipant(userData);

            System.out.println("UPM Participant registered successfully.");
        } catch (InvalidUserFieldException exception) {
            LOGGER.error("Error registering UPM user", exception);
            switch (exception.getField()) {
                case NICK -> System.out.println("Nick format is invalid or forbidden: must be 4-12 alphanumeric characters long.");
                case PASSWORD -> System.out.println("Password format not valid: must be at least 12 characters and include uppercase, lowercase and number");
                case NAME -> System.out.println("Name cannot be empty");
                case EMAIL -> System.out.println("Email already exists or is not valid");
            }
        } catch (UserControllerException exception) {
            LOGGER.error("Error registering UPM user", exception);
            System.out.println("Error registering participant. Try again later.");
        }
    }

    private void askEmail(Map<String, String> userData) {
        askGeneric("Please enter your email:", userData, "email");
    }

    private void askFullname(Map<String, String> userData) {
        askGeneric("Please enter your full name:", userData, "name");
    }

    private void askNickname(Map<String, String> userData) {
        askGeneric("Please enter your nickname:", userData, "nick");
    }

    private void askCreditCard(Map<String, String> userData) {
        askGeneric("Please enter your credit/debit card number: ", userData, "creditCard");
    }

    private void askDNI(Map<String, String> userData) {
        askGeneric("Please enter your DNI: ", userData, "dni");
    }

    private void askGeneric(String textToShow, Map<String, String> userData, String field) {
        System.out.println(textToShow);
        userData.put(field, scanner.nextLine());
    }

    private void askAndConfirmPassword(Map<String, String> userData) {
        System.out.println("Please enter your password:");
        String password = scanner.nextLine(), confirmPassword = "";
        do {
            System.out.println("Please enter your confirm password:");
            confirmPassword = scanner.nextLine();

            if (password.equals(confirmPassword)) {
                userData.put("password", confirmPassword);
            } else {
                System.out.println("Passwords do not match. Please try again.");
            }
        } while (!password.equals(confirmPassword));
    }
}
