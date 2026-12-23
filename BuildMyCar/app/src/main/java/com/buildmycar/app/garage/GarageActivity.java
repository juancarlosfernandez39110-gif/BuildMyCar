package com.buildmycar.app.garage;

import android.content.Intent;

import com.buildmycar.app.R;
import com.buildmycar.app.homologation.HomologationActivity;
import com.buildmycar.app.part.CatalogActivity;
import com.buildmycar.app.part.WishlistActivity;
import com.buildmycar.app.social.ExploreActivity;
import com.buildmycar.app.social.OwnProfileActivity;
import com.buildmycar.app.subscription.SubscriptionActivity;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.ListActivity;
import com.buildmycar.app.ui.Row;

/** Pantalla inicial: los coches del usuario. */
public class GarageActivity extends ListActivity {

    private GarageViewModel model;

    @Override
    protected void createScreen() {
        model = ApiViewModel.of(this, GarageViewModel.class);
        createList(R.menu.garage, R.string.add_car);
        hideBackButton();
        setTitle(getString(R.string.garage));
        observeList(model.cars, R.string.garage_empty, car -> new Row(car.id(),
                getString(R.string.car_title, car.brand(), car.model()),
                getString(R.string.car_subtitle, car.year(), car.engine()), car.licensePlate(),
                new Row.Cover(car.coverPhotoId(), true)));
        observe(model.logout, model::logout, nothing -> closeSession(false));
    }

    @Override
    protected void load() {
        model.load();
    }

    @Override
    protected void openItem(long id) {
        startActivity(new Intent(this, CarActivity.class).putExtra(CarActivity.EXTRA_ID, id));
    }

    @Override
    protected void addItem() {
        startActivity(new Intent(this, CarFormActivity.class));
    }

    @Override
    protected void onMenuItem(int itemId) {
        if (itemId == R.id.catalog) {
            startActivity(new Intent(this, CatalogActivity.class));
        } else if (itemId == R.id.homologation) {
            startActivity(HomologationActivity.guide(this));
        } else if (itemId == R.id.wishlist) {
            startActivity(new Intent(this, WishlistActivity.class));
        } else if (itemId == R.id.explore) {
            startActivity(new Intent(this, ExploreActivity.class));
        } else if (itemId == R.id.own_profile) {
            startActivity(new Intent(this, OwnProfileActivity.class));
        } else if (itemId == R.id.subscription) {
            startActivity(new Intent(this, SubscriptionActivity.class));
        } else {
            model.logout();
        }
    }
}
