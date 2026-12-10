
package com.doneconsulting.app.controller;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.doneconsulting.app.R;
import com.doneconsulting.app.model.Zone;
import com.doneconsulting.app.repository.ZoneRepository;

import java.util.List;

import android.view.LayoutInflater;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;

import android.content.Intent;
public class ZoneManagementActivity extends AppCompatActivity {

    private TextView textDepartmentName;
    private Button btnAddZone;
    private LinearLayout layoutZoneList;
    private ProgressBar progressZones;

    private ZoneRepository zoneRepository;

    private String departmentId;
    private String departmentName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect the Activity with its XML layout
        setContentView(R.layout.activity_zone_management);

        // Find the XML components
        textDepartmentName = findViewById(R.id.textDepartmentName);
        btnAddZone = findViewById(R.id.btnAddZone);
        layoutZoneList = findViewById(R.id.layoutZoneList);
        progressZones = findViewById(R.id.progressZones);

        // Receive the selected department
        departmentId = getIntent().getStringExtra("departmentId");
        departmentName = getIntent().getStringExtra("departmentName");

        // Verify that a department was selected
        if (departmentId == null || departmentId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Aucun département sélectionné",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Display selected department name
        textDepartmentName.setText(
                "Département : " +
                        (departmentName == null ? departmentId : departmentName)
        );

        zoneRepository = new ZoneRepository();

        // Add Zone form will be implemented later
        btnAddZone.setEnabled(true);

        btnAddZone.setOnClickListener(v -> showAddZoneDialog());

        // Retrieve zones from Firestore
        loadZones();
    }

