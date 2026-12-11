package com.app.strovia.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.app.strovia.model.Product;
import com.app.strovia.model.ProductPage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductRepository {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // ---------- ADD A PRODUCT (+ update counters) ----------
    public void addProduct(Product product, DataCallback<Void> callback) {
        DocumentReference userRef = userDoc();
        if (userRef == null) {
            callback.onError("You are not signed in.");
            return;
        }

        DocumentReference productRef = userRef.collection("products").document();   // new auto-ID
        DocumentReference categoryRef = userRef.collection("categories").document(product.getCategory());
        DocumentReference statsRef = userRef.collection("stats").document("summary");

        db.runTransaction(transaction -> {

                    // 1) READ first: is this category new?
                    boolean newCategory = !transaction.get(categoryRef).exists();

                    // 2) WRITE: the product
                    transaction.set(productRef, product);

                    // 3) WRITE: the category (only if new)
                    if (newCategory) {
                        Map<String, Object> category = new HashMap<>();
                        category.put("name", product.getCategory());
                        category.put("createdAt", FieldValue.serverTimestamp());
                        transaction.set(categoryRef, category);
                    }

                    // 4) WRITE: counters. increment() adds to whatever is already stored.
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("totalProducts", FieldValue.increment(1));
                    stats.put("inventoryValue", FieldValue.increment(product.getPrice() * product.getQuantity()));
                    stats.put("lowStockCount", FieldValue.increment(product.isLowStock() ? 1 : 0));
                    stats.put("outOfStockCount", FieldValue.increment(product.isOutOfStock() ? 1 : 0));
                    stats.put("categoryCount", FieldValue.increment(newCategory ? 1 : 0));
                    transaction.set(statsRef, stats, SetOptions.merge());   // merge: creates the doc if missing

                    return null;
                })
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
    }

    // ---------- LOAD ONE PAGE OF PRODUCTS (newest first) ----------
    public void getProducts(DocumentSnapshot after, int pageSize, DataCallback<ProductPage> callback) {
        DocumentReference userRef = userDoc();
        if (userRef == null) {
            callback.onError("You are not signed in.");
            return;
        }

        Query query = userRef.collection("products")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageSize);

        if (after != null) {
            query = query.startAfter(after);   // continue after the last item we already have
        }

        query.get()
                .addOnSuccessListener(snapshot -> {
                    List<Product> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Product product = doc.toObject(Product.class);
                        if (product != null) list.add(product);
                    }

                    DocumentSnapshot last = snapshot.isEmpty()
                            ? null
                            : snapshot.getDocuments().get(snapshot.size() - 1);

                    // A full page means there might be more
                    boolean hasMore = snapshot.size() == pageSize;

                    callback.onSuccess(new ProductPage(list, last, hasMore));
                })
                .addOnFailureListener(e -> callback.onError(toFriendlyMessage(e)));
    }

    private DocumentReference userDoc() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : db.collection("users").document(user.getUid());
    }

    private String toFriendlyMessage(Exception e) {
        if (e instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code code = ((FirebaseFirestoreException) e).getCode();
            if (code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                return "No internet connection. Please try again.";
            }
            if (code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return "You don't have permission to do this.";
            }
        }
        return "Something went wrong. Please try again.";
    }
}