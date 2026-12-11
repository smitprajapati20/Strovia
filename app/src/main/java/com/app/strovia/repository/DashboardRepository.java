package com.app.strovia.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.app.strovia.model.DashboardStats;

public class DashboardRepository {

    // T = whatever type the caller wants back (String, DashboardStats, ...)
    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Reads users/{uid} and returns the "name" field
    public void getUserName(DataCallback<String> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError("You are not signed in.");
            return;
        }

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    String name = doc.getString("name");
                    callback.onSuccess(name != null ? name : "");
                })
                .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
    }

    // Reads users/{uid}/stats/summary. If it doesn't exist yet, everything is 0.
    public void getStats(DataCallback<DashboardStats> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError("You are not signed in.");
            return;
        }

        db.collection("users").document(uid)
                .collection("stats").document("summary").get()
                .addOnSuccessListener(doc -> {
                    DashboardStats stats = doc.toObject(DashboardStats.class);
                    callback.onSuccess(stats != null ? stats : new DashboardStats());
                })
                .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
    }

    private String currentUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    private String toFriendlyMessage(Exception e) {
        if (e instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code code = ((FirebaseFirestoreException) e).getCode();
            if (code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                return "No internet connection. Please try again.";
            }
            if (code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return "You don't have permission to view this data.";
            }
        }
        return "Could not load your dashboard. Please try again.";
    }
}