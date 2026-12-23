package com.buildmycar.app.social;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;

import androidx.core.content.res.ResourcesCompat;

import com.buildmycar.app.R;

import java.util.List;

/** Dibuja el cartel en A4, igual que el de la web. Es blanco para gastar poca tinta y leerse bien de lejos. */
final class Poster {

    /** Un A4 a unos 150 puntos por pulgada. */
    private static final int WIDTH = 1240;
    private static final int HEIGHT = 1754;
    private static final int MARGIN = 80;
    private static final int GAP = 30;
    private static final int STRIPE = 40;
    private static final int QR_SIZE = 960;
    /** Borde blanco, en cuadros, que necesitan los lectores alrededor del QR. */
    private static final int QUIET = 4;

    private Poster() {
    }

    static Bitmap draw(Context context, Build build, List<String> modules) {
        Bitmap image = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.drawColor(Color.WHITE);
        Paint stripe = new Paint();
        stripe.setColor(context.getColor(R.color.accent));
        canvas.drawRect(0, HEIGHT - STRIPE, WIDTH, HEIGHT, stripe);

        Typeface font = ResourcesCompat.getFont(context, R.font.saira_bold);
        StaticLayout car = text(build.brand() + " " + build.model(), 110, 2, font);
        StaticLayout name = text(build.name() + " · " + build.year(), 56, 2, font);
        StaticLayout call = text(context.getString(R.string.qr_call), 68, 1, font);
        StaticLayout foot = text(context.getString(R.string.qr_foot, build.username()), 42, 1, font);

        int content = car.getHeight() + name.getHeight() + QR_SIZE + call.getHeight() + foot.getHeight() + 4 * GAP;
        int y = Math.max(GAP, (HEIGHT - STRIPE - content) / 2);
        y = drawText(canvas, car, y);
        y = drawText(canvas, name, y);
        drawQr(canvas, modules, y);
        y = drawText(canvas, call, y + QR_SIZE + GAP);
        drawText(canvas, foot, y);
        return image;
    }

    private static StaticLayout text(String text, int size, int maxLines, Typeface font) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(size);
        paint.setTypeface(font);
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, WIDTH - 2 * MARGIN)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build();
    }

    /** Devuelve dónde empieza lo siguiente. */
    private static int drawText(Canvas canvas, StaticLayout text, int y) {
        canvas.save();
        canvas.translate(MARGIN, y);
        text.draw(canvas);
        canvas.restore();
        return y + text.getHeight() + GAP;
    }

    private static void drawQr(Canvas canvas, List<String> modules, int top) {
        // Cuadros de un número entero de puntos: sin bordes borrosos.
        int cell = QR_SIZE / (modules.size() + 2 * QUIET);
        int side = cell * modules.size();
        int left = (WIDTH - side) / 2;
        int start = top + (QR_SIZE - side) / 2;
        Paint black = new Paint();
        black.setColor(Color.BLACK);
        for (int row = 0; row < modules.size(); row++) {
            for (int column = 0; column < modules.size(); column++) {
                if (modules.get(row).charAt(column) == '1') {
                    int x = left + column * cell;
                    int y = start + row * cell;
                    canvas.drawRect(x, y, x + cell, y + cell, black);
                }
            }
        }
    }
}
