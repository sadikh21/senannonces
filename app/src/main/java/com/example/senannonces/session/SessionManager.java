package com.example.senannonces.session;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "senannonces_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NOM = "nom";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String nom) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_NOM, nom)
                .apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getNom() {
        return prefs.getString(KEY_NOM, null);
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }

    /** À utiliser directement dans le header Authorization */
    public String getBearerToken() {
        String token = getToken();
        return token != null ? "Bearer " + token : null;
    }
}