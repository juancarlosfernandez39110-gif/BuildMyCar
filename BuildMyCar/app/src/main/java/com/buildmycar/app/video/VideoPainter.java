package com.buildmycar.app.video;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import androidx.core.content.res.ResourcesCompat;

import com.buildmycar.app.R;
import com.buildmycar.app.video.VideoStory.Scene;
import com.buildmycar.app.video.VideoStory.Shot;
import com.buildmycar.app.video.VideoStory.Stat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dibuja cualquier instante del vídeo, para la vista previa y para crearlo. Con el mismo instante sale siempre la
 * misma imagen. Es la misma escena que la de la web (src/video/scene.ts): los cambios van en los dos sitios.
 */
final class VideoPainter {

    /** Medidas de un vídeo vertical de Instagram y TikTok. */
    static final int WIDTH = 1080;
    static final int HEIGHT = 1920;

    /** Algo por encima de la mitad, porque abajo Instagram y TikTok ponen el texto y los botones. */
    private static final int CENTER = 900;
    private static final int MARGIN = 72;
    private static final int TEXT_WIDTH = WIDTH - 2 * MARGIN;
    /** Cuánto se acercan las fotos mientras se ven. */
    private static final float ZOOM = 0.06f;
    /** Momento de REVEAL en que la luz empieza a cruzar la imagen, y lo que tarda. */
    private static final float WIPE_START = 0.5f;
    private static final float WIPE_LENGTH = 1.3f;

    private static final int BLUR_RADIUS = 3;

    private static final int ACCENT = 0xFFFFB300;
    private static final int TEXT = 0xFFF7F4EE;
    private static final int SOFT = 0xFFD8CFBD;

    /** Recortes de una foto: para su escena, para la comparación final y, desenfocada, para el fondo. */
    private record ShotArt(Bitmap photo, Bitmap half, Bitmap backdrop) {
    }

    private record Lines(List<String> lines, float size) {
    }

    private final VideoStory story;
    private final String beforeAndAfter;
    private final String madeWith;
    private final List<String> rows;
    private final Typeface typeface;
    private final Bitmap cover;
    private final Map<Long, ShotArt> shots = new HashMap<>();
    private final RectF slot;
    private final RectF[] finalBoxes;
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint fill = new Paint();
    private final Paint image = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF target = new RectF();

    /** Prepara todo lo que no cambia de un fotograma a otro. Tarda: no llamar desde el hilo de la pantalla. */
    VideoPainter(Context context, VideoStory story, Map<Long, Bitmap> photos) {
        this.story = story;
        beforeAndAfter = context.getString(R.string.before_and_after);
        madeWith = context.getString(R.string.video_made_with);
        rows = new ArrayList<>(story.names());
        if (story.more() > 0) {
            rows.add(context.getString(R.string.video_more, story.more()));
        }
        typeface = ResourcesCompat.getFont(context, R.font.saira_bold);
        slot = slotOf(story.ratio());
        finalBoxes = finalBoxes(story.ratio());
        for (long id : story.photoIds()) {
            Bitmap photo = photos.get(id);
            shots.put(id, new ShotArt(
                    crop(photo, slot.width() * (1 + ZOOM), slot.height() * (1 + ZOOM)),
                    crop(photo, finalBoxes[0].width(), finalBoxes[0].height()),
                    backdropOf(photo)));
        }
        cover = coverOf(photos.get(story.before().photoId()));
    }

    float length() {
        return story.length();
    }

    /** Dibuja sobre un lienzo de WIDTH × HEIGHT. */
    void draw(Canvas canvas, float time) {
        Scene scene = story.sceneAt(time);
        float elapsed = time - scene.start();
        float progress = elapsed / scene.length();
        switch (scene.name()) {
            case INTRO -> drawIntro(canvas, elapsed);
            case BEFORE -> drawShot(canvas, story.before(), ZOOM * progress);
            case PROCESS -> drawShot(canvas, scene.shot(), ZOOM * (1 - easeOut(progress)));
            case REVEAL -> drawReveal(canvas, scene, elapsed);
            case FIGURES -> drawFigures(canvas, elapsed);
            case FINAL -> drawFinal(canvas, elapsed);
        }
    }

