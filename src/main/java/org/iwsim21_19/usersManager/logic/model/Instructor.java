package org.iwsim21_19.usersManager.logic.model;

import org.iwsim21_19.app.session.SessionRole;

import java.util.Map;

public class Instructor extends User {
	private String dni;
	private String iban;
    
	public Instructor(String nick, String name, String email, String password, String dni, String iban) {
        super(nick, name, email, password);

        this.dni = dni;
        this.iban = iban;
	}

    public Instructor(long id, String nick, String name, String email, String password, String dni, String iban) {
        super(id, nick, name, email, password);

        this.dni = dni;
        this.iban = iban;
    }

    @Override
    public SessionRole getRole() {
        return SessionRole.INSTRUCTOR;
    }

	public String getDni() {
	    return dni;
	}

    public void setDni(String dni) {
        this.dni = dni;
    }
	
	public String getIban() {
	    return iban;
	}

    public void setIban(String iban) {
	    this.iban = iban;
	}

    @Override
    public Map<String, String> getData() {
        Map<String, String> data = super.getData();

        data.put("dni", getDni());
        data.put("iban", getIban());

        return data;
    }
}
