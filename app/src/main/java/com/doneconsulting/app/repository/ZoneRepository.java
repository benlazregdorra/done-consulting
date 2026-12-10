
package com.doneconsulting.app.repository;

import com.doneconsulting.app.model.Zone;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ZoneRepository {

    private final FirebaseFirestore db;

    public ZoneRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // Callback for adding or updating a zone
    public interface ZoneCallback {
        void onSuccess();
        void onError(String message);
    }

    // Callback for retrieving a list of zones
    public interface ZoneListCallback {
        void onSuccess(List<Zone> zones);
        void onError(String message);
    }

    // CREATE: Add a new zone
    public void addZone(
            Zone zone,
            ZoneCallback callback) {

        if (zone.getDepartmentId() == null ||
                zone.getDepartmentId().trim().isEmpty()) {

            callback.onError("Department ID is required");
            return;
        }

        DocumentReference document =
                db.collection("zones").document();

        zone.setId(document.getId());

        document.set(zone)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // READ: Get zones belonging to one department
    public void getZonesByDepartment(
            String departmentId,
            ZoneListCallback callback) {

        if (departmentId == null ||
                departmentId.trim().isEmpty()) {

            callback.onError("Department ID is required");
            return;
        }

        db.collection("zones")
                .whereEqualTo("departmentId", departmentId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Zone> zones = new ArrayList<>();

                    for (QueryDocumentSnapshot document : snapshot) {

                        Zone zone = document.toObject(Zone.class);

                        zones.add(zone);
                    }

                    callback.onSuccess(zones);
                })
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // UPDATE: Edit or activate/deactivate a zone
    public void updateZone(
            Zone zone,
            ZoneCallback callback) {

        if (zone.getId() == null ||
                zone.getId().trim().isEmpty()) {

            callback.onError("Zone ID is required");
            return;
        }

        db.collection("zones")
                .document(zone.getId())
                .set(zone)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }
}
