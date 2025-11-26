package com.example.studentprogressanalyzer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.studentprogressanalyzer.models.Test;
import java.util.ArrayList;

public class TestDAO {
    private DatabaseHelper dbHelper;

    public TestDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long scheduleTest(Test test) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_TEST_NAME, test.getTestName());
            values.put(DatabaseHelper.COLUMN_TEST_SUBJECT, test.getSubject());
            values.put(DatabaseHelper.COLUMN_TEST_CLASS, test.getClassName());
            values.put(DatabaseHelper.COLUMN_TEST_DATE, test.getScheduledDate());
            values.put(DatabaseHelper.COLUMN_TEST_DESCRIPTION, test.getDescription());
            values.put(DatabaseHelper.COLUMN_TEST_MAX_MARKS, test.getMaxMarks());
            values.put(DatabaseHelper.COLUMN_TEST_STATUS, test.getStatus().name());
            values.put(DatabaseHelper.COLUMN_TEST_TEACHER_ID, test.getTeacherId());
            
            return db.insert(DatabaseHelper.TABLE_TESTS, null, values);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    public ArrayList<Test> getScheduledTests(int teacherId) {
        ArrayList<Test> testList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DatabaseHelper.TABLE_TESTS + 
                          " WHERE " + DatabaseHelper.COLUMN_TEST_TEACHER_ID + " = ? " +
                          " ORDER BY " + DatabaseHelper.COLUMN_TEST_DATE + " ASC";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(teacherId)});
            
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Test test = createTestFromCursor(cursor);
                    testList.add(test);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return testList;
    }

    public ArrayList<Test> getTestsByClass(String className) {
        ArrayList<Test> testList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DatabaseHelper.TABLE_TESTS + 
                          " WHERE " + DatabaseHelper.COLUMN_TEST_CLASS + " = ? " +
                          " ORDER BY " + DatabaseHelper.COLUMN_TEST_DATE + " ASC";
            
            cursor = db.rawQuery(query, new String[]{className});
            
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Test test = createTestFromCursor(cursor);
                    testList.add(test);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return testList;
    }

    public boolean updateTestStatus(int testId, Test.Status status) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_TEST_STATUS, status.name());
            
            int result = db.update(DatabaseHelper.TABLE_TESTS, values, 
                                  DatabaseHelper.COLUMN_TEST_ID + " = ?", 
                                  new String[]{String.valueOf(testId)});
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (db != null) db.close();
        }
    }

    private Test createTestFromCursor(Cursor cursor) {
        Test test = new Test();
        try {
            test.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_ID)));
            test.setTestName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_NAME)));
            test.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_SUBJECT)));
            test.setClassName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_CLASS)));
            test.setScheduledDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_DATE)));
            test.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_DESCRIPTION)));
            test.setMaxMarks(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_MAX_MARKS)));
            test.setStatus(Test.Status.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_STATUS))));
            test.setTeacherId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEST_TEACHER_ID)));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return test;
    }
}