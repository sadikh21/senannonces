package com.example.senannonces.model;

public class Annonce {
    private String id;           // ⚠️ String (UUID), pas int
    private String titre;
    private int prix;
    private String categorie;    // ⚠️ String (slug), pas objet Categorie
    private String quartier;
    private String imageUrl;
    private String vendeur;
    private String date;
    private String description;  // présent seulement dans le détail (/api/annonces/:id)
    private String telephone;    // présent seulement dans le détail

    public String getId() { return id; }
    public String getTitre() { return titre; }
    public int getPrix() { return prix; }
    public String getCategorie() { return categorie; }
    public String getQuartier() { return quartier; }
    public String getImageUrl() { return imageUrl; }
    public String getVendeur() { return vendeur; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public String getTelephone() { return telephone; }
}