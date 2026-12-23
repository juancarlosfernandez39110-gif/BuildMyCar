package com.buildmycar.app.social;

import android.view.View;
import android.widget.RadioButton;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.DialogReportBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.radiobutton.MaterialRadioButton;

import java.util.function.Consumer;

/** Pregunta el motivo de una denuncia. */
final class ReportDialog {

    private ReportDialog() {
    }

    static void show(AppCompatActivity activity, Consumer<Report> send) {
        DialogReportBinding binding = DialogReportBinding.inflate(activity.getLayoutInflater());
        for (ReportReason reason : ReportReason.values()) {
            RadioButton option = new MaterialRadioButton(binding.reasons.getContext());
            option.setId(View.generateViewId());
            option.setText(reason.label);
            option.setTag(reason);
            binding.reasons.addView(option);
        }
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.report)
                .setView(binding.getRoot())
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.report_send, (view, which) -> {
                    View chosen = binding.reasons.findViewById(binding.reasons.getCheckedRadioButtonId());
                    String details = String.valueOf(binding.details.getText()).trim();
                    send.accept(new Report((ReportReason) chosen.getTag(), details.isEmpty() ? null : details));
                })
                .show();
        // Sin motivo no hay nada que enviar.
        View sendButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        sendButton.setEnabled(false);
        binding.reasons.setOnCheckedChangeListener((group, checked) -> sendButton.setEnabled(true));
    }
}
