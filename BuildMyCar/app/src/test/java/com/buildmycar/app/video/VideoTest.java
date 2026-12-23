package com.buildmycar.app.video;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Looper;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import com.buildmycar.app.R;
import com.buildmycar.app.TestApp;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.modification.ModificationStatus;
import com.buildmycar.app.photo.Photo;
import com.buildmycar.app.photo.PhotosActivity;
import com.buildmycar.app.video.VideoStory.Choices;
import com.buildmycar.app.video.VideoStory.SceneName;
import com.google.gson.Gson;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.GraphicsMode;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import mockwebserver3.Dispatcher;
import mockwebserver3.MockResponse;
import mockwebserver3.RecordedRequest;
import okio.Buffer;

/** El vídeo del antes y el después: guion, dibujo, colores y pantalla. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class VideoTest {

    private static final Car CAR = new Car("SEAT", "Ibiza", 2004, "1.9 TDI", "1234 BCD", "Secreto");

    private TestApp app;
    private final Map<String, MockResponse> responses = new HashMap<>();

    @Before
    public void prepareServer() {
        app = (TestApp) RuntimeEnvironment.getApplication();
        app.session().open("token-1");
        app.server.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) {
                MockResponse response = responses.get(request.getUrl().encodedPath());
                return response == null ? new MockResponse.Builder().code(404).build() : response;
            }
        });
        respond("/api/projects/3", "{\"id\":3,\"carId\":7,\"name\":\"Stage 1\"}");
        respond("/api/cars/7", new Gson().toJson(CAR));
        respond("/api/projects/3/modifications", "[]");
        respond("/api/projects/3/budget", "{\"total\":{\"spentTotal\":2799.98},\"categories\":[]}");
    }

    @After
    public void closeServer() {
        app.server.close();
    }

    @Test
    public void storyTellsWhatTheUserChose() {
        List<Modification> modifications = LongStream.rangeClosed(1, 7)
                .mapToObj(i -> modification("Pieza " + i, ModificationStatus.INSTALLED)).collect(Collectors.toList());
        modifications.add(modification("Sin montar", ModificationStatus.PURCHASED));
        modifications.add(modification("Descartada", ModificationStatus.DISCARDED));

        VideoStory all = story(modifications, true, new BigDecimal("2799.98"));
        assertEquals("SEAT Ibiza · 2004", all.car());
        assertEquals(List.of(new VideoStory.Stat("7", "modificaciones instaladas"),
                new VideoStory.Stat("251", "días del antes al después"),
                new VideoStory.Stat("2.799,98\u00a0€", "total gastado")), all.stats());
        assertEquals(List.of("Pieza 1", "Pieza 2", "Pieza 3", "Pieza 4", "Pieza 5"), all.names());
        assertEquals(2, all.more());
        assertFalse(all.toString().contains("1234 BCD"));
        assertFalse(all.toString().contains("Secreto"));

        VideoStory few = story(modifications, false, null);
        assertEquals(List.of(new VideoStory.Stat("251", "días del antes al después")), few.stats());
        assertTrue(few.names().isEmpty());
        assertFalse(few.scenes().stream().anyMatch(scene -> scene.name() == SceneName.PROCESS));
    }

    @Test
    public void processPhotosAreSpreadAndOtherProjectsLeftOut() {
        List<Photo> fromServer = new ArrayList<>();
        for (int i = 9; i >= 1; i--) {
            fromServer.add(photo(i, i == 2 ? null : 3L, "DURING", "2026-05-0" + i));
        }
        fromServer.add(photo(20, 4L, "DURING", "2026-04-01"));

        List<Photo> photos = VideoStory.photosFor(3, fromServer);

        assertEquals(9, photos.size());
        assertEquals(List.of(1L, 4L, 6L, 9L),
                VideoStory.processShots(photos).stream().map(Photo::id).collect(Collectors.toList()));
    }

    /** Antes rojo y después verde: se comprueba qué foto se ve en cada momento. */
    @Test
    public void lightRevealsTheFinishedCar() {
        VideoPainter painter = new VideoPainter(app, story(List.of(), true, null),
                Map.of(1L, solid(Color.RED), 2L, solid(Color.GREEN), 3L, solid(Color.BLUE)));
        Bitmap frame = Bitmap.createBitmap(VideoPainter.WIDTH, VideoPainter.HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(frame);

        painter.draw(canvas, 3);
        assertEquals(Color.RED, frame.getPixel(540, 900));
        painter.draw(canvas, 4.7f);
        assertEquals(Color.BLUE, frame.getPixel(540, 900));
        painter.draw(canvas, 5.2f + 0.5f + 0.65f);
        assertEquals(Color.GREEN, frame.getPixel(200, 900));
        assertEquals(Color.RED, frame.getPixel(900, 900));
        painter.draw(canvas, 8);
        assertEquals(Color.GREEN, frame.getPixel(900, 900));
        painter.draw(canvas, painter.length() - 0.01f);
        assertEquals(Color.RED, frame.getPixel(540, 400));
        assertEquals(Color.GREEN, frame.getPixel(540, 1000));
    }

    @Test
    public void colorsAreConvertedToVideo() {
        assertYuv(Color.BLACK, 16, 128, 128);
        assertYuv(Color.WHITE, 235, 128, 128);
        assertYuv(Color.RED, 63, 102, 240);
        assertYuv(Color.BLUE, 32, 240, 118);
    }

    @Test
    public void screenPreparesTheVideoWithoutCosts() {
        respond("/api/cars/7/photos", "[" + json(4, 3L, "AFTER", "2026-11-20") + "," + json(2, 3L, "AFTER", "2026-10-20")
                + "," + json(1, null, "BEFORE", "2026-03-14") + "]");
        for (int id : new int[] {1, 2, 4}) {
            respondPhoto("/api/photos/" + id + "/image");
            respondPhoto("/api/photos/" + id + "/thumbnail");
        }
        VideoActivity screen = open(VideoActivity.of(app, 3));
        waitUntil(() -> screen.findViewById(R.id.save) != null && screen.findViewById(R.id.save).isEnabled());

        CheckBox costs = screen.findViewById(R.id.costs);
        assertFalse(costs.isChecked());
        assertEquals("Total gastado: 2.799,98\u00a0€", costs.getText().toString());
        assertEquals(View.GONE, screen.findViewById(R.id.befores).getVisibility());
        LinearLayout afters = screen.findViewById(R.id.afters);
        assertEquals(2, afters.getChildCount());
        assertTrue("Sale la última", afters.getChildAt(1).isSelected());

        afters.getChildAt(0).performClick();
        assertFalse("Se prepara de nuevo", screen.findViewById(R.id.save).isEnabled());
        waitUntil(() -> screen.findViewById(R.id.save).isEnabled());
        assertTrue(afters.getChildAt(0).isSelected());
    }

    @Test
    public void screenSaysWhichPhotoIsMissing() {
        respond("/api/projects/3/photos", "[" + json(1, 3L, "BEFORE", "2026-03-14") + "]");
        respond("/api/cars/7/photos", "[" + json(1, 3L, "BEFORE", "2026-03-14") + "]");
        Activity photos = Robolectric.buildActivity(PhotosActivity.class, PhotosActivity.ofProject(app, 3)).setup().get();
        ((Toolbar) photos.findViewById(R.id.toolbar)).getMenu().performIdentifierAction(R.id.create_video, 0);
        Intent intent = shadowOf(photos).getNextStartedActivity();
        assertNotNull(intent);

        VideoActivity screen = open(intent);
        waitUntil(() -> isVisible(screen, R.id.missing));

        assertEquals(app.getString(R.string.video_needs_after),
                ((TextView) screen.findViewById(R.id.missing)).getText().toString());
        assertFalse(isVisible(screen, R.id.editor));
    }

    private VideoStory story(List<Modification> modifications, boolean everything, BigDecimal spent) {
        Photo before = photo(1, 3L, "BEFORE", "2026-03-14");
        Photo after = photo(2, 3L, "AFTER", "2026-11-20");
        List<Photo> photos = List.of(before, photo(3, 3L, "DURING", "2026-06-01"), after);
        return VideoStory.of(app, "Stage 1", CAR, photos, modifications,
                new Choices(before, after, everything, everything, spent));
    }

    private static Modification modification(String name, ModificationStatus status) {
        return new Modification(name, ModificationCategory.OTHER, status, 1, BigDecimal.TEN, null);
    }

    private static Photo photo(long id, Long projectId, String stage, String takenOn) {
        return new Gson().fromJson(json(id, projectId, stage, takenOn), Photo.class);
    }

    private static String json(long id, Long projectId, String stage, String takenOn) {
        return "{\"id\":" + id + ",\"projectId\":" + projectId + ",\"stage\":\"" + stage + "\",\"takenOn\":\"" + takenOn
                + "\",\"width\":300,\"height\":200}";
    }

    private static Bitmap solid(int color) {
        Bitmap bitmap = Bitmap.createBitmap(300, 200, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(color);
        return bitmap;
    }

    private static void assertYuv(int color, int luma, int blue, int red) {
        ByteBuffer y = ByteBuffer.allocate(4);
        ByteBuffer u = ByteBuffer.allocate(1);
        ByteBuffer v = ByteBuffer.allocate(1);
        int[] pixels = {color, color, color, color};
        VideoEncoder.writeLuma(pixels, 2, 2, y, 2);
        VideoEncoder.writeChroma(pixels, 2, 2, u, 1, 1, v, 1, 1);
        assertEquals(luma, y.get(3) & 0xFF, 1);
        assertEquals(blue, u.get(0) & 0xFF, 1);
        assertEquals(red, v.get(0) & 0xFF, 1);
    }

    private void respond(String path, String body) {
        responses.put(path, new MockResponse.Builder().body(body).build());
    }

    private void respondPhoto(String path) {
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        solid(Color.GRAY).compress(Bitmap.CompressFormat.PNG, 100, png);
        responses.put(path, new MockResponse.Builder().body(new Buffer().write(png.toByteArray())).build());
    }

    private static VideoActivity open(Intent intent) {
        return Robolectric.buildActivity(VideoActivity.class, intent).setup().get();
    }

    private static boolean isVisible(Activity screen, int id) {
        View view = screen.findViewById(id);
        return view != null && view.getVisibility() == View.VISIBLE;
    }

    /** Las respuestas llegan por otro hilo: deja trabajar a la pantalla hasta que se cumpla la condición. */
    private static void waitUntil(BooleanSupplier condition) {
        Instant limit = Instant.now().plusSeconds(20);
        while (!condition.getAsBoolean()) {
            assertTrue("La pantalla no ha llegado al estado esperado", Instant.now().isBefore(limit));
            shadowOf(Looper.getMainLooper()).idle();
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(10));
        }
    }
}
