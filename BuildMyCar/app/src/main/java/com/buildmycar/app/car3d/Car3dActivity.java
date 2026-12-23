package com.buildmycar.app.car3d;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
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
import com.buildmycar.app.session.SessionActivity;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.Screens;
import com.google.gson.Gson;

import java.util.List;

/** Coche en 3D. Usa el mismo visor que la web, incluido en la app (assets/car3d), así que no necesita conexión. */
public class Car3dActivity extends SessionActivity {

    private static final String PAGE = "file:///android_asset/car3d/index.html";
    private static final String EXTRA_ID = "id";
    private static final String EXTRA_BRAND = "brand";
    private static final String EXTRA_MODEL = "model";

    private ActivityCar3dBinding binding;
    private boolean pageReady;
    @Nullable
    private List<CarBrand> brands;

    /** Lo que la página necesita saber del coche. */
    private record PageCar(long id, String brand, String model) {
    }

    public static Intent of(Context context, long id, Car car) {
        return new Intent(context, Car3dActivity.class)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_BRAND, car.brand())
                .putExtra(EXTRA_MODEL, car.model());
    }

    @Override
    protected void createScreen() {
        binding = ActivityCar3dBinding.inflate(getLayoutInflater());
        Screens.show(this, binding.getRoot());
        binding.toolbar.setTitle(getString(R.string.car_title,
                getIntent().getStringExtra(EXTRA_BRAND), getIntent().getStringExtra(EXTRA_MODEL)));
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        openPage();
        ApiViewModel.of(this, Car3dViewModel.class).brands.observe(this, result -> {
            if (result.isLoading() || result.error() != null && closedByServer(result.error())) {
                return;
            }
            // Si la lista falla, el coche se ve igual, con la carrocería por defecto.
            brands = result.isSuccess() ? result.data() : List.of();
            showCar();
        });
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
        binding.page.loadUrl(PAGE);
    }

    private void showCar() {
        if (!pageReady || brands == null) {
            return;
        }
        Gson gson = new Gson();
        PageCar car = new PageCar(getIntent().getLongExtra(EXTRA_ID, 0),
                getIntent().getStringExtra(EXTRA_BRAND), getIntent().getStringExtra(EXTRA_MODEL));
        binding.page.evaluateJavascript("openCar(" + gson.toJson(car) + "," + gson.toJson(brands) + ")", null);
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
