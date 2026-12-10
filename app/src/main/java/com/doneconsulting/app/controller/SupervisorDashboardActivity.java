
package com.doneconsulting.app.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.doneconsulting.app.MainActivity;
import com.doneconsulting.app.R;
import com.doneconsulting.app.AuthRepository;

public class SupervisorDashboardActivity extends AppCompatActivity {

    private Button btnLogout;
    private Button btnInspection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_supervisor_dashboard);

        // Connect buttons
        btnLogout = findViewById(R.id.btnLogout);
        btnInspection = findViewById(R.id.btnInspections);

        // Open Inspection screen
        btnInspection.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SupervisorDashboardActivity.this,
                    SupervisorInspectionActivity.class
            );

            startActivity(intent);
        });

        // Logout
        btnLogout.setOnClickListener(v -> logout());
    }

    private void logout() {

        new AuthRepository().logout();

        Intent intent = new Intent(
                SupervisorDashboardActivity.this,
                MainActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
