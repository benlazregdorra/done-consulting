
package com.doneconsulting.app.repository;

import com.doneconsulting.app.model.Inspection;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;

import java.util.List;

public class InspectionRepository {

    private final FirebaseFirestore db;

    public InspectionRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // Callback for saving an inspection
    public interface InspectionCallback {
        void onSuccess();
        void onError(String message);
    }

    // Callback for retrieving inspections
    public interface InspectionListCallback {
        void onSuccess(List<Inspection> inspections);
        void onError(String message);
    }

    // Save a new inspection
    public void addInspection(
            Inspection inspection,
            InspectionCallback callback) {

        DocumentReference document =
                db.collection("inspections").document();

        inspection.setId(document.getId());

        document.set(inspection)
                .addOnSuccessListener(unused ->
                        callback.onSuccess()
                )
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage())
                );
    }

    // Retrieve inspections for a location
    public void getInspectionsByLocation(
            String locationId,
            InspectionListCallback callback) {

        db.collection("inspections")
                .whereEqualTo("locationId", locationId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Inspection> inspections =
                            snapshot.toObjects(Inspection.class);

                    callback.onSuccess(inspections);
                })
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage())
                );
    }
}
