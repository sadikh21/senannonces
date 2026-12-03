package com.example.senannonces;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.senannonces.api.ApiService;
import com.example.senannonces.api.RetrofitClient;
import com.example.senannonces.model.Annonce;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ANNONCE_ID = "extra_annonce_id";
    private static final String TAG = "DetailActivity";

    private ImageView ivPhoto;
    private TextView tvTitre, tvPrix, tvQuartier, tvVendeur, tvDescription;
    private Button btnAppeler, btnRetry;
    private ProgressBar progressBar;
    private LinearLayout errorLayout;
    private TextView tvError;
    private View contentLayout;

    private ApiService apiService;
    private String annonceId;
    private Annonce currentAnnonce;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        ivPhoto = findViewById(R.id.ivPhotoDetail);
        tvTitre = findViewById(R.id.tvTitreDetail);
        tvPrix = findViewById(R.id.tvPrixDetail);
        tvQuartier = findViewById(R.id.tvQuartierDetail);
        tvVendeur = findViewById(R.id.tvVendeurDetail);
        tvDescription = findViewById(R.id.tvDescriptionDetail);
        btnAppeler = findViewById(R.id.btnAppeler);
        progressBar = findViewById(R.id.progressBarDetail);
        errorLayout = findViewById(R.id.errorLayoutDetail);
        tvError = findViewById(R.id.tvErrorDetail);
        btnRetry = findViewById(R.id.btnRetryDetail);

        apiService = RetrofitClient.getApiService();

        annonceId = getIntent().getStringExtra(EXTRA_ANNONCE_ID);

        if (annonceId == null) {
            Toast.makeText(this, "Annonce introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnRetry.setOnClickListener(v -> loadDetail());

        btnAppeler.setOnClickListener(v -> {
            if (currentAnnonce != null && currentAnnonce.getTelephone() != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + currentAnnonce.getTelephone()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Numéro non disponible", Toast.LENGTH_SHORT).show();
            }
        });

        loadDetail();
    }

    private void loadDetail() {
        showLoading();

        apiService.getAnnonceDetail(annonceId).enqueue(new Callback<Annonce>() {
            @Override
            public void onResponse(Call<Annonce> call, Response<Annonce> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentAnnonce = response.body();
                    displayAnnonce(currentAnnonce);
                    showSuccess();
                } else if (response.code() == 404) {
                    showError("Cette annonce n'existe plus.");
                } else {
                    showError("Erreur serveur (code " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Annonce> call, Throwable t) {
                showError("Pas de connexion internet. Vérifiez votre réseau.");
                Log.e(TAG, "Échec chargement détail", t);
            }
        });
    }

    private void displayAnnonce(Annonce annonce) {
        tvTitre.setText(annonce.getTitre());

        NumberFormat format = NumberFormat.getInstance(Locale.FRANCE);
        tvPrix.setText(format.format(annonce.getPrix()) + " FCFA");

        tvQuartier.setText("📍 " + annonce.getQuartier());
        tvVendeur.setText("Vendeur : " + annonce.getVendeur());
        tvDescription.setText(annonce.getDescription());

        Glide.with(this)
                .load(annonce.getImageUrl())
                .centerCrop()
                .into(ivPhoto);
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        errorLayout.setVisibility(View.GONE);
    }

    private void showSuccess() {
        progressBar.setVisibility(View.GONE);
        errorLayout.setVisibility(View.GONE);
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        errorLayout.setVisibility(View.VISIBLE);
        tvError.setText(message);
    }
}