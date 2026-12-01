package org.iwsim21_19.usersManager.presentation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.iwsim21_19.app.App;
import org.iwsim21_19.app.gui.GuiId;
import org.iwsim21_19.usersManager.logic.controller.IUserController;
import org.iwsim21_19.usersManager.logic.exceptions.InvalidUserFieldException;
import org.iwsim21_19.usersManager.logic.exceptions.UserControllerException;
import org.iwsim21_19.usersManager.logic.exceptions.UserNotFoundException;
import org.iwsim21_19.usersManager.logic.model.IUserView;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class GuiAdminUser implements IUserGui {
    private static final Logger LOGGER = LogManager.getLogger();

    private final Scanner scanner;
    private final IUserController userController;

    public GuiAdminUser(Scanner scanner, IUserController  userController) {
        this.scanner = scanner;
        this.userController = userController;
    }

	@Override
	public void show() {
        System.out.println("Admin User Interface");
        System.out.println("1. Add Instructor");
        System.out.println("2. Delete User");
        System.out.println("3. Log Out");
        System.out.print("Please select an option: ");
	}

	@Override
	public void input() {
        switch (scanner.nextLine()) {
            case "1":
                addInstructor();
                break;
            case "2":
                deleteUser();
                break;
            case "3":
                logOut();
            default:
                System.out.println("Invalid input. Please try again.");
        }
	}
	
	private void logOut() {
        App.getInstance().changeGui(GuiId.LOGIN);
        App.getInstance().setAuthSession(null);
	}
	
	private void addInstructor() {
        Map<String, String> instructorData = new HashMap<>();

        askNick(instructorData);
        askName(instructorData);
        askEmail(instructorData);
        askAndConfirmPassword(instructorData);
        askDNI(instructorData);
        askIBAN(instructorData);

        try {
            userController.createInstructor(instructorData);

            System.out.println("Instructor created successfully!");
        } catch (InvalidUserFieldException exception) {
            LOGGER.error("Error creating instructor", exception);
            switch (exception.getField()) {
                case NICK -> System.out.println("Nick format is invalid or forbidden: must be 4-12 alphanumeric characters long.");
                case PASSWORD -> System.out.println("Password format not invalid: must be at least 12 characters and include uppercase, lowercase and number");
                case NAME -> System.out.println("Name cannot be empty");
                case EMAIL -> System.out.println("Email already exists or is not valid");
            }
        } catch (UserControllerException exception) {
            LOGGER.error("Error creating instructor from GUI", exception);
            System.out.println("Error creating instructor. Try again later.");
        }
    }
	
	private void deleteUser() {
        System.out.println("Please enter the email of the user you want to delete: ");
        try {
            String userEmail = scanner.nextLine();
            boolean userFound = false;
            for  (IUserView user: userController.getAllUsers()) {
                if (user.getEmail().equals(userEmail)) {
                    long userId = user.getId();
                    userController.deleteUser(userId);
                    if (userId == App.getInstance().getAuthSession().getUserId()) {
                        System.out.println("You have removed yourself! You will not be able to login again.");
                    }
                    userFound = true;
                    System.out.println("User deleted successfully!");
                }
            }
            if (!userFound) {
                System.out.println("No user with that email exists.");
            }

        } catch (NumberFormatException exception) {
            LOGGER.error("Error deleting user from GUI", exception);
            System.out.println("Invalid ID format. Please enter a valid number.");
        } catch (UserNotFoundException exception) {
            LOGGER.error("Error deleting user from GUI", exception);
            System.out.println("User not found. Try another ID.");
        } catch (UserControllerException exception) {
            LOGGER.error("Error deleting user from GUI", exception);
            System.out.println("Error deleting user. Try again later.");
        }
	}

    private void askNick(Map<String, String> map) {
        askGeneric("Please enter the instructor's nickname: ",map,"nick");
    }
    private void askName(Map<String, String> map) {
        askGeneric("Please enter the instructor's name:", map, "name");
    }

    private void askEmail(Map<String, String> map) {
        askGeneric("Please enter the instructor's email:", map, "email");
    }

    private void askDNI(Map<String, String> map) {
        askGeneric("Please enter the instructor's DNI:", map, "dni");
    }

    private void askIBAN(Map<String, String> map) {
        askGeneric("Please enter the instructor's IBAN:", map, "iban");
    }

    private void askGeneric(String textToShow, Map<String, String> data, String field) {
        System.out.println(textToShow);
        data.put(field, scanner.nextLine());
    }

    private void askAndConfirmPassword(Map<String, String> userData) {
        System.out.println("Please enter instructor's password:");
        String password = scanner.nextLine(), confirmPassword = "";
        do {
            System.out.println("Please enter instructor's confirm password:");
            confirmPassword = scanner.nextLine();

            if (password.equals(confirmPassword)) {
                userData.put("password", confirmPassword);
            } else {
                System.out.println("Passwords do not match. Please try again.");
            }
        } while (!password.equals(confirmPassword));
    }
}
