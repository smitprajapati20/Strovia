package com.app.strovia.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.strovia.model.Product;
import com.app.strovia.repository.DataCallback;
import com.app.strovia.repository.ProductRepository;

import java.util.Arrays;
import java.util.List;

public class AddProductViewModel extends ViewModel {

    // Choices shown in the category dropdown
    public static final List<String> CATEGORIES = Arrays.asList(
            "Electronics", "Groceries", "Clothing", "Stationery",
            "Hardware", "Furniture", "Other");

    private final ProductRepository repository = new ProductRepository();

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> saved = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();

    private final MutableLiveData<String> nameError = new MutableLiveData<>();
    private final MutableLiveData<String> categoryError = new MutableLiveData<>();
    private final MutableLiveData<String> priceError = new MutableLiveData<>();
    private final MutableLiveData<String> quantityError = new MutableLiveData<>();
    private final MutableLiveData<String> minQuantityError = new MutableLiveData<>();

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getSaved() { return saved; }
    public LiveData<String> getMessage() { return message; }
    public LiveData<String> getNameError() { return nameError; }
    public LiveData<String> getCategoryError() { return categoryError; }
    public LiveData<String> getPriceError() { return priceError; }
    public LiveData<String> getQuantityError() { return quantityError; }
    public LiveData<String> getMinQuantityError() { return minQuantityError; }

    // All fields arrive as text from the View. The ViewModel converts and checks them.
    public void save(String name, String sku, String category,
                     String priceText, String quantityText, String minQuantityText) {

        if (Boolean.TRUE.equals(isLoading.getValue())) return;   // ignore double taps

        name = name.trim();
        sku = sku.trim();

        Double price = parsePrice(priceText);
        Integer quantity = parseCount(quantityText);
        Integer minQuantity = parseCount(minQuantityText);

        String nErr = name.length() < 2 ? "Enter the product name" : null;
        String cErr = category.trim().isEmpty() ? "Select a category" : null;
        String pErr = price == null ? "Enter a valid price" : null;
        String qErr = quantity == null ? "Enter a valid quantity" : null;
        String mErr = minQuantity == null ? "Enter a valid alert level" : null;

        nameError.setValue(nErr);
        categoryError.setValue(cErr);
        priceError.setValue(pErr);
        quantityError.setValue(qErr);
        minQuantityError.setValue(mErr);

        if (nErr != null || cErr != null || pErr != null || qErr != null || mErr != null) return;

        isLoading.setValue(true);

        Product product = new Product(name, sku, category.trim(), price, quantity, minQuantity);

        repository.addProduct(product, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                isLoading.setValue(false);
                saved.setValue(true);          // the View closes the screen
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.setValue(false);
                message.setValue(errorMessage);
            }
        });
    }

    public void messageShown() {
        message.setValue(null);
    }

    // Returns null when the text isn't a valid non-negative number
    private Double parsePrice(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            return (value >= 0 && !Double.isInfinite(value)) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseCount(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}