package com.app.strovia.model;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.List;

public class ProductPage {

    private final List<Product> products;
    private final DocumentSnapshot lastDoc;   // "bookmark": next page starts after this
    private final boolean hasMore;

    public ProductPage(List<Product> products, DocumentSnapshot lastDoc, boolean hasMore) {
        this.products = products;
        this.lastDoc = lastDoc;
        this.hasMore = hasMore;
    }

    public List<Product> getProducts() { return products; }
    public DocumentSnapshot getLastDoc() { return lastDoc; }
    public boolean hasMore() { return hasMore; }
}