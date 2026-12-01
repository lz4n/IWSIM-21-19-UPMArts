package org.iwsim21_19.usersManager.logic.controller;

import org.iwsim21_19.app.session.AuthSession;
import org.iwsim21_19.usersManager.logic.model.User;

import java.util.List;
import java.util.Map;

public interface IUserController {
    void createParticipant(Map<String,String> data);
    void createUPMParticipant(Map<String,String> data);
    void createInstructor(Map<String,String> data);
	User getUser(long id);
	List<User> getAllUsers();
	void updateUser(Map<String, String> data);
	User deleteUser(long id);
    AuthSession verifyUser(String username, String password);
}
