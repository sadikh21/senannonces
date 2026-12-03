package com.example.senannonces;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.senannonces.api.ApiService;
import com.example.senannonces.api.RetrofitClient;
import com.example.senannonces.model.AuthResponse;
import com.example.senannonces.model.ErrorResponse;
import com.example.senannonces.model.RegisterRequest;
import com.example.senannonces.session.SessionManager;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNom, etEmail, etPassword, etTelephone;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView tvErrorRegister;

    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmailReg);
        etPassword = findViewById(R.id.etPasswordReg);
        etTelephone = findViewById(R.id.etTelephone);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBarRegister);
        tvErrorRegister = findViewById(R.id.tvErrorRegister);

        apiService = RetrofitClient.getApiService();
        sessionManager = new SessionManager(this);

        btnRegister.setOnClickListener(v -> doRegister());
    }

    private void doRegister() {
        String nom = etNom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String telephone = etTelephone.getText().toString().trim();

        if (TextUtils.isEmpty(nom) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            tvErrorRegister.setText("Merci de remplir les champs obligatoires.");
            return;
        }

        showLoading(true);

        RegisterRequest request = new RegisterRequest(
                nom, email, password, telephone.isEmpty() ? null : telephone);

        apiService.register(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    sessionManager.saveSession(auth.getToken(), auth.getUtilisateur().getNom());
                    finish();
                    finish(); // ferme aussi LoginActivity, retour direct à la liste
                } else {
                    tvErrorRegister.setText(parseError(response));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                showLoading(false);
                tvErrorRegister.setText("Pas de connexion internet.");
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
        btnRegister.setEnabled(!loading);
        if (loading) tvErrorRegister.setText("");
    }
}