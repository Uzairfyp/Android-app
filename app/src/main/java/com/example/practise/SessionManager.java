package com.example.practise;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.HashMap;

public class SessionManager {

    // SharedPreferences
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    // SharedPreferences file name
    private static final String PREF_NAME = "UserSession";
    private static final String IS_LOGIN = "IsLoggedIn";

    // Keys for storing data
    public static final String KEY_EMAIL = "email";
    public static final String KEY_NAME = "name";

    // Constructor
    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // Create login session with email and name
    public void createLoginSession(String email, String name) {
        editor.putBoolean(IS_LOGIN, true);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_NAME, name);
        editor.apply(); // Save asynchronously
    }

    // Get stored session data
    public HashMap<String, String> getUserDetails() {
        HashMap<String, String> user = new HashMap<>();
        user.put(KEY_EMAIL, pref.getString(KEY_EMAIL, null));
        user.put(KEY_NAME, pref.getString(KEY_NAME, null));
        return user;
    }

    // Check if user is logged in
    public boolean isLoggedIn() {
        return pref.getBoolean(IS_LOGIN, false);
    }

    // Logout user
    public void logoutUser() {
        editor.clear();
        editor.apply();

        // Redirect to SignIn Activity
        Intent i = new Intent(context, activity_signin.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(i);
    }
}
