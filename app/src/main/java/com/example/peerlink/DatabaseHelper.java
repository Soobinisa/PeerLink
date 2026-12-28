package com.example.peerlink;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PeerLink.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_GROUPS = "study_groups";
    private static final String TABLE_USERS = "users";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createGroupsTable = "CREATE TABLE " + TABLE_GROUPS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "description TEXT, " +
                "max_members INTEGER, " +
                "schedule TEXT, " +
                "created_by_me INTEGER DEFAULT 1, " +
                "is_joined INTEGER DEFAULT 0)";

        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password_hash TEXT NOT NULL)";

        db.execSQL(createGroupsTable);
        db.execSQL(createUsersTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_GROUPS +
                    " ADD COLUMN created_by_me INTEGER DEFAULT 1");

            db.execSQL("ALTER TABLE " + TABLE_GROUPS +
                    " ADD COLUMN is_joined INTEGER DEFAULT 0");
        }

        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "full_name TEXT NOT NULL, " +
                    "email TEXT NOT NULL UNIQUE, " +
                    "password_hash TEXT NOT NULL)");
        }
    }

    // ==================== Auth / Users ====================

    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS + " WHERE LOWER(email) = LOWER(?)",
                new String[]{email.trim()})) {
            return cursor.moveToFirst();
        }
    }

    public boolean registerUser(String fullName, String email, String plainPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        if (emailExists(normalizedEmail)) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("full_name", fullName.trim());
        values.put("email", normalizedEmail);
        values.put("password_hash", hashPassword(plainPassword));

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean validateLogin(String emailOrName, String plainPassword) {
        String input = emailOrName.trim();
        String expectedHash = hashPassword(plainPassword);

        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS +
                        " WHERE (LOWER(email) = LOWER(?) OR LOWER(full_name) = LOWER(?))" +
                        " AND password_hash = ?",
                new String[]{input, input, expectedHash})) {
            return cursor.moveToFirst();
        }
    }

    public String getFullNameByEmailOrName(String emailOrName) {
        String input = emailOrName.trim();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT full_name FROM " + TABLE_USERS +
                        " WHERE LOWER(email) = LOWER(?) OR LOWER(full_name) = LOWER(?)",
                new String[]{input, input})) {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
            return input;
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : encoded) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    // ==================== Study Groups ====================

    // Create a new study group
    public boolean insertGroup(String title, String category,
                               String description, int maxMembers,
                               String schedule) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("category", category);
        values.put("description", description);
        values.put("max_members", maxMembers);
        values.put("schedule", schedule);
        values.put("created_by_me", 1);
        values.put("is_joined", 0);

        long result = db.insert(TABLE_GROUPS, null, values);
        db.close();

        return result != -1;
    }

    // Get all groups for Find Groups page
    public List<StudyGroup> getAllGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS + " ORDER BY id DESC");
    }

    // Get groups created by this user
    public List<StudyGroup> getCreatedGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS +
                " WHERE created_by_me = 1 ORDER BY id DESC");
    }

    // Get groups joined by this user
    public List<StudyGroup> getJoinedGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS +
                " WHERE is_joined = 1 ORDER BY id DESC");
    }

    // Shared method to retrieve group data
    private List<StudyGroup> getGroups(String query) {

        List<StudyGroup> groupList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String category = cursor.getString(2);
                int maxMembers = cursor.getInt(3);
                String schedule = cursor.getString(4);

                String members = "0/" + maxMembers + " members";

                groupList.add(new StudyGroup(
                        id, title, category, members, schedule
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return groupList;
    }

    // Join a group
    public boolean joinGroup(int groupId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_joined", 1);

        int result = db.update(
                TABLE_GROUPS,
                values,
                "id = ?",
                new String[]{String.valueOf(groupId)}
        );

        db.close();
        return result > 0;
    }

    // Leave a group
    public boolean leaveGroup(int groupId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_joined", 0);

        int result = db.update(
                TABLE_GROUPS,
                values,
                "id = ?",
                new String[]{String.valueOf(groupId)}
        );

        db.close();
        return result > 0;
    }
}