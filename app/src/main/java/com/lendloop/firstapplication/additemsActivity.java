package com.lendloop.firstapplication;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class additemsActivity extends AppCompatActivity {

    EditText etItemName, etCategory, etDescription, etOwner;
    Button btnSaveItem;
    ImageButton btnBack;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_items);

        // Initialize Database
        databaseHelper = new DatabaseHelper(this);

        btnBack = findViewById(R.id.btnBack);

        etItemName = findViewById(R.id.etItemName);
        etCategory = findViewById(R.id.etCategory);
        etDescription = findViewById(R.id.etDescription);
        etOwner = findViewById(R.id.etOwner);

        btnSaveItem = findViewById(R.id.btnSaveItem);

        btnBack.setOnClickListener(v -> finish());

        btnSaveItem.setOnClickListener(v -> saveItem());
    }

    private void saveItem() {

        String name = etItemName.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String owner = etOwner.getText().toString().trim();

        // Validate Item Name
        if (name.isEmpty()) {
            etItemName.setError("Enter item name");
            etItemName.requestFocus();
            return;
        }

        // Validate Category
        if (category.isEmpty()) {
            etCategory.setError("Enter category");
            etCategory.requestFocus();
            return;
        }

        // Validate Description
        if (description.isEmpty()) {
            etDescription.setError("Enter description");
            etDescription.requestFocus();
            return;
        }

        // Validate Owner
        if (owner.isEmpty()) {
            etOwner.setError("Enter owner name");
            etOwner.requestFocus();
            return;
        }

        // Get Logged-in User Email
        SharedPreferences preferences =
                getSharedPreferences("LendLoopData", MODE_PRIVATE);

        String ownerId = preferences
                .getString("user_email", "")
                .trim()
                .toLowerCase();

        // Check Login Status
        if (ownerId.isEmpty()) {

            Toast.makeText(this,
                    "Please login again before adding an item",
                    Toast.LENGTH_LONG).show();

            return;
        }

        try {

            // Save Item Directly into SQLite Database
            boolean saved = databaseHelper.insertItem(
                    ownerId,
                    name,
                    category,
                    description,
                    owner
            );

            if (saved) {

                Toast.makeText(this,
                        "Item added successfully!",
                        Toast.LENGTH_SHORT).show();

                setResult(RESULT_OK);
                finish();

            } else {

                Toast.makeText(this,
                        "Unable to save item. Try again.",
                        Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(this,
                    "Error saving item: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}
