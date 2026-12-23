package com.buildmycar.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.databinding.ItemRowBinding;

import java.util.function.LongConsumer;

final class RowAdapter extends ListAdapter<Row, RowAdapter.Holder> {

    private static final DiffUtil.ItemCallback<Row> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Row before, @NonNull Row after) {
            return before.id() == after.id();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Row before, @NonNull Row after) {
            return before.equals(after);
        }
    };

    private final LongConsumer onClick;

    RowAdapter(LongConsumer onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Row row = getItem(position);
        holder.binding.title.setText(row.title());
        showOptional(holder.binding.subtitle, row.subtitle());
        showOptional(holder.binding.detail, row.detail());
        holder.binding.getRoot().setOnClickListener(view -> onClick.accept(row.id()));
    }

    private static void showOptional(TextView view, @Nullable String text) {
        view.setText(text);
        view.setVisibility(text == null ? View.GONE : View.VISIBLE);
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final ItemRowBinding binding;

        Holder(ItemRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
