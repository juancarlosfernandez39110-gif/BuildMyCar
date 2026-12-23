package com.buildmycar.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ItemCoverBinding;
import com.buildmycar.app.photo.PhotoLoader;

import java.util.Objects;

/** Foto de portada que abre todas las fotos, salvo en un build compartido, donde solo se mira. No ocupa sitio hasta que se sabe si hay alguna. */
public final class CoverAdapter extends RecyclerView.Adapter<CoverAdapter.Holder> {

    @Nullable
    private final Runnable onClick;
    @Nullable
    private final Long buildId;
    @Nullable
    private Runnable on3dClick;
    private boolean visible;
    @Nullable
    private Long photoId;

    CoverAdapter(Runnable onClick) {
        this(onClick, null);
    }

    private CoverAdapter(@Nullable Runnable onClick, @Nullable Long buildId) {
        this.onClick = onClick;
        this.buildId = buildId;
    }

    public static CoverAdapter ofBuild(long buildId) {
        return new CoverAdapter(null, buildId);
    }

    /** Añade el botón que abre el coche en 3D. Se llama antes de mostrar la portada. */
    void set3dButton(Runnable onClick) {
        on3dClick = onClick;
    }

    public void show(@Nullable Long newPhotoId) {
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
        if (onClick != null) {
            holder.itemView.setOnClickListener(view -> onClick.run());
            holder.binding.openPhotos.setOnClickListener(view -> onClick.run());
        }
        holder.binding.openPhotos.setVisibility(onClick == null ? View.GONE : View.VISIBLE);
        if (on3dClick != null) {
            holder.binding.open3d.setVisibility(View.VISIBLE);
            holder.binding.open3d.setOnClickListener(view -> on3dClick.run());
        }
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.binding.openPhotos.setText(photoId == null ? R.string.add_first_photo : R.string.photos);
        PhotoLoader.of(holder.itemView).show(holder.binding.image, buildId, photoId, PhotoLoader.IMAGE);
    }

    public static final class Holder extends RecyclerView.ViewHolder {

        final ItemCoverBinding binding;

        Holder(ItemCoverBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
