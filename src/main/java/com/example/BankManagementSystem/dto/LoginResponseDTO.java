
package com.example.BankManagementSystem.dto;

import java.util.Set;

public class LoginResponseDTO {

    private String message;
    private String token;
    private String tokenType;
    private String username;
    private String email;
    private Set<String> roles;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(
            String message,
            String token,
            String tokenType,
            String username,
            String email,
            Set<String> roles) {

        this.message = message;
        this.token = token;
        this.tokenType = tokenType;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}
