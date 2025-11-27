package com.example.studentprogressanalyzer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AttendanceDAO {
    private DatabaseHelper dbHelper;

    public AttendanceDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long addAttendance(AttendanceRecord attendance) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID, attendance.getStudentId());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_DATE, attendance.getDate());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_STATUS, attendance.getStatus().name());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_REMARKS, attendance.getRemarks());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_REASON, attendance.getReason());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_TIMESTAMP, attendance.getTimestamp());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_MARKED_BY, attendance.getMarkedBy());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_IS_EDITED, attendance.isEdited() ? 1 : 0);
            
            return db.insertWithOnConflict(DatabaseHelper.TABLE_ATTENDANCE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    public ArrayList<AttendanceRecord> getStudentAttendance(int studentId) {
        ArrayList<AttendanceRecord> attendanceList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_ATTENDANCE + 
                      " WHERE " + DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID + " = ? " +
                      " ORDER BY " + DatabaseHelper.COLUMN_ATTENDANCE_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(studentId)});
        
        if (cursor.moveToFirst()) {
            do {
                AttendanceRecord record = new AttendanceRecord();
                record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_ID)));
                record.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID)));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_DATE)));
                record.setStatus(AttendanceRecord.Status.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_STATUS))));
                record.setRemarks(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_REMARKS)));
                attendanceList.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return attendanceList;
    }

    public double calculateAttendancePercentage(int studentId, String fromDate, String toDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String query = "SELECT COUNT(*) as total, " +
                      "SUM(CASE WHEN " + DatabaseHelper.COLUMN_ATTENDANCE_STATUS + " = 'PRESENT' THEN 1 ELSE 0 END) as present " +
                      "FROM " + DatabaseHelper.TABLE_ATTENDANCE + 
                      " WHERE " + DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID + " = ? " +
                      " AND " + DatabaseHelper.COLUMN_ATTENDANCE_DATE + " BETWEEN ? AND ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(studentId), fromDate, toDate});
        
        double percentage = 0;
        if (cursor.moveToFirst()) {
            int total = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
            int present = cursor.getInt(cursor.getColumnIndexOrThrow("present"));
            if (total > 0) {
                percentage = (present * 100.0) / total;
            }
        }
        
        cursor.close();
        db.close();
        return percentage;
    }

    public Map<String, AttendanceRecord.Status> getMonthlyAttendance(int studentId, String yearMonth) {
        Map<String, AttendanceRecord.Status> attendanceMap = new HashMap<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DatabaseHelper.TABLE_ATTENDANCE + 
                          " WHERE " + DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID + " = ? " +
                          " AND " + DatabaseHelper.COLUMN_ATTENDANCE_DATE + " LIKE ?";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(studentId), yearMonth + "%"});
            
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_DATE));
                    AttendanceRecord.Status status = AttendanceRecord.Status.valueOf(
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_STATUS)));
                    attendanceMap.put(date, status);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return attendanceMap;
    }
    
    public boolean bulkMarkAttendance(ArrayList<Integer> studentIds, String date, AttendanceRecord.Status status, int markedBy) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            
            for (int studentId : studentIds) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID, studentId);
                values.put(DatabaseHelper.COLUMN_ATTENDANCE_DATE, date);
                values.put(DatabaseHelper.COLUMN_ATTENDANCE_STATUS, status.name());
                values.put(DatabaseHelper.COLUMN_ATTENDANCE_TIMESTAMP, System.currentTimeMillis());
                values.put(DatabaseHelper.COLUMN_ATTENDANCE_MARKED_BY, markedBy);
                
                db.insertWithOnConflict(DatabaseHelper.TABLE_ATTENDANCE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
            
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (db != null) {
                db.endTransaction();
                db.close();
            }
        }
    }
    
    public boolean updateAttendance(AttendanceRecord attendance) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            // Get previous status for audit
            AttendanceRecord existing = getAttendanceByDateAndStudent(attendance.getStudentId(), attendance.getDate());
            if (existing != null) {
                attendance.setPreviousStatus(existing.getStatus().name());
                attendance.setEdited(true);
            }
            
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_STATUS, attendance.getStatus().name());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_REMARKS, attendance.getRemarks());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_REASON, attendance.getReason());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_TIMESTAMP, System.currentTimeMillis());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_PREVIOUS_STATUS, attendance.getPreviousStatus());
            values.put(DatabaseHelper.COLUMN_ATTENDANCE_IS_EDITED, 1);
            
            int result = db.update(DatabaseHelper.TABLE_ATTENDANCE, values,
                    DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID + " = ? AND " +
                    DatabaseHelper.COLUMN_ATTENDANCE_DATE + " = ?",
                    new String[]{String.valueOf(attendance.getStudentId()), attendance.getDate()});
            
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (db != null) db.close();
        }
    }
    
    public AttendanceRecord getAttendanceByDateAndStudent(int studentId, String date) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DatabaseHelper.TABLE_ATTENDANCE +
                          " WHERE " + DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID + " = ? " +
                          " AND " + DatabaseHelper.COLUMN_ATTENDANCE_DATE + " = ?";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(studentId), date});
            
            if (cursor != null && cursor.moveToFirst()) {
                return createAttendanceFromCursor(cursor);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return null;
    }
    
    public ArrayList<AttendanceRecord> getAttendanceByDate(String date) {
        ArrayList<AttendanceRecord> records = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DatabaseHelper.TABLE_ATTENDANCE +
                          " WHERE " + DatabaseHelper.COLUMN_ATTENDANCE_DATE + " = ?";
            
            cursor = db.rawQuery(query, new String[]{date});
            
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    records.add(createAttendanceFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return records;
    }
    
    private AttendanceRecord createAttendanceFromCursor(Cursor cursor) {
        AttendanceRecord record = new AttendanceRecord();
        try {
            record.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_ID)));
            record.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_STUDENT_ID)));
            record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_DATE)));
            record.setStatus(AttendanceRecord.Status.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_STATUS))));
            record.setRemarks(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_REMARKS)));
            
            int reasonIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ATTENDANCE_REASON);
            if (reasonIndex != -1) record.setReason(cursor.getString(reasonIndex));
            
            int timestampIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ATTENDANCE_TIMESTAMP);
            if (timestampIndex != -1) record.setTimestamp(cursor.getLong(timestampIndex));
            
            int markedByIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ATTENDANCE_MARKED_BY);
            if (markedByIndex != -1) record.setMarkedBy(cursor.getInt(markedByIndex));
            
            int prevStatusIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ATTENDANCE_PREVIOUS_STATUS);
            if (prevStatusIndex != -1) record.setPreviousStatus(cursor.getString(prevStatusIndex));
            
            int editedIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ATTENDANCE_IS_EDITED);
            if (editedIndex != -1) record.setEdited(cursor.getInt(editedIndex) == 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return record;
    }
    
    public boolean isAttendanceMarkedForDate(String date) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT COUNT(*) as count FROM " + DatabaseHelper.TABLE_ATTENDANCE +
                          " WHERE " + DatabaseHelper.COLUMN_ATTENDANCE_DATE + " = ?";
            
            cursor = db.rawQuery(query, new String[]{date});
            
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(cursor.getColumnIndexOrThrow("count")) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return false;
    }
}