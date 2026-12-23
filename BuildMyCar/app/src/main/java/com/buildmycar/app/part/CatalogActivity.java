package com.buildmycar.app.part;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ViewPartFiltersBinding;
import com.buildmycar.app.homologation.PartHomologation;
import com.buildmycar.app.homologation.TopicText;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.SearchWatcher;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Buscador de piezas. Abierto desde un proyecto, sirve además para elegir una y añadirla. */
public class CatalogActivity extends ListActivity {

    private static final String EXTRA_PROJECT_ID = "projectId";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d/M/yyyy");

    private final Runnable search = this::load;
    private ViewPartFiltersBinding filters;
    private CatalogViewModel model;
    private SaveWishViewModel wishes;
    private List<Part> parts = List.of();
    @Nullable
    private AlertDialog openPart;
    private String openPartText;

    public static Intent toAddTo(Context context, long projectId) {
        return new Intent(context, CatalogActivity.class).putExtra(EXTRA_PROJECT_ID, projectId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, CatalogViewModel.class);
        wishes = ApiViewModel.of(this, SaveWishViewModel.class);
        createList(R.string.add_part);
        setTitle(getString(isChoosing() ? R.string.choose_part : R.string.catalog));
        createFilters();
        observe(model.parts, this::load, this::showParts);
        observe(model.adding, () -> model.retryAdd(projectId()), modification -> finish());
        model.homologation.observe(this, this::showHomologation);
        observe(wishes.saving, wishes::retry, nothing -> wishes.confirm(this));
    }

    private void createFilters() {
        filters = ViewPartFiltersBinding.inflate(getLayoutInflater());
        showFilters(filters.getRoot());

        filters.search.addTextChangedListener(new SearchWatcher(typed -> {
            if (!typed.equals(model.text)) {
                model.text = typed;
                searchAfter(SearchWatcher.DELAY_MS);
            }
        }));

        filters.categoryFilter.setSimpleItems(Stream.concat(Stream.of(R.string.all_categories),
                Stream.of(ModificationCategory.values()).map(category -> category.label))
                .map(this::getString).toArray(String[]::new));
        filters.categoryFilter.setText(
                getString(model.category == null ? R.string.all_categories : model.category.label), false);
        filters.categoryFilter.setOnItemClickListener((parent, view, position, itemId) -> {
            model.category = position == 0 ? null : ModificationCategory.values()[position - 1];
            searchAfter(0);
        });

        filters.onlyOwn.setChecked(model.onlyOwn);
        filters.onlyOwn.setOnCheckedChangeListener((view, checked) -> {
            if (checked != model.onlyOwn) {
                model.onlyOwn = checked;
                searchAfter(0);
            }
        });
    }

    /** Espera un poco mientras se escribe, para no buscar con cada letra. */
    private void searchAfter(long delay) {
        model.filtersChanged = true;
        filters.search.removeCallbacks(search);
        filters.search.postDelayed(search, delay);
    }

    private void showParts(PartSearch result) {
        parts = result.parts();
        String message = parts.isEmpty() ? getString(R.string.parts_empty)
                : result.hasMore() ? getString(R.string.parts_more) : null;
        showRows(parts.stream().map(part -> toRow(this, part)).collect(Collectors.toList()), message,
                model.filtersChanged);
        model.filtersChanged = false;
    }

    static Row toRow(Context context, Part part) {
        String category = context.getString(part.category().label);
        return new Row(part.id(), part.fullName(),
                part.isOwn() ? context.getString(R.string.own_part, category) : category,
                priceOf(context, part), part.category().icon);
    }

    private static String priceOf(Context context, Part part) {
        String price = Numbers.formatCost(part.price());
        return part.isEstimated() ? context.getString(R.string.estimated_price, price) : price;
    }

    @Override
    protected void load() {
        model.load();
    }

    @Override
    protected void openItem(long id) {
        parts.stream().filter(part -> part.id() == id).findFirst().ifPresent(part -> {
            if (part.isOwn() && !isChoosing()) {
                startActivity(new Intent(this, PartFormActivity.class).putExtra(PartFormActivity.EXTRA_ID, id));
            } else {
                showPart(part);
            }
        });
    }

    private void showPart(Part part) {
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(part.fullName())
                .setMessage(describe(this, part))
                .setNegativeButton(R.string.close, null);
        if (part.url() != null) {
            dialog.setNeutralButton(R.string.open_link, (view, which) -> openLink(this, part.url()));
        }
        if (isChoosing()) {
            dialog.setPositiveButton(R.string.add_to_project,
                    (view, which) -> model.add(projectId(), part.id()));
        } else {
            dialog.setPositiveButton(R.string.save_wish, (view, which) -> wishes.save(part.id()));
        }
        openPartText = describe(this, part);
        openPart = dialog.show();
        model.loadHomologation(part);
    }

    /** Completa la ficha abierta. Es una ayuda: si no se puede cargar, la ficha se queda como está. */
    private void showHomologation(ApiResult<PartHomologation> result) {
        if (result.isSuccess() && openPart != null && openPart.isShowing()) {
            openPart.setMessage(openPartText + "\n\n" + TopicText.brief(this, result.data().topic()));
        } else if (result.error() != null) {
            closedByServer(result.error());
        }
    }

    static String describe(Context context, Part part) {
        String text = context.getString(part.category().label) + "\n" + priceOf(context, part);
        if (part.priceCheckedOn() != null) {
            return text + "\n\n"
                    + context.getString(R.string.price_checked_help, DATE.format(part.priceCheckedOn()));
        }
        return part.isEstimated() ? text + "\n\n" + context.getString(R.string.price_estimated_help) : text;
    }

    static void openLink(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(context, R.string.link_not_opened, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void addItem() {
        startActivity(new Intent(this, PartFormActivity.class));
    }

    private boolean isChoosing() {
        return getIntent().hasExtra(EXTRA_PROJECT_ID);
    }

    private long projectId() {
        return getIntent().getLongExtra(EXTRA_PROJECT_ID, 0);
    }
}
