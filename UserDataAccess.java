package org.iwsim21_19.usersManager.persistance;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.iwsim21_19.usersManager.logic.model.User;
import org.iwsim21_19.usersManager.persistance.exception.UserNotFoundPersistenceException;
import org.iwsim21_19.usersManager.persistance.exception.UserPersistenceException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UserDataAccess implements IUserDataAccess {
	private static final String FILE_PATH = "data/users.csv";
	private static final Logger LOGGER = LogManager.getLogger();

	private final UserFactory userFactory = new UserFactory();

	@Override
    public void create(User user) throws UserPersistenceException {
		if (user == null) {
			throw new UserPersistenceException("User cannot be null");
		}

		long newId = getNextId();
		user.setId(newId);

		LOGGER.debug("Persisting new user: id={}", newId);

		ensureFileIsCreated();
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
			writer.write(serializeUser(user));
			writer.newLine();

			LOGGER.info("User persisted: id={}", newId);
		} catch (IOException exception) {
			throw new UserPersistenceException("Error creating user", exception);
		}
	}

	@Override
	public List<User> readAll() {
		ensureFileIsCreated();
		try {
			List<User> users = Files.readAllLines(Paths.get(FILE_PATH)).stream()
					.map(this::deserializeUser)
					.toList();

			LOGGER.info("All users read from persistence: size={}", users.size());

			return users;
		} catch (IOException exception) {
			throw new UserPersistenceException("Error reading users", exception);
		}
	}

	@Override
	public User read(long id) {
		User user = readAll().stream()
				.filter(u -> u.getId() == id)
				.findFirst()
				.orElseThrow(() -> new UserNotFoundPersistenceException("User not found"));

		LOGGER.info("User read from file: id={}, nick={}", user.getId(), user.getNick());

		return user;
	}

	@Override
	public boolean existsId(long id) {
		return readAll().stream()
				.anyMatch(user -> user.getId() == id);
	}

    @Override
	public void update(User user) {
		if (user == null) {
			throw new UserPersistenceException("User cannot be null");
		}

		if (!existsId(user.getId())) {
			throw new UserNotFoundPersistenceException("User not found");
		}

		LOGGER.debug("Updating user in persistence: id={}", user.getId());

		List<User> updated = readAll().stream()
				.map(u -> u.getId() == user.getId() ? user : u)
				.toList();

		ensureFileIsCreated();
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
			for (User userToUpdate : updated) {
				writer.write(serializeUser(userToUpdate));
				writer.newLine();
			}
		} catch (IOException exception) {
			throw new UserPersistenceException("Error updating user", exception);
		}

		LOGGER.info("User updated in persistence: id={}, nick={}", user.getId(), user.getNick());
	}

    @Override
	public void delete(long id) {
		if (!existsId(id)) {
			throw new UserNotFoundPersistenceException("User not found");
		}

		LOGGER.debug("Deleting user from file: id={}", id);

		List<User> filtered = readAll().stream()
				.filter(user -> user.getId() != id)
				.toList();

		ensureFileIsCreated();
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
			for (User user : filtered) {
				writer.write(serializeUser(user));
				writer.newLine();
			}
		} catch (IOException exception) {
			throw new UserPersistenceException("Error deleting user", exception);
		}

		LOGGER.info("User deleted in persistence: id={}", id);
	}

	private void ensureFileIsCreated() {
		File file = new File(FILE_PATH);

		try {
			File parent = file.getParentFile();
			if (parent != null && !parent.exists()) {
				parent.mkdirs();
			}

			if (file.createNewFile()) {
				LOGGER.info("Users file not found. Creating a new one.");
			}
		} catch (IOException exception) {
			throw new UserPersistenceException("Error creating users file", exception);
		}
	}


	private long getNextId() {
		return readAll().stream()
				.mapToLong(User::getId)
				.max()
				.orElse(0) + 1;
	}

	private User deserializeUser(String line) {
		Map<String, String> data = Arrays.stream(line.split(";"))
				.map(field -> field.split("="))
				.filter(fieldArray -> fieldArray.length == 2)
				.collect(Collectors.toMap(fieldArray -> fieldArray[0], fieldArray -> fieldArray[1]));

		return userFactory.createUser(data);
	}


	private String serializeUser(User user) {
		StringBuilder line = new StringBuilder();

		user.getData().forEach(
				(key, value) -> line.append(key).append("=").append(value).append(";")
		);

		return line.toString();
	}
}
