package com.lendloop.firstapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "LendLoop.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_ITEMS = "items";
    private static final String TABLE_REQUESTS = "borrow_requests";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createItemsTable =
                "CREATE TABLE " + TABLE_ITEMS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "owner_id TEXT NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "category TEXT, " +
                        "description TEXT, " +
                        "owner TEXT, " +
                        "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)";

        db.execSQL(createItemsTable);

        String createRequestsTable =
                "CREATE TABLE " + TABLE_REQUESTS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "item_id INTEGER, " +
                        "item_name TEXT, " +
                        "owner_id TEXT, " +
                        "borrower_id TEXT, " +
                        "duration TEXT, " +
                        "status TEXT DEFAULT 'Pending', " +
                        "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)";

        db.execSQL(createRequestsTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Future database upgrades will be handled here.
    }

    // INSERT ITEM
    public boolean insertItem(
            String ownerId,
            String name,
            String category,
            String description,
            String owner) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("owner_id", ownerId);
        values.put("name", name);
        values.put("category", category);
        values.put("description", description);
        values.put("owner", owner);

        long result = db.insert(TABLE_ITEMS, null, values);

        return result != -1;
    }

    // GET ITEMS OF LOGGED-IN USER
    public Cursor getItemsByOwner(String ownerId) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_ITEMS,
                null,
                "LOWER(owner_id) = LOWER(?)",
                new String[]{ownerId.trim()},
                null,
                null,
                "id DESC"
        );
    }

    // INSERT BORROW REQUEST
    public boolean insertBorrowRequest(
            int itemId,
            String itemName,
            String ownerId,
            String borrowerId,
            String duration) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("item_id", itemId);
        values.put("item_name", itemName);
        values.put("owner_id", ownerId);
        values.put("borrower_id", borrowerId);
        values.put("duration", duration);
        values.put("status", "Pending");

        long result = db.insert(TABLE_REQUESTS, null, values);

        return result != -1;
    }

    // UPDATE BORROW REQUEST STATUS
    public boolean updateRequestStatus(int requestId, String status) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", status);

        int result = db.update(
                TABLE_REQUESTS,
                values,
                "id = ?",
                new String[]{String.valueOf(requestId)}
        );

        return result > 0;
    }

    // GET REQUESTS FOR ITEM OWNER
    public Cursor getRequestsForOwner(String ownerId) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_REQUESTS,
                null,
                "LOWER(owner_id) = LOWER(?)",
                new String[]{ownerId.trim()},
                null,
                null,
                "id DESC"
        );
    }

    // MIGRATE LEGACY ITEMS FROM SHAREDPREFERENCES TO SQLITE
    public boolean migrateLegacyItems(JSONArray items) {

        if (items == null) {
            Log.e("LEGACY_MIGRATION", "Items array is null");
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        int migratedCount = 0;
        int skippedCount = 0;

        db.beginTransaction();

        try {

            for (int i = 0; i < items.length(); i++) {

                JSONObject item = items.optJSONObject(i);

                if (item == null) {

                    skippedCount++;

                    Log.d("LEGACY_MIGRATION",
                            "Item " + i + " skipped: Invalid JSON object");

                    continue;
                }

                // DEBUG INFORMATION
                Log.d("LEGACY_MIGRATION",
                        "Item " + i +
                                " | Keys: " + item.names() +
                                " | Has ownerId: " + item.has("ownerId") +
                                " | Has name: " + item.has("name"));

                String ownerId = item.optString("ownerId", "").trim();
                String name = item.optString("name", "").trim();

                // NEVER ASSIGN AN ITEM TO AN UNKNOWN USER
                if (ownerId.isEmpty()
                        || ownerId.equalsIgnoreCase("null")
                        || name.isEmpty()
                        || name.equalsIgnoreCase("null")) {

                    skippedCount++;

                    Log.d("LEGACY_MIGRATION",
                            "Item " + i +
                                    " skipped: Missing ownerId or name");

                    continue;
                }

                ownerId = ownerId.toLowerCase(Locale.ROOT);

                String category = item.optString("category", "");
                String description = item.optString("description", "");
                String owner = item.optString("owner", "");

                ContentValues values = new ContentValues();

                values.put("owner_id", ownerId);
                values.put("name", name);
                values.put("category", category);
                values.put("description", description);
                values.put("owner", owner);

                long result = db.insert(TABLE_ITEMS, null, values);

                if (result == -1) {

                    throw new Exception(
                            "Database insert failed for item " + i
                    );
                }

                migratedCount++;
            }

            db.setTransactionSuccessful();

            Log.d("LEGACY_MIGRATION",
                    "Migration completed. Migrated: " +
                            migratedCount + " | Skipped: " + skippedCount);

            return true;

        } catch (Exception e) {

            Log.e("LEGACY_MIGRATION",
                    "Migration failed. Transaction rolled back.", e);

            return false;

        } finally {

            db.endTransaction();
        }
    }
}
