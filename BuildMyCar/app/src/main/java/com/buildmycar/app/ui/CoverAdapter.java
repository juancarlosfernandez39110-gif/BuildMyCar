package com.buildmycar.app.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ItemCoverBinding;
import com.buildmycar.app.photo.PhotoLoader;

import java.util.Objects;

/** Foto de portada que abre todas las fotos. No ocupa sitio hasta que se sabe si hay alguna. */
final class CoverAdapter extends RecyclerView.Adapter<CoverAdapter.Holder> {

    private final Runnable onClick;
    private boolean visible;
    @Nullable
    private Long photoId;

    CoverAdapter(Runnable onClick) {
        this.onClick = onClick;
    }

    void show(@Nullable Long newPhotoId) {
        if (!visible) {
            visible = true;
            photoId = newPhotoId;
            notifyItemInserted(0);
        } else if (!Objects.equals(photoId, newPhotoId)) {
            photoId = newPhotoId;
            notifyItemChanged(0);
        }
    }

    @Override
    public int getItemCount() {
        return visible ? 1 : 0;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Holder holder = new Holder(ItemCoverBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        holder.itemView.setOnClickListener(view -> onClick.run());
        holder.binding.openPhotos.setOnClickListener(view -> onClick.run());
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.binding.openPhotos.setText(photoId == null ? R.string.add_first_photo : R.string.photos);
        PhotoLoader.of(holder.itemView).show(holder.binding.image, photoId, PhotoLoader.IMAGE);
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final ItemCoverBinding binding;

        Holder(ItemCoverBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
