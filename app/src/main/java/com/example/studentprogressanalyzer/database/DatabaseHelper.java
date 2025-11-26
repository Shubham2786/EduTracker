package com.example.studentprogressanalyzer.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StudentProgressDB";
    private static final int DATABASE_VERSION = 7;

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_ROLE = "role";
    public static final String COLUMN_USER_EMPLOYEE_ID = "employee_id";
    public static final String COLUMN_USER_DEPARTMENT = "department";
    public static final String COLUMN_USER_DESIGNATION = "designation";
    public static final String COLUMN_USER_PHONE = "phone";
    public static final String COLUMN_USER_PROFILE_PIC = "profile_picture";
    public static final String COLUMN_USER_DEFAULT_YEAR = "default_year";
    public static final String COLUMN_USER_DEFAULT_DIVISION = "default_division";
    public static final String COLUMN_USER_DEFAULT_BATCH = "default_batch";

    // Students Table
    public static final String TABLE_STUDENTS = "students";
    public static final String COLUMN_STUDENT_ID = "id";
    public static final String COLUMN_STUDENT_NAME = "name";
    public static final String COLUMN_STUDENT_ROLL = "roll_number";
    public static final String COLUMN_STUDENT_CLASS = "class_name";
    public static final String COLUMN_STUDENT_EMAIL = "email";
    public static final String COLUMN_STUDENT_PHONE = "phone";
    public static final String COLUMN_STUDENT_ATTENDANCE = "attendance";
    public static final String COLUMN_STUDENT_YEAR = "academic_year";
    public static final String COLUMN_STUDENT_DIVISION = "division";
    public static final String COLUMN_STUDENT_BATCH = "batch";

    // Scores Table
    public static final String TABLE_SCORES = "scores";
    public static final String COLUMN_SCORE_ID = "id";
    public static final String COLUMN_SCORE_STUDENT_ID = "student_id";
    public static final String COLUMN_SCORE_SUBJECT = "subject";
    public static final String COLUMN_SCORE_VALUE = "score_value";
    public static final String COLUMN_SCORE_DATE = "score_date";
    public static final String COLUMN_SCORE_TEST_NAME = "test_name";

    // Attendance History Table
    public static final String TABLE_ATTENDANCE = "attendance_history";
    public static final String COLUMN_ATTENDANCE_ID = "id";
    public static final String COLUMN_ATTENDANCE_STUDENT_ID = "student_id";
    public static final String COLUMN_ATTENDANCE_DATE = "attendance_date";
    public static final String COLUMN_ATTENDANCE_STATUS = "status";
    public static final String COLUMN_ATTENDANCE_REMARKS = "remarks";
    public static final String COLUMN_ATTENDANCE_REASON = "reason";
    public static final String COLUMN_ATTENDANCE_TIMESTAMP = "timestamp";
    public static final String COLUMN_ATTENDANCE_MARKED_BY = "marked_by";
    public static final String COLUMN_ATTENDANCE_PREVIOUS_STATUS = "previous_status";
    public static final String COLUMN_ATTENDANCE_IS_EDITED = "is_edited";

    // Teacher Notes Table
    public static final String TABLE_NOTES = "teacher_notes";
    public static final String COLUMN_NOTE_ID = "id";
    public static final String COLUMN_NOTE_STUDENT_ID = "student_id";
    public static final String COLUMN_NOTE_TEACHER_ID = "teacher_id";
    public static final String COLUMN_NOTE_CONTENT = "content";
    public static final String COLUMN_NOTE_DATE = "note_date";
    public static final String COLUMN_NOTE_TYPE = "note_type";

    // Risk Alerts Table
    public static final String TABLE_RISK_ALERTS = "risk_alerts";
    public static final String COLUMN_ALERT_ID = "id";
    public static final String COLUMN_ALERT_STUDENT_ID = "student_id";
    public static final String COLUMN_ALERT_TYPE = "alert_type";
    public static final String COLUMN_ALERT_SEVERITY = "severity";
    public static final String COLUMN_ALERT_MESSAGE = "message";
    public static final String COLUMN_ALERT_DATE = "alert_date";
    public static final String COLUMN_ALERT_IS_RESOLVED = "is_resolved";

    // Tests Table
    public static final String TABLE_TESTS = "tests";
    public static final String COLUMN_TEST_ID = "id";
    public static final String COLUMN_TEST_NAME = "test_name";
    public static final String COLUMN_TEST_SUBJECT = "subject";
    public static final String COLUMN_TEST_CLASS = "class_name";
    public static final String COLUMN_TEST_DATE = "scheduled_date";
    public static final String COLUMN_TEST_DESCRIPTION = "description";
    public static final String COLUMN_TEST_MAX_MARKS = "max_marks";
    public static final String COLUMN_TEST_STATUS = "status";
    public static final String COLUMN_TEST_TEACHER_ID = "teacher_id";
    public static final String COLUMN_TEST_YEAR = "academic_year";
    public static final String COLUMN_TEST_DIVISION = "division";
    public static final String COLUMN_TEST_BATCH = "batch";
    
    // Teacher Assignments Table
    public static final String TABLE_TEACHER_ASSIGNMENTS = "teacher_assignments";
    public static final String COLUMN_ASSIGNMENT_ID = "id";
    public static final String COLUMN_ASSIGNMENT_TEACHER_ID = "teacher_id";
    public static final String COLUMN_ASSIGNMENT_YEAR = "academic_year";
    public static final String COLUMN_ASSIGNMENT_DIVISION = "division";
    public static final String COLUMN_ASSIGNMENT_BATCH = "batch";
    public static final String COLUMN_ASSIGNMENT_SUBJECT = "subject";
    public static final String COLUMN_ASSIGNMENT_IS_COORDINATOR = "is_coordinator";





    // Create Scores Table
    private static final String CREATE_TABLE_SCORES = "CREATE TABLE " + TABLE_SCORES + "("
            + COLUMN_SCORE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_SCORE_STUDENT_ID + " INTEGER NOT NULL,"
            + COLUMN_SCORE_SUBJECT + " TEXT NOT NULL,"
            + COLUMN_SCORE_VALUE + " INTEGER NOT NULL,"
            + COLUMN_SCORE_DATE + " TEXT NOT NULL,"
            + COLUMN_SCORE_TEST_NAME + " TEXT NOT NULL,"
            + "FOREIGN KEY(" + COLUMN_SCORE_STUDENT_ID + ") REFERENCES "
            + TABLE_STUDENTS + "(" + COLUMN_STUDENT_ID + ") ON DELETE CASCADE"
            + ")";

    // Create Attendance History Table
    private static final String CREATE_TABLE_ATTENDANCE = "CREATE TABLE " + TABLE_ATTENDANCE + "("
            + COLUMN_ATTENDANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ATTENDANCE_STUDENT_ID + " INTEGER NOT NULL,"
            + COLUMN_ATTENDANCE_DATE + " TEXT NOT NULL,"
            + COLUMN_ATTENDANCE_STATUS + " TEXT NOT NULL,"
            + COLUMN_ATTENDANCE_REMARKS + " TEXT,"
            + COLUMN_ATTENDANCE_REASON + " TEXT,"
            + COLUMN_ATTENDANCE_TIMESTAMP + " INTEGER DEFAULT 0,"
            + COLUMN_ATTENDANCE_MARKED_BY + " INTEGER,"
            + COLUMN_ATTENDANCE_PREVIOUS_STATUS + " TEXT,"
            + COLUMN_ATTENDANCE_IS_EDITED + " INTEGER DEFAULT 0,"
            + "FOREIGN KEY(" + COLUMN_ATTENDANCE_STUDENT_ID + ") REFERENCES "
            + TABLE_STUDENTS + "(" + COLUMN_STUDENT_ID + ") ON DELETE CASCADE,"
            + "UNIQUE(" + COLUMN_ATTENDANCE_STUDENT_ID + ", " + COLUMN_ATTENDANCE_DATE + ")"
            + ")";

    // Create Teacher Notes Table
    private static final String CREATE_TABLE_NOTES = "CREATE TABLE " + TABLE_NOTES + "("
            + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NOTE_STUDENT_ID + " INTEGER NOT NULL,"
            + COLUMN_NOTE_TEACHER_ID + " INTEGER NOT NULL,"
            + COLUMN_NOTE_CONTENT + " TEXT NOT NULL,"
            + COLUMN_NOTE_DATE + " TEXT NOT NULL,"
            + COLUMN_NOTE_TYPE + " TEXT DEFAULT 'GENERAL',"
            + "FOREIGN KEY(" + COLUMN_NOTE_STUDENT_ID + ") REFERENCES "
            + TABLE_STUDENTS + "(" + COLUMN_STUDENT_ID + ") ON DELETE CASCADE,"
            + "FOREIGN KEY(" + COLUMN_NOTE_TEACHER_ID + ") REFERENCES "
            + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE"
            + ")";

    // Create Risk Alerts Table
    private static final String CREATE_TABLE_RISK_ALERTS = "CREATE TABLE " + TABLE_RISK_ALERTS + "("
            + COLUMN_ALERT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ALERT_STUDENT_ID + " INTEGER NOT NULL,"
            + COLUMN_ALERT_TYPE + " TEXT NOT NULL,"
            + COLUMN_ALERT_SEVERITY + " TEXT NOT NULL,"
            + COLUMN_ALERT_MESSAGE + " TEXT NOT NULL,"
            + COLUMN_ALERT_DATE + " TEXT NOT NULL,"
            + COLUMN_ALERT_IS_RESOLVED + " INTEGER DEFAULT 0,"
            + "FOREIGN KEY(" + COLUMN_ALERT_STUDENT_ID + ") REFERENCES "
            + TABLE_STUDENTS + "(" + COLUMN_STUDENT_ID + ") ON DELETE CASCADE"
            + ")";



    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create Teacher Assignments Table
    private static final String CREATE_TABLE_TEACHER_ASSIGNMENTS = "CREATE TABLE " + TABLE_TEACHER_ASSIGNMENTS + "("
            + COLUMN_ASSIGNMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ASSIGNMENT_TEACHER_ID + " INTEGER NOT NULL,"
            + COLUMN_ASSIGNMENT_YEAR + " TEXT NOT NULL,"
            + COLUMN_ASSIGNMENT_DIVISION + " TEXT NOT NULL,"
            + COLUMN_ASSIGNMENT_BATCH + " TEXT,"
            + "FOREIGN KEY(" + COLUMN_ASSIGNMENT_TEACHER_ID + ") REFERENCES "
            + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE,"
            + "UNIQUE(" + COLUMN_ASSIGNMENT_TEACHER_ID + ", " + COLUMN_ASSIGNMENT_YEAR + ", "
            + COLUMN_ASSIGNMENT_DIVISION + ", " + COLUMN_ASSIGNMENT_BATCH + ")"
            + ")";

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_NAME + " TEXT NOT NULL,"
            + COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE,"
            + COLUMN_USER_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_USER_ROLE + " TEXT NOT NULL,"
            + COLUMN_USER_EMPLOYEE_ID + " TEXT,"
            + COLUMN_USER_DEPARTMENT + " TEXT,"
            + COLUMN_USER_DESIGNATION + " TEXT,"
            + COLUMN_USER_PHONE + " TEXT,"
            + COLUMN_USER_PROFILE_PIC + " TEXT,"
            + COLUMN_USER_DEFAULT_YEAR + " TEXT,"
            + COLUMN_USER_DEFAULT_DIVISION + " TEXT,"
            + COLUMN_USER_DEFAULT_BATCH + " TEXT"
            + ")");
        db.execSQL("CREATE TABLE " + TABLE_STUDENTS + "("
            + COLUMN_STUDENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_STUDENT_NAME + " TEXT NOT NULL,"
            + COLUMN_STUDENT_ROLL + " TEXT NOT NULL UNIQUE,"
            + COLUMN_STUDENT_CLASS + " TEXT NOT NULL,"
            + COLUMN_STUDENT_EMAIL + " TEXT,"
            + COLUMN_STUDENT_PHONE + " TEXT,"
            + COLUMN_STUDENT_ATTENDANCE + " INTEGER DEFAULT 85,"
            + COLUMN_STUDENT_YEAR + " TEXT,"
            + COLUMN_STUDENT_DIVISION + " TEXT,"
            + COLUMN_STUDENT_BATCH + " TEXT"
            + ")");
        db.execSQL(CREATE_TABLE_SCORES);
        db.execSQL(CREATE_TABLE_ATTENDANCE);
        db.execSQL(CREATE_TABLE_NOTES);
        db.execSQL(CREATE_TABLE_RISK_ALERTS);
        db.execSQL("CREATE TABLE " + TABLE_TESTS + "("
            + COLUMN_TEST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_TEST_NAME + " TEXT NOT NULL,"
            + COLUMN_TEST_SUBJECT + " TEXT NOT NULL,"
            + COLUMN_TEST_CLASS + " TEXT NOT NULL,"
            + COLUMN_TEST_DATE + " TEXT NOT NULL,"
            + COLUMN_TEST_DESCRIPTION + " TEXT,"
            + COLUMN_TEST_MAX_MARKS + " INTEGER DEFAULT 100,"
            + COLUMN_TEST_STATUS + " TEXT DEFAULT 'SCHEDULED',"
            + COLUMN_TEST_TEACHER_ID + " INTEGER NOT NULL,"
            + COLUMN_TEST_YEAR + " TEXT,"
            + COLUMN_TEST_DIVISION + " TEXT,"
            + COLUMN_TEST_BATCH + " TEXT,"
            + "FOREIGN KEY(" + COLUMN_TEST_TEACHER_ID + ") REFERENCES "
            + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE"
            + ")");
        db.execSQL(CREATE_TABLE_TEACHER_ASSIGNMENTS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(CREATE_TABLE_ATTENDANCE);
            db.execSQL(CREATE_TABLE_NOTES);
            db.execSQL(CREATE_TABLE_RISK_ALERTS);
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE " + TABLE_TESTS + "("
                + COLUMN_TEST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TEST_NAME + " TEXT NOT NULL,"
                + COLUMN_TEST_SUBJECT + " TEXT NOT NULL,"
                + COLUMN_TEST_CLASS + " TEXT NOT NULL,"
                + COLUMN_TEST_DATE + " TEXT NOT NULL,"
                + COLUMN_TEST_DESCRIPTION + " TEXT,"
                + COLUMN_TEST_MAX_MARKS + " INTEGER DEFAULT 100,"
                + COLUMN_TEST_STATUS + " TEXT DEFAULT 'SCHEDULED',"
                + COLUMN_TEST_TEACHER_ID + " INTEGER NOT NULL,"
                + "FOREIGN KEY(" + COLUMN_TEST_TEACHER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE"
                + ")");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_ATTENDANCE + " ADD COLUMN " + COLUMN_ATTENDANCE_REASON + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_ATTENDANCE + " ADD COLUMN " + COLUMN_ATTENDANCE_TIMESTAMP + " INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_ATTENDANCE + " ADD COLUMN " + COLUMN_ATTENDANCE_MARKED_BY + " INTEGER");
            db.execSQL("ALTER TABLE " + TABLE_ATTENDANCE + " ADD COLUMN " + COLUMN_ATTENDANCE_PREVIOUS_STATUS + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_ATTENDANCE + " ADD COLUMN " + COLUMN_ATTENDANCE_IS_EDITED + " INTEGER DEFAULT 0");
        }
        if (oldVersion < 5) {
            db.execSQL("ALTER TABLE " + TABLE_STUDENTS + " ADD COLUMN " + COLUMN_STUDENT_YEAR + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_STUDENTS + " ADD COLUMN " + COLUMN_STUDENT_DIVISION + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_STUDENTS + " ADD COLUMN " + COLUMN_STUDENT_BATCH + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_TESTS + " ADD COLUMN " + COLUMN_TEST_YEAR + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_TESTS + " ADD COLUMN " + COLUMN_TEST_DIVISION + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_TESTS + " ADD COLUMN " + COLUMN_TEST_BATCH + " TEXT");
            db.execSQL(CREATE_TABLE_TEACHER_ASSIGNMENTS);
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_EMPLOYEE_ID + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_DEPARTMENT + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_DESIGNATION + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_PHONE + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_PROFILE_PIC + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_DEFAULT_YEAR + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_DEFAULT_DIVISION + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_DEFAULT_BATCH + " TEXT");
        }
        if (oldVersion < 7) {
            db.execSQL("ALTER TABLE " + TABLE_TEACHER_ASSIGNMENTS + " ADD COLUMN " + COLUMN_ASSIGNMENT_SUBJECT + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_TEACHER_ASSIGNMENTS + " ADD COLUMN " + COLUMN_ASSIGNMENT_IS_COORDINATOR + " INTEGER DEFAULT 0");
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }
}
