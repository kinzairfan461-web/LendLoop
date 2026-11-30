
package com.lendloop.firstapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class sessionmanager {

    private static final String PREF_NAME = "LendLoopSession";
    private static final String KEY_LOGIN = "isLoggedIn";

    private SharedPreferences preferences;

    // Constructor
    public sessionmanager(Context context) {

        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Create login session
    public void createSession() {

        SharedPreferences.Editor editor = preferences.edit();

        editor.putBoolean(KEY_LOGIN, true);

        editor.apply();
    }

    // Check login session
    public boolean isLoggedIn() {

        return preferences.getBoolean(KEY_LOGIN, false);
    }

    // Logout and clear session
    public void logout() {

        SharedPreferences.Editor editor = preferences.edit();

        editor.clear();

        editor.apply();
    }
}
