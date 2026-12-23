package com.buildmycar.app.social;

import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ViewBuildSearchBinding;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.RowAdapter;
import com.buildmycar.app.ui.SearchWatcher;
import com.buildmycar.app.ui.TextAdapter;

import java.util.stream.Collectors;

/** Builds que han compartido los usuarios. */
public class ExploreActivity extends LoadingActivity {

    private final RowAdapter rows = new RowAdapter(id -> startActivity(BuildActivity.of(this, id)));
    private final TextAdapter footer = new TextAdapter();
    private final Runnable search = this::load;
    private ExploreViewModel model;

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, ExploreViewModel.class);
        createContent(new ConcatAdapter(rows, footer));
        setTitle(getString(R.string.explore));
        ViewBuildSearchBinding filters = ViewBuildSearchBinding.inflate(getLayoutInflater());
        showFilters(filters.getRoot());
        filters.search.addTextChangedListener(new SearchWatcher(typed -> {
            if (!typed.equals(model.text)) {
                model.text = typed;
                filters.search.removeCallbacks(search);
                filters.search.postDelayed(search, SearchWatcher.DELAY_MS);
            }
        }));
        observe(model.builds, this::load, this::showBuilds);
    }

    @Override
    protected void load() {
        model.load();
    }

    private void showBuilds(BuildSearch result) {
        rows.submitList(result.builds().stream().map(build -> build.toRow(this, true)).collect(Collectors.toList()));
        footer.setText(result.builds().isEmpty() ? getString(R.string.builds_empty)
                : result.hasMore() ? getString(R.string.builds_more) : null);
    }
}
