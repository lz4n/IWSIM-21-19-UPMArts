package org.iwsim21_19.usersManager.logic.model;

import org.iwsim21_19.usersManager.logic.controller.services.passwordService.IPasswordService;

import java.util.Map;

public class UPMStudent extends UPMParticipant {
    private static final float STUDENT_DISCOUNT = 0.25f;

    private String studentId;

    public UPMStudent(String nick, String name, String email, String password, String dni, String creditCard, String studentId) {
        super(nick, name, email, password, dni, creditCard);

        this.studentId = studentId;
    }

    public UPMStudent(long id, String nick, String name, String email, String password, String dni, String creditCard, String studentId) {
        super(id, nick, name, email, password, dni, creditCard);

        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    @Override
    public float getDiscount() {
        return STUDENT_DISCOUNT;
    }

    @Override
    public Map<String, String> getData() {
        Map<String, String> data = super.getData();

        data.put("studentId", getStudentId());

        return data;
    }
}
