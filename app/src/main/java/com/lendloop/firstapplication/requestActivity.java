package com.lendloop.firstapplication;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class requestActivity extends AppCompatActivity {

    ImageButton btnBack;
    Button btnAccept, btnReject;
    TextView txtStatus;

    SharedPreferences preferences;

    private static final String PREF_NAME = "LendLoopData";
    private static final String KEY_REQUESTS = "borrow_requests";

    private JSONArray requests;
    private JSONObject currentRequest;
    private int currentRequestIndex = -1;

    private ArrayList<Integer> filteredRequestIndexes = new ArrayList<>();
    private int currentPosition = 0;

    private String loggedInEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request);

        btnBack = findViewById(R.id.btnBack);
        btnAccept = findViewById(R.id.btnAccept);
        btnReject = findViewById(R.id.btnReject);
        txtStatus = findViewById(R.id.txtStatus);

        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        loggedInEmail = preferences
                .getString("user_email", "")
                .trim()
                .toLowerCase();

        btnBack.setOnClickListener(v -> finish());

        loadRequest();

        btnAccept.setOnClickListener(v -> updateRequest("Accepted"));
        btnReject.setOnClickListener(v -> updateRequest("Rejected"));
    }

    private void loadRequest() {

        try {
            String savedData = preferences.getString(KEY_REQUESTS, "[]");
            requests = new JSONArray(savedData);

            filteredRequestIndexes.clear();

            if (loggedInEmail.isEmpty()) {
                showNoRequests("Please login first");
                return;
            }

            // Check whether this screen is for owner or borrower.
            // Pass "requestType" = "borrower" to show borrower's requests.
            String requestType = getIntent().getStringExtra("requestType");

            for (int i = 0; i < requests.length(); i++) {

                JSONObject request = requests.getJSONObject(i);

                String ownerId = request.optString("ownerId", "")
                        .trim().toLowerCase();

                String borrowerId = request.optString("borrowerId", "")
                        .trim().toLowerCase();

                boolean isMatch;

                if ("borrower".equalsIgnoreCase(requestType)) {
                    isMatch = borrowerId.equals(loggedInEmail);
                } else {
                    isMatch = ownerId.equals(loggedInEmail);
                }

                if (isMatch) {
                    filteredRequestIndexes.add(i);
                }
            }

            if (filteredRequestIndexes.isEmpty()) {
                showNoRequests("No Borrow Requests Found");
                return;
            }

            // Load first matching request.
            currentPosition = 0;
            displayCurrentRequest();

        } catch (Exception e) {
            showNoRequests("Unable to load requests");
        }
    }

    private void displayCurrentRequest() {

        if (filteredRequestIndexes.isEmpty()
                || currentPosition < 0
                || currentPosition >= filteredRequestIndexes.size()) {

            showNoRequests("No Borrow Requests Found");
            return;
        }

        try {
            currentRequestIndex = filteredRequestIndexes.get(currentPosition);
            currentRequest = requests.getJSONObject(currentRequestIndex);

            String status = currentRequest.optString("status", "Pending");

            String borrowerName = currentRequest.optString(
                    "borrowerName", "Unknown Borrower");

            String itemName = currentRequest.optString(
                    "itemName", "Unknown Item");

            txtStatus.setText(
                    "Item: " + itemName
                            + "\nBorrower: " + borrowerName
                            + "\nRequest " + (currentPosition + 1)
                            + " of " + filteredRequestIndexes.size()
                            + "\n●  " + status
            );

            updateStatus(status);

        } catch (Exception e) {
            showNoRequests("Unable to display request");
        }
    }

    private void updateRequest(String status) {

        if (currentRequest == null || currentRequestIndex < 0) {
            return;
        }

        try {
            String currentStatus = currentRequest.optString("status", "Pending");

            if (!currentStatus.equalsIgnoreCase("Pending")) {
                Toast.makeText(this,
                        "This request has already been processed",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            currentRequest.put("status", status);

            preferences.edit()
                    .putString(KEY_REQUESTS, requests.toString())
                    .apply();

            updateStatus(status);

            Toast.makeText(this,
                    "Request " + status + " Successfully!",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to update request",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showNoRequests(String message) {

        currentRequest = null;
        currentRequestIndex = -1;

        txtStatus.setText(message);

        btnAccept.setEnabled(false);
        btnReject.setEnabled(false);
    }

    private void updateStatus(String status) {

        txtStatus.setTextColor(getColor(R.color.deep_purple));

        if (status.equalsIgnoreCase("Accepted")) {

            txtStatus.setBackgroundTintList(
                    ColorStateList.valueOf(
                            getColor(R.color.mint_green)
                    )
            );

            btnAccept.setEnabled(false);
            btnReject.setEnabled(false);

        } else if (status.equalsIgnoreCase("Rejected")) {

            txtStatus.setBackgroundTintList(
                    ColorStateList.valueOf(
                            getColor(R.color.soft_lavender)
                    )
            );

            btnAccept.setEnabled(false);
            btnReject.setEnabled(false);

        } else {

            txtStatus.setBackgroundTintList(
                    ColorStateList.valueOf(
                            getColor(R.color.soft_lavender)
                    )
            );

            btnAccept.setEnabled(true);
            btnReject.setEnabled(true);
        }

        btnAccept.setBackgroundTintList(
                ColorStateList.valueOf(
                        getColor(R.color.deep_purple)
                )
        );

        btnReject.setBackgroundTintList(
                ColorStateList.valueOf(
                        getColor(R.color.soft_lavender)
                )
        );

        btnReject.setTextColor(
                getColor(R.color.deep_purple)
        );
    }
}
