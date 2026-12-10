
package com.doneconsulting.app;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthRepository {

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public AuthRepository() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public interface LoginCallback {
        void onSuccess(String name, String role);
        void onError(String message);
    }

    public void login(String email, String password,
                      LoginCallback callback) {

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {


                    if (!task.isSuccessful()) {

                        Exception exception = task.getException();

                        String errorMessage = exception != null
                                ? exception.getMessage()
                                : "Unknown authentication error";

                        callback.onError(
                                "Authentication failed: " + errorMessage
                        );

                        return;
                    }


                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {
                        callback.onError("No authenticated user found.");
                        return;
                    }

                    db.collection("users")
                            .document(user.getUid())
                            .get()
                            .addOnSuccessListener(document -> {

                                if (!document.exists()) {
                                    auth.signOut();
                                    callback.onError("User profile not found.");
                                    return;
                                }

                                String name = document.getString("name");
                                String role = document.getString("role");

                                if (role == null || role.isEmpty()) {
                                    auth.signOut();
                                    callback.onError("User role is missing.");
                                    return;
                                }

                                callback.onSuccess(name, role);

                            })
                            .addOnFailureListener(e -> {
                                auth.signOut();
                                callback.onError(
                                        "Unable to load user profile: "
                                                + e.getMessage()
                                );
                            });
                });
    }

    public void logout() {
        auth.signOut();
    }
}
