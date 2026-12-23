package com.buildmycar.app.photo;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityPhotoFormBinding;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Dates;
import com.buildmycar.app.ui.DayPicker;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Screens;
import com.bumptech.glide.Glide;

import java.util.Map;

/** Alta de una foto elegida del dispositivo, o edición de una ya subida. */
public class PhotoFormActivity extends FormActivity<Photo> {

    private static final String EXTRA_OF_CAR = "ofCar";

    private ActivityPhotoFormBinding binding;
    private PhotoFormViewModel model;

    /** La foto se añade al coche o al proyecto indicado. */
    public static Intent toAdd(Context context, Uri photo, long parentId, boolean ofCar) {
        return new Intent(context, PhotoFormActivity.class)
                .setData(photo)
                .putExtra(EXTRA_PARENT_ID, parentId)
                .putExtra(EXTRA_OF_CAR, ofCar);
    }

    @Override
    protected void createScreen() {
        binding = ActivityPhotoFormBinding.inflate(getLayoutInflater());
        model = ApiViewModel.of(this, PhotoFormViewModel.class);
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("takenOn", binding.dateLayout), model, R.string.add_photo, R.string.edit_photo);
        model.stage.observe(this, stage -> binding.stage.check(buttonOf(stage)));
        model.takenOn.observe(this, date -> binding.date.setText(Dates.format(date)));
        binding.stage.addOnButtonCheckedListener((group, button, checked) -> {
            if (checked) {
                model.stage.setValue(stageOf(button));
            }
        });
        DayPicker picker = new DayPicker(this, model.takenOn, R.string.photo_date, false);
        binding.date.setOnClickListener(view -> picker.open());

        if (isEditing()) {
            PhotoLoader.of(binding.image).show(binding.image, id(), PhotoLoader.IMAGE);
            binding.toolbar.inflateMenu(R.menu.photo);
            binding.toolbar.setOnMenuItemClickListener(item -> {
                Screens.confirmDelete(this, R.string.delete_photo_title, R.string.delete_photo_message,
                        () -> model.delete(id()));
                return true;
            });
        } else {
            model.prepare(getIntent().getData(), getIntent().getBooleanExtra(EXTRA_OF_CAR, false));
            Glide.with(this).load(getIntent().getData()).into(binding.image);
        }
    }

    @Override
    protected void fill(Photo photo) {
        model.stage.setValue(photo.stage());
        model.takenOn.setValue(photo.takenOn());
    }

    @Override
    protected Photo read() {
        return new Photo(model.stage.getValue(), model.takenOn.getValue());
    }

    private static int buttonOf(PhotoStage stage) {
        return switch (stage) {
            case BEFORE -> R.id.stage_before;
            case DURING -> R.id.stage_during;
            case AFTER -> R.id.stage_after;
        };
    }

    private static PhotoStage stageOf(int button) {
        if (button == R.id.stage_before) {
            return PhotoStage.BEFORE;
        }
        return button == R.id.stage_during ? PhotoStage.DURING : PhotoStage.AFTER;
    }
}
