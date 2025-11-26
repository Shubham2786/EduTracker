package com.example.studentprogressanalyzer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import java.util.ArrayList;

public class TeacherAssignmentDAO {
    private DatabaseHelper dbHelper;

    public TeacherAssignmentDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long addAssignment(TeacherAssignment assignment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ASSIGNMENT_TEACHER_ID, assignment.getTeacherId());
        values.put(DatabaseHelper.COLUMN_ASSIGNMENT_YEAR, assignment.getAcademicYear());
        values.put(DatabaseHelper.COLUMN_ASSIGNMENT_DIVISION, assignment.getDivision());
        values.put(DatabaseHelper.COLUMN_ASSIGNMENT_BATCH, assignment.getBatch());
        values.put(DatabaseHelper.COLUMN_ASSIGNMENT_SUBJECT, assignment.getSubject());
        values.put(DatabaseHelper.COLUMN_ASSIGNMENT_IS_COORDINATOR, assignment.isCoordinator() ? 1 : 0);
        long result = db.insertWithOnConflict(DatabaseHelper.TABLE_TEACHER_ASSIGNMENTS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        db.close();
        return result;
    }

    public ArrayList<TeacherAssignment> getTeacherAssignments(int teacherId) {
        ArrayList<TeacherAssignment> assignments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TEACHER_ASSIGNMENTS, null,
                DatabaseHelper.COLUMN_ASSIGNMENT_TEACHER_ID + "=?",
                new String[]{String.valueOf(teacherId)}, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                TeacherAssignment assignment = new TeacherAssignment();
                assignment.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ASSIGNMENT_ID)));
                assignment.setTeacherId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ASSIGNMENT_TEACHER_ID)));
                assignment.setAcademicYear(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ASSIGNMENT_YEAR)));
                assignment.setDivision(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ASSIGNMENT_DIVISION)));
                assignment.setBatch(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ASSIGNMENT_BATCH)));
                int subjectIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ASSIGNMENT_SUBJECT);
                if (subjectIdx != -1) assignment.setSubject(cursor.getString(subjectIdx));
                int coordIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ASSIGNMENT_IS_COORDINATOR);
                if (coordIdx != -1) assignment.setCoordinator(cursor.getInt(coordIdx) == 1);
                assignments.add(assignment);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return assignments;
    }

    public void deleteAssignment(int assignmentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_TEACHER_ASSIGNMENTS,
                DatabaseHelper.COLUMN_ASSIGNMENT_ID + "=?",
                new String[]{String.valueOf(assignmentId)});
        db.close();
    }
}
