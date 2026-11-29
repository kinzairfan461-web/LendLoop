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

import org.json.JSONArray;
import org.json.JSONObject;

public class borrowitemActivity extends AppCompatActivity {

    TextView tvItemName, tvItemCategory, tvItemDescription;
    TextView tvOwnerName, tvRequestStatus;

    Spinner spinnerDuration;
    Button btnSendRequest;
    ImageButton btnBack;

    String itemName, category, description, ownerName;
    String ownerId, borrowerId, borrowerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borrow_item);

        tvItemName = findViewById(R.id.tvItemName);
        tvItemCategory = findViewById(R.id.tvItemCategory);
        tvItemDescription = findViewById(R.id.tvItemDescription);
        tvOwnerName = findViewById(R.id.tvOwnerName);
        tvRequestStatus = findViewById(R.id.tvRequestStatus);

        spinnerDuration = findViewById(R.id.spinnerDuration);
        btnSendRequest = findViewById(R.id.btnSendRequest);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        // Receive item information
        Intent intent = getIntent();

        itemName = intent.getStringExtra("itemName");
        category = intent.getStringExtra("category");
        description = intent.getStringExtra("description");
        ownerName = intent.getStringExtra("ownerName");

        // Receive actual item owner's ID
        ownerId = intent.getStringExtra("ownerId");

        if (itemName == null || itemName.trim().isEmpty())
            itemName = "Unknown Item";

        if (category == null || category.trim().isEmpty())
            category = "General";

        if (description == null || description.trim().isEmpty())
            description = "Available for borrowing.";

        if (ownerName == null || ownerName.trim().isEmpty())
            ownerName = "Item Owner";

        // Get logged-in borrower information
        SharedPreferences prefs =
                getSharedPreferences("LendLoopData", MODE_PRIVATE);

        borrowerId = prefs.getString("user_email", "");
        borrowerName = prefs.getString("user_name", "User");

        if (borrowerName == null || borrowerName.trim().isEmpty()) {
            borrowerName = "User";
        }

        // Display item information
        tvItemName.setText(itemName);
        tvItemCategory.setText("Category: " + category);
        tvItemDescription.setText(description);
        tvOwnerName.setText("Owner: " + ownerName);

        // Borrowing duration options
        String[] durations = {
                "Select Duration",
                "1 Day",
                "3 Days",
                "5 Days",
                "7 Days"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                durations
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDuration.setAdapter(adapter);

        tvRequestStatus.setVisibility(View.GONE);

        btnSendRequest.setOnClickListener(v -> sendRequest());
    }

    private void sendRequest() {

        int selectedPosition = spinnerDuration.getSelectedItemPosition();

        if (selectedPosition == 0) {
            Toast.makeText(this,
                    "Please select borrowing duration",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Check borrower login
        if (borrowerId == null || borrowerId.trim().isEmpty()) {
            Toast.makeText(this,
                    "Please login first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Check owner ID
        if (ownerId == null || ownerId.trim().isEmpty()) {
            Toast.makeText(this,
                    "Owner information missing. Please check item listing.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Prevent borrowing own item
        if (ownerId.trim().equalsIgnoreCase(borrowerId.trim())) {
            Toast.makeText(this,
                    "You cannot borrow your own item.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String duration = spinnerDuration.getSelectedItem().toString();

        try {

            SharedPreferences prefs =
                    getSharedPreferences("LendLoopData", MODE_PRIVATE);

            String savedRequests =
                    prefs.getString("borrow_requests", "[]");

            JSONArray requests = new JSONArray(savedRequests);

            JSONObject request = new JSONObject();

            // Request information
            request.put("requestId",
                    String.valueOf(System.currentTimeMillis()));

            request.put("itemName", itemName);
            request.put("category", category);
            request.put("description", description);
            request.put("duration", duration);

            // Owner information
            request.put("ownerName", ownerName);
            request.put("ownerId",
                    ownerId.trim().toLowerCase());

            // Borrower information
            request.put("borrowerName", borrowerName);
            request.put("borrowerId",
                    borrowerId.trim().toLowerCase());

            // Initial request status
            request.put("status", "Pending");

            // Add request to array
            requests.put(request);

            // Save requests locally
            boolean saved = prefs.edit()
                    .putString("borrow_requests", requests.toString())
                    .commit();

            if (!saved) {
                Toast.makeText(this,
                        "Unable to save request. Please try again.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Show success message
            tvRequestStatus.setVisibility(View.VISIBLE);

            tvRequestStatus.setText(
                    "Request Sent Successfully!\n" +
                            "Duration: " + duration + "\n" +
                            "Status: Pending"
            );

            btnSendRequest.setEnabled(false);

            Toast.makeText(this,
                    "Borrow request sent successfully!",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(this,
                    "Unable to send request. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
