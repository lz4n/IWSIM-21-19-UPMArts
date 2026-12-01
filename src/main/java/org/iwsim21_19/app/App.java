package org.iwsim21_19.app;

import org.iwsim21_19.app.gui.GuiId;
import org.iwsim21_19.app.gui.GuiMain;
import org.iwsim21_19.app.session.AuthSession;

public class App {
    private static App instance;

    private boolean isAppActive = true;
    private GuiMain guiMain;
    private AuthSession authSession;

	private App () {
        this.authSession = new AuthSession();
	}
	
	public static App getInstance() {
        if (instance == null) {
            instance = new App();
        }
        return instance;
	}

	public AuthSession getAuthSession() {
        return authSession;
	}

    public void setAuthSession(AuthSession authSession) {
        this.authSession = authSession;
    }

    public GuiMain getGuiMain() {
        return guiMain;
    }

    public void setGuiMain(GuiMain guiMain) {
        this.guiMain = guiMain;
    }

    public void changeGui(GuiId guiId) {
        this.guiMain.setCurrentGui(guiId);
    }

    public boolean isIsAppActive() {
        return isAppActive;
    }

    public void closeApp() {
        this.isAppActive = false;
    }
}
