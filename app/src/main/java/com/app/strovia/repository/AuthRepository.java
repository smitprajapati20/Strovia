package com.app.strovia.repository;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.app.strovia.model.User;

public class AuthRepository {

    // Shared by signup, login and password reset
    public interface AuthCallback {
        void onSuccess();
        void onError(String message);
    }

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // ---------- NEW: is someone already signed in? ----------
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    // ---------- NEW: login ----------
    public void login(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
    }

    // ---------- NEW: forgot password ----------
    public void sendPasswordReset(String email, AuthCallback callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
    }

    // ---------- NEW: logout ----------
    public void logout() {
        auth.signOut();
    }

    // ---------- Signup (same as before, only the callback type changed) ----------
    public void signUp(String name, String email, String password, AuthCallback callback) {

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {

                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) {
                        callback.onError("Account could not be created.");
                        return;
                    }

                    User user = new User(name, email);
                    db.collection("users")
                            .document(firebaseUser.getUid())
                            .set(user)
                            .addOnSuccessListener(unused -> callback.onSuccess())
                            .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
                })
                .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
    }

    // Turns scary Firebase errors into messages a user understands
    private String toFriendlyMessage(Exception e) {
        // WeakPassword is a kind of InvalidCredentials, so it must be checked first
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak. Use a stronger one.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No account found with this email.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Incorrect email or password.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists.";
        }
        if (e instanceof FirebaseNetworkException) {
            return "No internet connection. Please try again.";
        }
        return e.getLocalizedMessage() != null
                ? e.getLocalizedMessage()
                : "Something went wrong. Please try again.";
    }
}