package com.example.senannonces;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.senannonces.api.ApiService;
import com.example.senannonces.api.RetrofitClient;
import com.example.senannonces.model.Annonce;
import com.example.senannonces.model.AnnoncePostRequest;
import com.example.senannonces.model.Categorie;
import com.example.senannonces.model.ErrorResponse;
import com.example.senannonces.session.SessionManager;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PublierActivity extends AppCompatActivity {

    private static final String TAG = "PublierActivity";

    private EditText etTitre, etPrix, etQuartier, etDescription;
    private Spinner spinnerCategorie;
    private Button btnPublier;
    private ProgressBar progressBar;
    private TextView tvError;

    private ApiService apiService;
    private SessionManager sessionManager;
    private List<Categorie> categorieList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publier);

        sessionManager = new SessionManager(this);

        // Sécurité : accessible seulement si connecté
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Connectez-vous pour publier une annonce", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        etTitre = findViewById(R.id.etTitrePub);
        etPrix = findViewById(R.id.etPrixPub);
        etQuartier = findViewById(R.id.etQuartierPub);
        etDescription = findViewById(R.id.etDescriptionPub);
        spinnerCategorie = findViewById(R.id.spinnerCategoriePub);
        btnPublier = findViewById(R.id.btnPublier);
        progressBar = findViewById(R.id.progressBarPub);
        tvError = findViewById(R.id.tvErrorPub);

        apiService = RetrofitClient.getApiService();

        loadCategories();

        btnPublier.setOnClickListener(v -> doPublier());
    }

    private void loadCategories() {
        apiService.getCategories().enqueue(new Callback<List<Categorie>>() {
            @Override
            public void onResponse(Call<List<Categorie>> call, Response<List<Categorie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categorieList = response.body();
                    List<String> noms = new ArrayList<>();
                    for (Categorie c : categorieList) {
                        noms.add(c.getEmoji() + " " + c.getNom());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            PublierActivity.this, android.R.layout.simple_spinner_dropdown_item, noms);
                    spinnerCategorie.setAdapter(adapter);
                } else {
                    Log.e(TAG, "Erreur chargement catégories : " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Categorie>> call, Throwable t) {
                Log.e(TAG, "Échec chargement catégories", t);
            }
        });
    }

    private void doPublier() {
        String titre = etTitre.getText().toString().trim();
        String prixStr = etPrix.getText().toString().trim();
        String quartier = etQuartier.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(titre) || TextUtils.isEmpty(prixStr)
                || TextUtils.isEmpty(quartier) || TextUtils.isEmpty(description)) {
            tvError.setText("Merci de remplir tous les champs.");
            return;
        }

        if (categorieList.isEmpty()) {
            tvError.setText("Catégories non chargées, réessayez.");
            return;
        }

        int prix;
        try {
            prix = Integer.parseInt(prixStr);
        } catch (NumberFormatException e) {
            tvError.setText("Le prix doit être un nombre valide.");
            return;
        }

        int position = spinnerCategorie.getSelectedItemPosition();
        String categorieId = categorieList.get(position).getId();

        String token = sessionManager.getBearerToken();

        showLoading(true);

        AnnoncePostRequest request = new AnnoncePostRequest(titre, prix, categorieId, description, quartier);

        apiService.postAnnonce(token, request).enqueue(new Callback<Annonce>() {
            @Override
            public void onResponse(Call<Annonce> call, Response<Annonce> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(PublierActivity.this, "Annonce publiée !", Toast.LENGTH_SHORT).show();
                    finish(); // retour à la liste
                } else {
                    tvError.setText(parseError(response));
                }
            }

            @Override
            public void onFailure(Call<Annonce> call, Throwable t) {
                showLoading(false);
                tvError.setText("Pas de connexion internet. Vérifiez votre réseau.");
                Log.e(TAG, "Échec publication", t);
            }
        });
    }

    private String parseError(Response<?> response) {
        try {
            String errorBody = response.errorBody().string();
            ErrorResponse errorResponse = new Gson().fromJson(errorBody, ErrorResponse.class);
            return errorResponse.getError().getMessage();
        } catch (Exception e) {
            return "Erreur inconnue (code " + response.code() + ")";
        }
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnPublier.setEnabled(!loading);
        if (loading) tvError.setText("");
    }
}