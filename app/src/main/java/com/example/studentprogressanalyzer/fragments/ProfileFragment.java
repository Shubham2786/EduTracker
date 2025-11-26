package com.example.studentprogressanalyzer.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.activities.AddScoreActivity;
import com.example.studentprogressanalyzer.activities.LoginActivity;
import com.example.studentprogressanalyzer.activities.ProfileActivity;
import com.example.studentprogressanalyzer.activities.TeacherProfileActivity;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.utils.SessionManager;

public class ProfileFragment extends Fragment {

    private TextView userNameText, userEmailText, userRoleText;
    private TextView totalStudentsText, totalScoresText;
    private Button editProfileButton, addScoreButton, logoutButton;
    private SessionManager sessionManager;
    private StudentDAO studentDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(getContext());
        studentDAO = new StudentDAO(getContext());

        userNameText = view.findViewById(R.id.userName);
        userEmailText = view.findViewById(R.id.userEmail);
        userRoleText = view.findViewById(R.id.userRole);
        totalStudentsText = view.findViewById(R.id.totalStudentsProfile);
        totalScoresText = view.findViewById(R.id.totalScoresProfile);
        editProfileButton = view.findViewById(R.id.editProfileButton);
        addScoreButton = view.findViewById(R.id.addScoreButton);
        logoutButton = view.findViewById(R.id.logoutButton);

        loadUserInfo();
        loadStats();

        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), TeacherProfileActivity.class);
            startActivity(intent);
        });

        addScoreButton.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddScoreActivity.class);
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            confirmLogout();
        });

        return view;
    }

    private void loadUserInfo() {
        String name = sessionManager.getUserName();
        String email = sessionManager.getUserEmail();
        String role = sessionManager.getUserRole();

        userNameText.setText(name);
        userEmailText.setText(email);
        userRoleText.setText(role.toUpperCase());
    }

    private void loadStats() {
        int studentCount = studentDAO.getAllStudents().size();
        totalStudentsText.setText(String.valueOf(studentCount));

        int scoreCount = 0;
        for (int i = 1; i <= studentCount; i++) {
            scoreCount += studentDAO.getStudentScores(i).size();
        }
        totalScoresText.setText(String.valueOf(scoreCount));
    }

    private void confirmLogout() {
        new AlertDialog.Builder(getContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(getContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    getActivity().finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserInfo();
        loadStats();
    }
}
