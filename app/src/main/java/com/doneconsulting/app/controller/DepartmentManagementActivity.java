
package com.doneconsulting.app.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.doneconsulting.app.R;
import com.doneconsulting.app.model.Department;
import com.doneconsulting.app.repository.DepartmentRepository;

import java.util.List;
import android.content.Intent;

public class DepartmentManagementActivity extends AppCompatActivity {

    private TextView textFactoryName;
    private Button btnAddDepartment;
    private LinearLayout layoutDepartmentList;
    private ProgressBar progressDepartments;

    private DepartmentRepository departmentRepository;

    private String factoryId;
    private String factoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_department_management);

        // Connect XML components
        textFactoryName = findViewById(R.id.textFactoryName);
        btnAddDepartment = findViewById(R.id.btnAddDepartment);
        layoutDepartmentList = findViewById(R.id.layoutDepartmentList);
        progressDepartments = findViewById(R.id.progressDepartments);

        // Get the selected factory from the Intent
        factoryId = getIntent().getStringExtra("factoryId");
        factoryName = getIntent().getStringExtra("factoryName");

        // Check that a factory was selected
        if (factoryId == null || factoryId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Aucune usine sélectionnée",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Show factory name
        textFactoryName.setText(
                "Usine : " + (factoryName == null ? factoryId : factoryName)
        );

        departmentRepository = new DepartmentRepository();

        // Enable department creation
        btnAddDepartment.setEnabled(true);

// Open the form when the button is clicked
        btnAddDepartment.setOnClickListener(
                v -> showAddDepartmentDialog()
        );

        // Load departments from Firebase
        loadDepartments();
    }

    private void loadDepartments() {

        progressDepartments.setVisibility(View.VISIBLE);

        departmentRepository.getDepartmentsByFactory(
                factoryId,
                new DepartmentRepository.DepartmentListCallback() {

                    @Override
                    public void onSuccess(List<Department> departments) {

                        if (isFinishing() || isDestroyed()) return;

                        progressDepartments.setVisibility(View.GONE);
                        layoutDepartmentList.removeAllViews();

                        if (departments.isEmpty()) {

                            TextView emptyText =
                                    new TextView(
                                            DepartmentManagementActivity.this
                                    );

                            emptyText.setText(
                                    "Aucun département enregistré."
                            );

                            emptyText.setTextSize(16);
                            layoutDepartmentList.addView(emptyText);
                            return;
                        }

                        for (Department department : departments) {

                            // Container for one department
                            LinearLayout departmentCard = new LinearLayout(
                                    DepartmentManagementActivity.this
                            );

                            departmentCard.setOrientation(LinearLayout.VERTICAL);
                            departmentCard.setPadding(20, 20, 20, 20);

                            // Department information
                            TextView departmentText = new TextView(
                                    DepartmentManagementActivity.this
                            );

                            String status = department.isActive()
                                    ? "Actif"
                                    : "Inactif";

                            String description = department.getDescription() == null
                                    ? ""
                                    : department.getDescription();

                            departmentText.setText(
                                    department.getName()
                                            + "\n"
                                            + description
                                            + "\nStatut : " + status
                            );

                            departmentText.setTextSize(17);
                            departmentCard.addView(departmentText);

                            // Button row
                            LinearLayout buttonLayout = new LinearLayout(
                                    DepartmentManagementActivity.this
                            );

                            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

                            // Edit button
                            Button btnEdit = new Button(
                                    DepartmentManagementActivity.this
                            );

                            btnEdit.setText("Modifier");

                            // Activate/deactivate button
                            Button btnToggle = new Button(
                                    DepartmentManagementActivity.this
                            );
                            // Create the Zones button
                            Button btnZones = new Button(
                                    DepartmentManagementActivity.this
                            );

                            btnZones.setText("Zones");

                            btnZones.setOnClickListener(v -> {

                                Intent intent = new Intent(
                                        DepartmentManagementActivity.this,
                                        ZoneManagementActivity.class
                                );

                                // Pass the selected department information
                                intent.putExtra("departmentId", department.getId());
                                intent.putExtra("departmentName", department.getName());

                                startActivity(intent);
                            });


                            btnToggle.setText(
                                    department.isActive() ? "Désactiver" : "Activer"
                            );
                            // Zones button


                            btnZones.setText("Zones");

                            // Temporary listeners
                            btnEdit.setOnClickListener(v -> {
                                showEditDepartmentDialog(department);
                            });

                            btnToggle.setOnClickListener(
                                    v -> showToggleDepartmentDialog(department)
                            );

                            buttonLayout.addView(
                                    btnEdit,
                                    new LinearLayout.LayoutParams(0, -2, 1)
                            );

                            buttonLayout.addView(
                                    btnToggle,
                                    new LinearLayout.LayoutParams(0, -2, 1)
                            );

                            // Add button row only once
                            departmentCard.addView(buttonLayout);

                            // Second row: Zones
                            departmentCard.addView(btnZones);



                            // Separator
                            View separator = new View(
                                    DepartmentManagementActivity.this
                            );

                            separator.setBackgroundColor(0xFFD1D5DB);

                            LinearLayout.LayoutParams separatorParams =
                                    new LinearLayout.LayoutParams(-1, 2);

                            separatorParams.setMargins(0, 16, 0, 16);

                            // Add each view only once
                            layoutDepartmentList.addView(departmentCard);
                            layoutDepartmentList.addView(separator, separatorParams);
                        } // End for loop
                    } // End onSuccess()

                    @Override
                    public void onError(String message) {

                        if (isFinishing() || isDestroyed()) return;

                        progressDepartments.setVisibility(View.GONE);

                        Toast.makeText(
                                DepartmentManagementActivity.this,
                                "Erreur : " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

    }

    private void showAddDepartmentDialog() {

        // Load the XML form
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_department, null);

        EditText editName =
                dialogView.findViewById(R.id.editDepartmentName);

        EditText editDescription =
                dialogView.findViewById(R.id.editDepartmentDescription);

        // Create the dialog
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Ajouter un département")
                .setView(dialogView)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", null)
                .create();

        dialog.setOnShowListener(unused -> {

            Button saveButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            saveButton.setOnClickListener(v -> {

                String name = editName.getText()
                        .toString().trim();

                String description = editDescription.getText()
                        .toString().trim();

                // Validate the department name
                if (name.isEmpty()) {

                    editName.setError(
                            "Nom du département obligatoire"
                    );

                    editName.requestFocus();
                    return;
                }

                // Create department linked to selected factory
                Department department = new Department(
                        "",
                        factoryId,
                        name,
                        description,
                        true
                );

                // Prevent duplicate clicks while saving
                saveButton.setEnabled(false);

                // Save department to Firestore
                departmentRepository.addDepartment(
                        department,
                        new DepartmentRepository.DepartmentCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                Toast.makeText(
                                        DepartmentManagementActivity.this,
                                        "Département enregistré !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();

                                // Refresh department list
                                loadDepartments();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        DepartmentManagementActivity.this,
                                        "Erreur : " + message,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }


                );
            });
        });

        dialog.show();
    }

    private void showEditDepartmentDialog(Department department) {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_department, null);

        EditText editName =
                dialogView.findViewById(R.id.editDepartmentName);

        EditText editDescription =
                dialogView.findViewById(R.id.editDepartmentDescription);

        // Display existing department information
        editName.setText(department.getName());

        editDescription.setText(
                department.getDescription() == null
                        ? ""
                        : department.getDescription()
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifier un département")
                .setView(dialogView)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", null)
                .create();

        dialog.setOnShowListener(unused -> {

            Button saveButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            saveButton.setOnClickListener(v -> {

                String name = editName.getText()
                        .toString().trim();

                String description = editDescription.getText()
                        .toString().trim();

                if (name.isEmpty()) {
                    editName.setError("Nom obligatoire");
                    editName.requestFocus();
                    return;
                }

                Department updatedDepartment = new Department(
                        department.getId(),
                        department.getFactoryId(),
                        name,
                        description,
                        department.isActive()
                );

                saveButton.setEnabled(false);

                departmentRepository.updateDepartment(
                        updatedDepartment,
                        new DepartmentRepository.DepartmentCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) return;

                                Toast.makeText(
                                        DepartmentManagementActivity.this,
                                        "Département modifié !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                                loadDepartments();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) return;

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        DepartmentManagementActivity.this,
                                        "Erreur : " + message,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
            });
        });

        dialog.show();
    }


    private void showToggleDepartmentDialog(Department department) {

        // Reverse the current status
        boolean newStatus = !department.isActive();

        String action = newStatus ? "activer" : "désactiver";

        // Ask the Administrator for confirmation
        new AlertDialog.Builder(this)
                .setTitle(
                        newStatus
                                ? "Activer un département"
                                : "Désactiver un département"
                )
                .setMessage(
                        "Voulez-vous vraiment " + action
                                + " le département « "
                                + department.getName()
                                + " » ?"
                )
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Confirmer", (dialog, which) -> {

                    // Preserve the existing department information
                    Department updatedDepartment = new Department(
                            department.getId(),
                            department.getFactoryId(),
                            department.getName(),
                            department.getDescription(),
                            newStatus
                    );

                    // Update the existing Firestore document
                    departmentRepository.updateDepartment(
                            updatedDepartment,
                            new DepartmentRepository.DepartmentCallback() {

                                @Override
                                public void onSuccess() {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    Toast.makeText(
                                            DepartmentManagementActivity.this,
                                            newStatus
                                                    ? "Département activé !"
                                                    : "Département désactivé !",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    // Refresh department list
                                    loadDepartments();
                                }

                                @Override
                                public void onError(String message) {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    Toast.makeText(
                                            DepartmentManagementActivity.this,
                                            "Erreur : " + message,
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                    );
                })
                .show();
    }

}
