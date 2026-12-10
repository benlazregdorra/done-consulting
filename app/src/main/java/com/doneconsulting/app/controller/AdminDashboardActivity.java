
package com.doneconsulting.app.controller;

import com.doneconsulting.app.controller.FactoryManagementActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.doneconsulting.app.MainActivity;
import com.doneconsulting.app.AuthRepository;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Java-based View
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 100, 50, 40);

        TextView title = new TextView(this);
        title.setText("DoneConsulting");
        title.setTextSize(28);

        TextView welcome = new TextView(this);
        welcome.setText("Welcome, Administrator!");
        welcome.setTextSize(20);


        Button btnFactoryManagement = new Button(this);
        btnFactoryManagement.setText("Factory Management");

        btnFactoryManagement.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    FactoryManagementActivity.class
            );

            startActivity(intent);
        });
        Button btnUserManagement = new Button(this);
        btnUserManagement.setText("User Management");
        btnUserManagement.setEnabled(false);

        Button btnQualityReports = new Button(this);
        btnQualityReports.setText("Quality Reports");
        btnQualityReports.setEnabled(false);


        Button logoutButton = new Button(this);
        logoutButton.setText("LOGOUT");

        layout.addView(title);
        layout.addView(welcome);
        layout.addView(btnFactoryManagement);
        layout.addView(btnUserManagement);
        layout.addView(btnQualityReports);
        layout.addView(logoutButton);

        setContentView(layout);

        logoutButton.setOnClickListener(v -> {
            new AuthRepository().logout();

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    MainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}
