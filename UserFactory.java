package org.iwsim21_19.usersManager.persistance;

import org.iwsim21_19.usersManager.logic.model.*;

import java.util.Map;

public class UserFactory {
    public User createUser(Map<String, String> data) {
		String userType = data.get("type").toLowerCase();

	    return switch (userType) {
			case "administrator" -> createAdministrator(data);
			case "instructor" -> createInstructor(data);
			case "participant" -> createParticipant(data);
			case "upmstudent" -> createUPMStudent(data);
			case "upmstaff" -> createUPMStaff(data);
			default -> throw new IllegalArgumentException("Unknown user type \"" + userType + "\"");
		};
	}
	
	private Administrator createAdministrator(Map<String, String> data) {
		return new Administrator(
				Long.parseLong(data.get("id")),
				data.get("nick"),
				data.get("name"),
				data.get("email"),
				data.get("password"),
				data.get("phoneNumber")
				);
	}

	private Instructor createInstructor(Map<String, String> data) {
		return new Instructor(
				Long.parseLong(data.get("id")),
				data.get("nick"),
				data.get("name"),
				data.get("email"),
				data.get("password"),
				data.get("dni"),
				data.get("iban")
		);
	}

	private Participant createParticipant(Map<String, String> data) {
		return new Participant(
				Long.parseLong(data.get("id")),
				data.get("nick"),
				data.get("name"),
				data.get("email"),
				data.get("password"),
				data.get("dni"),
				data.get("creditCard")
		);
	}

	private UPMStudent createUPMStudent(Map<String, String> data) {
		return new UPMStudent(
				Long.parseLong(data.get("id")),
				data.get("nick"),
				data.get("name"),
				data.get("email"),
				data.get("password"),
				data.get("dni"),
				data.get("creditCard"),
				data.get("studentId")
		);
	}

	private UPMStaff createUPMStaff(Map<String, String> data) {
		return new UPMStaff(
				Long.parseLong(data.get("id")),
				data.get("nick"),
				data.get("name"),
				data.get("email"),
				data.get("password"),
				data.get("dni"),
				data.get("creditCard"),
				Integer.parseInt(data.get("yearsOfService"))
		);
	}
}
