package com.buildmycar.app.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.google.android.material.imageview.ShapeableImageView;

/** Imagen cuyo alto depende de su ancho, para que la pantalla no salte cuando termina de cargarse. */
public class RatioImageView extends ShapeableImageView {

    private float ratio;

    public RatioImageView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        TypedArray values = context.obtainStyledAttributes(attrs, R.styleable.RatioImageView);
        ratio = values.getFloat(R.styleable.RatioImageView_ratio, 1);
        values.recycle();
    }

    /** Ancho entre alto. */
    public void setRatio(float ratio) {
        if (this.ratio != ratio) {
            this.ratio = ratio;
            requestLayout();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.round(width / ratio), MeasureSpec.EXACTLY));
    }
}
