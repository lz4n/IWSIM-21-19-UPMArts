package org.iwsim21_19.usersManager.logic.model;

public class ArtisticExperience {
	private float experienceLevel;
	private ArtisticDiscipline artisticDiscipline;

	public ArtisticExperience(float experienceLevel, ArtisticDiscipline artisticDiscipline) {
	    this.experienceLevel = experienceLevel;
        this.artisticDiscipline = artisticDiscipline;
	}
	
	public float getExperienceLevel() {
	    return experienceLevel;
	}
	
	public void setExperienceLevel(float experienceLevel) {
	    this.experienceLevel = experienceLevel;
	}
	
	public ArtisticDiscipline getArtisticDiscipline() {
	    return artisticDiscipline;
	}
	
	public void setArtisticDiscipline(ArtisticDiscipline artisticDiscipline) {
	    this.artisticDiscipline = artisticDiscipline;
	}
}
