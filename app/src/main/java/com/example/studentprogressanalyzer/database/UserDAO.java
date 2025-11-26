package com.example.studentprogressanalyzer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.studentprogressanalyzer.models.User;

public class UserDAO {

    private DatabaseHelper dbHelper;

    public UserDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Register new user
    public long registerUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_USER_NAME, user.getName());
        values.put(DatabaseHelper.COLUMN_USER_EMAIL, user.getEmail());
        values.put(DatabaseHelper.COLUMN_USER_PASSWORD, user.getPassword());
        values.put(DatabaseHelper.COLUMN_USER_ROLE, user.getRole());

        long result = db.insert(DatabaseHelper.TABLE_USERS, null, values);
        db.close();
        return result;
    }

    // Login user
    public User loginUser(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        String selection = DatabaseHelper.COLUMN_USER_EMAIL + " = ? AND "
                + DatabaseHelper.COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            user = extractUserFromCursor(cursor);
            cursor.close();
        }

        db.close();
        return user;
    }

    // Check if email exists
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DatabaseHelper.COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();

        return exists;
    }

    // Get user by ID
    public User getUserById(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        String selection = DatabaseHelper.COLUMN_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            user = extractUserFromCursor(cursor);
            cursor.close();
        }

        db.close();
        return user;
    }

    // Update user profile
    public int updateUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_USER_NAME, user.getName());
        values.put(DatabaseHelper.COLUMN_USER_EMAIL, user.getEmail());
        values.put(DatabaseHelper.COLUMN_USER_EMPLOYEE_ID, user.getEmployeeId());
        values.put(DatabaseHelper.COLUMN_USER_DEPARTMENT, user.getDepartment());
        values.put(DatabaseHelper.COLUMN_USER_DESIGNATION, user.getDesignation());
        values.put(DatabaseHelper.COLUMN_USER_PHONE, user.getPhone());
        values.put(DatabaseHelper.COLUMN_USER_PROFILE_PIC, user.getProfilePicture());
        values.put(DatabaseHelper.COLUMN_USER_DEFAULT_YEAR, user.getDefaultYear());
        values.put(DatabaseHelper.COLUMN_USER_DEFAULT_DIVISION, user.getDefaultDivision());
        values.put(DatabaseHelper.COLUMN_USER_DEFAULT_BATCH, user.getDefaultBatch());

        String whereClause = DatabaseHelper.COLUMN_USER_ID + " = ?";
        String[] whereArgs = {String.valueOf(user.getId())};

        int result = db.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
        db.close();
        return result;
    }

    public int updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_USER_PASSWORD, newPassword);
        int result = db.update(DatabaseHelper.TABLE_USERS, values,
                DatabaseHelper.COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        db.close();
        return result;
    }

    private User extractUserFromCursor(Cursor cursor) {
        User user = new User(
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PASSWORD)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ROLE))
        );
        int empIdIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_EMPLOYEE_ID);
        if (empIdIdx != -1) user.setEmployeeId(cursor.getString(empIdIdx));
        int deptIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_DEPARTMENT);
        if (deptIdx != -1) user.setDepartment(cursor.getString(deptIdx));
        int desigIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_DESIGNATION);
        if (desigIdx != -1) user.setDesignation(cursor.getString(desigIdx));
        int phoneIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_PHONE);
        if (phoneIdx != -1) user.setPhone(cursor.getString(phoneIdx));
        int picIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_PROFILE_PIC);
        if (picIdx != -1) user.setProfilePicture(cursor.getString(picIdx));
        int yearIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_DEFAULT_YEAR);
        if (yearIdx != -1) user.setDefaultYear(cursor.getString(yearIdx));
        int divIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_DEFAULT_DIVISION);
        if (divIdx != -1) user.setDefaultDivision(cursor.getString(divIdx));
        int batchIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_DEFAULT_BATCH);
        if (batchIdx != -1) user.setDefaultBatch(cursor.getString(batchIdx));
        return user;
    }
}