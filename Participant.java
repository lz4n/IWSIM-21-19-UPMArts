package org.iwsim21_19.usersManager.logic.model;

import org.iwsim21_19.usersManager.logic.controller.services.passwordService.IPasswordService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Participant extends User {
	private String dni;
	private String creditCard;
    private List<ArtisticExperience> artisticExperiences;

	public Participant(String nick, String name, String email, String password, String dni, String creditCard) {
		super(nick, name, email, password);

		this.dni = dni;
		this.creditCard = creditCard;
	}

	public Participant(long id, String nick, String name, String email, String password, String dni, String creditCard) {
	    super(id, nick, name, email, password);

        this.dni = dni;
        this.creditCard = creditCard;
	}
	
	public String getDni() {
	    return dni;
	}

    public void setDni(String dni) {
        this.dni = dni;
    }
	
	public String getCreditCard() {
	    return creditCard;
	}
	
	public void setCreditCard(String creditCard) {
	    this.creditCard = creditCard;
	}
	
	public float getDiscount() {
	    return 0f;
	}

	public boolean isUPMMember() {
	    return false;
	}

    public List<ArtisticExperience> getArtisticExperiences() {
        return new ArrayList<>(artisticExperiences);
    }

	public void addArtisticExperience(ArtisticExperience artisticExperience) {
	    artisticExperiences.add(artisticExperience);
	}
	
	public void removeArtisticExperience(ArtisticExperience artisticExperience) {
        artisticExperiences.remove(artisticExperience);
	}

	@Override
	public Map<String, String> getData() {
	    Map<String, String> data = super.getData();

		data.put("dni", getDni());
		data.put("creditCard", getCreditCard());

		return data;
	}
}
