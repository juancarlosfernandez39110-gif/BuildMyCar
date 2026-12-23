package com.buildmycar.app.session;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

/** Guarda el token en el almacenamiento privado de la app, excluido de las copias de seguridad. */
public class SessionStore {

    private static final String TOKEN = "token";

    private final SharedPreferences preferences;

    public SessionStore(Context context) {
        preferences = context.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    @Nullable
    public String token() {
        return preferences.getString(TOKEN, null);
    }

    public boolean isOpen() {
        return token() != null;
    }

    public void open(String token) {
        preferences.edit().putString(TOKEN, token).apply();
    }

    public void close() {
        preferences.edit().clear().apply();
    }
}
