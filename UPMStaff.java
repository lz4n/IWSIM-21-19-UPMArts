package org.iwsim21_19.usersManager.logic.model;

import org.iwsim21_19.usersManager.logic.controller.services.passwordService.IPasswordService;

import java.util.Map;

public class UPMStaff extends UPMParticipant {
    private static final float STAFF_BASE_DISCOUNT = 0.25f, STAFF_PER_YEAR_DISCOUNT = 0.03f, STAFF_MAX_DISCOUNT = 0.5f;

    private int yearsOfService;

    public UPMStaff(String nick, String name, String email, String password, String dni, String creditCard, int yearsOfService) {
        super(nick, name, email, password, dni, creditCard);

        this.yearsOfService = yearsOfService;
    }

    public UPMStaff(long id, String nick, String name, String email, String password, String dni, String creditCard, int yearsOfService) {
        super(id, nick, name, email, password, dni, creditCard);

        this.yearsOfService = yearsOfService;
    }

    public int getYearsOfService() {
        return yearsOfService;
    }

    public void setYearsOfService(int yearsOfService) {
        this.yearsOfService = yearsOfService;
    }

    @Override
    public float getDiscount() {
        return Math.min(
                STAFF_BASE_DISCOUNT + STAFF_PER_YEAR_DISCOUNT * yearsOfService,
                STAFF_MAX_DISCOUNT
        );
    }

    @Override
    public Map<String, String> getData() {
        Map<String, String> data = super.getData();

        data.put("yearsOfService", String.valueOf(getYearsOfService()));

        return data;
    }
}
