package com.lendloop.firstapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.graphics.Typeface;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class browseitemsActivity extends AppCompatActivity {

    private EditText searchItems;
    private LinearLayout itemsContainer;

    private final List<Item> itemList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_items);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        searchItems = findViewById(R.id.searchItems);
        itemsContainer = findViewById(R.id.itemsContainer);

        loadSavedItems();
        displayItems(itemList);

        searchItems.addTextChangedListener(new TextWatcher() {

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
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (itemsContainer != null && searchItems != null) {
            loadSavedItems();
            filterItems(searchItems.getText().toString());
        }
    }

    private void loadSavedItems() {

        itemList.clear();

        try {
            SharedPreferences preferences =
                    getSharedPreferences("LendLoopData", MODE_PRIVATE);

            String savedData =
                    preferences.getString("saved_items", "[]");

            JSONArray itemsArray = new JSONArray(savedData);

            for (int i = 0; i < itemsArray.length(); i++) {

                JSONObject itemObject = itemsArray.getJSONObject(i);

                String name = itemObject.optString("name", "");
                String category = itemObject.optString("category", "");
                String description = itemObject.optString("description", "");
                String owner = itemObject.optString("owner", "");

                if (!name.isEmpty()) {
                    itemList.add(new Item(
                            name,
                            category,
                            description,
                            owner
                    ));
                }
            }

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Error loading saved items",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void displayItems(List<Item> items) {

        itemsContainer.removeAllViews();

        if (items.isEmpty()) {

            TextView emptyText = new TextView(this);
            emptyText.setText("No items found. Add an item first!");
            emptyText.setTextSize(16);
            emptyText.setTextColor(
                    getResources().getColor(R.color.text_secondary)
            );
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(10, 30, 10, 30);

            itemsContainer.addView(emptyText);
            return;
        }

        for (Item item : items) {

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(18, 16, 18, 16);
            card.setBackgroundResource(R.drawable.item_card_bg);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, 14);
            card.setLayoutParams(cardParams);

            TextView itemName = new TextView(this);
            itemName.setText(item.name);
            itemName.setTextSize(19);
            itemName.setTextColor(
                    getResources().getColor(R.color.deep_purple)
            );
            itemName.setTypeface(null, Typeface.BOLD);

            TextView category = new TextView(this);
            category.setText("Category: " + item.category);
            category.setTextSize(14);
            category.setTextColor(
                    getResources().getColor(R.color.text_secondary)
            );

            TextView description = new TextView(this);
            description.setText(item.description);
            description.setTextSize(14);
            description.setTextColor(
                    getResources().getColor(R.color.text_primary)
            );
            description.setPadding(0, 8, 0, 8);

            TextView owner = new TextView(this);
            owner.setText("Owner: " + item.owner);
            owner.setTextSize(14);
            owner.setTextColor(
                    getResources().getColor(R.color.deep_purple)
            );

            TextView status = new TextView(this);
            status.setText("Available for borrowing");
            status.setTextSize(13);
            status.setTextColor(
                    getResources().getColor(R.color.success)
            );
            status.setPadding(0, 8, 0, 0);

            card.addView(itemName);
            card.addView(category);
            card.addView(description);
            card.addView(owner);
            card.addView(status);

            // Request Item Button
            Button btnRequest = new Button(this);
            btnRequest.setText("Request Item");
            btnRequest.setTextColor(
                    getResources().getColor(android.R.color.white)
            );
            btnRequest.setBackgroundTintList(
                    ColorStateList.valueOf(
                            getResources().getColor(R.color.deep_purple)
                    )
            );

            LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            buttonParams.topMargin = 15;
            btnRequest.setLayoutParams(buttonParams);

            btnRequest.setOnClickListener(v -> {

                Intent intent = new Intent(
                        browseitemsActivity.this,
                        requestActivity.class
                );

                intent.putExtra("itemName", item.name);
                intent.putExtra("category", item.category);
                intent.putExtra("description", item.description);
                intent.putExtra("owner", item.owner);

                startActivity(intent);
            });

            card.addView(btnRequest);

            itemsContainer.addView(card);
        }
    }

    private void filterItems(String query) {

        List<Item> filteredList = new ArrayList<>();

        String searchQuery = query.toLowerCase(Locale.ROOT).trim();

        for (Item item : itemList) {

            if (item.name.toLowerCase(Locale.ROOT).contains(searchQuery)
                    || item.category.toLowerCase(Locale.ROOT)
                    .contains(searchQuery)) {

                filteredList.add(item);
            }
        }

        displayItems(filteredList);
    }

    private static class Item {

        String name;
        String category;
        String description;
        String owner;

        Item(String name, String category,
             String description, String owner) {

            this.name = name;
            this.category = category;
            this.description = description;
            this.owner = owner;
        }
    }
}
