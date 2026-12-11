package com.app.strovia.view.product;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.app.strovia.R;
import com.app.strovia.model.Product;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ViewHolder> {

    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));

    public ProductAdapter() {
        super(DIFF);
    }

    // Tells the adapter how to detect which rows changed
    private static final DiffUtil.ItemCallback<Product> DIFF = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product a, @NonNull Product b) {
            return a.getId() != null && a.getId().equals(b.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product a, @NonNull Product b) {
            return Objects.equals(a.getName(), b.getName())
                    && Objects.equals(a.getSku(), b.getSku())
                    && Objects.equals(a.getCategory(), b.getCategory())
                    && a.getPrice() == b.getPrice()
                    && a.getQuantity() == b.getQuantity()
                    && a.getMinQuantity() == b.getMinQuantity();
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = getItem(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(product.getName());

        String meta = product.getCategory();
        if (product.getSku() != null && !product.getSku().isEmpty()) {
            meta += "  •  " + product.getSku();
        }
        holder.tvMeta.setText(meta);

        holder.tvQty.setText(context.getString(R.string.qty_format, product.getQuantity()));
        holder.tvPrice.setText(currency.format(product.getPrice()));

        // Status chip: text colour + light background colour
        int textColor;
        int backColor;
        if (product.isOutOfStock()) {
            holder.tvStatus.setText(R.string.out_of_stock);
            textColor = R.color.error;
            backColor = R.color.error_light;
        } else if (product.isLowStock()) {
            holder.tvStatus.setText(R.string.low_stock);
            textColor = R.color.warning;
            backColor = R.color.warning_light;
        } else {
            holder.tvStatus.setText(R.string.in_stock);
            textColor = R.color.success;
            backColor = R.color.primary_light;
        }
        holder.tvStatus.setTextColor(ContextCompat.getColor(context, textColor));
        holder.tvStatus.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, backColor)));
    }

    // Holds the views of ONE row so they are found only once
    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName, tvMeta, tvQty, tvPrice, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvQty = itemView.findViewById(R.id.tvQty);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}