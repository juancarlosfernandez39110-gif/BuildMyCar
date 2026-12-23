package com.buildmycar.app.social;

import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.social.ModerationDecision.Decision;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.RowAdapter;
import com.buildmycar.app.ui.TextAdapter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/** Denuncias recibidas. La API solo se las entrega a un moderador. */
public class ModerationActivity extends LoadingActivity {

    private final RowAdapter rows = new RowAdapter(position -> openItem((int) position));
    private final TextAdapter footer = new TextAdapter();
    private ModerationViewModel model;
    private List<ReportedItem> items = List.of();

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, ModerationViewModel.class);
        createContent(new ConcatAdapter(rows, footer));
        setTitle(getString(R.string.reports));
        observe(model.reports, this::load, this::showItems);
        // Si falla, se recarga la lista para decidir otra vez sobre lo que haya en ese momento.
        observe(model.deciding, this::load, nothing -> load());
    }

    @Override
    protected void load() {
        model.load();
    }

    private void showItems(List<ReportedItem> newItems) {
        items = newItems;
        List<Row> newRows = new ArrayList<>();
        for (ReportedItem item : items) {
            newRows.add(new Row(newRows.size(), titleOf(item), subtitleOf(item), describe(item)));
        }
        rows.submitList(newRows);
        footer.setText(items.isEmpty() ? getString(R.string.reports_empty) : null);
    }

    private String titleOf(ReportedItem item) {
        return item.buildId() == null ? getString(R.string.username_shown, item.username()) : item.buildName();
    }

    private String subtitleOf(ReportedItem item) {
        String type = item.buildId() == null ? getString(R.string.reported_profile)
                : getString(R.string.reported_build, item.username());
        return item.removed() ? getString(R.string.reported_removed, type) : type;
    }

    /** El texto denunciado y, debajo, el motivo de cada denuncia. */
    private String describe(ReportedItem item) {
        StringBuilder text = new StringBuilder();
        if (item.text() != null) {
            text.append(item.text()).append("\n");
        }
        for (Report report : item.reports()) {
            text.append("\n• ").append(getString(report.reason().label));
            if (report.details() != null) {
                text.append(": ").append(report.details());
            }
        }
        return text.toString().trim();
    }

    private void openItem(int position) {
        ReportedItem item = items.get(position);
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(titleOf(item))
                .setMessage(describe(item))
                .setNeutralButton(R.string.view, (view, which) -> startActivity(item.buildId() == null
                        ? ProfileActivity.of(this, item.username()) : BuildActivity.of(this, item.buildId())))
                .setNegativeButton(item.removed() ? R.string.restore : R.string.keep_visible,
                        (view, which) -> model.decide(item, Decision.KEEP));
        if (!item.removed()) {
            dialog.setPositiveButton(R.string.remove, (view, which) -> model.decide(item, Decision.REMOVE));
        }
        dialog.show();
    }
}
