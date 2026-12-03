package com.example.senannonces;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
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
import com.example.senannonces.model.LoginRequest;
import com.example.senannonces.session.SessionManager;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoToRegister, tvErrorLogin;
    private ProgressBar progressBar;

    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
        progressBar = findViewById(R.id.progressBarLogin);
        tvErrorLogin = findViewById(R.id.tvErrorLogin);

        apiService = RetrofitClient.getApiService();
        sessionManager = new SessionManager(this);

        btnLogin.setOnClickListener(v -> doLogin());
        tvGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            tvErrorLogin.setText("Merci de remplir tous les champs.");
            return;
        }

        showLoading(true);

        Log.d(TAG, "Tentative de connexion avec email=" + email);

        apiService.login(new LoginRequest(email, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                showLoading(false);

                Log.d(TAG, "Réponse reçue, code HTTP = " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    Log.d(TAG, "Connexion réussie, token=" + auth.getToken());
                    sessionManager.saveSession(auth.getToken(), auth.getUtilisateur().getNom());
                    finish();
                } else {
                    String errMsg = parseError(response);
                    Log.e(TAG, "Erreur HTTP " + response.code() + " : " + errMsg);
                    tvErrorLogin.setText(errMsg);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                showLoading(false);
                tvErrorLogin.setText("Pas de connexion internet. Vérifiez votre réseau.");
                Log.e(TAG, "Échec réseau/parsing lors du login", t);
            }
        });
    }

    private String parseError(Response<?> response) {
        try {
            String errorBody = response.errorBody().string();
            Log.e(TAG, "Corps de l'erreur brut : " + errorBody);
            ErrorResponse errorResponse = new Gson().fromJson(errorBody, ErrorResponse.class);
            return errorResponse.getError().getMessage();
        } catch (Exception e) {
            Log.e(TAG, "Impossible de parser l'erreur", e);
            return "Erreur inconnue (code " + response.code() + ")";
        }
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        if (loading) tvErrorLogin.setText("");
    }
}