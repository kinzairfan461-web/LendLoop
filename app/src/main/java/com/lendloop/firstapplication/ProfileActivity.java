
package com.lendloop.firstapplication;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.ImageButton;
import android.app.AlertDialog;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView txtName, txtEmail;
    Button btnEditProfile, btnLogout;

    SharedPreferences preferences;
    sessionmanager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        preferences = getSharedPreferences(
                "LendLoopData",
                MODE_PRIVATE
        );

        sessionManager = new sessionmanager(this);

        ImageButton btnBack = findViewById(R.id.btnBack);

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);

        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);

        btnBack.setOnClickListener(v -> finish());

        loadProfile();

        btnEditProfile.setOnClickListener(v -> showEditDialog());

        btnLogout.setOnClickListener(v -> {

            new AlertDialog.Builder(ProfileActivity.this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")

                    .setPositiveButton("Yes", (dialog, which) -> {

                        // Clear only login session
                        sessionManager.logout();

                        Intent intent = new Intent(
                                ProfileActivity.this,
                                loginactivity.class
                        );

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        finish();

                    })

                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void loadProfile() {

        String name = preferences.getString("user_name", "");
        String email = preferences.getString("user_email", "");

        txtName.setText(
                name.isEmpty() ? "Name not available" : name
        );

        txtEmail.setText(
                email.isEmpty() ? "Email not available" : email
        );
    }

    private void showEditDialog() {

        EditText inputName = new EditText(this);
        inputName.setHint("Enter your name");
        inputName.setText(txtName.getText().toString());

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 10, 40, 10);

        layout.addView(inputName);

        new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(layout)

                .setPositiveButton("Save", (dialog, which) -> {

                    String name = inputName.getText()
                            .toString().trim();

                    String email = preferences.getString(
                            "user_email", ""
                    );

                    if (name.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Please enter your name",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        boolean updated = Authstore.updateName(
                                this, email, name
                        );

                        if (updated) {

                            preferences.edit()
                                    .putString("user_name", name)
                                    .apply();

                            loadProfile();

                            Toast.makeText(
                                    this,
                                    "Profile Updated!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Unable to update profile",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }
}