    /** El título se lee desde el primer fotograma, que es el que las redes suelen usar de portada. */
    private void drawIntro(Canvas canvas, float elapsed) {
        canvas.drawBitmap(cover, 0, 0, image);
        float rise = 26 * (1 - easeOut(elapsed / 0.8f));
        write(canvas, beforeAndAfter, 58, ACCENT, MARGIN, 860 + rise);
        Lines title = fit(story.title(), TEXT_WIDTH, 150, 84, 4);
        float bottom = writeLines(canvas, title, TEXT, 900 + rise);
        fillRect(canvas, ACCENT, MARGIN, bottom + 44, TEXT_WIDTH * easeOut(elapsed / 1.4f), 8);
        writeLines(canvas, fit(story.car(), TEXT_WIDTH, 58, 40, 2), SOFT, bottom + 80);
    }

    private void drawShot(Canvas canvas, Shot shot, float zoom) {
        ShotArt art = shots.get(shot.photoId());
        canvas.drawBitmap(art.backdrop(), 0, 0, image);
        canvas.save();
        canvas.clipRect(slot);
        float dx = slot.width() * zoom / 2;
        float dy = slot.height() * zoom / 2;
        target.set(slot.left - dx, slot.top - dy, slot.right + dx, slot.bottom + dy);
        canvas.drawBitmap(art.photo(), null, target, image);
        canvas.restore();
        fillRect(canvas, ACCENT, 0, slot.top - 6, WIDTH, 6);
        fillRect(canvas, ACCENT, 0, slot.bottom, WIDTH, 6);

        text.setTextAlign(Paint.Align.RIGHT);
        write(canvas, shot.date(), 38, SOFT, WIDTH - MARGIN, slot.top - 40);
        text.setTextAlign(Paint.Align.LEFT);
        // Al lado de la fecha, que puede ser larga.
        Lines label = fit(shot.label(), TEXT_WIDTH - text.measureText(shot.date()) - 36, 84, 40, 1);
        write(canvas, label.lines().get(0), label.size(), shot.equals(story.after()) ? ACCENT : TEXT, MARGIN,
                slot.top - 40);
        String car = fit(story.car(), TEXT_WIDTH, 44, 44, 1).lines().get(0);
        write(canvas, car, 44, SOFT, MARGIN, slot.bottom + 80);
    }

