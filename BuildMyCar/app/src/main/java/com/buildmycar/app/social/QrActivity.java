package com.buildmycar.app.social;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;

import androidx.annotation.Nullable;
import androidx.print.PrintHelper;
import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.Screens;
import com.buildmycar.app.ui.TextAdapter;

/** Cartel con el QR de un build propio, para imprimirlo o enseñarlo en el móvil. */
public class QrActivity extends LoadingActivity {

    private static final String EXTRA_ID = "id";

    private final TextAdapter notice = new TextAdapter();
    private final PosterAdapter poster = new PosterAdapter();
    private final TextAdapter help = new TextAdapter();
    private QrViewModel model;
    private long id;

    static Intent of(Context context, long id) {
        return new Intent(context, QrActivity.class).putExtra(EXTRA_ID, id);
    }

    @Override
    protected void createScreen() {
        id = getIntent().getLongExtra(EXTRA_ID, 0);
        model = ApiViewModel.of(this, QrViewModel.class);
        createContent(new ConcatAdapter(notice, poster, help));
        createMenu(R.menu.qr);
        setTitle(getString(R.string.qr_poster));
        observe(model.build, this::load, build -> show());
        observe(model.qr, this::load, qr -> show());
        observe(model.cancelling, () -> model.cancel(id), nothing -> load());
    }

    @Override
    protected void load() {
        model.load(id);
    }

    @Override
    protected void onMenuItem(int itemId) {
        Screens.confirm(this, R.string.qr_cancel_title, R.string.qr_cancel_message, R.string.qr_cancel,
                () -> model.cancel(id));
    }

    /** Hacen falta el build y su QR, que llegan por separado. */
    private void show() {
        Build build = dataOf(model.build.getValue());
        Qr qr = dataOf(model.qr.getValue());
        if (build == null || qr == null) {
            return;
        }
        notice.setText(qr.local() ? getString(R.string.qr_local) : null);
        help.setText(getString(build.budget() == null ? R.string.qr_help : R.string.qr_help_costs));
        showMenuItem(R.id.cancel_qr, qr.active());
        if (qr.modules() == null) {
            poster.show(null, null);
            showAddButton(R.string.qr_create, () -> model.create(id));
        } else {
            Bitmap image = Poster.draw(this, build, qr.modules());
            poster.show(image, getString(R.string.qr_description, build.name()));
            showAddButton(R.string.qr_print, () -> print(build, image));
        }
    }

    private void print(Build build, Bitmap image) {
        PrintHelper printer = new PrintHelper(this);
        printer.setScaleMode(PrintHelper.SCALE_MODE_FIT);
        printer.setOrientation(PrintHelper.ORIENTATION_PORTRAIT);
        printer.printBitmap(getString(R.string.qr_description, build.name()), image);
    }

    @Nullable
    private static <T> T dataOf(@Nullable ApiResult<T> result) {
        return result == null ? null : result.data();
    }
}
