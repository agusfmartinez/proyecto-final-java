package com.proyectofinal.api_empleados.dto;

// Lo que llega en /auth/register y /auth/login: { "email": ..., "password": ... }
public class AuthRequest {

    private String email;
    private String password;

    public AuthRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
