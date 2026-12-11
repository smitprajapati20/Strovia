package com.app.strovia.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.DocumentSnapshot;
import com.app.strovia.model.Product;
import com.app.strovia.model.ProductPage;
import com.app.strovia.repository.DataCallback;
import com.app.strovia.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductsViewModel extends ViewModel {

    private static final int PAGE_SIZE = 20;

    private final ProductRepository repository = new ProductRepository();

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();

    public LiveData<List<Product>> getProducts() { return products; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getMessage() { return message; }

    private final List<Product> all = new ArrayList<>();   // everything loaded so far
    private DocumentSnapshot lastDoc = null;               // bookmark for the next page
    private boolean hasMore = true;
    private boolean busy = false;
    private boolean pendingRefresh = false;
    private boolean loadedOnce = false;

    // Called when the Products tab opens: only loads the first time
    public void loadIfNeeded() {
        if (!loadedOnce) refresh();
    }

    // Start again from page 1 (e.g. after adding a product)
    public void refresh() {
        if (busy) {
            pendingRefresh = true;   // do it as soon as the current request ends
            return;
        }
        loadPage(true);
    }

    // Called when the user scrolls near the end of the list
    public void loadNextPage() {
        loadPage(false);
    }

    private void loadPage(boolean reset) {
        if (busy) return;
        if (!reset && !hasMore) return;

        busy = true;
        isLoading.setValue(true);

        repository.getProducts(reset ? null : lastDoc, PAGE_SIZE, new DataCallback<ProductPage>() {
            @Override
            public void onSuccess(ProductPage page) {
                if (reset) all.clear();
                all.addAll(page.getProducts());

                lastDoc = page.getLastDoc();
                hasMore = page.hasMore();
                loadedOnce = true;

                products.setValue(new ArrayList<>(all));   // a NEW list so the adapter sees the change
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                message.setValue(errorMessage);
                finish();
            }
        });
    }

    private void finish() {
        busy = false;
        isLoading.setValue(false);

        if (pendingRefresh) {
            pendingRefresh = false;
            loadPage(true);
        }
    }

    public void messageShown() {
        message.setValue(null);
    }
}