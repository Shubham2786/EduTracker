package com.example.studentprogressanalyzer.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.TeacherNoteDAO;
import com.example.studentprogressanalyzer.models.TeacherNote;
import com.example.studentprogressanalyzer.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddNoteActivity extends AppCompatActivity {
    private EditText noteContentEdit;
    private Spinner noteTypeSpinner;
    private Button saveButton;
    private TeacherNoteDAO noteDAO;
    private SessionManager sessionManager;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        studentId = getIntent().getIntExtra("studentId", -1);
        if (studentId == -1) {
            finish();
            return;
        }

        noteDAO = new TeacherNoteDAO(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupSpinner();
        setupSaveButton();
    }

    private void initViews() {
        noteContentEdit = findViewById(R.id.noteContentEdit);
        noteTypeSpinner = findViewById(R.id.noteTypeSpinner);
        saveButton = findViewById(R.id.saveNoteButton);
    }

    private void setupSpinner() {
        String[] noteTypes = {"GENERAL", "BEHAVIOR", "ACADEMIC", "ALERT"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, noteTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        noteTypeSpinner.setAdapter(adapter);
    }

    private void setupSaveButton() {
        saveButton.setOnClickListener(v -> {
            String content = noteContentEdit.getText().toString().trim();
            if (content.isEmpty()) {
                Toast.makeText(this, "Please enter note content", Toast.LENGTH_SHORT).show();
                return;
            }

            TeacherNote.NoteType noteType = TeacherNote.NoteType.valueOf(noteTypeSpinner.getSelectedItem().toString());
            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            
            TeacherNote note = new TeacherNote(studentId, sessionManager.getUserId(), content, currentDate, noteType);
            
            long result = noteDAO.addNote(note);
            if (result > 0) {
                Toast.makeText(this, "Note added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add note", Toast.LENGTH_SHORT).show();
            }
        });
    }
}