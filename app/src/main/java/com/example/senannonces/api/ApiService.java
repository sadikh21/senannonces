package com.example.senannonces.api;

import com.example.senannonces.model.Annonce;
import com.example.senannonces.model.AnnoncePostRequest;
import com.example.senannonces.model.AuthResponse;
import com.example.senannonces.model.Categorie;
import com.example.senannonces.model.LoginRequest;
import com.example.senannonces.model.RegisterRequest;
import com.example.senannonces.model.Utilisateur;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @GET("api/health")
    Call<Void> checkHealth();

    @GET("api/categories")
    Call<List<Categorie>> getCategories();

    @GET("api/annonces")
    Call<List<Annonce>> getAnnonces(
            @Query("search") String search,
            @Query("categorie") String categorie,
            @Query("sort") String sort
    );

    @GET("api/annonces/{id}")
    Call<Annonce> getAnnonceDetail(@Path("id") String id);

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @GET("api/auth/me")
    Call<Utilisateur> getMe(@Header("Authorization") String token);

    @POST("api/annonces")
    Call<Annonce> postAnnonce(
            @Header("Authorization") String token,
            @Body AnnoncePostRequest request
    );
}