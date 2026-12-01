package org.iwsim21_19.usersManager.logic.model;

public abstract class UPMParticipant extends Participant {
    public UPMParticipant(String nick, String name, String email, String password, String dni, String creditCard) {
        super(nick, name, email, password, dni, creditCard);
    }

    public UPMParticipant(long id, String nick, String name, String email, String password, String dni, String creditCard) {
        super(id, nick, name, email, password, dni, creditCard);
    }

    @Override
    public boolean isUPMMember() {
        return true;
    }
}
