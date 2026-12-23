package com.buildmycar.app.homologation;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Dates;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.Row;
import com.buildmycar.app.ui.RowAdapter;
import com.buildmycar.app.ui.TextAdapter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/** Guía de ITV y homologación: completa o, abierta desde un proyecto, para sus modificaciones. */
public class HomologationActivity extends LoadingActivity {

    private static final String EXTRA_PROJECT_ID = "projectId";

    /** Una fila y lo que se abre al tocarla. */
    private record Entry(Row row, @Nullable Topic topic) {
    }

    private final TextAdapter notice = new TextAdapter();
    private final RowAdapter rows = new RowAdapter(this::openTopic);
    private final TextAdapter footer = new TextAdapter();
    private final RowAdapter sources = new RowAdapter(this::openSource);
    private HomologationViewModel model;
    private List<Entry> entries = List.of();
    private List<Guide.Source> links = List.of();

    public static Intent guide(Context context) {
        return new Intent(context, HomologationActivity.class);
    }

    public static Intent ofProject(Context context, long projectId) {
        return guide(context).putExtra(EXTRA_PROJECT_ID, projectId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, HomologationViewModel.class);
        createContent(new ConcatAdapter(notice, rows, footer, sources));
        setTitle(getString(R.string.homologation));
        notice.setText(getString(R.string.homologation_notice));
        if (isOfProject()) {
            createMenu(R.menu.homologation);
            observe(model.project, this::load, this::showProject);
        }
        observe(model.guide, this::load, this::showGuide);
    }

    @Override
    protected void load() {
        model.loadGuide();
        if (isOfProject()) {
            model.loadProject(getIntent().getLongExtra(EXTRA_PROJECT_ID, 0));
        }
    }

    @Override
    protected void onMenuItem(int itemId) {
        startActivity(guide(this));
    }

    private void showGuide(Guide guide) {
        if (!isOfProject()) {
            List<Entry> topics = new ArrayList<>();
            for (Topic topic : guide.topics()) {
                topics.add(entry(topics.size(), topic.title(), topic.category().icon, topic));
            }
            showEntries(topics);
        }
        footer.setText(getString(R.string.homologation_steps, Dates.format(guide.checkedDate())));
        links = guide.sources();
        List<Row> items = new ArrayList<>();
        for (Guide.Source source : links) {
            items.add(new Row(items.size(), source.title(), getString(R.string.open_link), null));
        }
        sources.submitList(items);
    }

    private void showProject(ProjectHomologation project) {
        List<Entry> modifications = new ArrayList<>();
        for (ProjectHomologation.Item item : project.modifications()) {
            modifications.add(entry(modifications.size(), item.name(), item.category().icon, item.topic()));
        }
        notice.setText(getString(R.string.homologation_notice) + "\n\n" + getString(modifications.isEmpty()
                ? R.string.homologation_project_empty : R.string.homologation_project_help));
        showEntries(modifications);
    }

    private Entry entry(int position, String title, int icon, @Nullable Topic topic) {
        return new Entry(new Row(position, title, TopicText.level(this, topic), null, icon), topic);
    }

    private void showEntries(List<Entry> items) {
        entries = items;
        List<Row> shown = new ArrayList<>();
        items.forEach(entry -> shown.add(entry.row()));
        rows.submitList(shown);
    }

    private void openTopic(long position) {
        Entry entry = entries.get((int) position);
        new MaterialAlertDialogBuilder(this)
                .setTitle(entry.row().title())
                .setMessage(TopicText.full(this, entry.topic()))
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void openSource(long position) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(links.get((int) position).url())));
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, R.string.link_not_opened, Toast.LENGTH_LONG).show();
        }
    }

    private boolean isOfProject() {
        return getIntent().hasExtra(EXTRA_PROJECT_ID);
    }
}
