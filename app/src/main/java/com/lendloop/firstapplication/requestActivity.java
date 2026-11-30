package com.lendloop.firstapplication;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class requestActivity extends AppCompatActivity {

    ImageButton btnBack;
    Button btnAccept, btnReject;
    TextView txtStatus;

    DatabaseHelper databaseHelper;

    ArrayList<RequestRow> requests = new ArrayList<>();

    int currentPosition = 0;
    String loggedInEmail = "";
    boolean showingBorrowerRequests = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request);

        btnBack = findViewById(R.id.btnBack);
        btnAccept = findViewById(R.id.btnAccept);
        btnReject = findViewById(R.id.btnReject);
        txtStatus = findViewById(R.id.txtStatus);

        databaseHelper = new DatabaseHelper(this);

        // Hide buttons immediately
        btnAccept.setVisibility(View.GONE);
        btnReject.setVisibility(View.GONE);

        SharedPreferences preferences =
                getSharedPreferences("LendLoopData", MODE_PRIVATE);

        loggedInEmail = preferences
                .getString("user_email", "")
                .trim()
                .toLowerCase(Locale.ROOT);

        showingBorrowerRequests =
                "borrower".equalsIgnoreCase(
                        getIntent().getStringExtra("requestType")
                );

        btnBack.setOnClickListener(v -> finish());

        btnAccept.setOnClickListener(v -> updateRequest("Accepted"));

        btnReject.setOnClickListener(v -> updateRequest("Rejected"));

        loadRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && txtStatus != null) {
            loadRequests();
        }
    }

    // Load requests from SQLite
    private void loadRequests() {

        requests.clear();

        if (loggedInEmail.isEmpty()) {
            showNoRequests("Please login first");
            return;
        }

        Cursor cursor = null;

        try {

            SQLiteDatabase db =
                    databaseHelper.getReadableDatabase();

            String column = showingBorrowerRequests
                    ? "borrower_id"
                    : "owner_id";

            cursor = db.query(
                    "borrow_requests",
                    null,
                    "LOWER(" + column + ") = LOWER(?)",
                    new String[]{loggedInEmail},
                    null,
                    null,
                    "id DESC"
            );

            while (cursor.moveToNext()) {

                requests.add(new RequestRow(
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")
                        ),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("item_name")
                        ),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("borrower_id")
                        ),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("owner_id")
                        ),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("duration")
                        ),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("status")
                        )
                ));
            }

        } catch (Exception e) {

            e.printStackTrace();

            showNoRequests(
                    "Unable to load requests from database"
            );

            return;

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }

        if (requests.isEmpty()) {

            showNoRequests(
                    showingBorrowerRequests
                            ? "You have not sent any borrow requests yet"
                            : "No Borrow Requests Found"
            );

        } else {

            currentPosition = 0;
            displayCurrentRequest();
        }
    }

    // Display current request
    private void displayCurrentRequest() {

        if (currentPosition < 0 ||
                currentPosition >= requests.size()) {

            showNoRequests("No Borrow Requests Found");
            return;
        }

        RequestRow request = requests.get(currentPosition);

        String details;

        if (showingBorrowerRequests) {

            details = "ITEM: " + request.itemName
                    + "\nOWNER: " + request.ownerId
                    + "\nBORROWING DURATION: " + request.duration;

        } else {

            details = "ITEM: " + request.itemName
                    + "\nBORROWER: " + request.borrowerId
                    + "\nBORROWING DURATION: " + request.duration;
        }

        txtStatus.setText(
                details
                        + "\n\nREQUEST " + (currentPosition + 1)
                        + " OF " + requests.size()
                        + "\n\nCURRENT STATUS: "
                        + request.status
        );

        updateStatus(request.status);
    }

    // Update request status
    private void updateRequest(String status) {

        if (showingBorrowerRequests) {

            Toast.makeText(
                    this,
                    "Only the owner can update this request",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (requests.isEmpty() ||
                currentPosition >= requests.size()) {
            return;
        }

        RequestRow request = requests.get(currentPosition);

        if (!"Pending".equalsIgnoreCase(request.status)) {

            Toast.makeText(
                    this,
                    "This request has already been processed",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        boolean updated =
                databaseHelper.updateRequestStatus(
                        request.id,
                        status
                );

        if (updated) {

            request.status = status;

            displayCurrentRequest();

            Toast.makeText(
                    this,
                    "Request " + status + " successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Unable to update request in SQLite",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Show message when no requests exist
    private void showNoRequests(String message) {

        txtStatus.setText(message);

        btnAccept.setVisibility(View.GONE);
        btnReject.setVisibility(View.GONE);

        btnAccept.setEnabled(false);
        btnReject.setEnabled(false);
    }

    // Control button visibility according to user and status
    private void updateStatus(String status) {

        txtStatus.setTextColor(
                getColor(R.color.deep_purple)
        );

        boolean pending =
                "Pending".equalsIgnoreCase(status);

        // Only Owner can see buttons for Pending requests
        if (!showingBorrowerRequests && pending) {

            btnAccept.setVisibility(View.VISIBLE);
            btnReject.setVisibility(View.VISIBLE);

            btnAccept.setEnabled(true);
            btnReject.setEnabled(true);

        } else {

            // Borrower and processed requests: hide buttons
            btnAccept.setVisibility(View.GONE);
            btnReject.setVisibility(View.GONE);

            btnAccept.setEnabled(false);
            btnReject.setEnabled(false);
        }

        int background;

        if ("Accepted".equalsIgnoreCase(status)) {

            background = R.color.mint_green;

        } else {

            background = R.color.soft_lavender;
        }

        txtStatus.setBackgroundTintList(
                ColorStateList.valueOf(
                        getColor(background)
                )
        );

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

    // Request Model
    private static class RequestRow {

        int id;

        String itemName;
        String borrowerId;
        String ownerId;
        String duration;
        String status;

        RequestRow(
                int id,
                String itemName,
                String borrowerId,
                String ownerId,
                String duration,
                String status
        ) {

            this.id = id;

            this.itemName = itemName == null
                    ? "Unknown Item" : itemName;

            this.borrowerId = borrowerId == null
                    ? "Unknown Borrower" : borrowerId;

            this.ownerId = ownerId == null
                    ? "Unknown Owner" : ownerId;

            this.duration = duration == null
                    ? "Not specified" : duration;

            this.status = status == null
                    ? "Pending" : status;
        }
    }
}
