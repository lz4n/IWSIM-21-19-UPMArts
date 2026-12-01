package org.iwsim21_19.app.session;

public class AuthSession {
	private boolean isValid;
	private long userId;
	private SessionRole sessionRole;

	public AuthSession() {
        this.isValid = false;
	}
	
	public AuthSession (long userId, SessionRole userRole) {
        this.isValid = true;
        this.userId = userId;
        this.sessionRole = userRole;
	}
	
	public boolean isValid() {
        return isValid;
	}
	
	public long getUserId() {
        return userId;
	}
	
	public SessionRole getSessionrRole() {
        return sessionRole;
	}
}
