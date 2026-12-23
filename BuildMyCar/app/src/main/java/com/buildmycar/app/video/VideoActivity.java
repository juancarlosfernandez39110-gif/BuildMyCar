package com.buildmycar.app.video;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ItemVideoPhotoBinding;
import com.buildmycar.app.databinding.ViewVideoBinding;
import com.buildmycar.app.photo.Photo;
import com.buildmycar.app.photo.PhotoLoader;
import com.buildmycar.app.photo.PhotoStage;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Dates;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.video.VideoViewModel.Creation;

import java.util.List;
import java.util.function.Consumer;

/** Vídeo corto con el antes y el después de un proyecto, para guardarlo en la galería y publicarlo. */
public class VideoActivity extends LoadingActivity {

    private static final String EXTRA_PROJECT_ID = "projectId";

    private final ActivityResultLauncher<String> permission =
            registerForActivityResult(new RequestPermission(), this::onPermission);
    private VideoViewModel model;
    private ViewVideoBinding video;

    public static Intent of(Context context, long projectId) {
        return new Intent(context, VideoActivity.class).putExtra(EXTRA_PROJECT_ID, projectId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, VideoViewModel.class);
        video = ViewVideoBinding.inflate(getLayoutInflater());
        video.getRoot().setLayoutParams(new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        createContent(new OneViewAdapter(video.getRoot()));
        setTitle(getString(R.string.video));
        setUpButtons();

        observe(model.project, this::load, project -> model.loadCar(project.carId()));
        observe(model.car, this::load, car -> showOptions());
        observe(model.carPhotos, this::load, photos -> showOptions());
        observe(model.modifications, this::load, modifications -> showOptions());
        observe(model.budget, this::load, budget -> showOptions());
        model.painter.observe(this, painter -> showCreation());
        model.photosFailed.observe(this, failed -> showCreation());
        model.creation.observe(this, creation -> showCreation());
    }

    private void setUpButtons() {
        video.play.setOnClickListener(view -> {
            video.preview.setPlaying(!video.preview.isPlaying());
            showPlayButton();
        });
        video.process.setChecked(model.showProcess);
        video.modifications.setChecked(model.showModifications);
        video.costs.setChecked(model.showCosts);
        video.process.setOnCheckedChangeListener((view, checked) -> {
            model.showProcess = checked;
            model.prepare();
        });
        video.modifications.setOnCheckedChangeListener((view, checked) -> {
            model.showModifications = checked;
            model.prepare();
        });
        video.costs.setOnCheckedChangeListener((view, checked) -> {
            model.showCosts = checked;
            model.prepare();
        });
        video.save.setOnClickListener(view -> save());
        video.retry.setOnClickListener(view -> model.retryPhotos());
        showPlayButton();
    }

    private void showPlayButton() {
        video.play.setText(video.preview.isPlaying() ? R.string.video_pause : R.string.video_play);
    }

    @Override
    protected void load() {
        if (!model.isCreating()) {
            model.load(getIntent().getLongExtra(EXTRA_PROJECT_ID, 0));
        }
    }

    /** Espera a tener todos los datos. */
    private void showOptions() {
        if (!model.isLoaded() || model.isCreating()) {
            return;
        }
        model.choosePhotos();
        boolean canCreate = model.before != null && model.after != null;
        video.editor.setVisibility(canCreate ? View.VISIBLE : View.GONE);
        video.missing.setVisibility(canCreate ? View.GONE : View.VISIBLE);
        if (!canCreate) {
            video.missing.setText(model.before != null ? R.string.video_needs_after
                    : model.after != null ? R.string.video_needs_before : R.string.video_needs_both);
            return;
        }
        List<Photo> photos = model.photos();
        showPhotos(video.beforeTitle, video.befores, VideoStory.ofStage(photos, PhotoStage.BEFORE), model.before,
                photo -> model.before = photo);
        showPhotos(video.afterTitle, video.afters, VideoStory.ofStage(photos, PhotoStage.AFTER), model.after,
                photo -> model.after = photo);

        int process = VideoStory.processShots(photos).size();
        video.process.setText(getResources().getQuantityString(R.plurals.video_process, process, process));
        video.process.setVisibility(process > 0 ? View.VISIBLE : View.GONE);
        boolean installed = !VideoStory.installed(VideoViewModel.dataOf(model.modifications)).isEmpty();
        video.modifications.setVisibility(installed ? View.VISIBLE : View.GONE);
        video.costs.setText(getString(R.string.video_costs,
                Numbers.formatCost(VideoViewModel.dataOf(model.budget).total().spentTotal())));
        model.prepare();
    }

    /** Con una sola foto no hay nada que elegir. */
    private void showPhotos(TextView title, LinearLayout list, List<Photo> photos, Photo chosen,
            Consumer<Photo> onChoose) {
        int visibility = photos.size() > 1 ? View.VISIBLE : View.GONE;
        title.setVisibility(visibility);
        list.setVisibility(visibility);
        list.removeAllViews();
        if (photos.size() < 2) {
            return;
        }
        for (Photo photo : photos) {
            ItemVideoPhotoBinding item = ItemVideoPhotoBinding.inflate(getLayoutInflater(), list, true);
            PhotoLoader.of(list).show(item.image, photo.id(), PhotoLoader.THUMBNAIL);
            item.date.setText(Dates.format(photo.takenOn()));
            item.getRoot().setSelected(photo == chosen);
            item.getRoot().setOnClickListener(view -> {
                if (model.isCreating()) {
                    return;
                }
                onChoose.accept(photo);
                for (int i = 0; i < list.getChildCount(); i++) {
                    list.getChildAt(i).setSelected(list.getChildAt(i) == view);
                }
                model.prepare();
            });
        }
    }

    /** Vista previa, botón de crear y resultado. */
    private void showCreation() {
        Creation creation = model.creation.getValue();
        VideoPainter painter = model.painter.getValue();
        boolean creating = model.isCreating();
        if (painter != null) {
            video.preview.show(painter);
        }
        video.preview.setPaused(creating);
        video.preview.setAlpha(painter == null ? 0.4f : 1);
        video.play.setEnabled(painter != null && !creating);
        video.process.setEnabled(!creating);
        video.modifications.setEnabled(!creating);
        video.costs.setEnabled(!creating);
        video.save.setEnabled(painter != null && !creating);
        video.save.setText(creating ? getString(R.string.video_saving, creation.percent())
                : getString(R.string.video_save));
        video.wait.setVisibility(creating ? View.VISIBLE : View.GONE);
        // Con la pantalla apagada, Android puede cerrar la app a mitad.
        video.getRoot().setKeepScreenOn(creating);

        boolean photosFailed = Boolean.TRUE.equals(model.photosFailed.getValue());
        video.retry.setVisibility(photosFailed ? View.VISIBLE : View.GONE);
        showError(photosFailed ? getString(R.string.video_photos_failed)
                : creation != null && creation.failed() ? getString(R.string.video_failed) : null);

        Uri saved = creation == null ? null : creation.saved();
        video.saved.setVisibility(saved == null ? View.GONE : View.VISIBLE);
        video.share.setVisibility(saved == null ? View.GONE : View.VISIBLE);
        video.share.setOnClickListener(view -> share(saved));
    }

    private void showError(@Nullable String message) {
        video.error.setText(message);
        video.error.setVisibility(message == null ? View.GONE : View.VISIBLE);
    }

    private void save() {
        if (VideoGallery.needsPermission()
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        } else {
            model.create();
        }
    }

    private void onPermission(boolean granted) {
        if (granted) {
            model.create();
        } else {
            showError(getString(R.string.video_needs_permission));
        }
    }

    /** El usuario elige la aplicación y publica él mismo. */
    private void share(Uri saved) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("video/mp4")
                .putExtra(Intent.EXTRA_STREAM, saved)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(send, null));
    }

    /** Pantalla de un solo bloque, que se desplaza como las listas. */
    private static final class OneViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private final View view;

        OneViewAdapter(View view) {
            this.view = view;
        }

        @Override
        public int getItemCount() {
            return 1;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new RecyclerView.ViewHolder(view) {
            };
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        }
    }
}
