package com.buildmycar.app.ui;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.buildmycar.app.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class Screens {

    private Screens() {
    }

    /** Muestra la pantalla sin que las barras del sistema ni el teclado tapen el contenido. */
    public static void show(AppCompatActivity activity, View root) {
        activity.setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    public static void confirmDelete(AppCompatActivity activity, int title, int message, Runnable delete) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> delete.run())
                .show();
    }
}
