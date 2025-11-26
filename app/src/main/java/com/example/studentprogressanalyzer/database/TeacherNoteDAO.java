package com.example.studentprogressanalyzer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.studentprogressanalyzer.models.TeacherNote;
import java.util.ArrayList;

public class TeacherNoteDAO {
    private DatabaseHelper dbHelper;

    public TeacherNoteDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long addNote(TeacherNote note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NOTE_STUDENT_ID, note.getStudentId());
        values.put(DatabaseHelper.COLUMN_NOTE_TEACHER_ID, note.getTeacherId());
        values.put(DatabaseHelper.COLUMN_NOTE_CONTENT, note.getContent());
        values.put(DatabaseHelper.COLUMN_NOTE_DATE, note.getDate());
        values.put(DatabaseHelper.COLUMN_NOTE_TYPE, note.getNoteType().name());
        
        long result = db.insert(DatabaseHelper.TABLE_NOTES, null, values);
        db.close();
        return result;
    }

    public ArrayList<TeacherNote> getStudentNotes(int studentId) {
        ArrayList<TeacherNote> notesList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_NOTES + 
                      " WHERE " + DatabaseHelper.COLUMN_NOTE_STUDENT_ID + " = ? " +
                      " ORDER BY " + DatabaseHelper.COLUMN_NOTE_DATE + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(studentId)});
        
        if (cursor.moveToFirst()) {
            do {
                TeacherNote note = new TeacherNote();
                note.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE_ID)));
                note.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE_STUDENT_ID)));
                note.setTeacherId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE_TEACHER_ID)));
                note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE_CONTENT)));
                note.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE_DATE)));
                note.setNoteType(TeacherNote.NoteType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE_TYPE))));
                notesList.add(note);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return notesList;
    }

    public boolean updateNote(TeacherNote note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NOTE_CONTENT, note.getContent());
        values.put(DatabaseHelper.COLUMN_NOTE_TYPE, note.getNoteType().name());
        
        int result = db.update(DatabaseHelper.TABLE_NOTES, values, 
                              DatabaseHelper.COLUMN_NOTE_ID + " = ?", 
                              new String[]{String.valueOf(note.getId())});
        db.close();
        return result > 0;
    }

    public boolean deleteNote(int noteId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete(DatabaseHelper.TABLE_NOTES, 
                              DatabaseHelper.COLUMN_NOTE_ID + " = ?", 
                              new String[]{String.valueOf(noteId)});
        db.close();
        return result > 0;
    }
}