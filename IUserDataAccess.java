package org.iwsim21_19.usersManager.persistance;

import org.iwsim21_19.usersManager.logic.model.User;

import java.util.List;

public interface IUserDataAccess {
	void create(User user);
	List<User> readAll();
	User read(long id);
	boolean existsId(long id);
	void update(User user);
	void delete(long id);
}