    /** Una luz ámbar cruza la imagen y deja detrás el coche terminado. */
    private void drawReveal(Canvas canvas, Scene scene, float elapsed) {
        float progress = easeInOut((elapsed - WIPE_START) / WIPE_LENGTH);
        if (progress < 1) {
            drawShot(canvas, story.before(), ZOOM);
        }
        if (progress == 0) {
            return;
        }
        float edge = WIDTH * progress;
        canvas.save();
        canvas.clipRect(0, 0, edge, HEIGHT);
        drawShot(canvas, story.after(),
                ZOOM * (1 - easeOut((elapsed - WIPE_START) / (scene.length() - WIPE_START))));
        canvas.restore();
        if (progress < 1) {
            fill.setColor(Color.BLACK);
            fill.setShader(new LinearGradient(edge - 130, 0, edge + 60, 0,
                    new int[] {0x00FFB300, 0xBFFFD980, 0x00FFB300}, new float[] {0, 0.68f, 1},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(edge - 130, 0, edge + 60, HEIGHT, fill);
            fill.setShader(null);
            fillRect(canvas, 0xFFFFF6DF, edge - 4, 0, 8, HEIGHT);
        }
    }

    private void drawFigures(Canvas canvas, float elapsed) {
        canvas.drawBitmap(shots.get(story.after().photoId()).backdrop(), 0, 0, image);
        int statHeight = 250;
        int rowHeight = 78;
        int height = story.stats().size() * statHeight + (rows.isEmpty() ? 0 : 40 + rows.size() * rowHeight);
        float y = Math.max(250, CENTER - height / 2f);
        int order = 0;
        for (Stat stat : story.stats()) {
            int alpha = enter(canvas, elapsed, order++);
            Lines value = fit(stat.value(), TEXT_WIDTH, 170, 90, 1);
            write(canvas, value.lines().get(0), value.size(), withAlpha(ACCENT, alpha), MARGIN, y + 140);
            write(canvas, stat.label(), 50, withAlpha(TEXT, alpha), MARGIN, y + 200);
            canvas.restore();
            y += statHeight;
        }
        y += 40;
        for (String row : rows) {
            int alpha = enter(canvas, elapsed, order++);
            fillRect(canvas, withAlpha(ACCENT, alpha), MARGIN, y + 12, 8, 44);
            String name = fit(row, TEXT_WIDTH - 36, 46, 46, 1).lines().get(0);
            write(canvas, name, 46, withAlpha(TEXT, alpha), MARGIN + 36, y + 50);
            canvas.restore();
            y += rowHeight;
        }
    }

    /** Cada línea entra desde la izquierda, un poco después que la anterior. Devuelve su opacidad. */
    private static int enter(Canvas canvas, float elapsed, int order) {
        float progress = easeOut((elapsed - 0.12f * order) / 0.5f);
        canvas.save();
        canvas.translate(-60 * (1 - progress), 0);
        return Math.round(255 * progress);
    }

    /** Las dos fotos juntas, para quien pare el vídeo a comparar. */
    private void drawFinal(Canvas canvas, float elapsed) {
        canvas.drawBitmap(shots.get(story.after().photoId()).backdrop(), 0, 0, image);
        float away = 1 - easeOut(elapsed / 0.6f);
        drawHalf(canvas, story.before(), finalBoxes[0], -away * WIDTH, TEXT);
        drawHalf(canvas, story.after(), finalBoxes[1], away * WIDTH, ACCENT);
        int alpha = Math.round(255 * (1 - away));
        float end = writeLines(canvas, fit(story.title(), TEXT_WIDTH, 72, 52, 2), withAlpha(TEXT, alpha),
                finalBoxes[1].bottom + 30);
        write(canvas, madeWith, 40, withAlpha(SOFT, alpha), MARGIN, end + 60);
    }

    private void drawHalf(Canvas canvas, Shot shot, RectF box, float offset, int color) {
        canvas.save();
        canvas.translate(offset, 0);
        canvas.drawBitmap(shots.get(shot.photoId()).half(), null, box, image);
        fill.setColor(Color.BLACK);
        fill.setShader(new LinearGradient(0, box.bottom - 170, 0, box.bottom, 0x00000000, 0xCC000000,
                Shader.TileMode.CLAMP));
        canvas.drawRect(box.left, box.bottom - 170, box.right, box.bottom, fill);
        fill.setShader(null);
        float margin = box.width() == WIDTH ? MARGIN : 40;
        write(canvas, shot.label(), 60, color, box.left + margin, box.bottom - 36);
        canvas.restore();
    }

    /** Hueco de las fotos: siempre a todo el ancho. */
    private static RectF slotOf(float ratio) {
        float height = Math.round(WIDTH / ratio);
        return new RectF(0, CENTER - height / 2, WIDTH, CENTER + height / 2);
    }

    /** En la comparación final, las fotos apaisadas van una sobre otra y las verticales, una al lado de otra. */
    private static RectF[] finalBoxes(float ratio) {
        int gap = 12;
        if (ratio >= 1.1f) {
            return new RectF[] {new RectF(0, 200, WIDTH, 800), new RectF(0, 800 + gap, WIDTH, 1400 + gap)};
        }
        float width = (WIDTH - gap) / 2f;
        return new RectF[] {new RectF(0, 340, width, 1300), new RectF(width + gap, 340, WIDTH, 1300)};
    }

    /** Recorta el centro de la imagen, sin deformarla. */
    private static Bitmap crop(Bitmap photo, float width, float height) {
        Bitmap result = Bitmap.createBitmap(Math.round(width), Math.round(height), Bitmap.Config.ARGB_8888);
        float scale = Math.max((float) result.getWidth() / photo.getWidth(),
                (float) result.getHeight() / photo.getHeight());
        float dx = (result.getWidth() - photo.getWidth() * scale) / 2;
        float dy = (result.getHeight() - photo.getHeight() * scale) / 2;
        new Canvas(result).drawBitmap(photo, null,
                new RectF(dx, dy, result.getWidth() - dx, result.getHeight() - dy),
                new Paint(Paint.FILTER_BITMAP_FLAG));
        return result;
    }

    private static Bitmap coverOf(Bitmap photo) {
        Bitmap result = crop(photo, WIDTH, HEIGHT);
        Canvas canvas = new Canvas(result);
        Paint shade = new Paint();
        shade.setShader(new LinearGradient(0, 0, 0, HEIGHT,
                new int[] {0x59000000, 0x73000000, 0xE0000000, 0xF0000000}, new float[] {0, 0.35f, 0.75f, 1},
                Shader.TileMode.CLAMP));
        canvas.drawPaint(shade);
        drawCeiling(canvas);
        return result;
    }

    private static Bitmap backdropOf(Bitmap photo) {
        // Se desenfoca en pequeño, que es rápido, y al agrandarlo no se nota.
        Bitmap small = crop(crop(photo, 270, 480), 90, 160);
        blur(small);
        Bitmap result = crop(small, WIDTH, HEIGHT);
        Canvas canvas = new Canvas(result);
        canvas.drawColor(0xBD060402);
        Paint lamp = new Paint();
        lamp.setShader(new RadialGradient(WIDTH / 2f, 0, 900, 0x47FFB300, 0x00FFB300, Shader.TileMode.CLAMP));
        canvas.drawPaint(lamp);
        drawCeiling(canvas);
        return result;
    }

    /** Cada punto pasa a ser la media de sus vecinos, tres veces en cada dirección. */
    private static void blur(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int pass = 0; pass < 3; pass++) {
            pixels = average(pixels, width, height, 1, width);
            pixels = average(pixels, height, width, width, 1);
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    /** Media a lo largo de cada línea; step separa sus puntos y lineStep, una línea de la siguiente. */
    private static int[] average(int[] pixels, int length, int lines, int step, int lineStep) {
        int[] result = new int[pixels.length];
        int count = 2 * BLUR_RADIUS + 1;
        for (int line = 0; line < lines; line++) {
            for (int i = 0; i < length; i++) {
                int red = 0;
                int green = 0;
                int blue = 0;
                for (int near = i - BLUR_RADIUS; near <= i + BLUR_RADIUS; near++) {
                    int color = pixels[line * lineStep + Math.max(0, Math.min(near, length - 1)) * step];
                    red += Color.red(color);
                    green += Color.green(color);
                    blue += Color.blue(color);
                }
                result[line * lineStep + i * step] = Color.rgb(red / count, green / count, blue / count);
            }
        }
        return result;
    }

    /** Las mismas luces de taller que la entrada de la app. */
    private static void drawCeiling(Canvas canvas) {
        Path lights = new Path();
        for (int i = 0; i < 18; i++) {
            int column = i / 2 - 1;
            float x = column * 174 - 40;
            float y = i % 2 * 87 + (column % 2 == 0 ? 0 : 44) - 10;
            for (int corner = 0; corner < 6; corner++) {
                double angle = corner * Math.PI / 3;
                float cornerX = (float) (x + 116 * Math.cos(angle));
                float cornerY = (float) (y + 49 * Math.sin(angle));
                if (corner == 0) {
                    lights.moveTo(cornerX, cornerY);
                } else {
                    lights.lineTo(cornerX, cornerY);
                }
            }
            lights.close();
        }
        Paint tube = new Paint(Paint.ANTI_ALIAS_FLAG);
        tube.setStyle(Paint.Style.STROKE);
        tube.setStrokeJoin(Paint.Join.ROUND);
        float[] widths = {30, 18, 9, 3.5f};
        int[] colors = {0x12FFB300, 0x21FFB300, 0x66FFB300, 0xFFFFE9B5};
        canvas.save();
        canvas.clipRect(0, 0, WIDTH, 170);
        for (int i = 0; i < widths.length; i++) {
            tube.setStrokeWidth(widths[i]);
            tube.setColor(colors[i]);
            canvas.drawPath(lights, tube);
        }
        canvas.restore();
    }

    private void fillRect(Canvas canvas, int color, float x, float y, float width, float height) {
        fill.setColor(color);
        canvas.drawRect(x, y, x + width, y + height, fill);
    }

    private void write(Canvas canvas, String line, float size, int color, float x, float baseline) {
        setFont(size);
        text.setColor(color);
        canvas.drawText(line, x, baseline, text);
    }

    /** Escribe las líneas bajo «top» y devuelve dónde acaban. */
    private float writeLines(Canvas canvas, Lines lines, int color, float top) {
        float size = lines.size();
        float baseline = top + size * 0.9f;
        for (String line : lines.lines()) {
            write(canvas, line, size, color, MARGIN, baseline);
            baseline += size * 1.08f;
        }
        return baseline - size * 0.96f;
    }

    private void setFont(float size) {
        text.setTypeface(typeface);
        text.setTextSize(size);
    }

    /** Parte el texto en líneas y lo encoge hasta que quepa; si ni así cabe, acaba en puntos suspensivos. */
    private Lines fit(String value, float maxWidth, float size, float minSize, int maxLines) {
        for (float current = size; ; current = Math.max(minSize, current * 0.92f)) {
            setFont(current);
            List<String> lines = wrap(value, maxWidth);
            if (lines.size() <= maxLines && allFit(lines, maxWidth)) {
                return new Lines(balance(value, maxWidth, lines), current);
            }
            if (current == minSize) {
                List<String> kept = new ArrayList<>();
                for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
                    boolean cut = i == maxLines - 1 && lines.size() > maxLines;
                    kept.add(shorten(lines.get(i), maxWidth, cut));
                }
                return new Lines(kept, current);
            }
        }
    }

    private List<String> wrap(String value, float maxWidth) {
        List<String> lines = new ArrayList<>();
        for (String word : value.trim().split("\\s+")) {
            int last = lines.size() - 1;
            String joined = last < 0 ? word : lines.get(last) + " " + word;
            if (last >= 0 && text.measureText(joined) <= maxWidth) {
                lines.set(last, joined);
            } else {
                lines.add(word);
            }
        }
        return lines;
    }

    private boolean allFit(List<String> lines, float maxWidth) {
        return lines.stream().allMatch(line -> text.measureText(line) <= maxWidth);
    }

    /** Iguala el largo de las líneas, sin añadir ninguna, para no dejar una palabra suelta al final. */
    private List<String> balance(String value, float maxWidth, List<String> lines) {
        List<String> best = lines;
        for (float width = maxWidth * 0.95f; width > maxWidth / 3; width -= maxWidth * 0.05f) {
            List<String> narrower = wrap(value, width);
            if (narrower.size() > lines.size() || !allFit(narrower, width)) {
                break;
            }
            best = narrower;
        }
        return best;
    }

    private String shorten(String line, float maxWidth, boolean cut) {
        if (!cut && text.measureText(line) <= maxWidth) {
            return line;
        }
        int end = line.length();
        while (end > 1 && text.measureText(line.substring(0, end) + "…") > maxWidth) {
            end = line.offsetByCodePoints(end, -1);
        }
        return line.substring(0, end).trim() + "…";
    }

    private static int withAlpha(int color, int alpha) {
        return color & 0x00FFFFFF | alpha << 24;
    }

    private static float clamp(float value) {
        return Math.max(0, Math.min(value, 1));
    }

    private static float easeOut(float value) {
        float left = 1 - clamp(value);
        return 1 - left * left * left;
    }

    private static float easeInOut(float value) {
        float x = clamp(value);
        float left = -2 * x + 2;
        return x < 0.5f ? 4 * x * x * x : 1 - left * left * left / 2;
    }
}
