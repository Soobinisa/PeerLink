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
    private static final int DATABASE_VERSION = 4;

    private static final String TABLE_GROUPS = "study_groups";
    private static final String TABLE_USERS = "users";

    // ---- For Materials ----
    private static final String TABLE_MATERIALS = "group_materials";
    private static final String COL_MAT_ID = "id";
    private static final String COL_MAT_GROUP_ID = "group_id";
    private static final String COL_MAT_TITLE = "title";
    private static final String COL_MAT_FILE_PATH = "file_path";
    private static final String COL_MAT_TYPE = "type";
    private static final String COL_MAT_CREATED_AT = "created_at";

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

        String createMaterialsTable = "CREATE TABLE IF NOT EXISTS " + TABLE_MATERIALS + " ("
                + COL_MAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MAT_GROUP_ID + " INTEGER NOT NULL, "
                + COL_MAT_TITLE + " TEXT NOT NULL, "
                + COL_MAT_FILE_PATH + " TEXT NOT NULL, "
                + COL_MAT_TYPE + " TEXT DEFAULT 'image', "
                + COL_MAT_CREATED_AT + " INTEGER NOT NULL)";
        db.execSQL(createMaterialsTable);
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

        if (oldVersion < 4) {
            String createMaterialsTable = "CREATE TABLE IF NOT EXISTS " + TABLE_MATERIALS + " ("
                    + COL_MAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_MAT_GROUP_ID + " INTEGER NOT NULL, "
                    + COL_MAT_TITLE + " TEXT NOT NULL, " +
                    COL_MAT_FILE_PATH + " TEXT NOT NULL, "
                    + COL_MAT_TYPE + " TEXT DEFAULT 'image', "
                    + COL_MAT_CREATED_AT + " INTEGER NOT NULL)";
            db.execSQL(createMaterialsTable);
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

    public List<StudyGroup> getAllGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS + " ORDER BY id DESC");
    }

    public List<StudyGroup> getCreatedGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS +
                " WHERE created_by_me = 1 ORDER BY id DESC");
    }

    public List<StudyGroup> getJoinedGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS +
                " WHERE is_joined = 1 ORDER BY id DESC");
    }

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

    public boolean deleteGroup(int groupId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(
                    TABLE_MATERIALS,
                    COL_MAT_GROUP_ID + " = ?",
                    new String[]{String.valueOf(groupId)}
            );
            int rowsDeleted = db.delete(
                    TABLE_GROUPS,
                    "id = ?",
                    new String[]{String.valueOf(groupId)}
            );
            db.setTransactionSuccessful();
            return rowsDeleted > 0;
        } finally {
            db.endTransaction();

        }
    }
    public StudyGroup getGroupById(int groupId) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT id, title, category, description, max_members, schedule " +
                        "FROM " + TABLE_GROUPS + " WHERE id = ?",
                new String[]{String.valueOf(groupId)})) {
            if (cursor.moveToFirst()) {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String category = cursor.getString(2);
                int maxMembers = cursor.getInt(4);
                String schedule = cursor.getString(5);
                String members = "0/" + maxMembers + " members";
                return new StudyGroup(id, title, category, members, schedule);
            }
            return null;
        }
    }

    public boolean updateGroup(int groupId,
                               String title,
                               String category,
                               String description,
                               int maxMembers,
                               String schedule) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title.trim());
        values.put("category", category.trim());
        values.put("description", description.trim());
        values.put("max_members", maxMembers);
        values.put("schedule", schedule.trim());

        int rowsUpdated = db.update(
                TABLE_GROUPS,
                values,
                "id = ?",
                new String[]{String.valueOf(groupId)}
        );
        db.close();
        return rowsUpdated > 0;
    }
    // ==================== Materials ====================

    public long insertGroupMaterial(int groupId, String title, String filePath, String type) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MAT_GROUP_ID, groupId);
        values.put(COL_MAT_TITLE, title);
        values.put(COL_MAT_FILE_PATH, filePath);
        values.put(COL_MAT_TYPE, type);
        values.put(COL_MAT_CREATED_AT, System.currentTimeMillis());
        return db.insert(TABLE_MATERIALS, null, values);
    }

    public List<GroupMaterial> getMaterialsForGroup(int groupId) {
        List<GroupMaterial> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MATERIALS,
                null,
                COL_MAT_GROUP_ID + " = ?",
                new String[]{String.valueOf(groupId)},
                null,
                null,
                COL_MAT_CREATED_AT + " DESC"
        );
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MAT_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_TITLE));
                    String filePath = cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_FILE_PATH));
                    String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_TYPE));
                    long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COL_MAT_CREATED_AT));
                    items.add(new GroupMaterial(id, groupId, title, filePath, type, createdAt));
                }
            } finally {
                cursor.close();
            }
        }
        return items;
    }
}