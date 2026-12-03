package com.example.senannonces;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.senannonces.adapter.AnnonceAdapter;
import com.example.senannonces.api.ApiService;
import com.example.senannonces.api.RetrofitClient;
import com.example.senannonces.model.Annonce;
import com.example.senannonces.model.Categorie;
import com.example.senannonces.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "SenAnnonces";

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private LinearLayout errorLayout;
    private TextView tvError;
    private Button btnRetry;
    private Button btnAuth;
    private SearchView searchView;
    private Spinner spinnerCategorie;

    private AnnonceAdapter adapter;
    private final List<Annonce> annonceList = new ArrayList<>();
    private ApiService apiService;
    private SessionManager sessionManager;
    private Button btnPublier;
    private Spinner spinnerTri;
    private String currentSort = "recent"; // valeur par défaut
    private String currentSearch = null;
    private String currentCategorie = null; // null = toutes catégories

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        errorLayout = findViewById(R.id.errorLayout);
        tvError = findViewById(R.id.tvError);
        btnRetry = findViewById(R.id.btnRetry);
        btnAuth = findViewById(R.id.btnAuth);
        searchView = findViewById(R.id.searchView);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        spinnerTri = findViewById(R.id.spinnerTri);
        btnPublier = findViewById(R.id.btnPublier);

        apiService = RetrofitClient.getApiService();
        sessionManager = new SessionManager(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Adapter : seul le clic sur une annonce ouvre le détail
        adapter = new AnnonceAdapter(annonceList, annonce -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ANNONCE_ID, annonce.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // Spinner de tri : configuré une seule fois, au démarrage
        String[] optionsTri = {"Plus récentes", "Prix croissant", "Prix décroissant"};
        ArrayAdapter<String> triAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, optionsTri);
        spinnerTri.setAdapter(triAdapter);

        spinnerTri.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 1:
                        currentSort = "prix_asc";
                        break;
                    case 2:
                        currentSort = "prix_desc";
                        break;
                    default:
                        currentSort = "recent";
                        break;
                }
                loadAnnonces();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnPublier.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                startActivity(new Intent(this, PublierActivity.class));
            } else {
                Toast.makeText(this, "Connectez-vous pour publier", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        btnRetry.setOnClickListener(v -> loadAnnonces());

        btnAuth.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                sessionManager.clearSession();
                updateAuthButton();
                Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentSearch = query;
                loadAnnonces();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        loadCategories();
        loadAnnonces();
    }
      @Override
      protected void onResume() {
        super.onResume();
        updateAuthButton();
    }



    private void updateAuthButton() {
        if (sessionManager.isLoggedIn()) {
            btnAuth.setText("Déconnexion (" + sessionManager.getNom() + ")");
        } else {
            btnAuth.setText("Connexion");
        }
    }

    private void loadCategories() {
        apiService.getCategories().enqueue(new Callback<List<Categorie>>() {
            @Override
            public void onResponse(Call<List<Categorie>> call, Response<List<Categorie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Categorie> categories = response.body();

                    List<String> noms = new ArrayList<>();
                    noms.add("Toutes catégories");
                    for (Categorie c : categories) {
                        noms.add(c.getEmoji() + " " + c.getNom());
                    }

                    ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                            MainActivity.this, android.R.layout.simple_spinner_dropdown_item, noms);
                    spinnerCategorie.setAdapter(spinnerAdapter);

                    spinnerCategorie.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                            if (position == 0) {
                                currentCategorie = null; // "Toutes catégories"
                            } else {
                                currentCategorie = categories.get(position - 1).getId();
                            }
                            loadAnnonces();
                        }

                        @Override
                        public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                    });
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

    private void loadAnnonces() {
        showLoading();

            apiService.getAnnonces(currentSearch, currentCategorie, currentSort)
                .enqueue(new Callback<List<Annonce>>() {
                    @Override
                    public void onResponse(Call<List<Annonce>> call, Response<List<Annonce>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            adapter.updateList(response.body());
                            showSuccess();
                        } else {
                            showError("Erreur serveur (code " + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Annonce>> call, Throwable t) {
                        showError("Pas de connexion internet. Vérifiez votre réseau.");
                        Log.e(TAG, "Échec chargement annonces", t);
                    }
                });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        errorLayout.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
    }

    private void showSuccess() {
        progressBar.setVisibility(View.GONE);
        errorLayout.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        errorLayout.setVisibility(View.VISIBLE);
        tvError.setText(message);
    }
}