package org.iwsim21_19;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.iwsim21_19.app.App;
import org.iwsim21_19.app.GlobalExceptionHandler;
import org.iwsim21_19.app.gui.GuiMain;
import org.iwsim21_19.usersManager.logic.controller.IUserController;
import org.iwsim21_19.usersManager.logic.controller.UserController;
import org.iwsim21_19.usersManager.logic.controller.services.nickService.INickService;
import org.iwsim21_19.usersManager.logic.controller.services.nickService.NickService;
import org.iwsim21_19.usersManager.logic.controller.services.passwordService.IPasswordService;
import org.iwsim21_19.usersManager.logic.controller.services.upmAuthenticator.IUPMAuthenticator;
import org.iwsim21_19.usersManager.logic.controller.services.upmAuthenticator.UPMAuthenticator;
import org.iwsim21_19.usersManager.logic.controller.services.passwordService.PasswordService;
import org.iwsim21_19.usersManager.persistance.IUserDataAccess;
import org.iwsim21_19.usersManager.persistance.UserDataAccess;

public class Main {
	private static final Logger LOGGER = LogManager.getLogger();

	public static void main(String[] args) {
		LOGGER.info("App initialized");

        Thread.setDefaultUncaughtExceptionHandler(new GlobalExceptionHandler());

        LOGGER.debug("Creating persistence layers");
		IUserDataAccess userDataAccess = new UserDataAccess();

        LOGGER.debug("Creating business layers");
        IUPMAuthenticator upmAuthenticator = new UPMAuthenticator();
		IPasswordService passwordService = new PasswordService();
        INickService nickService = new NickService();
        IUserController userController = new UserController(userDataAccess, upmAuthenticator, passwordService, nickService);

        LOGGER.debug("Creating guis");
        GuiMain guiMain = new GuiMain(userController);

        LOGGER.debug("Creating global context");
        App app = App.getInstance();

		app.setGuiMain(guiMain);
        while (app.isIsAppActive()) {
            app.getGuiMain().show();
			app.getGuiMain().input();
        }
    }
}
