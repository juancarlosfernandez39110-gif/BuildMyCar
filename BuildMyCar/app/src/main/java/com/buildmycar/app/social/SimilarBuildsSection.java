package com.buildmycar.app.social;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.RowAdapter;
import com.buildmycar.app.ui.TextAdapter;

import java.util.List;
import java.util.stream.Collectors;

/** Apartado de la ficha del coche con lo que han hecho otros con el mismo. Si falla, el resto de la ficha se ve igual. */
public final class SimilarBuildsSection {

    private final AppCompatActivity screen;
    private final SimilarBuildsViewModel model;
    private final TextAdapter title = new TextAdapter();
    private final RowAdapter rows;
    private final TextAdapter footer = new TextAdapter();
    private Car car;

    public SimilarBuildsSection(AppCompatActivity screen) {
        this.screen = screen;
        model = ApiViewModel.of(screen, SimilarBuildsViewModel.class);
        rows = new RowAdapter(id -> screen.startActivity(BuildActivity.of(screen, id)));
        model.builds.observe(screen, result -> show());
    }

    public RecyclerView.Adapter<?> adapter() {
        return new ConcatAdapter(title, rows, footer);
    }

    public void load(long carId) {
        model.load(carId);
    }

    /** Los textos llevan el nombre del coche: hasta conocerlo no se enseña nada. */
    public void setCar(Car newCar) {
        car = newCar;
        show();
    }

    private void show() {
        ApiResult<SimilarBuilds> result = model.builds.getValue();
        // Mientras se actualiza se queda lo que hubiera.
        if (car == null || result == null || result.isLoading()) {
            return;
        }
        title.setText(screen.getString(R.string.similar_title, car.brand(), car.model()));
        SimilarBuilds similar = result.isSuccess() ? result.data() : null;
        if (similar == null) {
            rows.submitList(List.of());
            footer.setText(screen.getString(R.string.similar_failed));
            return;
        }
        rows.submitList(similar.builds().stream().map(build -> build.toRow(screen)).collect(Collectors.toList()));
        footer.setText(similar.builds().isEmpty()
                ? screen.getString(R.string.similar_empty, car.brand(), car.model())
                : similar.hasMore() ? screen.getString(R.string.similar_more) : null);
    }
}
