
package com.doneconsulting.app;
import com.doneconsulting.app.controller.AdminGeneralDashboardActivity;
import com.doneconsulting.app.controller.RHDashboardActivity;
import com.doneconsulting.app.controller.GouvernanteDashboardActivity;
import com.doneconsulting.app.controller.SupervisorDashboardActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.doneconsulting.app.controller.AdminDashboardActivity;
import com.doneconsulting.app.utils.Roles;

public class MainActivity extends AppCompatActivity {

    private EditText editEmail;
    private EditText editPassword;
    private Button btnLogin;

    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);

        authRepository = new AuthRepository();

        btnLogin.setOnClickListener(v -> validateLogin());
    }

    private void validateLogin() {

        String email = editEmail.getText()
                .toString().trim();

        String password = editPassword.getText()
                .toString();

        if (email.isEmpty()) {
            editEmail.setError("Email is required");
            editEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {
            editEmail.setError("Invalid email");
            editEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            editPassword.setError("Password is required");
            editPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("CONNECTING...");

        authRepository.login(
                email,
                password,
                new AuthRepository.LoginCallback() {


                    @Override
                    public void onSuccess(String name, String role) {

                        if (isFinishing() || isDestroyed()) return;

                        btnLogin.setEnabled(true);
                        btnLogin.setText("LOGIN");

                        if (Roles.ADMIN.equals(role)) {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Welcome, " + name,
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    AdminDashboardActivity.class
                            );

                            startActivity(intent);
                            finish();

                        } else if (Roles.SUPERVISOR.equals(role)) {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Welcome, " + name,
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    SupervisorDashboardActivity.class
                            );

                            startActivity(intent);
                            finish();

                        } else if (Roles.GOUVERNANTE.equals(role)) {

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    GouvernanteDashboardActivity.class
                            );

                            startActivity(intent);
                            finish();
                        }else if (Roles.RH.equals(role)) {

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    RHDashboardActivity.class
                            );

                            startActivity(intent);
                            finish();
                        }else if (Roles.ADMIN_GENERAL.equals(role)) {

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    AdminGeneralDashboardActivity.class
                            );

                            startActivity(intent);
                            finish();
                        }else {

                            authRepository.logout();

                            Toast.makeText(
                                    MainActivity.this,
                                    "Dashboard for " + role +
                                            " is not implemented yet.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }


                    @Override
                    public void onError(String message) {

                        if (isFinishing() || isDestroyed()) return;

                        btnLogin.setEnabled(true);
                        btnLogin.setText("LOGIN");

                        Toast.makeText(
                                MainActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
