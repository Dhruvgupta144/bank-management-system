
package com.example.BankManagementSystem.dto;

public class RegistrationResponseDTO {

    private String message;
    private String username;
    private String profileNumber;

    public RegistrationResponseDTO() {
    }

    public RegistrationResponseDTO(String message,
                                   String username,
                                   String profileNumber) {
        this.message = message;
        this.username = username;
        this.profileNumber = profileNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getProfileNumber() {
        return profileNumber;
    }

    public void setProfileNumber(String profileNumber) {
        this.profileNumber = profileNumber;
    }
}
