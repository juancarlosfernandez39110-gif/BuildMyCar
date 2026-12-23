package com.buildmycar.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.buildmycar.app.R;

/** Barra de porcentaje en segmentos inclinados, como las luces de cambio de marcha. Al pasar del 100 % acaba en rojo. */
public class SegmentedBar extends View {

    private static final int SEGMENTS = 20;
    /** Partes del ancho de cada segmento que ocupan el hueco y la inclinación. */
    private static final float GAP = 0.22f;
    private static final float SLANT = 0.3f;

    private final Paint off = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint on = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path segments = new Path();
    private float percent;

    public SegmentedBar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        off.setColor(ContextCompat.getColor(context, R.color.surface_highest));
    }

    public void setPercent(float percent) {
        this.percent = percent;
        updateLight();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        segments.rewind();
        float step = width / (float) SEGMENTS;
        for (int i = 0; i < SEGMENTS; i++) {
            float start = i * step;
            float end = start + step * (1 - GAP);
            segments.moveTo(start + step * SLANT, 0);
            segments.lineTo(end + step * SLANT, 0);
            segments.lineTo(end, height);
            segments.lineTo(start, height);
            segments.close();
        }
        updateLight();
    }

    private void updateLight() {
        if (getWidth() > 0) {
            int start = ContextCompat.getColor(getContext(), R.color.accent);
            int end = ContextCompat.getColor(getContext(), percent > 100 ? R.color.error : R.color.light);
            on.setShader(new LinearGradient(0, 0, getWidth() * lit(), 0, start, end, Shader.TileMode.CLAMP));
        }
    }

    /** Parte encendida, de 0 a 1. */
    private float lit() {
        return Math.max(0, Math.min(percent, 100)) / 100;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(segments, off);
        canvas.save();
        canvas.clipRect(0, 0, getWidth() * lit(), getHeight());
        canvas.drawPath(segments, on);
        canvas.restore();
    }
}
