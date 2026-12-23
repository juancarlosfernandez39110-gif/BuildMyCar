package com.buildmycar.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.photo.PhotoLoader;

import java.util.function.LongConsumer;

/** Filas de una lista. */
public final class RowAdapter extends ListAdapter<Row, RowAdapter.Holder> {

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

    @Nullable
    private final LongConsumer onClick;

    /** Con onClick null, las filas solo se leen. */
    public RowAdapter(@Nullable LongConsumer onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    @Override
    public int getItemViewType(int position) {
        Row.Cover cover = getItem(position).cover();
        return cover != null && cover.large() ? R.layout.item_row_large : R.layout.item_row;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int layout) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Row row = getItem(position);
        holder.title.setText(row.title());
        // El diseño grande no tiene sitio para el dibujo.
        if (holder.icon != null) {
            holder.icon.setImageResource(row.icon());
            holder.icon.setVisibility(row.icon() == 0 ? View.GONE : View.VISIBLE);
        }
        showOptional(holder.subtitle, row.subtitle());
        showOptional(holder.detail, row.detail());
        holder.cover.setVisibility(row.cover() == null ? View.GONE : View.VISIBLE);
        PhotoLoader.of(holder.cover).show(holder.cover, row.cover() == null ? null : row.cover().buildId(),
                row.cover() == null ? null : row.cover().photoId(),
                getItemViewType(position) == R.layout.item_row_large ? PhotoLoader.IMAGE : PhotoLoader.THUMBNAIL);
        if (onClick != null) {
            holder.itemView.setOnClickListener(view -> onClick.accept(row.id()));
        }
    }

    private static void showOptional(TextView view, @Nullable String text) {
        view.setText(text);
        view.setVisibility(text == null ? View.GONE : View.VISIBLE);
    }

    /** Los dos diseños de fila tienen las mismas vistas, salvo el dibujo. */
    public static final class Holder extends RecyclerView.ViewHolder {

        final ImageView cover;
        @Nullable
        final ImageView icon;
        final TextView title;
        final TextView subtitle;
        final TextView detail;

        Holder(View root) {
            super(root);
            cover = root.findViewById(R.id.cover);
            icon = root.findViewById(R.id.icon);
            title = root.findViewById(R.id.title);
            subtitle = root.findViewById(R.id.subtitle);
            detail = root.findViewById(R.id.detail);
        }
    }
}
