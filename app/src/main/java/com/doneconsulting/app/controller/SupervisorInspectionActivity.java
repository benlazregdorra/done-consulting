
package com.doneconsulting.app.controller;

import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.doneconsulting.app.model.CleaningLocation;
import com.doneconsulting.app.model.Inspection;
import com.doneconsulting.app.repository.InspectionRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class SupervisorInspectionActivity
        extends AppCompatActivity {

    private LinearLayout container;
    private final RadioGroup[] criteriaGroups =
            new RadioGroup[4];

    private final String[] criteriaNames = {
            "Sol", "Vitres", "Poubelle", "Poussière"
    };

    private String selectedLocationId;
    private EditText editComment;
    private Button saveButton;

    private final InspectionRepository repository =
            new InspectionRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(30, 30, 30, 30);

        scrollView.addView(container);
        setContentView(scrollView);

        showLocations();
    }

    private void showLocations() {

        container.removeAllViews();

        addTitle("Sélectionner un emplacement");

        FirebaseFirestore.getInstance()
                .collection("cleaning_locations")
                .whereEqualTo("active", true)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.isEmpty()) {
                        addTitle("Aucun emplacement actif");
                        return;
                    }

                    for (DocumentSnapshot document : snapshot.getDocuments()) {

                        CleaningLocation location =
                                document.toObject(
                                        CleaningLocation.class
                                );

                        if (location == null) continue;

                        Button button = new Button(this);
                        button.setText(location.getName());

                        button.setOnClickListener(v -> {
                            selectedLocationId = document.getId();
                            showInspectionForm(location.getName());
                        });

                        container.addView(button);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erreur : " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void showInspectionForm(String locationName) {

        container.removeAllViews();

        addTitle("Inspection : " + locationName);

        for (int i = 0; i < criteriaNames.length; i++) {

            TextView label = new TextView(this);
            label.setText(criteriaNames[i]);
            label.setTextSize(19);
            label.setPadding(0, 20, 0, 8);

            container.addView(label);

            RadioGroup group = new RadioGroup(this);
            group.setOrientation(RadioGroup.HORIZONTAL);

            String[] values = {"VERT", "JAUNE", "ROUGE"};

            for (String value : values) {

                RadioButton radio = new RadioButton(this);
                radio.setId(View.generateViewId());
                radio.setText(value);
                radio.setTag(value);
                group.addView(radio);
            }

            criteriaGroups[i] = group;
            container.addView(group);
        }

        editComment = new EditText(this);
        editComment.setHint("Commentaire");
        editComment.setMinLines(2);

        container.addView(editComment);

        saveButton = new Button(this);
        saveButton.setText("Enregistrer l'inspection");
        saveButton.setOnClickListener(v -> saveInspection());

        container.addView(saveButton);

        Button backButton = new Button(this);
        backButton.setText("Retour aux emplacements");
        backButton.setOnClickListener(v -> showLocations());

        container.addView(backButton);
    }

    private String getSelectedValue(RadioGroup group) {

        int selectedId = group.getCheckedRadioButtonId();

        if (selectedId == -1) return null;

        RadioButton selected =
                group.findViewById(selectedId);

        return (String) selected.getTag();
    }

    private void saveInspection() {

        String[] values = new String[4];

        for (int i = 0; i < 4; i++) {

            values[i] = getSelectedValue(criteriaGroups[i]);

            if (values[i] == null) {
                Toast.makeText(
                        this,
                        "Évaluez les quatre critères",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
        }

        String status = "CONFORME";

        for (String value : values) {
            if (value.equals("JAUNE")) {
                status = "A_SURVEILLER";
            }
        }

        for (String value : values) {
            if (value.equals("ROUGE")) {
                status = "NON_CONFORME";
                break;
            }
        }

        String comment =
                editComment.getText().toString().trim();

        if (status.equals("NON_CONFORME")
                && comment.isEmpty()) {

            editComment.setError(
                    "Commentaire obligatoire pour une non-conformité"
            );
            return;
        }

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this,
                    "Utilisateur non connecté",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String supervisorId =
                FirebaseAuth.getInstance()
                        .getCurrentUser().getUid();

        Inspection inspection = new Inspection(
                "",
                selectedLocationId,
                supervisorId,
                values[0],
                values[1],
                values[2],
                values[3],
                status,
                comment,
                System.currentTimeMillis()
        );

        saveButton.setEnabled(false);

        repository.addInspection(
                inspection,
                new InspectionRepository.InspectionCallback() {

                    @Override
                    public void onSuccess() {
                        if (isFinishing() || isDestroyed()) return;

                        Toast.makeText(
                                SupervisorInspectionActivity.this,
                                "Inspection enregistrée !",
                                Toast.LENGTH_SHORT
                        ).show();

                        showLocations();
                    }

                    @Override
                    public void onError(String message) {
                        if (isFinishing() || isDestroyed()) return;

                        saveButton.setEnabled(true);

                        Toast.makeText(
                                SupervisorInspectionActivity.this,
                                "Erreur : " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void addTitle(String title) {

        TextView textView = new TextView(this);
        textView.setText(title);
        textView.setTextSize(23);
        textView.setTextColor(Color.BLACK);
        textView.setPadding(0, 10, 0, 20);

        container.addView(textView);
    }
}
