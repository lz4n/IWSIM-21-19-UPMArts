package org.iwsim21_19.app.gui;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.iwsim21_19.usersManager.logic.controller.IUserController;
import org.iwsim21_19.usersManager.presentation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class GuiMain {
    private static final Logger LOGGER = LogManager.getLogger();

    private final Map<GuiId, IUserGui> guis;
    private IUserGui currentGui;

	public GuiMain (IUserController userController) {
        guis = new HashMap<>();

        Scanner scanner = new Scanner(System.in);

        guis.put(GuiId.LOGIN, new GuiLogin(scanner, userController));
        guis.put(GuiId.ADMIN_USER, new GuiAdminUser(scanner, userController));

        currentGui = guis.get(GuiId.LOGIN);
    }
	
	public void show() {
        this.currentGui.show();
    }
	
	public void input() {
        this.currentGui.input();
	}

    public void setCurrentGui(GuiId guiId) {
        LOGGER.debug("Changing current gui: guiId={}", guiId);

        if (!guis.containsKey(guiId)) {
            LOGGER.error("No gui found: guiId={}", guiId);

            return;
        }

        this.currentGui = guis.get(guiId);

        LOGGER.info("Current gui changed: guiId={}", guiId);
    }
}
