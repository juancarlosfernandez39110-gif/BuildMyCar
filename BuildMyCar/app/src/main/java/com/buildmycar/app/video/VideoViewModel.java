package com.buildmycar.app.video;

import android.app.Application;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;

import com.buildmycar.app.BuildMyCarApp;
import com.buildmycar.app.budget.Budget;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.photo.Photo;
import com.buildmycar.app.photo.PhotoLoader;
import com.buildmycar.app.photo.PhotoStage;
import com.buildmycar.app.project.Project;
import com.buildmycar.app.ui.ApiViewModel;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Datos y opciones del vídeo, y su creación. Sigue adelante aunque se gire la pantalla. */
public class VideoViewModel extends ApiViewModel {

    private static final String TAG = "BuildMyCar";

    /** Situación del vídeo: percent mientras se crea, y al terminar, saved o failed. */
    record Creation(int percent, @Nullable Uri saved, boolean failed) {

        boolean isRunning() {
            return saved == null && !failed;
        }
    }

    final ApiRequest<Project> project = new ApiRequest<>();
    final ApiRequest<Car> car = new ApiRequest<>();
    final ApiRequest<List<Photo>> carPhotos = new ApiRequest<>();
    final ApiRequest<List<Modification>> modifications = new ApiRequest<>();
    final ApiRequest<Budget> budget = new ApiRequest<>();

    /** Null mientras se prepara. */
    final MutableLiveData<VideoPainter> painter = new MutableLiveData<>();
    final MutableLiveData<Boolean> photosFailed = new MutableLiveData<>(false);
    /** Null si no se ha creado ninguno con las opciones actuales. */
    final MutableLiveData<Creation> creation = new MutableLiveData<>();

    @Nullable
    Photo before;
    @Nullable
    Photo after;
    boolean showProcess = true;
    boolean showModifications = true;
    /** Los costes son privados mientras el usuario no diga lo contrario. */
    boolean showCosts;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    /** Solo se usa en el hilo de trabajo. */
    private final Map<Long, Bitmap> images = new HashMap<>();
    @Nullable
    private volatile VideoStory story;
    private volatile boolean closed;

    public VideoViewModel(@NonNull Application application) {
        super(application);
    }

    void load(long projectId) {
        project.run(api.project(projectId));
        modifications.run(api.modifications(projectId));
        budget.run(api.projectBudget(projectId));
    }

    void loadCar(long carId) {
        car.run(api.car(carId));
        carPhotos.run(api.carPhotos(carId));
    }

    boolean isLoaded() {
        return dataOf(project) != null && dataOf(car) != null && dataOf(carPhotos) != null
                && dataOf(modifications) != null && dataOf(budget) != null;
    }

    /** Null si falta o ha fallado. */
    @Nullable
    static <T> T dataOf(ApiRequest<T> request) {
        return request.getValue() == null ? null : request.getValue().data();
    }

    List<Photo> photos() {
        return VideoStory.photosFor(dataOf(project).id(), dataOf(carPhotos));
    }

    /**
     * Mantiene las fotos elegidas mientras existan. Si no, como en la pantalla de fotos: el primer «antes» y el último
     * «después», mejor si son del proyecto.
     */
    void choosePhotos() {
        List<Photo> befores = VideoStory.ofStage(photos(), PhotoStage.BEFORE);
        List<Photo> afters = VideoStory.ofStage(photos(), PhotoStage.AFTER);
        before = same(before, befores);
        if (before == null) {
            before = befores.stream().filter(photo -> photo.projectId() != null).findFirst()
                    .orElse(befores.isEmpty() ? null : befores.get(0));
        }
        after = same(after, afters);
        if (after == null) {
            after = afters.stream().filter(photo -> photo.projectId() != null).reduce((older, newer) -> newer)
                    .orElse(afters.isEmpty() ? null : afters.get(afters.size() - 1));
        }
    }

    @Nullable
    private static Photo same(@Nullable Photo chosen, List<Photo> photos) {
        return chosen == null ? null
                : photos.stream().filter(photo -> photo.id().equals(chosen.id())).findFirst().orElse(null);
    }

    /** Prepara el vídeo con las opciones actuales, si han cambiado. */
    void prepare() {
        if (before == null || after == null || isCreating()) {
            return;
        }
        VideoStory next = VideoStory.of(getApplication(), dataOf(project).name(), dataOf(car), photos(),
                dataOf(modifications), new VideoStory.Choices(before, after, showProcess, showModifications,
                        showCosts ? dataOf(budget).total().spentTotal() : null));
        if (next.equals(story)) {
            return;
        }
        story = next;
        painter.setValue(null);
        photosFailed.setValue(false);
        creation.setValue(null);
        worker.execute(() -> prepare(next));
    }

    void retryPhotos() {
        story = null;
        prepare();
    }

    private void prepare(VideoStory next) {
        if (next != story || closed) {
            return;
        }
        try {
            PhotoLoader loader = ((BuildMyCarApp) getApplication()).photos();
            images.keySet().retainAll(next.photoIds());
            for (long id : next.photoIds()) {
                if (!images.containsKey(id)) {
                    images.put(id, loader.download(getApplication(), id));
                }
            }
            VideoPainter ready = new VideoPainter(getApplication(), next, images);
            if (next == story) {
                painter.postValue(ready);
            }
        } catch (ExecutionException | OutOfMemoryError ex) {
            Log.w(TAG, "No se han podido preparar las fotos del vídeo", ex);
            if (next == story) {
                photosFailed.postValue(true);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    boolean isCreating() {
        return creation.getValue() != null && creation.getValue().isRunning();
    }

    void create() {
        VideoPainter current = painter.getValue();
        if (current == null || isCreating()) {
            return;
        }
        creation.setValue(new Creation(0, null, false));
        worker.execute(() -> create(current));
    }

    private void create(VideoPainter current) {
        File file = new File(getApplication().getCacheDir(), "video.mp4");
        try {
            new VideoEncoder(current, () -> closed,
                    percent -> creation.postValue(new Creation(percent, null, false))).encodeTo(file);
            if (!closed) {
                creation.postValue(new Creation(100, VideoGallery.save(getApplication(), file), false));
            }
        } catch (IOException | RuntimeException | OutOfMemoryError ex) {
            // El codificador de cada móvil falla a su manera, casi siempre con excepciones sin declarar.
            Log.w(TAG, "No se ha podido crear el vídeo", ex);
            creation.postValue(new Creation(0, null, true));
        } finally {
            file.delete();
        }
    }

    @Override
    protected void onCleared() {
        closed = true;
        worker.shutdownNow();
    }
}
