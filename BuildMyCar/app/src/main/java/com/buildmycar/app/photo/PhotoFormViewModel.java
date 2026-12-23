package com.buildmycar.app.photo;

import android.app.Application;
import android.media.ExifInterface;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;

import com.buildmycar.app.ui.FormViewModel;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import retrofit2.Call;

public class PhotoFormViewModel extends FormViewModel<Photo> {

    private static final DateTimeFormatter EXIF_DATE = DateTimeFormatter.ofPattern("uuuu:MM:dd");
    private static final int EXIF_DATE_LENGTH = 10;

    final MutableLiveData<PhotoStage> stage = new MutableLiveData<>();
    final MutableLiveData<LocalDate> takenOn = new MutableLiveData<>();

    private Uri uri;
    private boolean ofCar;

    public PhotoFormViewModel(@NonNull Application application) {
        super(application);
    }

    /** Propone el momento y la fecha de una foto nueva. Al girar la pantalla conserva lo elegido. */
    void prepare(Uri photo, boolean ofCar) {
        if (uri != null) {
            return;
        }
        uri = photo;
        this.ofCar = ofCar;
        stage.setValue(PhotoStage.DURING);
        LocalDate today = LocalDate.now();
        takenOn.setValue(today);
        // La foto puede estar en la nube: leerla en este hilo bloquearía la pantalla.
        new Thread(() -> {
            LocalDate date = dateOf(photo);
            if (date != null && !date.isAfter(today) && takenOn.getValue() == today) {
                takenOn.postValue(date);
            }
        }).start();
    }

    void delete(long id) {
        deleting.run(api.deletePhoto(id));
    }

    @Override
    protected Call<Photo> loadCall(long id) {
        return api.photo(id);
    }

    @Override
    protected Call<Photo> createCall(long parentId, Photo photo) {
        return ofCar ? api.addCarPhoto(parentId, PhotoUpload.form(getApplication(), uri, photo))
                : api.addProjectPhoto(parentId, PhotoUpload.form(getApplication(), uri, photo));
    }

    @Override
    protected Call<Photo> updateCall(long id, Photo photo) {
        return api.updatePhoto(id, photo);
    }

    /** Día en que se hizo, según la cámara; null si la foto no lo dice. */
    @Nullable
    private LocalDate dateOf(Uri photo) {
        try (InputStream file = getApplication().getContentResolver().openInputStream(photo)) {
            String date = file == null ? null
                    : new ExifInterface(file).getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL);
            return date == null || date.length() < EXIF_DATE_LENGTH ? null
                    : LocalDate.parse(date.substring(0, EXIF_DATE_LENGTH), EXIF_DATE);
        } catch (IOException | SecurityException | DateTimeParseException ex) {
            // Sin fecha se queda la de hoy; si la foto no se puede abrir, se avisa al enviarla.
            return null;
        }
    }
}
