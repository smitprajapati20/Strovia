package com.app.strovia.view.product;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.app.strovia.R;
import com.app.strovia.viewmodel.AddProductViewModel;

public class AddProductActivity extends AppCompatActivity {

    // ---- Step 1: declare views ----
    private TextInputLayout tilName, tilCategory, tilPrice, tilQuantity, tilMinQuantity;
    private TextInputEditText etName, etSku, etPrice, etQuantity, etMinQuantity;
    private AutoCompleteTextView actvCategory;
    private MaterialButton btnSave;
    private CircularProgressIndicator progress;
    private ImageView ivBack;

    private AddProductViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        viewModel = new ViewModelProvider(this).get(AddProductViewModel.class);

        initViews();
        setupCategoryDropdown();
        setupClickListeners();
        observeViewModel();
    }

    // ---- Step 2: connect variables to XML ids ----
    private void initViews() {
        tilName = findViewById(R.id.tilName);
        tilCategory = findViewById(R.id.tilCategory);
        tilPrice = findViewById(R.id.tilPrice);
        tilQuantity = findViewById(R.id.tilQuantity);
        tilMinQuantity = findViewById(R.id.tilMinQuantity);

        etName = findViewById(R.id.etName);
        etSku = findViewById(R.id.etSku);
        etPrice = findViewById(R.id.etPrice);
        etQuantity = findViewById(R.id.etQuantity);
        etMinQuantity = findViewById(R.id.etMinQuantity);
        actvCategory = findViewById(R.id.actvCategory);

        btnSave = findViewById(R.id.btnSave);
        progress = findViewById(R.id.progress);
        ivBack = findViewById(R.id.ivBack);
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, AddProductViewModel.CATEGORIES);
        actvCategory.setAdapter(adapter);
    }

    // Direction 1: screen -> ViewModel
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> viewModel.save(
                etName.getText().toString(),
                etSku.getText().toString(),
                actvCategory.getText().toString(),
                etPrice.getText().toString(),
                etQuantity.getText().toString(),
                etMinQuantity.getText().toString()));
    }

    // Direction 2: ViewModel -> screen
    private void observeViewModel() {

        viewModel.getIsLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            btnSave.setEnabled(!loading);
        });

        viewModel.getNameError().observe(this, e -> tilName.setError(e));
        viewModel.getCategoryError().observe(this, e -> tilCategory.setError(e));
        viewModel.getPriceError().observe(this, e -> tilPrice.setError(e));
        viewModel.getQuantityError().observe(this, e -> tilQuantity.setError(e));
        viewModel.getMinQuantityError().observe(this, e -> tilMinQuantity.setError(e));

        viewModel.getMessage().observe(this, text -> {
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
                viewModel.messageShown();
            }
        });

        // Saved: tell the previous screen "something changed", then close
        viewModel.getSaved().observe(this, saved -> {
            if (saved) {
                Toast.makeText(this, R.string.product_added, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        });
    }
}