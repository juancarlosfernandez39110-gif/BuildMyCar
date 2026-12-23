package com.buildmycar.app.social;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.budget.BudgetAdapter;
import com.buildmycar.app.modification.CostText;
import com.buildmycar.app.photo.ComparisonAdapter;
import com.buildmycar.app.photo.PhotoAdapter;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.CoverAdapter;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.RowAdapter;
import com.buildmycar.app.ui.TextAdapter;

import java.util.ArrayList;
import java.util.List;

/** Un build compartido, tal como lo ven los demás. */
public class BuildActivity extends LoadingActivity {

    private static final String EXTRA_ID = "id";

    private final TextAdapter header = new TextAdapter();
    private final BudgetAdapter budget = new BudgetAdapter(null);
    private final RowAdapter modifications = new RowAdapter(null);
    private final TextAdapter noModifications = new TextAdapter();
    private CoverAdapter cover;
    private ComparisonAdapter comparison;
    private PhotoAdapter photos;
    private BuildViewModel model;
    private long id;
    @Nullable
    private String username;

    public static Intent of(Context context, long id) {
        return new Intent(context, BuildActivity.class).putExtra(EXTRA_ID, id);
    }

    @Override
    protected void createScreen() {
        id = getIntent().getLongExtra(EXTRA_ID, 0);
        model = ApiViewModel.of(this, BuildViewModel.class);
        cover = CoverAdapter.ofBuild(id);
        comparison = new ComparisonAdapter(id);
        photos = PhotoAdapter.ofBuild(id);
        createContent(new ConcatAdapter(cover, header, budget, modifications, noModifications, comparison, photos));
        createMenu(R.menu.build);
        observe(model.build, this::load, this::showBuild);
        observe(model.reporting, () -> model.retryReport(id),
                nothing -> Toast.makeText(this, R.string.report_sent, Toast.LENGTH_LONG).show());
    }

    @Override
    protected void load() {
        model.load(id);
    }

    @Override
    protected void onMenuItem(int itemId) {
        if (itemId == R.id.view_profile) {
            startActivity(ProfileActivity.of(this, username));
        } else if (itemId == R.id.qr) {
            startActivity(QrActivity.of(this, id));
        } else if (itemId == R.id.edit_sharing) {
            startActivity(new Intent(this, SharingFormActivity.class).putExtra(SharingFormActivity.EXTRA_ID, id));
        } else {
            ReportDialog.show(this, report -> model.report(id, report));
        }
    }

    private void showBuild(Build build) {
        username = build.username();
        setTitle(build.name());
        showMenuItem(R.id.view_profile, true);
        showMenuItem(R.id.qr, build.own());
        showMenuItem(R.id.edit_sharing, build.own());
        showMenuItem(R.id.report, !build.own());
        if (build.coverPhotoId() != null) {
            cover.show(build.coverPhotoId());
        }
        String facts = getString(R.string.build_car_engine, build.brand(), build.model(), build.year(),
                build.engine()) + "\n" + getString(R.string.username_shown, build.username());
        header.setText(build.description() == null ? facts : facts + "\n\n" + build.description());
        budget.submitList(build.budget() == null || build.modifications().isEmpty() ? List.of()
                : List.of(new BudgetAdapter.Card(getString(R.string.budget), build.budget())));
        List<Row> rows = new ArrayList<>();
        for (Build.BuildModification modification : build.modifications()) {
            rows.add(toRow(rows.size(), modification));
        }
        modifications.submitList(rows);
        noModifications.setText(rows.isEmpty() ? getString(R.string.build_modifications_empty) : null);
        comparison.show(build.photos());
        photos.submitList(build.photos());
    }

    private Row toRow(int position, Build.BuildModification modification) {
        String subtitle = getString(R.string.modification_subtitle,
                getString(modification.status().label), getString(modification.category().label));
        if (modification.plannedCost() == null) {
            return new Row(position, modification.name(), modification.quantity() == 1 ? subtitle
                    : getString(R.string.build_units, subtitle, modification.quantity()), null,
                    modification.category().icon);
        }
        return new Row(position, modification.name(), subtitle, CostText.of(this, modification.quantity(),
                modification.plannedCost(), modification.plannedTotal(), modification.actualCost(),
                modification.actualTotal()), modification.category().icon);
    }
}
