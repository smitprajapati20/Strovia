package com.app.strovia.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class Product {

    @DocumentId
    private String id;          // filled automatically from the document ID

    private String name;
    private String sku;
    private String category;
    private double price;
    private int quantity;
    private int minQuantity;    // low-stock alert level

    @ServerTimestamp
    private Date createdAt;

    // Firestore needs an EMPTY constructor
    public Product() {
    }

    public Product(String name, String sku, String category,
                   double price, int quantity, int minQuantity) {
        this.name = name;
        this.sku = sku;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.minQuantity = minQuantity;
    }

    // ---- Helper logic: NOT saved to Firestore ----
    @Exclude
    public boolean isOutOfStock() {
        return quantity <= 0;
    }

    @Exclude
    public boolean isLowStock() {
        return quantity > 0 && quantity <= minQuantity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getMinQuantity() { return minQuantity; }
    public void setMinQuantity(int minQuantity) { this.minQuantity = minQuantity; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}