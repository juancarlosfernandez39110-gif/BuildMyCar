package com.buildmycar.app.video;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Dibuja el vídeo en directo, sin tener que crearlo antes. */
public class VideoPreview extends View {

    @Nullable
    private VideoPainter painter;
    /** Parada desde el principio si el usuario ha quitado las animaciones del móvil. */
    private boolean playing = ValueAnimator.areAnimatorsEnabled();
    private boolean paused;
    private float time;
    private long lastDraw;

    public VideoPreview(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    void show(VideoPainter newPainter) {
        if (painter != newPainter) {
            painter = newPainter;
            restartClock();
        }
    }

    boolean isPlaying() {
        return playing;
    }

    void setPlaying(boolean playing) {
        this.playing = playing;
        restartClock();
    }

    /** Se detiene mientras se crea el vídeo, para dejarle el procesador, y luego sigue como estaba. */
    void setPaused(boolean paused) {
        if (this.paused != paused) {
            this.paused = paused;
            restartClock();
        }
    }

    private void restartClock() {
        lastDraw = 0;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = resolveSize(getSuggestedMinimumWidth(), widthMeasureSpec);
        setMeasuredDimension(width, width * VideoPainter.HEIGHT / VideoPainter.WIDTH);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (painter == null) {
            return;
        }
        boolean running = playing && !paused;
        long now = SystemClock.uptimeMillis();
        if (running && lastDraw > 0) {
            time += (now - lastDraw) / 1000f;
        }
        lastDraw = now;
        time %= painter.length();
        canvas.scale((float) getWidth() / VideoPainter.WIDTH, (float) getHeight() / VideoPainter.HEIGHT);
        painter.draw(canvas, time);
        if (running) {
            postInvalidateOnAnimation();
        }
    }
}
