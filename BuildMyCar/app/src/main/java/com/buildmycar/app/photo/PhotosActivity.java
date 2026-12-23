package com.buildmycar.app.photo;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.TextAdapter;
import com.buildmycar.app.video.VideoActivity;

import java.util.List;

/** Fotos de un coche o de un proyecto: el antes y el después, y la cronología. */
public class PhotosActivity extends LoadingActivity {

    private static final String EXTRA_CAR_ID = "carId";
    private static final String EXTRA_PROJECT_ID = "projectId";

    private final ComparisonAdapter comparison = new ComparisonAdapter();
    private final PhotoAdapter photos = new PhotoAdapter(this::openPhoto);
    private final TextAdapter footer = new TextAdapter();
    private final ActivityResultLauncher<PickVisualMediaRequest> picker =
            registerForActivityResult(new PickVisualMedia(), this::onPicked);
    private PhotosViewModel model;

    public static Intent ofCar(Context context, long carId) {
        return new Intent(context, PhotosActivity.class).putExtra(EXTRA_CAR_ID, carId);
    }

    public static Intent ofProject(Context context, long projectId) {
        return new Intent(context, PhotosActivity.class).putExtra(EXTRA_PROJECT_ID, projectId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, PhotosViewModel.class);
        createContent(new ConcatAdapter(comparison, photos, footer));
        setTitle(getString(R.string.photos));
        if (!isOfCar()) {
            createMenu(R.menu.photos);
        }
        // El selector del sistema solo da acceso a la foto elegida, así que no hace falta pedir ningún permiso.
        showAddButton(R.string.add_photo, () -> picker.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        observe(model.photos, this::load, this::showPhotos);
    }

    @Override
    protected void load() {
        if (isOfCar()) {
            model.loadCar(parentId());
        } else {
            model.loadProject(parentId());
        }
    }

    /** La única opción es crear el vídeo. */
    @Override
    protected void onMenuItem(int itemId) {
        startActivity(VideoActivity.of(this, parentId()));
    }

    private void showPhotos(List<Photo> items) {
        comparison.show(items);
        photos.submitList(items);
        footer.setText(items.isEmpty() ? getString(R.string.photos_empty) : null);
    }

    private void openPhoto(long id) {
        startActivity(new Intent(this, PhotoFormActivity.class).putExtra(PhotoFormActivity.EXTRA_ID, id));
    }

    /** Null si se cierra el selector sin elegir. */
    private void onPicked(@Nullable Uri photo) {
        if (photo != null) {
            startActivity(PhotoFormActivity.toAdd(this, photo, parentId(), isOfCar()));
        }
    }

    private boolean isOfCar() {
        return getIntent().hasExtra(EXTRA_CAR_ID);
    }

    private long parentId() {
        return getIntent().getLongExtra(isOfCar() ? EXTRA_CAR_ID : EXTRA_PROJECT_ID, 0);
    }
}
