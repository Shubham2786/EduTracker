package com.example.studentprogressanalyzer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.studentprogressanalyzer.models.RiskAlert;
import java.util.ArrayList;

public class RiskAlertDAO {
    private DatabaseHelper dbHelper;

    public RiskAlertDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long addAlert(RiskAlert alert) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ALERT_STUDENT_ID, alert.getStudentId());
        values.put(DatabaseHelper.COLUMN_ALERT_TYPE, alert.getAlertType().name());
        values.put(DatabaseHelper.COLUMN_ALERT_SEVERITY, alert.getSeverity().name());
        values.put(DatabaseHelper.COLUMN_ALERT_MESSAGE, alert.getMessage());
        values.put(DatabaseHelper.COLUMN_ALERT_DATE, alert.getDate());
        values.put(DatabaseHelper.COLUMN_ALERT_IS_RESOLVED, alert.isResolved() ? 1 : 0);
        
        long result = db.insert(DatabaseHelper.TABLE_RISK_ALERTS, null, values);
        db.close();
        return result;
    }

    public ArrayList<RiskAlert> getStudentAlerts(int studentId, boolean includeResolved) {
        ArrayList<RiskAlert> alertsList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_RISK_ALERTS + 
                      " WHERE " + DatabaseHelper.COLUMN_ALERT_STUDENT_ID + " = ?";
        
        if (!includeResolved) {
            query += " AND " + DatabaseHelper.COLUMN_ALERT_IS_RESOLVED + " = 0";
        }
        
        query += " ORDER BY " + DatabaseHelper.COLUMN_ALERT_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(studentId)});
        
        if (cursor.moveToFirst()) {
            do {
                RiskAlert alert = new RiskAlert();
                alert.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_ID)));
                alert.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_STUDENT_ID)));
                alert.setAlertType(RiskAlert.AlertType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_TYPE))));
                alert.setSeverity(RiskAlert.Severity.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_SEVERITY))));
                alert.setMessage(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_MESSAGE)));
                alert.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_DATE)));
                alert.setResolved(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_IS_RESOLVED)) == 1);
                alertsList.add(alert);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return alertsList;
    }

    public boolean resolveAlert(int alertId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ALERT_IS_RESOLVED, 1);
        
        int result = db.update(DatabaseHelper.TABLE_RISK_ALERTS, values, 
                              DatabaseHelper.COLUMN_ALERT_ID + " = ?", 
                              new String[]{String.valueOf(alertId)});
        db.close();
        return result > 0;
    }

    public ArrayList<RiskAlert> getAllActiveAlerts() {
        ArrayList<RiskAlert> alertsList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_RISK_ALERTS + 
                      " WHERE " + DatabaseHelper.COLUMN_ALERT_IS_RESOLVED + " = 0" +
                      " ORDER BY " + DatabaseHelper.COLUMN_ALERT_SEVERITY + " DESC, " + 
                      DatabaseHelper.COLUMN_ALERT_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                RiskAlert alert = new RiskAlert();
                alert.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_ID)));
                alert.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_STUDENT_ID)));
                alert.setAlertType(RiskAlert.AlertType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_TYPE))));
                alert.setSeverity(RiskAlert.Severity.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_SEVERITY))));
                alert.setMessage(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_MESSAGE)));
                alert.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALERT_DATE)));
                alert.setResolved(false);
                alertsList.add(alert);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return alertsList;
    }
}