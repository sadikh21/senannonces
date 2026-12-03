package com.example.senannonces.model;

public class RegisterRequest {
    private String nom;
    private String email;
    private String password;
    private String telephone; // peut être null

    public RegisterRequest(String nom, String email, String password, String telephone) {
        this.nom = nom;
        this.email = email;
        this.password = password;
        this.telephone = telephone;
    }
}