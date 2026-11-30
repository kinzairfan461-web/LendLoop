package com.lendloop.firstapplication;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class borrowitemActivity extends AppCompatActivity {

    TextView tvItemName, tvItemCategory, tvItemDescription;
    TextView tvOwnerName, tvRequestStatus;
    Spinner spinnerDuration;
    Button btnSendRequest;
    ImageButton btnBack;

    String itemName, category, description, ownerName;
    String ownerId, borrowerId;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borrow_item);

        databaseHelper = new DatabaseHelper(this);

        tvItemName = findViewById(R.id.tvItemName);
        tvItemCategory = findViewById(R.id.tvItemCategory);
        tvItemDescription = findViewById(R.id.tvItemDescription);
        tvOwnerName = findViewById(R.id.tvOwnerName);
        tvRequestStatus = findViewById(R.id.tvRequestStatus);
        spinnerDuration = findViewById(R.id.spinnerDuration);
        btnSendRequest = findViewById(R.id.btnSendRequest);
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        Intent intent = getIntent();
        itemName = intent.getStringExtra("itemName");
        category = intent.getStringExtra("category");
        description = intent.getStringExtra("description");
        ownerName = intent.getStringExtra("ownerName");
        ownerId = intent.getStringExtra("ownerId");

        if (itemName == null || itemName.trim().isEmpty()) itemName = "Unknown Item";
        if (category == null || category.trim().isEmpty()) category = "General";
        if (description == null || description.trim().isEmpty()) description = "Available for borrowing.";
        if (ownerName == null || ownerName.trim().isEmpty()) ownerName = "Item Owner";

        SharedPreferences prefs = getSharedPreferences("LendLoopData", MODE_PRIVATE);
        borrowerId = prefs.getString("user_email", "").trim().toLowerCase();

        tvItemName.setText(itemName);
        tvItemCategory.setText("Category: " + category);
        tvItemDescription.setText(description);
        tvOwnerName.setText("Owner: " + ownerName);

        String[] durations = {"Select Duration", "1 Day", "3 Days", "5 Days", "7 Days"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, durations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDuration.setAdapter(adapter);

        tvRequestStatus.setVisibility(View.GONE);
        btnSendRequest.setOnClickListener(v -> sendRequest());
    }

    private void sendRequest() {
        if (spinnerDuration.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select borrowing duration", Toast.LENGTH_SHORT).show();
            return;
        }
        if (borrowerId.isEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ownerId == null || ownerId.trim().isEmpty()) {
            Toast.makeText(this, "Owner information missing", Toast.LENGTH_LONG).show();
            return;
        }
        if (ownerId.trim().equalsIgnoreCase(borrowerId)) {
            Toast.makeText(this, "You cannot borrow your own item.", Toast.LENGTH_SHORT).show();
            return;
        }

        String duration = spinnerDuration.getSelectedItem().toString();
        boolean saved = databaseHelper.insertBorrowRequest(
                -1, itemName, ownerId.trim().toLowerCase(), borrowerId, duration);

        if (saved) {
            tvRequestStatus.setVisibility(View.VISIBLE);
            tvRequestStatus.setText("Request Sent Successfully!\nDuration: " + duration + "\nStatus: Pending");
            btnSendRequest.setEnabled(false);
            Toast.makeText(this, "Borrow request saved in SQLite!", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Unable to save request. Please try again.", Toast.LENGTH_LONG).show();
        }
    }
}
