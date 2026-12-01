package org.iwsim21_19.usersManager.logic.model;


import org.iwsim21_19.app.session.SessionRole;

import java.util.HashMap;
import java.util.Map;

public abstract class User implements IIdentificableUser, IUserView {
	private long id;
	private String nick;
	private String name;
	private String email;
	private String password;

	public User(String nick, String name, String email, String password) {
	    this.id = Long.MIN_VALUE;
        this.nick = nick;
        this.name = name;
        this.email = email;
        this.password = password;
	}

	public User(long id, String nick, String name, String email, String password) {
		this.id = id;
		this.nick = nick;
		this.name = name;
		this.email = email;
		this.password = password;
	}


	public SessionRole getRole() {
        return SessionRole.PARTICIPANT;
    }

    @Override
	public long getId() {
	    return id;
	}

	public void setId(long id) {
		this.id = id;
	}

    @Override
	public String getNick() {
	    return nick;
	}
	
	public void setNick(String nick) {
	    this.nick = nick;
	}

    @Override
	public String getName() {
	    return name;
	}
	
	public void setName(String name) {
	    this.name = name;
	}

    @Override
	public String getEmail() {
	    return email;
	}
	
	public void setEmail(String email) {
	    this.email = email;
	}
	
	public String getPassword() {
	    return password;
	}
	
	public void setPassword(String password) {
	    this.password = password;
	}

	public Map<String, String> getData() {
	    Map<String, String> data = new HashMap<>();

		data.put("id", String.valueOf(getId()));
		data.put("type", getClass().getSimpleName());
		data.put("nick", getNick());
		data.put("name", getName());
		data.put("email", getEmail());
		data.put("password", getPassword());

		return data;
	}
}
