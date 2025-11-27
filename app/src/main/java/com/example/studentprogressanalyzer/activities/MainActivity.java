package com.example.studentprogressanalyzer.activities;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.fragments.DashboardFragment;
import com.example.studentprogressanalyzer.fragments.StudentsFragment;
import com.example.studentprogressanalyzer.fragments.AnalyticsFragment;
import com.example.studentprogressanalyzer.fragments.ProfileFragment;
import com.example.studentprogressanalyzer.utils.SessionManager;
import com.example.studentprogressanalyzer.utils.RoleManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private FloatingActionButton fabAddStudent;
    private FragmentManager fragmentManager;
    private SessionManager sessionManager;
    private RoleManager roleManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        roleManager = new RoleManager(this);
        fragmentManager = getSupportFragmentManager();

        // Get views
        bottomNav = findViewById(R.id.bottomNavigation);
        fabAddStudent = findViewById(R.id.fabAddStudent);

        // Set toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Dashboard");
        }

        // Load default fragment
        loadFragment(new DashboardFragment());

        // Bottom navigation item selected
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            String title = "";

            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                fragment = new DashboardFragment();
                title = "Dashboard";
                fabAddStudent.show();
            } else if (itemId == R.id.nav_students) {
                fragment = new StudentsFragment();
                title = "Students";
                fabAddStudent.show();
            } else if (itemId == R.id.nav_analytics) {
                fragment = new AnalyticsFragment();
                title = "Analytics";
                fabAddStudent.hide();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ProfileFragment();
                title = "Profile";
                fabAddStudent.hide();
            }

            if (fragment != null) {
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(title);
                }
                loadFragment(fragment);
                return true;
            }
            return false;
        });

        // FAB click - Context sensitive actions
        fabAddStudent.setOnClickListener(v -> {
            Fragment currentFragment = fragmentManager.findFragmentById(R.id.fragmentContainer);
            if (currentFragment instanceof StudentsFragment) {
                Intent intent = new Intent(MainActivity.this, AddStudentActivity.class);
                startActivity(intent);
            } else if (currentFragment instanceof DashboardFragment) {
                // Show options: Add Student or Schedule Test
                showAddOptions();
            }
        });

        // Handle back press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Fragment currentFragment = fragmentManager.findFragmentById(R.id.fragmentContainer);
                if (currentFragment instanceof StudentsFragment) {
                    StudentsFragment studentsFragment = (StudentsFragment) currentFragment;
                    if (!studentsFragment.currentLevel.equals("YEAR")) {
                        studentsFragment.navigateBack();
                        return;
                    }
                }
                
                if (bottomNav.getSelectedItemId() == R.id.nav_dashboard) {
                    finishAffinity();
                } else {
                    bottomNav.setSelectedItemId(R.id.nav_dashboard);
                }
            }
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh current fragment when returning
        Fragment currentFragment = fragmentManager.findFragmentById(R.id.fragmentContainer);
        if (currentFragment != null) {
            fragmentManager.beginTransaction()
                    .detach(currentFragment)
                    .attach(currentFragment)
                    .commit();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            sessionManager.logoutUser();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        } else if (id == R.id.action_add_dummy_data) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Add Dummy Data")
                .setMessage("This will add 10 students with random test scores and attendance. Continue?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    new Thread(() -> {
                        com.example.studentprogressanalyzer.utils.DummyDataGenerator.generateDummyData(MainActivity.this);
                        runOnUiThread(() -> {
                            android.widget.Toast.makeText(MainActivity.this, "Dummy data added successfully!", android.widget.Toast.LENGTH_LONG).show();
                            // Refresh current fragment
                            Fragment currentFragment = fragmentManager.findFragmentById(R.id.fragmentContainer);
                            if (currentFragment != null) {
                                fragmentManager.beginTransaction()
                                    .detach(currentFragment)
                                    .attach(currentFragment)
                                    .commit();
                            }
                        });
                    }).start();
                })
                .setNegativeButton("No", null)
                .show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    
    private void showAddOptions() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Add New")
               .setItems(new String[]{"Add Student", "Schedule Test"}, (dialog, which) -> {
                   if (which == 0) {
                       startActivity(new Intent(MainActivity.this, AddStudentActivity.class));
                   } else {
                       startActivity(new Intent(MainActivity.this, ScheduleTestActivity.class));
                   }
               })
               .show();
    }
}