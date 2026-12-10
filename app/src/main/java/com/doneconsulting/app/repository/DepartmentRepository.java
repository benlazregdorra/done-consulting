
package com.doneconsulting.app.repository;

import com.doneconsulting.app.model.Department;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DepartmentRepository {

    private final FirebaseFirestore db;

    public DepartmentRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public interface DepartmentCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface DepartmentListCallback {
        void onSuccess(List<Department> departments);
        void onError(String message);
    }

    // CREATE: Add a department
    public void addDepartment(
            Department department,
            DepartmentCallback callback) {

        if (department.getFactoryId() == null ||
                department.getFactoryId().trim().isEmpty()) {
            callback.onError("Factory ID is required");
            return;
        }

        DocumentReference document =
                db.collection("departments").document();

        department.setId(document.getId());

        document.set(department)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // READ: Get departments for ONE factory
    public void getDepartmentsByFactory(
            String factoryId,
            DepartmentListCallback callback) {

        if (factoryId == null || factoryId.trim().isEmpty()) {
            callback.onError("Factory ID is required");
            return;
        }

        db.collection("departments")
                .whereEqualTo("factoryId", factoryId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Department> departments =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot document : snapshot) {

                        Department department =
                                document.toObject(Department.class);

                        departments.add(department);
                    }

                    callback.onSuccess(departments);
                })
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }

    // UPDATE: Modify an existing department
    public void updateDepartment(
            Department department,
            DepartmentCallback callback) {

        if (department.getId() == null ||
                department.getId().isEmpty()) {
            callback.onError("Department ID is required");
            return;
        }

        db.collection("departments")
                .document(department.getId())
                .set(department)
                .addOnSuccessListener(unused ->
                        callback.onSuccess())
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }
}
