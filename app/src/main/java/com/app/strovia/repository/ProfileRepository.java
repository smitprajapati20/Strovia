package com.app.strovia.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.app.strovia.model.User;

public class ProfileRepository {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Reads users/{uid} and returns it as a User
    public void getProfile(DataCallback<User> callback) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            callback.onError("You are not signed in.");
            return;
        }

        db.collection("users").document(firebaseUser.getUid()).get()
                .addOnSuccessListener(doc -> {
                    User user = doc.toObject(User.class);

                    // Document missing? Build a basic profile from the login account.
                    if (user == null) {
                        String name = firebaseUser.getDisplayName() != null ? firebaseUser.getDisplayName() : "";
                        String email = firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "";
                        user = new User(name, email);
                    }
                    if (user.getEmail() == null || user.getEmail().isEmpty()) {
                        user.setEmail(firebaseUser.getEmail());
                    }
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> callback.onError("Could not load your profile."));
    }

    // Changes the name in Firestore AND in the login account
    public void updateName(String name, DataCallback<Void> callback) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            callback.onError("You are not signed in.");
            return;
        }

        db.collection("users").document(firebaseUser.getUid())
                .update("name", name)
                .addOnSuccessListener(unused -> {
                    UserProfileChangeRequest request = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    firebaseUser.updateProfile(request)
                            .addOnCompleteListener(task -> callback.onSuccess(null));
                })
                .addOnFailureListener(e -> callback.onError("Could not update your name."));
    }
}