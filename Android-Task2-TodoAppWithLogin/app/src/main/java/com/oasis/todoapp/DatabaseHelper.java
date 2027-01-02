package com.oasis.todoapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper managing user accounts (hashed passwords)
 * and user-specific to-do tasks.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "todo_app.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password_hash";

    private static final String TABLE_TASKS = "tasks";
    private static final String COL_TASK_ID = "id";
    private static final String COL_TASK_USER_ID = "user_id";
    private static final String COL_TASK_TITLE = "title";
    private static final String COL_TASK_NOTES = "notes";
    private static final String COL_TASK_COMPLETED = "completed";

    public static class UserRecord {
        public final long id;
        public final String name;
        public final String email;

        public UserRecord(long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }
    }

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " ("
                        + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COL_USER_NAME + " TEXT NOT NULL, "
                        + COL_USER_EMAIL + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                        + COL_USER_PASSWORD + " TEXT NOT NULL)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_TASKS + " ("
                        + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COL_TASK_USER_ID + " INTEGER NOT NULL, "
                        + COL_TASK_TITLE + " TEXT NOT NULL, "
                        + COL_TASK_NOTES + " TEXT, "
                        + COL_TASK_COMPLETED + " INTEGER NOT NULL DEFAULT 0, "
                        + "FOREIGN KEY(" + COL_TASK_USER_ID + ") REFERENCES "
                        + TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public long registerUser(String name, String email, String plainPassword) {
        if (emailExists(email)) {
            return -1L;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name.trim());
        values.put(COL_USER_EMAIL, email.trim().toLowerCase());
        values.put(COL_USER_PASSWORD, PasswordHasher.hashPassword(plainPassword));
        return db.insert(TABLE_USERS, null, values);
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USER_EMAIL + " = ?",
                new String[]{email.trim().toLowerCase()},
                null, null, null
        )) {
            return cursor.moveToFirst();
        }
    }

    public UserRecord authenticateUser(String email, String plainPassword) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_ID, COL_USER_NAME, COL_USER_EMAIL, COL_USER_PASSWORD},
                COL_USER_EMAIL + " = ?",
                new String[]{email.trim().toLowerCase()},
                null, null, null
        )) {
            if (cursor.moveToFirst()) {
                long id = cursor.getLong(0);
                String name = cursor.getString(1);
                String storedEmail = cursor.getString(2);
                String storedHash = cursor.getString(3);
                if (PasswordHasher.verifyPassword(plainPassword, storedHash)) {
                    return new UserRecord(id, name, storedEmail);
                }
            }
            return null;
        }
    }

    public long addTask(long userId, String title, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_USER_ID, userId);
        values.put(COL_TASK_TITLE, title.trim());
        values.put(COL_TASK_NOTES, notes == null ? "" : notes.trim());
        values.put(COL_TASK_COMPLETED, 0);
        return db.insert(TABLE_TASKS, null, values);
    }

    public List<TaskItem> getTasksForUser(long userId) {
        List<TaskItem> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_TASKS,
                new String[]{COL_TASK_ID, COL_TASK_USER_ID, COL_TASK_TITLE, COL_TASK_NOTES, COL_TASK_COMPLETED},
                COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null, null,
                COL_TASK_COMPLETED + " ASC, " + COL_TASK_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                tasks.add(new TaskItem(
                        cursor.getLong(0),
                        cursor.getLong(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4) == 1
                ));
            }
        }
        return tasks;
    }

    public void updateTaskCompleted(long taskId, long userId, boolean completed) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_COMPLETED, completed ? 1 : 0);
        db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
    }

    public void deleteTask(long taskId, long userId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(
                TABLE_TASKS,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
    }
}
