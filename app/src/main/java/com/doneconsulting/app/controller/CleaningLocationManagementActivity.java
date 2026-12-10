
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
import com.doneconsulting.app.model.CleaningLocation;
import com.doneconsulting.app.repository.CleaningLocationRepository;

import java.util.List;

import android.view.LayoutInflater;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
public class CleaningLocationManagementActivity
        extends AppCompatActivity {

    private TextView textZoneName;
    private Button btnAddLocation;
    private LinearLayout layoutLocationList;
    private ProgressBar progressLocations;

    private CleaningLocationRepository locationRepository;

    private String zoneId;
    private String zoneName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect Java to the XML layout
        setContentView(R.layout.activity_cleaning_location_management);

        // Connect XML components
        textZoneName = findViewById(R.id.textZoneName);
        btnAddLocation = findViewById(R.id.btnAddLocation);
        layoutLocationList = findViewById(R.id.layoutLocationList);
        progressLocations = findViewById(R.id.progressLocations);

        // Receive the selected zone
        zoneId = getIntent().getStringExtra("zoneId");
        zoneName = getIntent().getStringExtra("zoneName");

        // Verify the zone ID
        if (zoneId == null || zoneId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Aucune zone sélectionnée",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Display the selected zone name
        textZoneName.setText(
                "Zone : " +
                        (zoneName == null ? zoneId : zoneName)
        );

        // Initialize Firebase repository
        locationRepository = new CleaningLocationRepository();

        // Enable the Add Location button
        btnAddLocation.setEnabled(true);

// Open the form when clicked
        btnAddLocation.setOnClickListener(
                v -> showAddLocationDialog()
        );

        // Retrieve locations from Firestore
        loadLocations();
    }

    private void loadLocations() {

        progressLocations.setVisibility(View.VISIBLE);

        locationRepository.getLocationsByZone(
                zoneId,
                new CleaningLocationRepository.LocationListCallback() {

                    @Override
                    public void onSuccess(
                            List<CleaningLocation> locations) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        progressLocations.setVisibility(View.GONE);
                        layoutLocationList.removeAllViews();

                        if (locations.isEmpty()) {

                            TextView emptyText = new TextView(
                                    CleaningLocationManagementActivity.this
                            );

                            emptyText.setText(
                                    "Aucun emplacement enregistré."
                            );
                            emptyText.setTextSize(16);

                            layoutLocationList.addView(emptyText);
                            return;
                        }


                        for (CleaningLocation location : locations) {

                            // Container for one cleaning location
                            LinearLayout locationCard = new LinearLayout(
                                    CleaningLocationManagementActivity.this
                            );

                            locationCard.setOrientation(LinearLayout.VERTICAL);
                            locationCard.setPadding(20, 20, 20, 20);

                            // Location information
                            TextView locationText = new TextView(
                                    CleaningLocationManagementActivity.this
                            );

                            String status = location.isActive()
                                    ? "Actif"
                                    : "Inactif";

                            String description = location.getDescription() == null
                                    ? ""
                                    : location.getDescription();

                            locationText.setText(
                                    location.getName()
                                            + "\n"
                                            + description
                                            + "\nStatut : " + status
                            );

                            locationText.setTextSize(17);

                            locationCard.addView(locationText);

                            // Container for buttons
                            LinearLayout buttonLayout = new LinearLayout(
                                    CleaningLocationManagementActivity.this
                            );

                            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

                            // Edit button
                            Button btnEdit = new Button(
                                    CleaningLocationManagementActivity.this
                            );

                            btnEdit.setText("Modifier");

                            // Activate / Deactivate button
                            Button btnToggle = new Button(
                                    CleaningLocationManagementActivity.this
                            );

                            btnToggle.setText(
                                    location.isActive() ? "Désactiver" : "Activer"
                            );

                            // Temporary click listeners
                            btnEdit.setOnClickListener(v -> {
                                showEditLocationDialog(location);
                            });

                            btnToggle.setOnClickListener(
                                    v -> showToggleLocationDialog(location)
                            );

                            // First button
                            buttonLayout.addView(
                                    btnEdit,
                                    new LinearLayout.LayoutParams(0, -2, 1)
                            );

                            // Second button
                            buttonLayout.addView(
                                    btnToggle,
                                    new LinearLayout.LayoutParams(0, -2, 1)
                            );

                            // Add button row only once
                            locationCard.addView(buttonLayout);

                            // Separator
                            View separator = new View(
                                    CleaningLocationManagementActivity.this
                            );

                            separator.setBackgroundColor(0xFFD1D5DB);

                            LinearLayout.LayoutParams separatorParams =
                                    new LinearLayout.LayoutParams(-1, 2);

                            separatorParams.setMargins(0, 16, 0, 16);

                            // Add each View only once
                            layoutLocationList.addView(locationCard);
                            layoutLocationList.addView(separator, separatorParams);
                        }

                    }

                    @Override
                    public void onError(String message) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        progressLocations.setVisibility(View.GONE);

                        Toast.makeText(
                                CleaningLocationManagementActivity.this,
                                "Erreur : " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void showAddLocationDialog() {

        // Load the XML form
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_location, null);

        // Connect the input fields
        EditText editName =
                dialogView.findViewById(R.id.editLocationName);

        EditText editDescription =
                dialogView.findViewById(R.id.editLocationDescription);

        // Create the dialog
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Ajouter un emplacement")
                .setView(dialogView)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", null)
                .create();

        dialog.setOnShowListener(unused -> {

            Button saveButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            saveButton.setOnClickListener(v -> {

                // Read the form
                String name = editName.getText()
                        .toString().trim();

                String description = editDescription.getText()
                        .toString().trim();

                // Validate the required field
                if (name.isEmpty()) {

                    editName.setError(
                            "Nom de l'emplacement obligatoire"
                    );

                    editName.requestFocus();
                    return;
                }

                // Create a location linked to the selected zone
                CleaningLocation location = new CleaningLocation(
                        "",
                        zoneId,
                        name,
                        description,
                        true
                );

                // Prevent duplicate submissions
                saveButton.setEnabled(false);

                // Save to Firebase through the Repository
                locationRepository.addLocation(
                        location,
                        new CleaningLocationRepository.LocationCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                Toast.makeText(
                                        CleaningLocationManagementActivity.this,
                                        "Emplacement enregistré !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();

                                // Refresh the list
                                loadLocations();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        CleaningLocationManagementActivity.this,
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

    private void showEditLocationDialog(CleaningLocation location) {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_location, null);

        EditText editName =
                dialogView.findViewById(R.id.editLocationName);

        EditText editDescription =
                dialogView.findViewById(R.id.editLocationDescription);

        editName.setText(location.getName());

        editDescription.setText(
                location.getDescription() == null
                        ? ""
                        : location.getDescription()
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifier un emplacement")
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

                CleaningLocation updatedLocation = new CleaningLocation(
                        location.getId(),
                        location.getZoneId(),
                        name,
                        description,
                        location.isActive()
                );

                saveButton.setEnabled(false);

                locationRepository.updateLocation(
                        updatedLocation,
                        new CleaningLocationRepository.LocationCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) return;

                                Toast.makeText(
                                        CleaningLocationManagementActivity.this,
                                        "Emplacement modifié !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                                loadLocations();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) return;

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        CleaningLocationManagementActivity.this,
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

    private void showToggleLocationDialog(CleaningLocation location) {

        boolean newStatus = !location.isActive();

        new AlertDialog.Builder(this)
                .setTitle(newStatus
                        ? "Activer un emplacement"
                        : "Désactiver un emplacement")
                .setMessage("Confirmer le changement de statut de « "
                        + location.getName() + " » ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Confirmer", (dialog, which) -> {

                    CleaningLocation updatedLocation =
                            new CleaningLocation(
                                    location.getId(),
                                    location.getZoneId(),
                                    location.getName(),
                                    location.getDescription(),
                                    newStatus
                            );

                    locationRepository.updateLocation(
                            updatedLocation,
                            new CleaningLocationRepository.LocationCallback() {

                                @Override
                                public void onSuccess() {

                                    if (isFinishing() || isDestroyed()) return;

                                    Toast.makeText(
                                            CleaningLocationManagementActivity.this,
                                            newStatus
                                                    ? "Emplacement activé !"
                                                    : "Emplacement désactivé !",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadLocations();
                                }

                                @Override
                                public void onError(String message) {

                                    if (isFinishing() || isDestroyed()) return;

                                    Toast.makeText(
                                            CleaningLocationManagementActivity.this,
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
