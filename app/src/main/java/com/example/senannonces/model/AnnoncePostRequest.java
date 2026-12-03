package com.example.senannonces.model;

public class AnnoncePostRequest {
    private String titre;
    private int prix;
    private String categorie;  // ⚠️ String (slug), pas int
    private String description;
    private String quartier;

    public AnnoncePostRequest(String titre, int prix, String categorie, String description, String quartier) {
        this.titre = titre;
        this.prix = prix;
        this.categorie = categorie;
        this.description = description;
        this.quartier = quartier;
    }
}