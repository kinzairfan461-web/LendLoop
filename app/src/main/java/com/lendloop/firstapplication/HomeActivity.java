package com.lendloop.firstapplication;

import android.os.Bundle;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.database.Cursor;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    Button btnAddItem;
    Button btnHome, btnMyItems, btnRequests, btnProfile;

    EditText etSearch;
    LinearLayout itemsContainer;
    TextView tvNoItemsFound;

    TextView categoryBooks;
    TextView categoryElectronics;
    TextView categoryStationery;
    TextView categoryOther;

    List<Item> allItems = new ArrayList<>();
    DatabaseHelper databaseHelper;

    // Item Model
    static class Item {

        String name;
        String category;
        String description;
        String owner;
        String ownerId;
        String emoji;

        Item(String name, String category, String description,
             String owner, String ownerId, String emoji) {

            this.name = name;
            this.category = category;
            this.description = description;
            this.owner = owner;
            this.ownerId = ownerId;
            this.emoji = emoji;
        }
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private int color(int resource) {
        return getResources().getColor(resource);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionmanager sessionManager = new sessionmanager(this);

        if (!sessionManager.isLoggedIn()) {

            Intent intent = new Intent(
                    HomeActivity.this,
                    loginactivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }
        setContentView(R.layout.activity_home);

        databaseHelper = new DatabaseHelper(this);

        btnAddItem = findViewById(R.id.btnAddItem);
        btnHome = findViewById(R.id.btnHome);
        btnMyItems = findViewById(R.id.btnMyItems);
        btnRequests = findViewById(R.id.btnRequests);
        btnProfile = findViewById(R.id.btnProfile);

        etSearch = findViewById(R.id.etSearch);
        itemsContainer = findViewById(R.id.itemsContainer);
        tvNoItemsFound = findViewById(R.id.tvNoItemsFound);

        categoryBooks = findViewById(R.id.categoryBooks);
        categoryElectronics = findViewById(R.id.categoryElectronics);
        categoryStationery = findViewById(R.id.categoryStationery);
        categoryOther = findViewById(R.id.categoryOther);

        // Search
        etSearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterItems(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // Category Filtering
        categoryBooks.setOnClickListener(v ->
                etSearch.setText("Books"));

        categoryElectronics.setOnClickListener(v ->
                etSearch.setText("Electronics"));

        categoryStationery.setOnClickListener(v ->
                etSearch.setText("Stationery"));

        categoryOther.setOnClickListener(v ->
                etSearch.setText("Others"));

        // Add Item
        btnAddItem.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    additemsActivity.class
            );

            startActivity(intent);
        });

        // Home
        btnHome.setOnClickListener(v ->
                showMessage("You are already on Home"));

        // My Items
        btnMyItems.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    myitemsActivity.class
            );

            startActivity(intent);
        });

        // Requests - Owner and Borrower
        btnRequests.setOnClickListener(v -> {

            String[] options = {
                    "Requests Received (Owner)",
                    "My Borrow Requests (Borrower)"
            };

            new AlertDialog.Builder(HomeActivity.this)
                    .setTitle("Manage Borrow Requests")
                    .setItems(options, (dialog, which) -> {

                        Intent intent = new Intent(
                                HomeActivity.this,
                                requestActivity.class
                        );

                        if (which == 0) {

                            intent.putExtra(
                                    "requestType",
                                    "owner"
                            );

                        } else {

                            intent.putExtra(
                                    "requestType",
                                    "borrower"
                            );
                        }

                        startActivity(intent);
                    })
                    .show();
        });

        // Profile
        btnProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    ProfileActivity.class
            );

            startActivity(intent);
        });

        loadSavedItems();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (itemsContainer != null) {
            loadSavedItems();
        }
    }

    // Load items from SQLite
    private void loadSavedItems() {

        allItems.clear();

        Cursor cursor = null;

        try {

            android.database.sqlite.SQLiteDatabase db =
                    databaseHelper.getReadableDatabase();

            cursor = db.query(
                    "items",
                    new String[]{
                            "name",
                            "category",
                            "description",
                            "owner",
                            "owner_id"
                    },
                    null,
                    null,
                    null,
                    null,
                    "id DESC"
            );

            while (cursor.moveToNext()) {

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                );

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category")
                );

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                );

                String owner = cursor.getString(
                        cursor.getColumnIndexOrThrow("owner")
                );

                String ownerId = cursor.getString(
                        cursor.getColumnIndexOrThrow("owner_id")
                );

                if (name != null && !name.trim().isEmpty()) {

                    String safeCategory =
                            category == null ? "General" : category;

                    allItems.add(new Item(
                            name,
                            safeCategory,
                            description == null ? "" : description,
                            owner == null ? "Item Owner" : owner,
                            ownerId == null ? "" :
                                    ownerId.trim().toLowerCase(Locale.ROOT),
                            getItemEmoji(safeCategory)
                    ));
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                    "Could not load items from SQLite: " + e.getMessage()
            );

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }

        filterItems(etSearch.getText().toString());
    }

    // Item Emoji
    private String getItemEmoji(String category) {

        String value = category.toLowerCase(Locale.ROOT);

        if (value.contains("book")) {
            return "📚";

        } else if (value.contains("electronic")) {
            return "🎧";

        } else if (value.contains("stationery")) {
            return "📓";

        } else {
            return "🎒";
        }
    }

    // Filter Items
    private void filterItems(String query) {

        List<Item> filteredItems = new ArrayList<>();

        String searchText = query.trim().toLowerCase(Locale.ROOT);

        for (Item item : allItems) {

            if (item.name.toLowerCase(Locale.ROOT).contains(searchText)
                    || item.category.toLowerCase(Locale.ROOT).contains(searchText)
                    || item.description.toLowerCase(Locale.ROOT).contains(searchText)) {

                filteredItems.add(item);
            }
        }

        displayItems(filteredItems);
    }

    // Display Item Cards
    private void displayItems(List<Item> items) {

        itemsContainer.removeAllViews();

        if (items.isEmpty()) {

            tvNoItemsFound.setVisibility(View.VISIBLE);
            return;
        }

        tvNoItemsFound.setVisibility(View.GONE);

        for (Item item : items) {

            // Main Card
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            card.setBackgroundResource(R.drawable.item_card_bg);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.bottomMargin = dp(14);
            card.setLayoutParams(cardParams);

            // Emoji
            TextView emoji = new TextView(this);
            emoji.setText(item.emoji);
            emoji.setTextSize(30);
            emoji.setGravity(Gravity.CENTER);

            GradientDrawable emojiBackground = new GradientDrawable();
            emojiBackground.setColor(color(R.color.soft_lavender));
            emojiBackground.setCornerRadius(dp(14));

            emoji.setBackground(emojiBackground);

            LinearLayout.LayoutParams emojiParams =
                    new LinearLayout.LayoutParams(dp(65), dp(75));

            emoji.setLayoutParams(emojiParams);

            // Details
            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);

            LinearLayout.LayoutParams detailsParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            detailsParams.leftMargin = dp(12);
            details.setLayoutParams(detailsParams);

            // Name
            TextView name = new TextView(this);
            name.setText(item.name);
            name.setTextColor(color(R.color.deep_purple));
            name.setTextSize(15);
            name.setTypeface(null, Typeface.BOLD);

            // Category
            TextView category = new TextView(this);
            category.setText(item.category);
            category.setTextColor(color(R.color.deep_purple));
            category.setTextSize(12);

            LinearLayout.LayoutParams categoryParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            categoryParams.topMargin = dp(3);

            // Availability
            TextView status = new TextView(this);
            status.setText("Available for borrowing");
            status.setTextColor(color(R.color.deep_purple));
            status.setTextSize(10);
            status.setPadding(dp(7), dp(5), dp(7), dp(5));

            GradientDrawable statusBackground = new GradientDrawable();
            statusBackground.setColor(color(R.color.mint_green));
            statusBackground.setCornerRadius(dp(8));

            status.setBackground(statusBackground);

            LinearLayout.LayoutParams statusParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            statusParams.topMargin = dp(7);

            // Borrow Button
            Button borrowButton = new Button(this);
            borrowButton.setText("Borrow Item");
            borrowButton.setAllCaps(false);
            borrowButton.setTextSize(12);
            borrowButton.setTextColor(color(R.color.white));

            borrowButton.setBackgroundTintList(
                    ColorStateList.valueOf(color(R.color.deep_purple))
            );

            LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(43)
                    );

            buttonParams.topMargin = dp(8);
            borrowButton.setLayoutParams(buttonParams);

            // Open Borrow Activity
            borrowButton.setOnClickListener(v -> {

                if (item.ownerId == null ||
                        item.ownerId.trim().isEmpty()) {

                    Toast.makeText(
                            HomeActivity.this,
                            "Owner ID missing. Please update item listing.",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                Intent intent = new Intent(
                        HomeActivity.this,
                        borrowitemActivity.class
                );

                intent.putExtra("itemName", item.name);
                intent.putExtra("category", item.category);
                intent.putExtra("description", item.description);
                intent.putExtra("ownerName", item.owner);
                intent.putExtra("ownerId", item.ownerId);

                startActivity(intent);
            });

            details.addView(name);
            details.addView(category, categoryParams);
            details.addView(status, statusParams);
            details.addView(borrowButton);

            card.addView(emoji);
            card.addView(details);

            itemsContainer.addView(card);
        }
    }

    // Toast Message
    private void showMessage(String message) {

        Toast.makeText(
                HomeActivity.this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}