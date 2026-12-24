package com.buildmycar.app.car3d;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityCar3dBinding;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.garage.CarBrand;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.modification.ModificationStatus;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.session.SessionActivity;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;

import java.util.List;

/** Coche en 3D. Usa el mismo visor que la web, incluido en la app (assets/car3d), así que no necesita conexión. */
public class Car3dActivity extends SessionActivity {

    private static final String PAGE = "file:///android_asset/car3d/index.html";
    private static final String EXTRA_ID = "id";
    private static final String EXTRA_BRAND = "brand";
    private static final String EXTRA_MODEL = "model";
    private static final String EXTRA_COLOR = "color";
    private static final String EXTRA_BODY = "body";

    private ActivityCar3dBinding binding;
    private Car3dViewModel model;
    private boolean pageReady;

    /** Lo que la página necesita saber del coche. */
    private record PageCar(String brand, String model, @Nullable String color, @Nullable String body) {
    }

    /** Lo que la página necesita para poner cada pieza en el coche. */
    private record PageModification(String name, ModificationCategory category, ModificationStatus status) {

        static PageModification of(Modification modification) {
            return new PageModification(modification.name(), modification.category(), modification.status());
        }
    }

    public static Intent of(Context context, long id, Car car) {
        return new Intent(context, Car3dActivity.class)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_BRAND, car.brand())
                .putExtra(EXTRA_MODEL, car.model())
                .putExtra(EXTRA_COLOR, car.color())
                .putExtra(EXTRA_BODY, car.body());
    }

    @Override
    protected void createScreen() {
        binding = ActivityCar3dBinding.inflate(getLayoutInflater());
        Screens.show(this, binding.getRoot());
        binding.toolbar.setTitle(getString(R.string.car_title,
                getIntent().getStringExtra(EXTRA_BRAND), getIntent().getStringExtra(EXTRA_MODEL)));
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        model = ApiViewModel.of(this, Car3dViewModel.class);
        openPage();
        model.saving.observe(this, result -> {
            if (result.error() != null && !closedByServer(result.error())) {
                Snackbar.make(binding.getRoot(), getString(R.string.look_not_saved, result.error().message(this)),
                        Snackbar.LENGTH_LONG).show();
            }
        });
        model.loadModifications(getIntent().getLongExtra(EXTRA_ID, 0));
        model.brands.observe(this, this::onLoaded);
        model.modifications.observe(this, this::onLoaded);
    }

    private void onLoaded(ApiResult<?> result) {
        if (result.error() == null || !closedByServer(result.error())) {
            showCar();
        }
    }

    /** La página solo sale de la propia app: sin red y sin poder ir a otra dirección. */
    @SuppressLint("SetJavaScriptEnabled")
    private void openPage() {
        WebSettings settings = binding.page.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setBlockNetworkLoads(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        binding.page.setBackgroundColor(getColor(R.color.background));
        binding.page.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                pageReady = true;
                showCar();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }

            /** Sin memoria para el 3D, se cierra esta pantalla y no toda la app. */
            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                finish();
                return true;
            }
        });
        binding.page.addJavascriptInterface(new PageListener(), "app");
        binding.page.loadUrl(PAGE);
    }

    /** Lo que la página puede pedir a la app. Llama desde otro hilo. */
    private final class PageListener {

        @JavascriptInterface
        public void saveLook(String color, @Nullable String body) {
            runOnUiThread(() -> model.save(getIntent().getLongExtra(EXTRA_ID, 0), new CarLook(color, body)));
        }
    }

    private void showCar() {
        ApiResult<List<CarBrand>> brands = model.brands.getValue();
        ApiResult<List<Modification>> modifications = model.modifications.getValue();
        if (!pageReady || brands == null || brands.isLoading() || modifications == null || modifications.isLoading()) {
            return;
        }
        // Si algo falla, el coche se ve igual: con la carrocería por defecto o sin sus modificaciones.
        List<CarBrand> pageBrands = brands.isSuccess() ? brands.data() : List.of();
        List<PageModification> pageModifications = modifications.isSuccess()
                ? modifications.data().stream().map(PageModification::of).toList() : null;
        Gson gson = new Gson();
        CarLook look = model.lookOr(new CarLook(
                getIntent().getStringExtra(EXTRA_COLOR), getIntent().getStringExtra(EXTRA_BODY)));
        PageCar car = new PageCar(getIntent().getStringExtra(EXTRA_BRAND), getIntent().getStringExtra(EXTRA_MODEL),
                look.color(), look.body());
        binding.page.evaluateJavascript("openCar(" + gson.toJson(car) + "," + gson.toJson(pageBrands) + ","
                + gson.toJson(pageModifications) + ")", null);
    }

    @Override
    protected void onDestroy() {
        if (binding != null) {
            binding.getRoot().removeView(binding.page);
            binding.page.destroy();
        }
        super.onDestroy();
    }
}
