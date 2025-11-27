package com.example.studentprogressanalyzer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.Score;

import java.util.ArrayList;

public class StudentDAO {

    private DatabaseHelper dbHelper;

    public StudentDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Add new student
    public long addStudent(Student student) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_STUDENT_NAME, student.getName());
        values.put(DatabaseHelper.COLUMN_STUDENT_ROLL, student.getRollNumber());
        values.put(DatabaseHelper.COLUMN_STUDENT_CLASS, student.getClassName());
        values.put(DatabaseHelper.COLUMN_STUDENT_EMAIL, student.getEmail());
        values.put(DatabaseHelper.COLUMN_STUDENT_PHONE, student.getPhone());
        values.put(DatabaseHelper.COLUMN_STUDENT_ATTENDANCE, student.getAttendance());
        values.put(DatabaseHelper.COLUMN_STUDENT_YEAR, student.getAcademicYear());
        values.put(DatabaseHelper.COLUMN_STUDENT_DIVISION, student.getDivision());
        values.put(DatabaseHelper.COLUMN_STUDENT_BATCH, student.getBatch());

        long result = db.insert(DatabaseHelper.TABLE_STUDENTS, null, values);
        db.close();
        return result;
    }

    // Get all students
    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_STUDENTS,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COLUMN_STUDENT_NAME + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = extractStudentFromCursor(cursor);
                loadStudentScores(student);
                studentList.add(student);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();
        return studentList;
    }

    // Get student by ID
    public Student getStudentById(int studentId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Student student = null;

        String selection = DatabaseHelper.COLUMN_STUDENT_ID + " = ?";
        String[] selectionArgs = {String.valueOf(studentId)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_STUDENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            student = extractStudentFromCursor(cursor);
            loadStudentScores(student);
            cursor.close();
        }

        db.close();
        return student;
    }

    // Update student
    public int updateStudent(Student student) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_STUDENT_NAME, student.getName());
        values.put(DatabaseHelper.COLUMN_STUDENT_ROLL, student.getRollNumber());
        values.put(DatabaseHelper.COLUMN_STUDENT_CLASS, student.getClassName());
        values.put(DatabaseHelper.COLUMN_STUDENT_EMAIL, student.getEmail());
        values.put(DatabaseHelper.COLUMN_STUDENT_PHONE, student.getPhone());
        values.put(DatabaseHelper.COLUMN_STUDENT_ATTENDANCE, student.getAttendance());
        values.put(DatabaseHelper.COLUMN_STUDENT_YEAR, student.getAcademicYear());
        values.put(DatabaseHelper.COLUMN_STUDENT_DIVISION, student.getDivision());
        values.put(DatabaseHelper.COLUMN_STUDENT_BATCH, student.getBatch());

        String whereClause = DatabaseHelper.COLUMN_STUDENT_ID + " = ?";
        String[] whereArgs = {String.valueOf(student.getId())};

        int result = db.update(DatabaseHelper.TABLE_STUDENTS, values, whereClause, whereArgs);
        db.close();
        return result;
    }

    // Delete student
    public int deleteStudent(int studentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        String whereClause = DatabaseHelper.COLUMN_STUDENT_ID + " = ?";
        String[] whereArgs = {String.valueOf(studentId)};

        int result = db.delete(DatabaseHelper.TABLE_STUDENTS, whereClause, whereArgs);
        db.close();
        return result;
    }

    // Add score for student
    public long addScore(Score score) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_SCORE_STUDENT_ID, score.getStudentId());
        values.put(DatabaseHelper.COLUMN_SCORE_SUBJECT, score.getSubject());
        values.put(DatabaseHelper.COLUMN_SCORE_VALUE, score.getScore());
        values.put(DatabaseHelper.COLUMN_SCORE_DATE, score.getDate());
        values.put(DatabaseHelper.COLUMN_SCORE_TEST_NAME, score.getTestName());

        long result = db.insert(DatabaseHelper.TABLE_SCORES, null, values);
        db.close();
        return result;
    }

    // Get all scores for a student
    public ArrayList<Score> getStudentScores(int studentId) {
        ArrayList<Score> scoreList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DatabaseHelper.COLUMN_SCORE_STUDENT_ID + " = ?";
        String[] selectionArgs = {String.valueOf(studentId)};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_SCORES,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_SCORE_DATE + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SCORE_ID);
                int studentIdIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SCORE_STUDENT_ID);
                int subjectIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SCORE_SUBJECT);
                int scoreIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SCORE_VALUE);
                int dateIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SCORE_DATE);
                int testNameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SCORE_TEST_NAME);

                Score score = new Score(
                        cursor.getInt(idIndex),
                        cursor.getInt(studentIdIndex),
                        cursor.getString(subjectIndex),
                        cursor.getInt(scoreIndex),
                        cursor.getString(dateIndex),
                        cursor.getString(testNameIndex)
                );
                scoreList.add(score);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();
        return scoreList;
    }

    // Delete score
    public int deleteScore(int scoreId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        String whereClause = DatabaseHelper.COLUMN_SCORE_ID + " = ?";
        String[] whereArgs = {String.valueOf(scoreId)};

        int result = db.delete(DatabaseHelper.TABLE_SCORES, whereClause, whereArgs);
        db.close();
        return result;
    }

    // Search students by name or roll number
    public ArrayList<Student> searchStudents(String query) {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DatabaseHelper.COLUMN_STUDENT_NAME + " LIKE ? OR "
                + DatabaseHelper.COLUMN_STUDENT_ROLL + " LIKE ?";
        String[] selectionArgs = {"%" + query + "%", "%" + query + "%"};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_STUDENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_STUDENT_NAME + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = extractStudentFromCursor(cursor);
                loadStudentScores(student);
                studentList.add(student);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();
        return studentList;
    }

    // Helper method to extract student from cursor
    private Student extractStudentFromCursor(Cursor cursor) {
        int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_ID);
        int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_NAME);
        int rollIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_ROLL);
        int classIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_CLASS);
        int emailIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_EMAIL);
        int phoneIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_PHONE);
        int attendanceIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_ATTENDANCE);
        int yearIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_YEAR);
        int divisionIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_DIVISION);
        int batchIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STUDENT_BATCH);

        Student student = new Student(
                cursor.getInt(idIndex),
                cursor.getString(nameIndex),
                cursor.getString(rollIndex),
                cursor.getString(classIndex),
                cursor.getString(emailIndex),
                cursor.getString(phoneIndex)
        );
        student.setAttendance(cursor.getInt(attendanceIndex));
        if (yearIndex != -1) student.setAcademicYear(cursor.getString(yearIndex));
        if (divisionIndex != -1) student.setDivision(cursor.getString(divisionIndex));
        if (batchIndex != -1) student.setBatch(cursor.getString(batchIndex));

        return student;
    }

    // Helper method to load scores into student object
    private void loadStudentScores(Student student) {
        ArrayList<Score> scores = getStudentScores(student.getId());

        for (Score score : scores) {
            student.addScore(score.getScore(), score.getDate(), score.getTestName());
            student.addSubjectScore(score.getSubject(), score.getScore());
        }
    }

    // Check if roll number exists
    public boolean isRollNumberExists(String rollNumber) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DatabaseHelper.COLUMN_STUDENT_ROLL + " = ?";
        String[] selectionArgs = {rollNumber};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_STUDENTS,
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

    public ArrayList<Student> getFilteredStudents(String gradeFilter, String riskFilter, String attendanceFilter, String trendFilter) {
        ArrayList<Student> allStudents = getAllStudents();
        ArrayList<Student> filteredStudents = new ArrayList<>();
        
        for (Student student : allStudents) {
            boolean matches = true;
            
            // Grade filter
            if (gradeFilter != null && !gradeFilter.equals("ALL")) {
                if (!student.getGrade().equals(gradeFilter)) {
                    matches = false;
                }
            }
            
            // Risk filter
            if (riskFilter != null && !riskFilter.equals("ALL")) {
                if (!student.getRiskLevel().equals(riskFilter)) {
                    matches = false;
                }
            }
            
            // Attendance filter
            if (attendanceFilter != null && !attendanceFilter.equals("ALL")) {
                switch (attendanceFilter) {
                    case "HIGH":
                        if (student.getAttendance() < 90) matches = false;
                        break;
                    case "MEDIUM":
                        if (student.getAttendance() < 75 || student.getAttendance() >= 90) matches = false;
                        break;
                    case "LOW":
                        if (student.getAttendance() >= 75) matches = false;
                        break;
                }
            }
            
            // Trend filter
            if (trendFilter != null && !trendFilter.equals("ALL")) {
                String trend = student.getPerformanceTrend();
                switch (trendFilter) {
                    case "IMPROVING":
                        if (!trend.contains("Improving")) matches = false;
                        break;
                    case "DECLINING":
                        if (!trend.contains("Declining")) matches = false;
                        break;
                    case "STABLE":
                        if (!trend.contains("Stable")) matches = false;
                        break;
                }
            }
            
            if (matches) {
                filteredStudents.add(student);
            }
        }
        
        return filteredStudents;
    }

    public ArrayList<Student> getStudentsByClass(String className) {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String selection = DatabaseHelper.COLUMN_STUDENT_CLASS + " = ?";
        String[] selectionArgs = {className};
        
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_STUDENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_STUDENT_NAME + " ASC"
        );
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = extractStudentFromCursor(cursor);
                loadStudentScores(student);
                studentList.add(student);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return studentList;
    }

    public ArrayList<Student> getStudentsByYearDivisionBatch(String year, String division, String batch) {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String selection = DatabaseHelper.COLUMN_STUDENT_YEAR + " = ? AND " +
                          DatabaseHelper.COLUMN_STUDENT_DIVISION + " = ? AND " +
                          DatabaseHelper.COLUMN_STUDENT_BATCH + " = ?";
        String[] selectionArgs = {year, division, batch};
        
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_STUDENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_STUDENT_NAME + " ASC"
        );
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = extractStudentFromCursor(cursor);
                loadStudentScores(student);
                studentList.add(student);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return studentList;
    }
}
