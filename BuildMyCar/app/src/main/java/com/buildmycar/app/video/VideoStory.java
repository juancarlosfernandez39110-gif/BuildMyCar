package com.buildmycar.app.video;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationStatus;
import com.buildmycar.app.photo.Photo;
import com.buildmycar.app.photo.PhotoStage;
import com.buildmycar.app.ui.Dates;
import com.buildmycar.app.ui.Numbers;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Guion del vídeo: lo que se lee y cuándo sale, en segundos. Es el mismo que el de la web (src/video/story.ts). La
 * matrícula y las notas del coche no llegan hasta aquí.
 *
 * @param ratio ancho entre alto del hueco de las fotos, igual para todas
 * @param more  modificaciones que no caben en la lista
 */
record VideoStory(String title, String car, Shot before, Shot after, float ratio, List<Stat> stats,
        List<String> names, int more, List<Scene> scenes) {

    private static final int MAX_PROCESS = 4;
    private static final int MAX_NAMES = 5;

    enum SceneName { INTRO, BEFORE, PROCESS, REVEAL, FIGURES, FINAL }

    record Shot(long photoId, String label, String date) {
    }

    record Stat(String value, String label) {
    }

    /** En PROCESS, shot es la foto que se ve; en las demás escenas es null. */
    record Scene(SceneName name, float start, float length, @Nullable Shot shot) {
    }

    /** Lo que el usuario decide enseñar. Con spent null, los costes no salen. */
    record Choices(Photo before, Photo after, boolean process, boolean modifications, @Nullable BigDecimal spent) {
    }

    /** Fotos que sirven para el proyecto, de más antigua a más reciente: las suyas y las del coche en general. */
    static List<Photo> photosFor(long projectId, List<Photo> carPhotos) {
        List<Photo> photos = carPhotos.stream()
                .filter(photo -> photo.projectId() == null || photo.projectId() == projectId)
                .collect(Collectors.toList());
        Collections.reverse(photos);
        return photos;
    }

    static List<Photo> ofStage(List<Photo> photos, PhotoStage stage) {
        return photos.stream().filter(photo -> photo.stage() == stage).collect(Collectors.toList());
    }

    /** Fotos del proceso que salen, repartidas entre la primera y la última si hay demasiadas. */
    static List<Photo> processShots(List<Photo> photos) {
        List<Photo> during = ofStage(photos, PhotoStage.DURING);
        if (during.size() <= MAX_PROCESS) {
            return during;
        }
        List<Photo> chosen = new ArrayList<>();
        for (int i = 0; i < MAX_PROCESS; i++) {
            chosen.add(during.get(Math.round(i * (during.size() - 1) / (float) (MAX_PROCESS - 1))));
        }
        return chosen;
    }

    static List<Modification> installed(List<Modification> modifications) {
        return modifications.stream().filter(modification -> modification.status() == ModificationStatus.INSTALLED)
                .collect(Collectors.toList());
    }

    static VideoStory of(Context context, String title, Car car, List<Photo> photos,
            List<Modification> modifications, Choices choices) {
        List<Modification> installed = choices.modifications() ? installed(modifications) : List.of();
        int days = (int) ChronoUnit.DAYS.between(choices.before().takenOn(), choices.after().takenOn());

        List<Stat> stats = new ArrayList<>();
        if (!installed.isEmpty()) {
            stats.add(new Stat(String.valueOf(installed.size()),
                    context.getResources().getQuantityString(R.plurals.video_installed, installed.size())));
        }
        if (days > 0) {
            stats.add(new Stat(String.valueOf(days),
                    context.getResources().getQuantityString(R.plurals.video_days, days)));
        }
        if (choices.spent() != null) {
            stats.add(new Stat(Numbers.formatCost(choices.spent()), context.getString(R.string.video_spent)));
        }

        Timeline timeline = new Timeline();
        timeline.add(SceneName.INTRO, 2, null);
        timeline.add(SceneName.BEFORE, 2.2f, null);
        if (choices.process()) {
            processShots(photos).forEach(photo -> timeline.add(SceneName.PROCESS, 1, shot(context, photo)));
        }
        timeline.add(SceneName.REVEAL, 4.4f, null);
        if (!stats.isEmpty()) {
            timeline.add(SceneName.FIGURES, 3.8f, null);
        }
        timeline.add(SceneName.FINAL, 3, null);

        double ratio = Math.sqrt(choices.before().ratio() * choices.after().ratio());
        return new VideoStory(title, context.getString(R.string.video_car, car.brand(), car.model(), car.year()),
                shot(context, choices.before()), shot(context, choices.after()),
                (float) Math.max(0.9, Math.min(ratio, 1.5)), stats,
                installed.stream().limit(MAX_NAMES).map(Modification::name).collect(Collectors.toList()),
                Math.max(0, installed.size() - MAX_NAMES), timeline.scenes);
    }

    float length() {
        Scene last = scenes.get(scenes.size() - 1);
        return last.start() + last.length();
    }

    Scene sceneAt(float time) {
        Scene current = scenes.get(0);
        for (Scene scene : scenes) {
            if (scene.start() <= time) {
                current = scene;
            }
        }
        return current;
    }

    /** Fotos que salen en el vídeo, sin repetir. */
    Set<Long> photoIds() {
        Set<Long> ids = new LinkedHashSet<>(List.of(before.photoId(), after.photoId()));
        scenes.stream().filter(scene -> scene.shot() != null).forEach(scene -> ids.add(scene.shot().photoId()));
        return ids;
    }

    private static Shot shot(Context context, Photo photo) {
        return new Shot(photo.id(), context.getString(photo.stage().label).toUpperCase(Locale.forLanguageTag("es-ES")),
                Dates.format(photo.takenOn()));
    }

    private static final class Timeline {

        final List<Scene> scenes = new ArrayList<>();
        private float length;

        void add(SceneName name, float seconds, @Nullable Shot shot) {
            scenes.add(new Scene(name, length, seconds, shot));
            length += seconds;
        }
    }
}
