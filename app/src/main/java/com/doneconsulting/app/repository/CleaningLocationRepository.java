
package com.doneconsulting.app.repository;

import com.doneconsulting.app.model.CleaningLocation;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CleaningLocationRepository {

    private final FirebaseFirestore db;

    public CleaningLocationRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // Callback for create and update operations
    public interface LocationCallback {
        void onSuccess();
        void onError(String message);
    }

    // Callback for retrieving cleaning locations
    public interface LocationListCallback {
        void onSuccess(List<CleaningLocation> locations);
        void onError(String message);
    }

    // CREATE: Add a new cleaning location
    public void addLocation(
            CleaningLocation location,
            LocationCallback callback) {

        if (location == null
                || location.getZoneId() == null
                || location.getZoneId().trim().isEmpty()) {

            callback.onError("Valid zone ID is required");
            return;
        }

        DocumentReference document =
                db.collection("cleaning_locations").document();

        location.setId(document.getId());

        document.set(location)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // READ: Get locations belonging to one zone
    public void getLocationsByZone(
            String zoneId,
            LocationListCallback callback) {

        if (zoneId == null || zoneId.trim().isEmpty()) {
            callback.onError("Zone ID is required");
            return;
        }

        db.collection("cleaning_locations")
                .whereEqualTo("zoneId", zoneId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<CleaningLocation> locations =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot document : snapshot) {

                        CleaningLocation location =
                                document.toObject(CleaningLocation.class);

                        locations.add(location);
                    }

                    callback.onSuccess(locations);
                })
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // UPDATE: Edit or activate/deactivate a location
    public void updateLocation(
            CleaningLocation location,
            LocationCallback callback) {

        if (location == null
                || location.getId() == null
                || location.getId().trim().isEmpty()) {

            callback.onError("Valid location ID is required");
            return;
        }

        db.collection("cleaning_locations")
                .document(location.getId())
                .set(location)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }
}
