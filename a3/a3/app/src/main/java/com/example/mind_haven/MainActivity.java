package com.example.mind_haven;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.example.mind_haven.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private SharedPreferences prefs;

    private static final String PREF_NAME = "MindHavenPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USERNAME = "username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Check if user is logged in
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            navigateToSignIn();
            return;
        }

        // Set up toolbar
        setSupportActionBar(binding.topAppBar);

        // Set up navigation
        NavController nav = Navigation.findNavController(this, R.id.nav_host);
        NavigationUI.setupWithNavController(binding.bottomNav, nav);

        // Welcome message
        String username = prefs.getString(KEY_USERNAME, "User");
        Toast.makeText(this, "Welcome, " + username + "!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu - this adds items to the action bar
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            showLogoutDialog();
            return true;
        } else if (id == R.id.action_profile) {
            showProfileDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showProfileDialog() {
        String fullName = prefs.getString("fullName", "N/A");
        String username = prefs.getString(KEY_USERNAME, "N/A");
        String email = prefs.getString("email", "N/A");

        String message = "Full Name: " + fullName + "\n" +
                "Username: " + username + "\n" +
                "Email: " + email;

        new AlertDialog.Builder(this)
                .setTitle("Profile")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void logout() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        navigateToSignIn();
    }

    private void navigateToSignIn() {
        Intent intent = new Intent(MainActivity.this, com.example.mind_haven.SignInActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}