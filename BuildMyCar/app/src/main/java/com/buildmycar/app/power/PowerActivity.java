package com.buildmycar.app.power;

import android.content.Context;
import android.content.Intent;

import androidx.recyclerview.widget.ConcatAdapter;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Dates;
import com.buildmycar.app.ui.LoadingActivity;
import com.buildmycar.app.ui.TextAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Mejoras de potencia de un coche y lo que ha costado cada CV. */
public class PowerActivity extends LoadingActivity {

    private static final String EXTRA_CAR_ID = "carId";

    private final PowerAdapter cards = new PowerAdapter(this::openGain);
    private final TextAdapter empty = new TextAdapter();
    private PowerViewModel model;

    public static Intent ofCar(Context context, long carId) {
        return new Intent(context, PowerActivity.class).putExtra(EXTRA_CAR_ID, carId);
    }

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, PowerViewModel.class);
        createContent(new ConcatAdapter(cards, empty));
        setTitle(getString(R.string.power));
        showAddButton(R.string.add_power_gain, () -> startActivity(new Intent(this, PowerFormActivity.class)
                .putExtra(PowerFormActivity.EXTRA_PARENT_ID, carId())));
        observe(model.power, this::load, this::showPower);
    }

    @Override
    protected void load() {
        model.load(carId());
    }

    private void showPower(CarPower power) {
        List<PowerAdapter.Card> items = new ArrayList<>();
        // Con una sola mejora, el total sería repetirla.
        if (power.total() != null && power.gains().size() > 1) {
            items.add(new PowerAdapter.Card(null, getString(R.string.power_total), null, false, power.total(),
                    power.totalHasParts()));
        }
        for (PowerGain gain : power.gains()) {
            String parts = gain.parts().stream().map(PowerPart::name).collect(Collectors.joining(" + "));
            items.add(new PowerAdapter.Card(gain.id(),
                    parts.isEmpty() ? getString(R.string.power_no_parts_title) : parts,
                    getString(R.string.power_origin, getString(gain.source().label), Dates.format(gain.measuredOn())),
                    Objects.equals(gain.id(), power.bestId()), gain.result(), !gain.parts().isEmpty()));
        }
        cards.submitList(items);
        empty.setText(items.isEmpty() ? getString(R.string.power_empty) : null);
    }

    private void openGain(long id) {
        startActivity(new Intent(this, PowerFormActivity.class).putExtra(PowerFormActivity.EXTRA_ID, id));
    }

    private long carId() {
        return getIntent().getLongExtra(EXTRA_CAR_ID, 0);
    }
}
