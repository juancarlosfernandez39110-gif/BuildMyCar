package com.buildmycar.app.photo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ItemPhotoBinding;
import com.buildmycar.app.ui.Dates;

import java.util.Objects;
import java.util.function.LongConsumer;

/** Cronología: cada foto con su fecha y su momento. */
public final class PhotoAdapter extends ListAdapter<Photo, PhotoAdapter.Holder> {

    /** Una foto muy alta o muy alargada se recorta para que no ocupe toda la pantalla ni quede diminuta. */
    private static final float MIN_RATIO = 0.75f;
    private static final float MAX_RATIO = 2.5f;

    private static final DiffUtil.ItemCallback<Photo> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Photo before, @NonNull Photo after) {
            return Objects.equals(before.id(), after.id());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Photo before, @NonNull Photo after) {
            return before.stage().equals(after.stage()) && before.takenOn().equals(after.takenOn())
                    && Objects.equals(before.projectName(), after.projectName());
        }
    };

    @Nullable
    private final LongConsumer onClick;
    @Nullable
    private final Long buildId;

    PhotoAdapter(LongConsumer onClick) {
        this(onClick, null);
    }

    private PhotoAdapter(@Nullable LongConsumer onClick, @Nullable Long buildId) {
        super(DIFF);
        this.onClick = onClick;
        this.buildId = buildId;
    }

    /** Fotos de un build compartido: solo se miran. */
    public static PhotoAdapter ofBuild(long buildId) {
        return new PhotoAdapter(null, buildId);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemPhotoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ItemPhotoBinding binding = holder.binding;
        Context context = binding.getRoot().getContext();
        Photo photo = getItem(position);
        String stage = context.getString(photo.stage().label);
        String date = Dates.format(photo.takenOn());
        binding.date.setText(date);
        binding.stage.setText(photo.projectName() == null ? stage
                : context.getString(R.string.photo_of_project, stage, photo.projectName()));
        binding.image.setRatio(Math.min(MAX_RATIO, Math.max(MIN_RATIO, photo.ratio())));
        binding.image.setContentDescription(context.getString(R.string.photo_description, stage, date));
        PhotoLoader.of(binding.image).show(binding.image, buildId, photo.id(), PhotoLoader.IMAGE);
        if (onClick != null) {
            binding.getRoot().setOnClickListener(view -> onClick.accept(photo.id()));
        }
    }

    public static final class Holder extends RecyclerView.ViewHolder {

        final ItemPhotoBinding binding;

        Holder(ItemPhotoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
