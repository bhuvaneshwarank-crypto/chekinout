package com.checkinout.CheckInOut.dto;

public class ChangePasswordRequest {
    private String empId;
    private String name;
    private String newPassword;

    public ChangePasswordRequest() {
    }

    public ChangePasswordRequest(String empId, String name, String newPassword) {
        this.empId = empId;
        this.name = name;
        this.newPassword = newPassword;
    }

    public String getEmpId() {
        return empId;
    }

    public void setEmpId(String empId) {
        this.empId = empId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
