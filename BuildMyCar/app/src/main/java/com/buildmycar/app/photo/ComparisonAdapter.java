package com.buildmycar.app.photo;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.databinding.ItemComparisonBinding;
import com.buildmycar.app.ui.Dates;

import java.util.List;

/** El primer «antes» junto al último «después», o nada si falta alguno de los dos. */
public final class ComparisonAdapter extends RecyclerView.Adapter<ComparisonAdapter.Holder> {

    @Nullable
    private final Long buildId;
    @Nullable
    private Photo before;
    @Nullable
    private Photo after;

    ComparisonAdapter() {
        this(null);
    }

    /** Con buildId, las fotos son de un build compartido. */
    public ComparisonAdapter(@Nullable Long buildId) {
        this.buildId = buildId;
    }

    /** Recibe las fotos de la más reciente a la más antigua. */
    public void show(List<Photo> photos) {
        int oldCount = getItemCount();
        before = photos.stream().filter(photo -> photo.stage() == PhotoStage.BEFORE)
                .reduce((newer, older) -> older).orElse(null);
        after = photos.stream().filter(photo -> photo.stage() == PhotoStage.AFTER).findFirst().orElse(null);
        int newCount = getItemCount();
        if (oldCount < newCount) {
            notifyItemInserted(0);
        } else if (oldCount > newCount) {
            notifyItemRemoved(0);
        } else if (newCount == 1) {
            notifyItemChanged(0);
        }
    }

    @Override
    public int getItemCount() {
        return before == null || after == null ? 0 : 1;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemComparisonBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ItemComparisonBinding binding = holder.binding;
        PhotoLoader loader = PhotoLoader.of(binding.getRoot());
        loader.show(binding.before, buildId, before.id(), PhotoLoader.THUMBNAIL);
        loader.show(binding.after, buildId, after.id(), PhotoLoader.THUMBNAIL);
        binding.beforeDate.setText(Dates.format(before.takenOn()));
        binding.afterDate.setText(Dates.format(after.takenOn()));
    }

    public static final class Holder extends RecyclerView.ViewHolder {

        final ItemComparisonBinding binding;

        Holder(ItemComparisonBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
