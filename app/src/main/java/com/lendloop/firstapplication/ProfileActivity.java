package com.lendloop.firstapplication;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView txtName, txtEmail;
    Button btnEditProfile, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);

        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // Sample profile information
        txtName.setText("Your Name");
        txtEmail.setText("your@email.com");

        // Edit Profile
        btnEditProfile.setOnClickListener(v -> {
            showEditDialog();
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(ProfileActivity.this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes", (dialog, which) -> {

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

    private void showEditDialog() {

        EditText inputName = new EditText(this);
        inputName.setHint("Enter your name");
        inputName.setText(txtName.getText().toString());

        EditText inputEmail = new EditText(this);
        inputEmail.setHint("Enter your email");
        inputEmail.setText(txtEmail.getText().toString());

        android.widget.LinearLayout layout =
                new android.widget.LinearLayout(this);

        layout.setOrientation(
                android.widget.LinearLayout.VERTICAL
        );

        layout.setPadding(40, 10, 40, 10);

        layout.addView(inputName);
        layout.addView(inputEmail);

        new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = inputName.getText().toString().trim();
                    String email = inputEmail.getText().toString().trim();

                    if (name.isEmpty() || email.isEmpty()) {
                        Toast.makeText(this,
                                "Please fill all fields",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        txtName.setText(name);
                        txtEmail.setText(email);

                        Toast.makeText(this,
                                "Profile Updated!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

