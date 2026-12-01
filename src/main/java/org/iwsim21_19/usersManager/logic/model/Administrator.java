package org.iwsim21_19.usersManager.logic.model;

import org.iwsim21_19.app.session.SessionRole;

import java.util.Map;

public class Administrator extends User {
	private String phoneNumber;

	public Administrator(String nick, String name, String email, String password, String phoneNumber) {
        super(nick, name, email, password);

        this.phoneNumber = phoneNumber;
	}

	public Administrator(long id, String nick, String name, String email, String password, String phoneNumber) {
		super(id, nick, name, email, password);

		this.phoneNumber = phoneNumber;
	}

    @Override
    public SessionRole getRole() {
        return SessionRole.ADMINISTRATOR;
    }

	public String getPhoneNumber() {
        return phoneNumber;
	}
	
	public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
	}

	@Override
	public Map<String, String> getData() {
		Map<String, String> data = super.getData();

		data.put("phoneNumber", getPhoneNumber());

		return data;
	}
}
