
package com.lendloop.firstapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class loginactivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;

    sessionmanager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new sessionmanager(this);

        // Skip login if session already exists
        if (sessionManager.isLoggedIn()) {
            openHome();
            return;
        }

        setContentView(R.layout.activity_loginactivity);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Please enter email and password!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this,
                        "Please enter a valid email!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int result = Authstore.login(this, email, password);

            if (result == 0) {

                Toast.makeText(this,
                        "Account does not exist!",
                        Toast.LENGTH_SHORT).show();

            } else if (result == 2) {

                Toast.makeText(this,
                        "Incorrect password!",
                        Toast.LENGTH_SHORT).show();

            } else {

                String name = Authstore.getName(this, email);

                SharedPreferences profilePrefs =
                        getSharedPreferences(
                                "LendLoopData",
                                MODE_PRIVATE
                        );

                profilePrefs.edit()
                        .putString("user_name", name)
                        .putString("user_email",
                                email.toLowerCase())
                        .apply();

                // Create persistent session
                sessionManager.createSession();

                Toast.makeText(this,
                        "Login Successful!",
                        Toast.LENGTH_SHORT).show();

                openHome();
            }
        });

        tvRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    loginactivity.this,
                    regisActivity.class
            );

            startActivity(intent);
        });
    }

    private void openHome() {
        Intent intent = new Intent(
                loginactivity.this,
                HomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
