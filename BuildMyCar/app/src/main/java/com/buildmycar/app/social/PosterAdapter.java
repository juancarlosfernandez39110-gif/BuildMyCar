package com.buildmycar.app.social;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.databinding.ItemPosterBinding;

/** El cartel dentro de la pantalla, o nada si todavía no hay QR. */
final class PosterAdapter extends RecyclerView.Adapter<PosterAdapter.Holder> {

    @Nullable
    private Bitmap image;
    @Nullable
    private String description;

    void show(@Nullable Bitmap newImage, @Nullable String newDescription) {
        int before = getItemCount();
        image = newImage;
        description = newDescription;
        if (before == getItemCount()) {
            notifyItemRangeChanged(0, before);
        } else if (before == 0) {
            notifyItemInserted(0);
        } else {
            notifyItemRemoved(0);
        }
    }

    @Override
    public int getItemCount() {
        return image == null ? 0 : 1;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemPosterBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false).getRoot());
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.view.setImageBitmap(image);
        holder.view.setContentDescription(description);
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final ImageView view;

        Holder(ImageView view) {
            super(view);
            this.view = view;
        }
    }
}
