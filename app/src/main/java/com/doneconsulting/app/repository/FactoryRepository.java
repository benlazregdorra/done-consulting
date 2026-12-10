package com.doneconsulting.app.repository;

import com.doneconsulting.app.model.Factory;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FactoryRepository {

    private final FirebaseFirestore db;

    public FactoryRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public interface FactoryCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface FactoryListCallback {
        void onSuccess(List<Factory> factories);
        void onError(String message);
    }

    // CREATE
    public void addFactory(Factory factory,
                           FactoryCallback callback) {

        DocumentReference document =
                db.collection("factories").document();

        factory.setId(document.getId());

        document.set(factory)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // READ
    public void getFactories(FactoryListCallback callback) {

        db.collection("factories")
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Factory> factories = new ArrayList<>();

                    for (QueryDocumentSnapshot document : snapshot) {
                        Factory factory =
                                document.toObject(Factory.class);

                        factories.add(factory);
                    }

                    callback.onSuccess(factories);
                })
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // UPDATE
    public void updateFactory(Factory factory,
                              FactoryCallback callback) {

        if (factory.getId() == null ||
                factory.getId().isEmpty()) {
            callback.onError("Factory ID is missing");
            return;
        }

        db.collection("factories")
                .document(factory.getId())
                .set(factory)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // DELETE
    public void deleteFactory(String factoryId,
                              FactoryCallback callback) {

        db.collection("factories")
                .document(factoryId)
                .delete()
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }
}
