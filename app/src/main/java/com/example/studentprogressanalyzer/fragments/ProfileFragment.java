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
import com.example.studentprogressanalyzer.activities.LoginActivity;
import com.example.studentprogressanalyzer.activities.TeacherProfileActivity;
import com.example.studentprogressanalyzer.utils.SessionManager;

public class ProfileFragment extends Fragment {

    private TextView userNameText, userEmailText, userRoleText;
    private Button editProfileButton, logoutButton, teacherCornerButton;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(getContext());

        userNameText = view.findViewById(R.id.userName);
        userEmailText = view.findViewById(R.id.userEmail);
        userRoleText = view.findViewById(R.id.userRole);
        editProfileButton = view.findViewById(R.id.editProfileButton);
        logoutButton = view.findViewById(R.id.logoutButton);
        teacherCornerButton = view.findViewById(R.id.teacherCornerButton);

        loadUserInfo();

        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), TeacherProfileActivity.class);
            startActivity(intent);
        });
        
        teacherCornerButton.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), com.example.studentprogressanalyzer.activities.TeacherDashboardActivity.class);
            intent.putExtra("user", new com.example.studentprogressanalyzer.database.UserDAO(getContext()).getUserById(sessionManager.getUserId()));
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
    }
}
