package org.example.auth.dtos;

public class LoginRequest {
    private String username;
    private String password;

    /**
     * Acesta este formatul exact în care datele trebuie să ajungă la endpoint-ul /auth/login.
     * Serverul (Spring) ia corpul JSON al cererii și îl mapează automat pe acest obiect.
     */
    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}