    private void loadZones() {

        progressZones.setVisibility(View.VISIBLE);

        zoneRepository.getZonesByDepartment(
                departmentId,
                new ZoneRepository.ZoneListCallback() {

                    @Override
                    public void onSuccess(List<Zone> zones) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        progressZones.setVisibility(View.GONE);
                        layoutZoneList.removeAllViews();

                        if (zones.isEmpty()) {

                            TextView emptyText = new TextView(
                                    ZoneManagementActivity.this
                            );

                            emptyText.setText(
                                    "Aucune zone enregistrée."
                            );

                            emptyText.setTextSize(16);
                            layoutZoneList.addView(emptyText);
                            return;
                        }


                        for (Zone zone : zones) {

                            // Container for one zone
                            LinearLayout zoneCard = new LinearLayout(
                                    ZoneManagementActivity.this
                            );

                            zoneCard.setOrientation(LinearLayout.VERTICAL);
                            zoneCard.setPadding(20, 20, 20, 20);

                            // Zone information
                            TextView zoneText = new TextView(
                                    ZoneManagementActivity.this
                            );

                            String status = zone.isActive()
                                    ? "Active" : "Inactive";

                            String description = zone.getDescription() == null
                                    ? "" : zone.getDescription();

                            zoneText.setText(
                                    zone.getName()
                                            + "\n"
                                            + description
                                            + "\nStatut : " + status
                            );

                            zoneText.setTextSize(17);
                            zoneCard.addView(zoneText);

                            // Button row
                            LinearLayout buttonLayout = new LinearLayout(
                                    ZoneManagementActivity.this
                            );

                            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

                            // Edit button
                            Button btnEdit = new Button(
                                    ZoneManagementActivity.this
                            );
                            btnEdit.setText("Modifier");

                            // Activate/deactivate button
                            Button btnToggle = new Button(
                                    ZoneManagementActivity.this
                            );
                            btnToggle.setText(
                                    zone.isActive() ? "Désactiver" : "Activer"
                            );
                            // Create the Emplacements button
                            Button btnLocations = new Button(
                                    ZoneManagementActivity.this
                            );

                            btnLocations.setText("Emplacements");

                            // Temporary listeners
                            btnEdit.setOnClickListener(
                                    v -> showEditZoneDialog(zone)
                            );

                            btnToggle.setOnClickListener(
                                    v -> showToggleZoneDialog(zone)
                            );

                            btnLocations.setOnClickListener(v -> {

                                Intent intent = new Intent(
                                        ZoneManagementActivity.this,
                                        CleaningLocationManagementActivity.class
                                );

                                // Send the selected zone's information
                                intent.putExtra("zoneId", zone.getId());
                                intent.putExtra("zoneName", zone.getName());

                                startActivity(intent);
                            });


                            // Add buttons to their row
                            buttonLayout.addView(
                                    btnEdit,
                                    new LinearLayout.LayoutParams(0, -2, 1)
                            );

                            buttonLayout.addView(
                                    btnToggle,
                                    new LinearLayout.LayoutParams(0, -2, 1)
                            );

                            // Add button row to zone card ONCE
                            zoneCard.addView(buttonLayout);

                            zoneCard.addView(btnLocations);
                            // Separator between zones
                            View separator = new View(
                                    ZoneManagementActivity.this
                            );
                            separator.setBackgroundColor(0xFFD1D5DB);

                            LinearLayout.LayoutParams separatorParams =
                                    new LinearLayout.LayoutParams(-1, 2);

                            separatorParams.setMargins(0, 16, 0, 16);

                            // Add zone card and separator ONCE
                            layoutZoneList.addView(zoneCard);
                            layoutZoneList.addView(separator, separatorParams);
                        }

                    }

                    @Override
                    public void onError(String message) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        progressZones.setVisibility(View.GONE);

                        Toast.makeText(
                                ZoneManagementActivity.this,
                                "Erreur : " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void showAddZoneDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_zone, null);

        EditText editName =
                dialogView.findViewById(R.id.editZoneName);

        EditText editDescription =
                dialogView.findViewById(R.id.editZoneDescription);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Ajouter une zone")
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
                    editName.setError("Nom de la zone obligatoire");
                    editName.requestFocus();
                    return;
                }

                // Create a zone linked to the selected department
                Zone zone = new Zone(
                        "",
                        departmentId,
                        name,
                        description,
                        true
                );

                saveButton.setEnabled(false);

                zoneRepository.addZone(
                        zone,
                        new ZoneRepository.ZoneCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                Toast.makeText(
                                        ZoneManagementActivity.this,
                                        "Zone enregistrée !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                                loadZones();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        ZoneManagementActivity.this,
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

    private void showEditZoneDialog(Zone zone) {

        // Reuse the existing zone form
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_zone, null);

        EditText editName =
                dialogView.findViewById(R.id.editZoneName);

        EditText editDescription =
                dialogView.findViewById(R.id.editZoneDescription);

        // Fill the form with the existing zone information
        editName.setText(zone.getName());

        editDescription.setText(
                zone.getDescription() == null
                        ? ""
                        : zone.getDescription()
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifier une zone")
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

                // Validate zone name
                if (name.isEmpty()) {
                    editName.setError("Nom de la zone obligatoire");
                    editName.requestFocus();
                    return;
                }

                // Preserve ID, parent department and active status
                Zone updatedZone = new Zone(
                        zone.getId(),
                        zone.getDepartmentId(),
                        name,
                        description,
                        zone.isActive()
                );

                saveButton.setEnabled(false);

                zoneRepository.updateZone(
                        updatedZone,
                        new ZoneRepository.ZoneCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                Toast.makeText(
                                        ZoneManagementActivity.this,
                                        "Zone modifiée avec succès !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                                loadZones();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        ZoneManagementActivity.this,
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

    private void showToggleZoneDialog(Zone zone) {

        // Reverse the current zone status
        boolean newStatus = !zone.isActive();

        String action = newStatus ? "activer" : "désactiver";

        new AlertDialog.Builder(this)
                .setTitle(
                        newStatus
                                ? "Activer une zone"
                                : "Désactiver une zone"
                )
                .setMessage(
                        "Voulez-vous vraiment " + action
                                + " la zone « "
                                + zone.getName()
                                + " » ?"
                )
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Confirmer", (dialog, which) -> {

                    // Preserve existing zone information
                    Zone updatedZone = new Zone(
                            zone.getId(),
                            zone.getDepartmentId(),
                            zone.getName(),
                            zone.getDescription(),
                            newStatus
                    );

                    // Update the existing Firestore document
                    zoneRepository.updateZone(
                            updatedZone,
                            new ZoneRepository.ZoneCallback() {

                                @Override
                                public void onSuccess() {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    Toast.makeText(
                                            ZoneManagementActivity.this,
                                            newStatus
                                                    ? "Zone activée !"
                                                    : "Zone désactivée !",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadZones();
                                }

                                @Override
                                public void onError(String message) {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    Toast.makeText(
                                            ZoneManagementActivity.this,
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
