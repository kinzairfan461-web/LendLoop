package com.lendloop.firstapplication;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageButton;
import android.content.SharedPreferences;
import android.content.Intent;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.database.Cursor;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

public class myitemsActivity extends AppCompatActivity {

    LinearLayout myItemsContainer;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_my_items);

        ImageButton btnBack = findViewById(R.id.btnBack);

        myItemsContainer = findViewById(R.id.myItemsContainer);
        databaseHelper = new DatabaseHelper(this);

        btnBack.setOnClickListener(v -> finish());

        // Home Navigation
        findViewById(R.id.navHome).setOnClickListener(v -> {

            Intent intent = new Intent(
                    myitemsActivity.this,
                    HomeActivity.class
            );

            startActivity(intent);
            finish();
        });

        // My Items Navigation
        findViewById(R.id.navMyItems).setOnClickListener(v -> {
            // Already on My Items screen
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (myItemsContainer != null) {

            // First migrate old SharedPreferences items
            migrateLegacyItemsIfNeeded();

            // Then load items from SQLite
            loadMyItems();
        }
    }

    // MIGRATE OLD ITEMS FROM SHAREDPREFERENCES TO SQLITE
    private void migrateLegacyItemsIfNeeded() {

        SharedPreferences preferences =
                getSharedPreferences("LendLoopData", MODE_PRIVATE);

        // Check whether migration already completed
        if (preferences.getBoolean("legacy_items_migrated", false)) {
            return;
        }

        try {

            String savedData =
                    preferences.getString("saved_items", "[]");

            JSONArray items = new JSONArray(savedData);


            // No old items available
            if (items.length() == 0) {

                preferences.edit()
                        .putBoolean("legacy_items_migrated", true)
                        .apply();

                return;
            }

            // Transfer old items into SQLite
            boolean migrated =
                    databaseHelper.migrateLegacyItems(items);

            if (migrated) {

                // Mark migration as completed
                preferences.edit()
                        .putBoolean("legacy_items_migrated", true)
                        .apply();

                Toast.makeText(this,
                        "Old items migrated successfully!",
                        Toast.LENGTH_LONG).show();

            } else {

                Toast.makeText(this,
                        "Migration failed. Old data is safe.",
                        Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(this,
                    "Unable to migrate old items.",
                    Toast.LENGTH_LONG).show();
        }
    }

    // LOAD ITEMS FROM SQLITE
    private void loadMyItems() {

        myItemsContainer.removeAllViews();

        SharedPreferences preferences =
                getSharedPreferences("LendLoopData", MODE_PRIVATE);

        String currentUserId = preferences
                .getString("user_email", "")
                .trim()
                .toLowerCase();

        if (currentUserId.isEmpty()) {
            showEmptyMessage();
            return;
        }

        Cursor cursor = null;

        try {

            cursor = databaseHelper.getItemsByOwner(currentUserId);

            if (cursor == null || cursor.getCount() == 0) {

                showEmptyMessage();
                return;
            }

            while (cursor.moveToNext()) {

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name"));

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category"));

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description"));

                String owner = cursor.getString(
                        cursor.getColumnIndexOrThrow("owner"));

                createItemCard(name, category, description, owner);
            }

        } catch (Exception e) {

            e.printStackTrace();

            TextView errorText = new TextView(this);

            errorText.setText("Unable to load items.");
            errorText.setTextColor(Color.RED);
            errorText.setPadding(12, 30, 12, 30);

            myItemsContainer.addView(errorText);

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // CREATE ITEM CARD
    private void createItemCard(
            String name,
            String category,
            String description,
            String owner) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(18), dp(18),
                dp(18), dp(18)
        );

        GradientDrawable cardBackground = new GradientDrawable();

        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dp(16));
        cardBackground.setStroke(dp(1), Color.rgb(225, 215, 235));

        card.setBackground(cardBackground);
        card.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(16));

        card.setLayoutParams(cardParams);

        // Item Name
        TextView itemName = new TextView(this);

        itemName.setText(name);
        itemName.setTextSize(19);
        itemName.setTypeface(null, Typeface.BOLD);
        itemName.setTextColor(
                getResources().getColor(R.color.deep_purple)
        );

        card.addView(itemName);

        // Category
        TextView itemCategory = new TextView(this);

        itemCategory.setText("Category: " + category);
        itemCategory.setTextSize(13);
        itemCategory.setTextColor(Color.rgb(105, 75, 125));
        itemCategory.setPadding(
                dp(10), dp(7), dp(10), dp(7)
        );

        GradientDrawable categoryBackground = new GradientDrawable();

        categoryBackground.setColor(Color.rgb(242, 234, 250));
        categoryBackground.setCornerRadius(dp(8));

        itemCategory.setBackground(categoryBackground);

        LinearLayout.LayoutParams categoryParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        categoryParams.setMargins(0, dp(12), 0, dp(10));

        itemCategory.setLayoutParams(categoryParams);

        card.addView(itemCategory);

        // Description
        TextView itemDescription = new TextView(this);

        itemDescription.setText(description);
        itemDescription.setTextSize(14);
        itemDescription.setTextColor(Color.rgb(90, 90, 90));
        itemDescription.setPadding(0, dp(4), 0, dp(12));

        card.addView(itemDescription);

        // Owner
        TextView itemOwner = new TextView(this);

        itemOwner.setText("Owner: " + owner);
        itemOwner.setTextSize(13);
        itemOwner.setTextColor(
                getResources().getColor(R.color.deep_purple)
        );
        itemOwner.setTypeface(null, Typeface.BOLD);

        card.addView(itemOwner);

        myItemsContainer.addView(card);
    }

    // EMPTY MESSAGE
    private void showEmptyMessage() {

        LinearLayout emptyLayout = new LinearLayout(this);

        emptyLayout.setOrientation(LinearLayout.VERTICAL);
        emptyLayout.setGravity(Gravity.CENTER);
        emptyLayout.setPadding(
                dp(20), dp(35), dp(20), dp(35)
        );

        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.rgb(246, 241, 250));
        background.setCornerRadius(dp(16));

        emptyLayout.setBackground(background);

        TextView emptyTitle = new TextView(this);

        emptyTitle.setText("No Items Yet! 💜");
        emptyTitle.setTextSize(20);
        emptyTitle.setTypeface(null, Typeface.BOLD);
        emptyTitle.setTextColor(
                getResources().getColor(R.color.deep_purple)
        );

        emptyLayout.addView(emptyTitle);

        TextView emptyDescription = new TextView(this);

        emptyDescription.setText(
                "You haven't shared any items yet.\n" +
                        "Add your first item and start sharing!"
        );

        emptyDescription.setTextSize(14);
        emptyDescription.setTextColor(Color.GRAY);
        emptyDescription.setGravity(Gravity.CENTER);
        emptyDescription.setPadding(0, dp(12), 0, 0);

        emptyLayout.addView(emptyDescription);

        myItemsContainer.addView(emptyLayout);
    }

    // DP CONVERSION
    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}
