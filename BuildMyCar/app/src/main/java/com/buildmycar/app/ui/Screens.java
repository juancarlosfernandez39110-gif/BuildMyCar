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
        confirm(activity, title, message, R.string.delete, delete);
    }

    public static void confirm(AppCompatActivity activity, int title, int message, int action, Runnable onConfirm) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(action, (dialog, which) -> onConfirm.run())
                .show();
    }
}
