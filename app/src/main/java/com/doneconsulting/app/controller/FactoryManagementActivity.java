
package com.doneconsulting.app.controller;

import android.content.Intent;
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
import com.doneconsulting.app.model.Factory;
import com.doneconsulting.app.repository.FactoryRepository;

import java.util.List;

public class FactoryManagementActivity extends AppCompatActivity {

    private Button btnAddFactory;
    private LinearLayout layoutFactoryList;
    private ProgressBar progressFactories;
    private FactoryRepository factoryRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_factory_management);

        btnAddFactory = findViewById(R.id.btnAddFactory);
        layoutFactoryList = findViewById(R.id.layoutFactoryList);
        progressFactories = findViewById(R.id.progressFactories);

        factoryRepository = new FactoryRepository();

        loadFactories();

        btnAddFactory.setOnClickListener(
                v -> showAddFactoryDialog()
        );
    }

    // =========================================
    // ADD FACTORY
    // =========================================

    private void showAddFactoryDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_factory, null);

        EditText editName =
                dialogView.findViewById(R.id.editFactoryName);

        EditText editAddress =
                dialogView.findViewById(R.id.editFactoryAddress);

        EditText editLatitude =
                dialogView.findViewById(R.id.editLatitude);

        EditText editLongitude =
                dialogView.findViewById(R.id.editLongitude);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Ajouter une usine")
                .setView(dialogView)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", null)
                .create();

        dialog.setOnShowListener(unused -> {

            Button saveButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            saveButton.setOnClickListener(v -> {

                Factory factory = readFactoryFromForm(
                        dialogView, null
                );

                if (factory == null) {
                    return;
                }

                saveButton.setEnabled(false);

                factoryRepository.addFactory(
                        factory,
                        new FactoryRepository.FactoryCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                Toast.makeText(
                                        FactoryManagementActivity.this,
                                        "Usine enregistrée !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                                loadFactories();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        FactoryManagementActivity.this,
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

    // =========================================
    // LOAD FACTORIES FROM FIRESTORE
    // =========================================

    private void loadFactories() {

        progressFactories.setVisibility(View.VISIBLE);

        factoryRepository.getFactories(
                new FactoryRepository.FactoryListCallback() {

                    @Override
                    public void onSuccess(List<Factory> factories) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        progressFactories.setVisibility(View.GONE);

                        layoutFactoryList.removeAllViews();

                        if (factories.isEmpty()) {

                            TextView emptyText = new TextView(
                                    FactoryManagementActivity.this
                            );

                            emptyText.setText(
                                    "Aucune usine enregistrée."
                            );
                            emptyText.setTextSize(16);

                            layoutFactoryList.addView(emptyText);
                            return;
                        }

                        for (Factory factory : factories) {

                            // Card for one factory
                            LinearLayout factoryCard = new LinearLayout(
                                    FactoryManagementActivity.this
                            );

                            factoryCard.setOrientation(
                                    LinearLayout.VERTICAL
                            );
                            factoryCard.setPadding(20, 20, 20, 20);

                            // Factory information
                            TextView factoryText = new TextView(
                                    FactoryManagementActivity.this
                            );

                            String status = factory.isActive()
                                    ? "Active"
                                    : "Inactive";

                            factoryText.setText(
                                    factory.getName() + "\n"
                                            + factory.getAddress() + "\n"
                                            + "Statut : " + status
                            );

                            factoryText.setTextSize(17);
                            factoryText.setPadding(0, 0, 0, 12);

                            factoryCard.addView(factoryText);

                            // First row of buttons
                            LinearLayout buttonLayout = new LinearLayout(
                                    FactoryManagementActivity.this
                            );

                            buttonLayout.setOrientation(
                                    LinearLayout.HORIZONTAL
                            );

                            // Edit button
                            Button btnEdit = new Button(
                                    FactoryManagementActivity.this
                            );

                            btnEdit.setText("Modifier");

                            // Activate / Deactivate button
                            Button btnToggle = new Button(
                                    FactoryManagementActivity.this
                            );

                            btnToggle.setText(
                                    factory.isActive()
                                            ? "Désactiver"
                                            : "Activer"
                            );

                            // Departments button
                            Button btnDepartments = new Button(
                                    FactoryManagementActivity.this
                            );

                            btnDepartments.setText("Départements");

                            // Edit factory listener
                            btnEdit.setOnClickListener(
                                    v -> showEditFactoryDialog(factory)
                            );

                            // Activate / deactivate listener
                            btnToggle.setOnClickListener(
                                    v -> showToggleFactoryDialog(factory)
                            );

                            // Open departments of selected factory
                            btnDepartments.setOnClickListener(v -> {

                                Intent intent = new Intent(
                                        FactoryManagementActivity.this,
                                        DepartmentManagementActivity.class
                                );

                                intent.putExtra(
                                        "factoryId",
                                        factory.getId()
                                );

                                intent.putExtra(
                                        "factoryName",
                                        factory.getName()
                                );

                                startActivity(intent);
                            });

                            // Add Modifier to first row
                            buttonLayout.addView(
                                    btnEdit,
                                    new LinearLayout.LayoutParams(
                                            0,
                                            LinearLayout.LayoutParams.WRAP_CONTENT,
                                            1
                                    )
                            );

                            // Add Activer/Désactiver to first row
                            buttonLayout.addView(
                                    btnToggle,
                                    new LinearLayout.LayoutParams(
                                            0,
                                            LinearLayout.LayoutParams.WRAP_CONTENT,
                                            1
                                    )
                            );

                            // Add first row to card ONCE
                            factoryCard.addView(buttonLayout);

                            // Add Departments button to card ONCE
                            factoryCard.addView(btnDepartments);

                            // Separator between factories
                            View separator = new View(
                                    FactoryManagementActivity.this
                            );

                            separator.setBackgroundColor(
                                    0xFFD1D5DB
                            );

                            LinearLayout.LayoutParams separatorParams =
                                    new LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            2
                                    );

                            separatorParams.setMargins(
                                    0, 16, 0, 16
                            );

                            // Add each View only once
                            layoutFactoryList.addView(factoryCard);

                            layoutFactoryList.addView(
                                    separator,
                                    separatorParams
                            );
                        }
                    }

                    @Override
                    public void onError(String message) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        progressFactories.setVisibility(View.GONE);

                        Toast.makeText(
                                FactoryManagementActivity.this,
                                "Erreur : " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // =========================================
    // EDIT FACTORY
    // =========================================

    private void showEditFactoryDialog(Factory factory) {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_factory, null);

        EditText editName =
                dialogView.findViewById(R.id.editFactoryName);

        EditText editAddress =
                dialogView.findViewById(R.id.editFactoryAddress);

        EditText editLatitude =
                dialogView.findViewById(R.id.editLatitude);

        EditText editLongitude =
                dialogView.findViewById(R.id.editLongitude);

        // Fill form with existing factory information
        editName.setText(factory.getName());
        editAddress.setText(factory.getAddress());

        editLatitude.setText(
                String.valueOf(factory.getLatitude())
        );

        editLongitude.setText(
                String.valueOf(factory.getLongitude())
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifier une usine")
                .setView(dialogView)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", null)
                .create();

        dialog.setOnShowListener(unused -> {

            Button saveButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            saveButton.setOnClickListener(v -> {

                Factory updatedFactory = readFactoryFromForm(
                        dialogView, factory
                );

                if (updatedFactory == null) {
                    return;
                }

                saveButton.setEnabled(false);

                factoryRepository.updateFactory(
                        updatedFactory,
                        new FactoryRepository.FactoryCallback() {

                            @Override
                            public void onSuccess() {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                Toast.makeText(
                                        FactoryManagementActivity.this,
                                        "Usine modifiée avec succès !",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                                loadFactories();
                            }

                            @Override
                            public void onError(String message) {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                saveButton.setEnabled(true);

                                Toast.makeText(
                                        FactoryManagementActivity.this,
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

    // =========================================
    // VALIDATE FACTORY FORM
    // Shared by ADD and EDIT
    // =========================================

    private Factory readFactoryFromForm(
            View dialogView,
            Factory existingFactory
    ) {

        EditText editName =
                dialogView.findViewById(R.id.editFactoryName);

        EditText editAddress =
                dialogView.findViewById(R.id.editFactoryAddress);

        EditText editLatitude =
                dialogView.findViewById(R.id.editLatitude);

        EditText editLongitude =
                dialogView.findViewById(R.id.editLongitude);

        String name = editName.getText().toString().trim();
        String address = editAddress.getText().toString().trim();

        String latitudeText =
                editLatitude.getText().toString().trim();

        String longitudeText =
                editLongitude.getText().toString().trim();

        if (name.isEmpty()) {
            editName.setError("Nom obligatoire");
            editName.requestFocus();
            return null;
        }

        if (address.isEmpty()) {
            editAddress.setError("Adresse obligatoire");
            editAddress.requestFocus();
            return null;
        }

        if (latitudeText.isEmpty()) {
            editLatitude.setError("Latitude obligatoire");
            editLatitude.requestFocus();
            return null;
        }

        if (longitudeText.isEmpty()) {
            editLongitude.setError("Longitude obligatoire");
            editLongitude.requestFocus();
            return null;
        }

        double latitude;
        double longitude;

        try {
            latitude = Double.parseDouble(latitudeText);
            longitude = Double.parseDouble(longitudeText);

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Coordonnées GPS invalides",
                    Toast.LENGTH_SHORT
            ).show();

            return null;
        }

        if (Double.isNaN(latitude)
                || Double.isInfinite(latitude)
                || latitude < -90 || latitude > 90) {

            editLatitude.setError(
                    "Latitude entre -90 et 90"
            );

            editLatitude.requestFocus();
            return null;
        }

        if (Double.isNaN(longitude)
                || Double.isInfinite(longitude)
                || longitude < -180 || longitude > 180) {

            editLongitude.setError(
                    "Longitude entre -180 et 180"
            );

            editLongitude.requestFocus();
            return null;
        }

        // Preserve ID and active status when editing
        String id = existingFactory == null
                ? ""
                : existingFactory.getId();

        boolean active = existingFactory == null
                || existingFactory.isActive();

        return new Factory(
                id,
                name,
                address,
                latitude,
                longitude,
                active
        );
    }

    // =========================================
    // ACTIVATE / DEACTIVATE FACTORY
    // =========================================

    private void showToggleFactoryDialog(Factory factory) {

        boolean newStatus = !factory.isActive();

        String action = newStatus
                ? "activer"
                : "désactiver";

        new AlertDialog.Builder(this)
                .setTitle(
                        newStatus
                                ? "Activer une usine"
                                : "Désactiver une usine"
                )
                .setMessage(
                        "Voulez-vous vraiment " + action
                                + " l'usine « "
                                + factory.getName()
                                + " » ?"
                )
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Confirmer", (dialog, which) -> {

                    Factory updatedFactory = new Factory(
                            factory.getId(),
                            factory.getName(),
                            factory.getAddress(),
                            factory.getLatitude(),
                            factory.getLongitude(),
                            newStatus
                    );

                    factoryRepository.updateFactory(
                            updatedFactory,
                            new FactoryRepository.FactoryCallback() {

                                @Override
                                public void onSuccess() {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    Toast.makeText(
                                            FactoryManagementActivity.this,
                                            newStatus
                                                    ? "Usine activée !"
                                                    : "Usine désactivée !",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadFactories();
                                }

                                @Override
                                public void onError(String message) {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    Toast.makeText(
                                            FactoryManagementActivity.this,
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
