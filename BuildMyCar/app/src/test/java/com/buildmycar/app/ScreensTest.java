package com.buildmycar.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.ai.SuggestionsActivity;
import com.buildmycar.app.ai.SummaryActivity;
import com.buildmycar.app.auth.AuthActivity;
import com.buildmycar.app.budget.BudgetActivity;
import com.buildmycar.app.car3d.Car3dActivity;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.garage.CarActivity;
import com.buildmycar.app.garage.CarFormActivity;
import com.buildmycar.app.garage.GarageActivity;
import com.buildmycar.app.homologation.HomologationActivity;
import com.buildmycar.app.maintenance.MaintenanceActivity;
import com.buildmycar.app.maintenance.MileageFormActivity;
import com.buildmycar.app.maintenance.RecordFormActivity;
import com.buildmycar.app.maintenance.ReminderFormActivity;
import com.buildmycar.app.modification.ModificationFormActivity;
import com.buildmycar.app.part.CatalogActivity;
import com.buildmycar.app.part.PartFormActivity;
import com.buildmycar.app.part.WishlistActivity;
import com.buildmycar.app.photo.PhotoFormActivity;
import com.buildmycar.app.photo.PhotosActivity;
import com.buildmycar.app.power.PowerActivity;
import com.buildmycar.app.power.PowerFormActivity;
import com.buildmycar.app.project.ProjectActivity;
import com.buildmycar.app.social.BuildActivity;
import com.buildmycar.app.social.ExploreActivity;
import com.buildmycar.app.social.ModerationActivity;
import com.buildmycar.app.social.OwnProfileActivity;
import com.buildmycar.app.social.ProfileActivity;
import com.buildmycar.app.social.ProfileFormActivity;
import com.buildmycar.app.social.QrActivity;
import com.buildmycar.app.social.SharingFormActivity;
import com.buildmycar.app.subscription.Shop;
import com.buildmycar.app.subscription.SubscriptionActivity;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;

import mockwebserver3.Dispatcher;
import mockwebserver3.MockResponse;
import mockwebserver3.RecordedRequest;
import okio.ByteString;

/** Recorre las pantallas contra un servidor simulado. */
@RunWith(RobolectricTestRunner.class)
public class ScreensTest {

    private static final String CAR = "{\"id\":7,\"brand\":\"SEAT\",\"model\":\"Ibiza\",\"year\":2004,"
            + "\"engine\":\"1.9 TDI\",\"licensePlate\":\"1234 BCD\",\"notes\":null,\"createdAt\":\"2026-12-23T10:00:00Z\"}";
    private static final String PROJECT = "{\"id\":3,\"carId\":7,\"name\":\"Stage 1\"}";
    private static final String MODIFICATION = "{\"id\":5,\"projectId\":3,\"name\":\"Coilovers\","
            + "\"category\":\"SUSPENSION\",\"status\":\"PURCHASED\",\"quantity\":2,\"plannedCost\":450.50,"
            + "\"actualCost\":1399.99,\"plannedTotal\":901.00,\"actualTotal\":2799.98}";
    private static final String TOTALS = "{\"plannedTotal\":901.00,\"spentTotal\":2799.98,\"margin\":-1898.98,"
            + "\"remainingToBuy\":0.00,\"usedPercent\":310.8}";
    private static final String BUDGET = "{\"total\":" + TOTALS + ",\"categories\":[{\"category\":\"SUSPENSION\","
            + "\"total\":" + TOTALS + "}]}";
    private static final String NO_TOTALS = "{\"plannedTotal\":0.00,\"spentTotal\":0.00,\"margin\":0.00,"
            + "\"remainingToBuy\":0.00,\"usedPercent\":null}";
    private static final String TOPIC = "{\"id\":\"frenos\",\"title\":\"Frenos y pinzas\",\"category\":\"BRAKES\","
            + "\"level\":\"REFORM\",\"codes\":[\"7.1\"],\"summary\":\"Es una reforma.\",\"notes\":[],\"papers\":[{"
            + "\"id\":\"PROJECT\",\"name\":\"Proyecto técnico\",\"help\":\"Lo redacta un técnico.\"}]}";
    private static final String GUIDE = "{\"checkedOn\":\"2026-12-23\",\"sources\":[{\"title\":\"Manual de Reformas\","
            + "\"url\":\"https://example.com/manual.pdf\"}],\"topics\":[" + TOPIC + "]}";
    private static final String POWER_PARTS = "{\"id\":5,\"name\":\"Coilovers\",\"projectName\":\"Stage 1\","
            + "\"status\":\"INSTALLED\",\"actualTotal\":300.00},{\"id\":6,\"name\":\"Escape\","
            + "\"projectName\":\"Stage 1\",\"status\":\"PLANNED\",\"actualTotal\":null}";
    private static final String POWER_RESULT = "{\"powerBefore\":150.5,\"powerAfter\":180.5,\"gain\":30.0,"
            + "\"cost\":300.00,\"costPerHp\":10.00,\"hpPer100Euros\":10.0}";
    private static final String POWER_GAIN = "{\"id\":9,\"carId\":7,\"source\":\"DYNO\","
            + "\"measuredOn\":\"2026-03-14\",\"result\":" + POWER_RESULT + ",\"parts\":[" + POWER_PARTS + "]}";
    private static final String CATALOG_PART = "{\"id\":11,\"brand\":\"Brembo\",\"name\":\"Disco Xtra\","
            + "\"category\":\"BRAKES\",\"price\":64.37,\"priceCheckedOn\":\"2026-12-23\","
            + "\"url\":\"https://example.com/disco\",\"own\":false}";
    private static final String ESTIMATED_PART = "{\"id\":12,\"brand\":\"EBC\",\"name\":\"Pastillas\","
            + "\"category\":\"BRAKES\",\"price\":130.00,\"priceCheckedOn\":null,\"url\":null,\"own\":false}";
    private static final String OWN_PART = "{\"id\":13,\"brand\":null,\"name\":\"Soporte casero\","
            + "\"category\":\"OTHER\",\"price\":20.50,\"priceCheckedOn\":null,\"url\":null,\"own\":true}";

    private static final String SUGGESTIONS = "{\"advice\":\"Empieza por los frenos.\",\"suggestions\":[{\"part\":"
            + ESTIMATED_PART + ",\"quantity\":2,\"total\":260.00,\"reason\":\"Frenan más.\"}],"
            + "\"total\":260.00,\"overBudget\":60.00}";

    private static final String AFTER_PHOTO = photo(23, "AFTER", "2026-11-20", "\"Stage 1\"");
    private static final String BEFORE_PHOTO = photo(21, "BEFORE", "2026-03-14", "null");

    private static final String BUILD_SUMMARY = "{\"id\":40,\"name\":\"Escape E30\",\"brand\":\"BMW\","
            + "\"model\":\"325i\",\"year\":1989,\"username\":\"ana_e30\",\"coverPhotoId\":null}";
    private static final String PROFILE = "{\"profile\":{\"username\":\"ana_e30\",\"bio\":null,\"removed\":false},"
            + "\"moderator\":false}";

    private static final String OIL = "{\"id\":31,\"carId\":7,\"type\":\"OIL\",\"name\":null,\"dueOn\":\"2020-03-03\","
            + "\"dueKm\":95000,\"everyMonths\":12,\"everyKm\":15000,\"status\":\"OVERDUE\","
            + "\"noticeFrom\":\"2020-02-02\",\"kmLeft\":800}";
    private static final String INSURANCE = "{\"id\":32,\"carId\":7,\"type\":\"INSURANCE\",\"name\":null,"
            + "\"dueOn\":\"2199-01-01\",\"dueKm\":null,\"everyMonths\":null,\"everyKm\":null,\"status\":\"OK\","
            + "\"noticeFrom\":\"2198-12-02\",\"kmLeft\":null}";
    private static final String RECORD = "{\"id\":33,\"carId\":7,\"type\":\"OTHER\",\"name\":\"Encerar\","
            + "\"doneOn\":\"2026-01-15\",\"km\":94200,\"cost\":45.50}";

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private TestApp app;
    private final Map<String, MockResponse> responses = new HashMap<>();
    private final BlockingQueue<RecordedRequest> requests = new LinkedBlockingQueue<>();

    @Before
    public void prepareServer() {
        app = (TestApp) RuntimeEnvironment.getApplication();
        app.session().open("token-1");
        app.server.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) {
                requests.add(request);
                MockResponse response = responses.get(request.getMethod() + " " + request.getUrl().encodedPath());
                return response == null ? new MockResponse.Builder().code(404).build() : response;
            }
        });
        respond("GET /api/cars", 200, "[" + CAR + "]");
        respond("GET /api/cars/7", 200, CAR);
        respond("GET /api/cars/7/projects", 200, "[" + PROJECT + "]");
        respond("GET /api/projects/3", 200, PROJECT);
        respond("GET /api/projects/3/modifications", 200, "[" + MODIFICATION + "]");
        respond("GET /api/modifications/5", 200, MODIFICATION);
        respond("GET /api/cars/7/budget", 200, BUDGET);
        respond("GET /api/projects/3/budget", 200, BUDGET);
        respond("GET /api/maintenance/reminders", 200, "[]");
        respond("GET /api/cars/7/maintenance", 200, maintenance("", "", "0.00"));
        respondParts(false, CATALOG_PART, ESTIMATED_PART, OWN_PART);
        respond("GET /api/parts/13", 200, OWN_PART);
    }

    @After
    public void closeServer() {
        app.server.close();
    }

    @Test
    public void withoutSessionTheAppAsksToLogIn() {
        app.session().close();

        Activity garage = open(GarageActivity.class, null);

        assertTrue(garage.isFinishing());
        assertOpened(garage, AuthActivity.class);
    }

    @Test
    public void loginStoresTheTokenAndOpensTheGarage() {
        app.session().close();
        respond("POST /api/auth/login", 200, "{\"accessToken\":\"token-2\",\"tokenType\":\"Bearer\"}");
        Activity screen = open(AuthActivity.class, null);

        type(screen, R.id.email, " ana@example.com ");
        type(screen, R.id.password, "secreta-123");
        screen.findViewById(R.id.save).performClick();
        waitUntil(screen::isFinishing);

        assertEquals("token-2", app.session().token());
        assertOpened(screen, GarageActivity.class);
        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals("ana@example.com", body.get("email").getAsString());
        assertEquals("secreta-123", body.get("password").getAsString());
    }

    @Test
    public void registrationLogsInWithTheSameData() {
        app.session().close();
        respond("POST /api/auth/register", 201, "{\"id\":1}");
        respond("POST /api/auth/login", 200, "{\"accessToken\":\"token-2\"}");
        Activity screen = open(AuthActivity.class, null);

        screen.findViewById(R.id.switch_mode).performClick();
        type(screen, R.id.email, "ana@example.com");
        type(screen, R.id.password, "secreta-123");
        screen.findViewById(R.id.save).performClick();
        waitUntil(screen::isFinishing);

        assertEquals("token-2", app.session().token());
    }

    @Test
    public void wrongPasswordShowsTheServerMessage() {
        app.session().close();
        respond("POST /api/auth/login", 401, "{\"detail\":\"Correo o contraseña incorrectos\"}");
        Activity screen = open(AuthActivity.class, null);

        screen.findViewById(R.id.save).performClick();
        waitUntil(() -> isVisible(screen, R.id.error));

        assertEquals("Correo o contraseña incorrectos", textOf(screen, R.id.error));
        assertFalse(app.session().isOpen());
    }

    @Test
    public void garageShowsCarsAndSendsTheToken() {
        Activity garage = open(GarageActivity.class, null);

        waitUntilListContains(garage, "SEAT Ibiza");

        assertEquals("Bearer token-1", nextRequest("GET").getHeaders().get("Authorization"));
        row(garage, 0).performClick();
        assertEquals(7, assertOpened(garage, CarActivity.class).getLongExtra(CarActivity.EXTRA_ID, 0));
    }

    @Test
    public void emptyGarageInvitesToAddACar() {
        respond("GET /api/cars", 200, "[]");

        Activity garage = open(GarageActivity.class, null);

        waitUntilListContains(garage, app.getString(R.string.garage_empty));
    }

    @Test
    public void rejectedSessionReturnsToLogin() {
        respond("GET /api/cars", 401, "{\"detail\":\"Inicia sesión para continuar\"}");

        Activity garage = open(GarageActivity.class, null);
        waitUntil(garage::isFinishing);

        assertFalse(app.session().isOpen());
        assertTrue(assertOpened(garage, AuthActivity.class).getBooleanExtra(AuthActivity.EXTRA_EXPIRED, false));
    }

    @Test
    public void logoutClosesTheSessionOnTheServerToo() {
        respond("POST /api/auth/logout", 204, "");
        Activity garage = open(GarageActivity.class, null);

        chooseMenu(garage, R.id.logout);
        waitUntil(garage::isFinishing);

        assertEquals("/api/auth/logout", nextRequest("POST").getUrl().encodedPath());
        assertFalse(app.session().isOpen());
    }

    @Test
    public void carShowsItsProjects() {
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));

        waitUntilListContains(car, "Stage 1");
        waitUntilListContains(car, "1234 BCD");
    }

    @Test
    public void deletingACarWarnsFirst() {
        respond("DELETE /api/cars/7", 204, "");
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));

        chooseMenu(car, R.id.delete);
        Dialog dialog = ShadowDialog.getLatestDialog();
        TextView message = dialog.findViewById(android.R.id.message);
        assertEquals(app.getString(R.string.delete_car_message), message.getText().toString());
        assertNull("No se borra nada antes de confirmar", findRequest("DELETE"));

        dialog.findViewById(android.R.id.button1).performClick();
        waitUntil(car::isFinishing);
        assertNotNull(findRequest("DELETE"));
    }

    @Test
    public void invalidFieldsAreMarked() {
        respond("POST /api/cars", 400, "{\"detail\":\"Revisa los datos enviados\","
                + "\"errors\":{\"brand\":\"La marca es obligatoria\"}}");
        Activity form = open(CarFormActivity.class, null);

        form.findViewById(R.id.save).performClick();
        waitUntil(() -> errorOf(form, R.id.brand_layout) != null);

        assertEquals("La marca es obligatoria", errorOf(form, R.id.brand_layout));
        assertFalse(isVisible(form, R.id.error));
        assertFalse(form.isFinishing());
    }

    @Test
    public void addingACarSuggestsBrandsAndTheirModels() {
        respond("GET /api/car-models", 200, "[{\"brand\":\"Audi\",\"models\":[{\"name\":\"A3\",\"body\":\"HATCHBACK\"},"
                + "{\"name\":\"A4\",\"body\":\"SEDAN\"}]},{\"brand\":\"Citroën\",\"models\":[{\"name\":\"C4\",\"body\":\"HATCHBACK\"}]}]");
        respond("POST /api/cars", 201, CAR);
        Activity form = open(CarFormActivity.class, null);

        waitUntil(() -> optionsOf(form, R.id.brand).equals(List.of("Audi", "Citroën")));
        assertEquals(List.of(), optionsOf(form, R.id.model));
        type(form, R.id.brand, "citroen");
        assertEquals(List.of("C4"), optionsOf(form, R.id.model));
        type(form, R.id.brand, "Audi");
        assertEquals(List.of("A3", "A4"), optionsOf(form, R.id.model));

        type(form, R.id.model, "Prototipo");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);
        assertEquals("Prototipo", bodyOf(nextRequest("POST")).get("model").getAsString());
    }

    @Test
    public void projectShowsModificationsWithTheirCosts() {
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));

        waitUntilListContains(project, "Coilovers");
        waitUntilListContains(project, "Comprada · Suspensión");
        waitUntilListContains(project, "Real: 2 × 1.399,99\u00a0€ = 2.799,98\u00a0€");
    }

    @Test
    public void projectShowsItsBudgetAndOpensTheCategories() {
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));

        waitUntilListContains(project, "Margen del presupuesto");
        waitUntilListContains(project, "-1.898,98\u00a0€");
        waitUntilListContains(project, "Falta por comprar");
        waitUntilListContains(project, app.getString(R.string.add_first_photo));
        waitUntilListContains(project, "310,8\u00a0% usado");
        row(project, 1).performClick();

        Activity budget = open(BudgetActivity.class, assertOpened(project, BudgetActivity.class));
        waitUntilListContains(budget, "Total previsto");
        waitUntilListContains(budget, "Suspensión");
        assertFalse("Aquí no hay nada que añadir", isVisible(budget, R.id.add));
    }

    @Test
    public void carShowsItsBudget() {
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));

        waitUntilListContains(car, "310,8\u00a0% usado");
        waitUntilListContains(car, "1234 BCD");
        row(car, 2).performClick();

        open(BudgetActivity.class, assertOpened(car, BudgetActivity.class));
        waitUntil(() -> requests.stream()
                .filter(request -> request.getUrl().encodedPath().equals("/api/cars/7/budget")).count() == 2);
    }

    @Test
    public void budgetWithoutPlannedCostHasNoPercentage() {
        respond("GET /api/projects/3/budget", 200, "{\"total\":" + NO_TOTALS
                + ",\"categories\":[{\"category\":\"OTHER\",\"total\":" + NO_TOTALS + "}]}");
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));

        waitUntilListContains(project, app.getString(R.string.budget_nothing_planned));
    }

    @Test
    public void carOpensItsPowerPerEuro() {
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));

        chooseMenu(car, R.id.power);

        assertOpened(car, PowerActivity.class);
    }

    @Test
    public void powerShowsWhatEachHorsepowerCost() {
        respond("GET /api/cars/7/power-gains", 200, "{\"total\":" + POWER_RESULT + ",\"bestId\":9,\"gains\":["
                + "{\"id\":10,\"carId\":7,\"source\":\"ESTIMATE\",\"measuredOn\":\"2026-05-01\",\"parts\":[],"
                + "\"result\":{\"powerBefore\":180.5}}," + POWER_GAIN + "]}");
        Activity power = open(PowerActivity.class, PowerActivity.ofCar(app, 7));

        waitUntilListContains(power, "Coilovers + Escape");
        waitUntilListContains(power, "En total");
        waitUntilListContains(power, "Tus CV más baratos");
        waitUntilListContains(power, "Banco de potencia · 14 de marzo de 2026");
        waitUntilListContains(power, "150,5 CV → 180,5 CV");
        waitUntilListContains(power, "+30 CV");
        waitUntilListContains(power, "10,00\u00a0€");
        waitUntilListContains(power, "Falta la potencia de después.");
        row(power, 2).performClick();
        assertEquals(9, assertOpened(power, PowerFormActivity.class).getLongExtra(PowerFormActivity.EXTRA_ID, 0));
    }

    @Test
    public void withoutPowerTheScreenExplainsWhatItIsFor() {
        respond("GET /api/cars/7/power-gains", 200, "{\"total\":null,\"bestId\":null,\"gains\":[]}");
        Activity power = open(PowerActivity.class, PowerActivity.ofCar(app, 7));

        waitUntilListContains(power, app.getString(R.string.power_empty));
    }

    @Test
    public void powerGainIsSentWithItsParts() {
        respond("GET /api/cars/7/power-gains/parts", 200, "[" + POWER_PARTS + "]");
        respond("POST /api/cars/7/power-gains", 201, POWER_GAIN);
        Activity form = open(PowerFormActivity.class, new Intent().putExtra(PowerFormActivity.EXTRA_PARENT_ID, 7L));
        ViewGroup parts = form.findViewById(R.id.parts);
        waitUntil(() -> parts.getChildCount() == 2);
        assertEquals("Escape\nStage 1 · Planificada · sin coste real",
                ((CheckBox) parts.getChildAt(1)).getText().toString());

        type(form, R.id.power_before, "150,55");
        form.findViewById(R.id.save).performClick();
        assertEquals(app.getString(R.string.invalid_power), errorOf(form, R.id.power_before_layout));
        assertNull(findRequest("POST"));

        type(form, R.id.power_before, "150,5");
        parts.getChildAt(0).performClick();
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals("150.5", body.get("powerBefore").getAsString());
        assertNull("La de después se puede dejar para más tarde", body.get("powerAfter"));
        assertEquals("DYNO", body.get("source").getAsString());
        assertEquals("[5]", body.get("modificationIds").toString());
    }

    @Test
    public void rotatingKeepsThePowerAndTheChosenParts() {
        respond("GET /api/power-gains/9", 200, POWER_GAIN);
        respond("GET /api/cars/7/power-gains/parts", 200, "[" + POWER_PARTS + "]");
        ActivityController<PowerFormActivity> controller = Robolectric.buildActivity(PowerFormActivity.class,
                new Intent().putExtra(PowerFormActivity.EXTRA_ID, 9L)).setup();
        Activity before = controller.get();
        waitUntil(() -> ((ViewGroup) before.findViewById(R.id.parts)).getChildCount() == 2);
        type(before, R.id.power_after, "190");
        ((ViewGroup) before.findViewById(R.id.parts)).getChildAt(1).performClick();

        controller.recreate();
        Activity after = controller.get();
        shadowOf(Looper.getMainLooper()).idle();

        ViewGroup parts = after.findViewById(R.id.parts);
        assertEquals("150,5", textOf(after, R.id.power_before));
        assertEquals("190", textOf(after, R.id.power_after));
        assertEquals("14 de marzo de 2026", textOf(after, R.id.date));
        assertTrue(((CheckBox) parts.getChildAt(0)).isChecked());
        assertFalse(((CheckBox) parts.getChildAt(1)).isChecked());
    }

    @Test
    public void deletingAPowerGainWarnsFirst() {
        respond("GET /api/power-gains/9", 200, POWER_GAIN);
        respond("DELETE /api/power-gains/9", 204, "");
        Activity form = open(PowerFormActivity.class, new Intent().putExtra(PowerFormActivity.EXTRA_ID, 9L));

        chooseMenu(form, R.id.delete);
        assertNull("No se borra nada antes de confirmar", findRequest("DELETE"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(form::isFinishing);

        assertNotNull(findRequest("DELETE"));
    }

    @Test
    public void projectWithoutModificationsShowsNoBudget() {
        respond("GET /api/projects/3/modifications", 200, "[]");
        respond("GET /api/projects/3/budget", 200, "{\"total\":" + NO_TOTALS + ",\"categories\":[]}");
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));

        waitUntilListContains(project, app.getString(R.string.modifications_empty));
        waitUntil(() -> !isVisible(project, R.id.progress));

        assertEquals("Solo la portada y el aviso", 2,
                ((RecyclerView) project.findViewById(R.id.list)).getAdapter().getItemCount());
    }

    @Test
    public void newModificationIsSentWithExactAmounts() {
        respond("POST /api/projects/3/modifications", 201, MODIFICATION);
        Activity form = open(ModificationFormActivity.class,
                new Intent().putExtra(ModificationFormActivity.EXTRA_PARENT_ID, 3L));

        assertFalse("Una pieza planificada no pide coste real", isVisible(form, R.id.actual_cost_layout));
        type(form, R.id.name, "Coilovers");
        choose(form, R.id.category, 3);
        choose(form, R.id.status, 1);
        assertTrue(isVisible(form, R.id.actual_cost_layout));
        type(form, R.id.planned_cost, "450,5");
        type(form, R.id.actual_cost, "0");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals("SUSPENSION", body.get("category").getAsString());
        assertEquals("PURCHASED", body.get("status").getAsString());
        assertEquals("450.5", body.get("plannedCost").getAsString());
        assertEquals("0", body.get("actualCost").getAsString());
        assertFalse(body.has("quantity"));
    }

    @Test
    public void unreadableAmountIsNotSent() {
        Activity form = open(ModificationFormActivity.class,
                new Intent().putExtra(ModificationFormActivity.EXTRA_PARENT_ID, 3L));

        type(form, R.id.planned_cost, "1.200,50");
        form.findViewById(R.id.save).performClick();

        assertEquals(app.getString(R.string.invalid_cost), errorOf(form, R.id.planned_cost_layout));
        assertNull(findRequest("POST"));
    }

    @Test
    public void rotatingKeepsWhatWasBeingEdited() {
        ActivityController<ModificationFormActivity> controller = Robolectric.buildActivity(
                ModificationFormActivity.class, new Intent().putExtra(ModificationFormActivity.EXTRA_ID, 5L)).setup();
        Activity before = controller.get();
        waitUntil(() -> textOf(before, R.id.name).equals("Coilovers"));
        type(before, R.id.name, "Amortiguadores");
        choose(before, R.id.status, 2);

        controller.recreate();
        Activity after = controller.get();
        shadowOf(Looper.getMainLooper()).idle();

        assertEquals("Amortiguadores", textOf(after, R.id.name));
        assertEquals("Instalada", textOf(after, R.id.status));
        assertEquals("Suspensión", textOf(after, R.id.category));
        assertEquals("1399,99", textOf(after, R.id.actual_cost));
        AutoCompleteTextView status = after.findViewById(R.id.status);
        assertEquals("El desplegable conserva todas las opciones", 4, status.getAdapter().getCount());
    }

    @Test
    public void failedLoadNeverOverwritesTheSavedData() {
        respond("GET /api/modifications/5", 500, "{}");
        Activity form = open(ModificationFormActivity.class,
                new Intent().putExtra(ModificationFormActivity.EXTRA_ID, 5L));
        waitUntil(() -> isVisible(form, R.id.error));

        respond("GET /api/modifications/5", 200, MODIFICATION);
        form.findViewById(R.id.save).performClick();
        waitUntil(() -> textOf(form, R.id.name).equals("Coilovers"));

        assertNull(findRequest("PUT"));
    }

    @Test
    public void garageOpensTheCatalog() {
        Activity garage = open(GarageActivity.class, null);

        chooseMenu(garage, R.id.catalog);

        assertOpened(garage, CatalogActivity.class);
        assertNull("Abrir el catálogo no cierra la sesión", findRequest("POST"));
    }

    @Test
    public void catalogTellsCheckedPricesFromEstimates() {
        Activity catalog = open(CatalogActivity.class, null);

        waitUntilListContains(catalog, "Brembo Disco Xtra");
        waitUntilListContains(catalog, "130,00\u00a0€ (estimado)");
        waitUntilListContains(catalog, "Otros · Tu pieza");

        row(catalog, 0).performClick();
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertTrue(messageOf(dialog).contains("23/12/2026"));
        assertEquals("Fuera de un proyecto solo se guarda en la lista de deseos", app.getString(R.string.save_wish),
                ((TextView) dialog.findViewById(android.R.id.button1)).getText().toString());
        dialog.findViewById(android.R.id.button3).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("https://example.com/disco", shadowOf(catalog).getNextStartedActivity().getDataString());

        row(catalog, 1).performClick();
        assertTrue(messageOf(ShadowDialog.getLatestDialog()).contains(app.getString(R.string.price_estimated_help)));
    }

    @Test
    public void searchSendsTextCategoryAndOwner() {
        Activity catalog = open(CatalogActivity.class, null);
        waitUntilListContains(catalog, "Brembo Disco Xtra");

        type(catalog, R.id.search, " disco ñ& ");
        choose(catalog, R.id.category_filter, 5);
        ((CheckBox) catalog.findViewById(R.id.only_own)).setChecked(true);

        waitUntil(() -> requests.stream().map(RecordedRequest::getUrl).anyMatch(url ->
                "disco ñ&".equals(url.queryParameter("search"))
                        && "BRAKES".equals(url.queryParameter("category"))
                        && "true".equals(url.queryParameter("own"))));
    }

    @Test
    public void searchExplainsEmptyAndCutResults() {
        respondParts(false);
        waitUntilListContains(open(CatalogActivity.class, null), app.getString(R.string.parts_empty));

        respondParts(true, CATALOG_PART);
        waitUntilListContains(open(CatalogActivity.class, null), app.getString(R.string.parts_more));
    }

    @Test
    public void rotatingKeepsTheSearch() {
        ActivityController<CatalogActivity> controller =
                Robolectric.buildActivity(CatalogActivity.class).setup();
        type(controller.get(), R.id.search, "disco");
        choose(controller.get(), R.id.category_filter, 5);

        controller.recreate();
        Activity after = controller.get();
        requests.clear();
        controller.pause().stop().start().resume();
        waitUntil(() -> findRequest("GET") != null);

        assertEquals("disco", textOf(after, R.id.search));
        assertEquals("Frenos", textOf(after, R.id.category_filter));
        assertEquals("disco", nextRequest("GET").getUrl().queryParameter("search"));
        assertEquals("BRAKES", nextRequest("GET").getUrl().queryParameter("category"));
    }

    @Test
    public void catalogSaysIfAPartNeedsHomologation() {
        respond("GET /api/homologation/part", 200, "{\"topic\":" + TOPIC + "}");
        Activity catalog = open(CatalogActivity.class, new Intent());
        waitUntilListContains(catalog, "Brembo Disco Xtra");

        row(catalog, 0).performClick();

        TextView message = ShadowDialog.getLatestDialog().findViewById(android.R.id.message);
        waitUntil(() -> message.getText().toString().contains("Suele ser reforma"));
        assertTrue(message.getText().toString().contains("Papeles habituales: proyecto técnico."));
    }

    @Test
    public void projectShowsTheHomologationOfItsModifications() {
        respond("GET /api/homologation", 200, GUIDE);
        respond("GET /api/projects/3/homologation", 200, "{\"modifications\":[{\"modificationId\":5,"
                + "\"name\":\"Kit de frenos\",\"category\":\"BRAKES\",\"topic\":" + TOPIC + "},{\"modificationId\":6,"
                + "\"name\":\"Cosa rara\",\"category\":\"OTHER\",\"topic\":null}]}");
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));
        chooseMenu(project, R.id.homologation);
        Activity screen = open(HomologationActivity.class, assertOpened(project, HomologationActivity.class));

        waitUntilListContains(screen, "Kit de frenos");
        assertTrue(listContains(screen, "no un consejo legal"));
        assertTrue(listContains(screen, "Consulta con tu ITV"));
        row(screen, 1).performClick();
        TextView message = ShadowDialog.getLatestDialog().findViewById(android.R.id.message);
        assertTrue(message.getText().toString().contains("• Proyecto técnico. Lo redacta un técnico."));
    }

    @Test
    public void garageOpensTheHomologationGuide() {
        respond("GET /api/homologation", 200, GUIDE);
        Activity garage = open(GarageActivity.class, new Intent());
        chooseMenu(garage, R.id.homologation);
        Activity screen = open(HomologationActivity.class, assertOpened(garage, HomologationActivity.class));

        waitUntilListContains(screen, "Frenos y pinzas");
        waitUntilListContains(screen, "Manual de Reformas");
        assertTrue(listContains(screen, "23 de diciembre de 2026"));
    }

    @Test
    public void projectAddsAPartFromTheCatalog() {
        respond("POST /api/projects/3/parts", 201, MODIFICATION);
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));
        chooseOption(project, 0);
        Activity catalog = open(CatalogActivity.class, assertOpened(project, CatalogActivity.class));
        waitUntilListContains(catalog, "Brembo Disco Xtra");

        row(catalog, 0).performClick();
        assertNull("No se añade nada antes de confirmar", findRequest("POST"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(catalog::isFinishing);

        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals(11, body.get("partId").getAsLong());
        assertEquals(1, body.get("quantity").getAsInt());
    }

    @Test
    public void projectStillAddsModificationsByHand() {
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));

        chooseOption(project, 1);

        assertEquals(3, assertOpened(project, ModificationFormActivity.class)
                .getLongExtra(ModificationFormActivity.EXTRA_PARENT_ID, 0));
    }

    @Test
    public void ownPartCanBeEdited() {
        respond("PUT /api/parts/13", 200, OWN_PART);
        Activity catalog = open(CatalogActivity.class, null);
        waitUntilListContains(catalog, "Soporte casero");
        row(catalog, 2).performClick();
        Activity form = open(PartFormActivity.class, assertOpened(catalog, PartFormActivity.class));
        waitUntil(() -> textOf(form, R.id.price).equals("20,50"));

        type(form, R.id.price, "25");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("PUT"));
        assertEquals("Soporte casero", body.get("name").getAsString());
        assertEquals("OTHER", body.get("category").getAsString());
        assertEquals("25", body.get("price").getAsString());
    }

    @Test
    public void newPartIsCreated() {
        respond("POST /api/parts", 201, OWN_PART);
        Activity catalog = open(CatalogActivity.class, null);
        catalog.findViewById(R.id.add).performClick();
        Activity form = open(PartFormActivity.class, assertOpened(catalog, PartFormActivity.class));

        type(form, R.id.name, "Soporte casero");
        choose(form, R.id.category, 9);
        type(form, R.id.price, "20,50");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals("20.50", body.get("price").getAsString());
        assertFalse(body.has("brand"));
    }

    @Test
    public void catalogPartIsSavedInTheWishlist() {
        respond("PUT /api/wishlist/11", 204, "");
        Activity catalog = open(CatalogActivity.class, null);
        waitUntilListContains(catalog, "Brembo Disco Xtra");

        row(catalog, 0).performClick();
        press(android.R.id.button1);

        waitUntil(() -> app.getString(R.string.wish_saved).equals(ShadowToast.getTextOfLatestToast()));
        assertNotNull(findPath("/api/wishlist/11"));
    }

    @Test
    public void ownPartIsSavedInTheWishlistFromItsForm() {
        respond("PUT /api/wishlist/13", 204, "");
        Activity form = open(PartFormActivity.class, new Intent().putExtra(PartFormActivity.EXTRA_ID, 13L));

        chooseMenu(form, R.id.save_wish);

        waitUntil(() -> app.getString(R.string.wish_saved).equals(ShadowToast.getTextOfLatestToast()));
        assertFalse(form.isFinishing());
    }

    @Test
    public void wishMovesToTheChosenProjectAndOpensItOnce() {
        respond("GET /api/wishlist", 200, "[" + CATALOG_PART + "," + OWN_PART + "]");
        respond("GET /api/projects", 200,
                "[{\"id\":2,\"name\":\"Otro\",\"carBrand\":\"BMW\",\"carModel\":\"325i\"},"
                        + "{\"id\":3,\"name\":\"Stage 1\",\"carBrand\":\"SEAT\",\"carModel\":\"Ibiza\"}]");
        respond("POST /api/wishlist/11/move", 201, MODIFICATION);
        ActivityController<WishlistActivity> controller = Robolectric.buildActivity(WishlistActivity.class).setup();
        Activity wishlist = controller.get();
        waitUntilListContains(wishlist, "Soporte casero");

        // La primera fila es la explicación de la lista.
        row(wishlist, 1).performClick();
        Dialog details = ShadowDialog.getLatestDialog();
        press(android.R.id.button1);
        waitUntil(() -> ShadowDialog.getLatestDialog() != details);
        ListView projects = ((AlertDialog) ShadowDialog.getLatestDialog()).getListView();
        assertEquals("SEAT Ibiza · Stage 1", projects.getAdapter().getItem(1));
        assertNull("No se mueve nada antes de elegir", findRequest("POST"));
        projects.performItemClick(null, 1, 1);

        waitUntil(() -> shadowOf(wishlist).peekNextStartedActivity() != null);
        assertEquals(3, bodyOf(nextRequest("POST")).get("projectId").getAsLong());
        assertEquals(3, assertOpened(wishlist, ProjectActivity.class).getLongExtra(ProjectActivity.EXTRA_ID, 0));
        controller.recreate();
        shadowOf(Looper.getMainLooper()).idle();
        assertNull("Al girar no se abre otra vez", shadowOf(controller.get()).getNextStartedActivity());
    }

    @Test
    public void withoutProjectsAWishCannotMove() {
        respond("GET /api/wishlist", 200, "[" + CATALOG_PART + "]");
        respond("GET /api/projects", 200, "[]");
        Activity wishlist = open(WishlistActivity.class, null);
        waitUntilListContains(wishlist, "Brembo Disco Xtra");

        row(wishlist, 1).performClick();
        Dialog details = ShadowDialog.getLatestDialog();
        press(android.R.id.button1);
        waitUntil(() -> ShadowDialog.getLatestDialog() != details);

        assertEquals(app.getString(R.string.no_projects_message), messageOf(ShadowDialog.getLatestDialog()));
    }

    @Test
    public void removedWishLeavesTheList() {
        respond("GET /api/wishlist", 200, "[" + CATALOG_PART + "]");
        respond("DELETE /api/wishlist/11", 204, "");
        Activity garage = open(GarageActivity.class, null);
        chooseMenu(garage, R.id.wishlist);
        Activity wishlist = open(WishlistActivity.class, assertOpened(garage, WishlistActivity.class));
        waitUntilListContains(wishlist, "Brembo Disco Xtra");

        respond("GET /api/wishlist", 200, "[]");
        row(wishlist, 1).performClick();
        press(android.R.id.button2);

        waitUntilListContains(wishlist, app.getString(R.string.wishlist_empty));
        assertNotNull(findRequest("DELETE"));
    }

    @Test
    public void carCoverIsTheNewestPhotoAndOpensThemAll() {
        respond("GET /api/cars/7", 200, CAR.replace("\"notes\"", "\"coverPhotoId\":23,\"notes\""));
        respond("GET /api/cars/7/photos", 200, "[]");
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));

        waitUntilListContains(car, app.getString(R.string.photos));
        waitUntil(() -> findPath("/api/photos/23/image") != null);
        assertEquals("Bearer token-1", findPath("/api/photos/23/image").getHeaders().get("Authorization"));

        row(car, 0).performClick();
        Activity photos = open(PhotosActivity.class, assertOpened(car, PhotosActivity.class));
        waitUntilListContains(photos, app.getString(R.string.photos_empty));
    }

    @Test
    public void projectShowsOnlyItsOwnPhotos() {
        respond("GET /api/projects/3/photos", 200, "[" + AFTER_PHOTO + "]");
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));
        waitUntilListContains(project, app.getString(R.string.add_first_photo));

        row(project, 0).performClick();

        Activity photos = open(PhotosActivity.class, assertOpened(project, PhotosActivity.class));
        waitUntilListContains(photos, "20 de noviembre de 2026");
    }

    @Test
    public void photosShowTheFirstBeforeNextToTheLastAfter() {
        respond("GET /api/cars/7/photos", 200, "[" + String.join(",", AFTER_PHOTO,
                photo(22, "BEFORE", "2026-04-01", "null"), BEFORE_PHOTO) + "]");
        Activity photos = open(PhotosActivity.class, PhotosActivity.ofCar(app, 7));

        waitUntilListContains(photos, app.getString(R.string.before_and_after));
        waitUntilListContains(photos, "Después · Stage 1");

        assertEquals("14 de marzo de 2026", textOf(photos, R.id.before_date));
        assertEquals("20 de noviembre de 2026", textOf(photos, R.id.after_date));
    }

    @Test
    public void withoutAnAfterThereIsNothingToCompare() {
        respond("GET /api/cars/7/photos", 200, "[" + BEFORE_PHOTO + "]");
        Activity photos = open(PhotosActivity.class, PhotosActivity.ofCar(app, 7));

        waitUntilListContains(photos, "14 de marzo de 2026");

        assertNull(photos.findViewById(R.id.before_date));
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void newPhotoIsSentReducedUprightAndWithoutHiddenData() throws IOException {
        respond("POST /api/projects/3/photos", 201, AFTER_PHOTO);
        Activity form = open(PhotoFormActivity.class, PhotoFormActivity.toAdd(app, sidewaysPhoto(), 3, false));

        waitUntil(() -> textOf(form, R.id.date).equals("3 de febrero de 2025"));
        form.findViewById(R.id.stage_after).performClick();
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        ByteString body = nextRequest("POST").getBody();
        String text = body.string(StandardCharsets.ISO_8859_1);
        assertTrue(text.contains("name=\"stage\""));
        assertTrue(text.contains("AFTER"));
        assertTrue(text.contains("2025-02-03"));
        assertFalse("Los datos ocultos no salen del móvil", text.contains("Exif"));
        byte[] bytes = body.toByteArray();
        int start = body.indexOf(ByteString.decodeHex("ffd8ff"));
        Bitmap sent = BitmapFactory.decodeByteArray(bytes, start, bytes.length - start);
        assertEquals(1024, sent.getWidth());
        assertEquals(2048, sent.getHeight());
    }

    @Test
    public void unreadablePhotoIsExplained() {
        Uri missing = Uri.fromFile(new File(folder.getRoot(), "no-existe.jpg"));
        Activity form = open(PhotoFormActivity.class, PhotoFormActivity.toAdd(app, missing, 7, true));

        form.findViewById(R.id.save).performClick();
        waitUntil(() -> isVisible(form, R.id.error));

        assertEquals(app.getString(R.string.photo_unreadable), textOf(form, R.id.error));
        assertFalse(form.isFinishing());
    }

    @Test
    public void photoCanBeEdited() {
        respond("GET /api/photos/21", 200, BEFORE_PHOTO);
        respond("PUT /api/photos/21", 200, BEFORE_PHOTO);
        Activity form = open(PhotoFormActivity.class, new Intent().putExtra(PhotoFormActivity.EXTRA_ID, 21L));
        waitUntil(() -> textOf(form, R.id.date).equals("14 de marzo de 2026"));

        form.findViewById(R.id.date).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        ShadowDialog.getLatestDialog().findViewById(com.google.android.material.R.id.confirm_button).performClick();
        form.findViewById(R.id.stage_during).performClick();
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("PUT"));
        assertEquals("DURING", body.get("stage").getAsString());
        assertEquals("El calendario no cambia de día", "2026-03-14", body.get("takenOn").getAsString());
    }

    @Test
    public void deletingAPhotoWarnsFirst() {
        respond("GET /api/photos/21", 200, BEFORE_PHOTO);
        respond("DELETE /api/photos/21", 204, "");
        Activity form = open(PhotoFormActivity.class, new Intent().putExtra(PhotoFormActivity.EXTRA_ID, 21L));

        chooseMenu(form, R.id.delete);
        assertNull("No se borra nada antes de confirmar", findRequest("DELETE"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(form::isFinishing);

        assertNotNull(findRequest("DELETE"));
    }

    @Test
    public void exploreShowsBuildsAndSearches() {
        respond("GET /api/builds", 200, "{\"builds\":[" + BUILD_SUMMARY + "],\"hasMore\":false}");
        Activity explore = open(ExploreActivity.class, null);
        waitUntilListContains(explore, "Escape E30");
        waitUntilListContains(explore, "@ana_e30");

        type(explore, R.id.search, " bmw ");
        waitUntil(() -> {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300));
            return requests.stream().anyMatch(request -> "bmw".equals(request.getUrl().queryParameter("search")));
        });

        row(explore, 0).performClick();
        assertOpened(explore, BuildActivity.class);
    }

    @Test
    public void sharedBuildWithoutCostsShowsNoAmounts() {
        respond("GET /api/builds/40", 200, build("null", "null"));
        Activity build = open(BuildActivity.class, BuildActivity.of(app, 40));

        waitUntilListContains(build, "BMW 325i · 1989 · 2.5 M20");
        waitUntilListContains(build, "Instalada · Escape · 2 unidades");
        waitUntilListContains(build, "14 de marzo de 2026");

        assertFalse(listContains(build, "€"));
        assertFalse(listContains(build, "Margen del presupuesto"));
        assertNotNull("Las fotos se piden como parte del build", waitForPath("/api/builds/40/photos/21/image"));
        assertNull(findPath("/api/photos/21/image"));
    }

    @Test
    public void sharedBuildWithCostsShowsTheBudget() {
        respond("GET /api/builds/40", 200, build(TOTALS, "450.50"));
        Activity build = open(BuildActivity.class, BuildActivity.of(app, 40));

        waitUntilListContains(build, "Margen del presupuesto");
        waitUntilListContains(build, "Previsto: 2 × 450,50\u00a0€ = 901,00\u00a0€");
    }

    @Test
    public void reportNeedsAReason() {
        respond("GET /api/builds/40", 200, build("null", "null"));
        respond("POST /api/builds/40/reports", 204, "");
        Activity build = open(BuildActivity.class, BuildActivity.of(app, 40));
        waitUntilListContains(build, "@ana_e30");

        chooseMenu(build, R.id.report);
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        View send = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        assertFalse(send.isEnabled());
        ((RadioGroup) dialog.findViewById(R.id.reasons)).getChildAt(1).performClick();
        assertTrue(send.isEnabled());
        send.performClick();
        waitUntil(() -> findRequest("POST") != null);

        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals("PERSONAL_DATA", body.get("reason").getAsString());
        assertFalse(body.has("details"));
    }

    @Test
    @Config(qualifiers = "w400dp-h2000dp")
    public void carShowsWhatOthersDidWithTheSameModel() {
        String similar = BUILD_SUMMARY.replace("}", ",\"modifications\":[\"Llantas\",\"Frenos\",\"Escape\",\"Faros\"],"
                + "\"budget\":%s}");
        respond("GET /api/cars/7/similar-builds", 200, "{\"builds\":[" + similar.formatted(TOTALS) + ","
                + similar.replace("\"id\":40", "\"id\":41").formatted("null") + "],\"hasMore\":false}");
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));

        waitUntilListContains(car, "Otros SEAT Ibiza");
        waitUntilListContains(car, "Llantas, Frenos, Escape y 1 más");
        waitUntilListContains(car, "2.799,98\u00a0€ gastados de 901,00\u00a0€ previstos");
        waitUntilListContains(car, "No enseña los costes");
        waitUntilListContains(car, "310,8\u00a0% usado");

        RecyclerView list = car.findViewById(R.id.list);
        list.getChildAt(list.getChildCount() - 1).performClick();
        assertEquals(41, assertOpened(car, BuildActivity.class).getLongExtra("id", 0));
    }

    @Test
    @Config(qualifiers = "w400dp-h2000dp")
    public void carIsStillUsableWithoutTheBuildsOfOthers() {
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));
        waitUntilListContains(car, app.getString(R.string.similar_failed));
        waitUntilListContains(car, "Stage 1");

        respond("GET /api/cars/7/similar-builds", 200, "{\"builds\":[],\"hasMore\":false}");
        Activity again = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));
        waitUntilListContains(again, "Todavía nadie más ha compartido un build de un SEAT Ibiza.");
    }

    @Test
    public void ownerCreatesAndCancelsTheQr() {
        String own = build("null", "null").replace("\"own\":false", "\"own\":true");
        respond("GET /api/builds/40", 200, own);
        respond("GET /api/projects/40/qr", 200, "{\"active\":false,\"url\":null,\"local\":true,\"modules\":null}");
        String active = "{\"active\":true,\"url\":\"http://localhost:5173/qr/abc\",\"local\":true,"
                + "\"modules\":[\"10\",\"01\"]}";
        Activity build = open(BuildActivity.class, BuildActivity.of(app, 40));
        waitUntilListContains(build, "@ana_e30");
        chooseMenu(build, R.id.qr);
        Activity qr = open(QrActivity.class, assertOpened(build, QrActivity.class));
        waitUntilListContains(qr, "todavía no funciona en el móvil de otra persona");
        waitUntil(() -> "Crear QR".equals(textOf(qr, R.id.add)));
        assertNull(qr.findViewById(R.id.poster));

        respond("PUT /api/projects/40/qr", 200, active);
        respond("GET /api/projects/40/qr", 200, active);
        qr.findViewById(R.id.add).performClick();
        waitUntil(() -> qr.findViewById(R.id.poster) != null && "Imprimir cartel".equals(textOf(qr, R.id.add)));

        respond("DELETE /api/projects/40/qr", 204, "");
        respond("GET /api/projects/40/qr", 200, "{\"active\":false,\"url\":null,\"local\":false,\"modules\":null}");
        chooseMenu(qr, R.id.cancel_qr);
        assertNull("No se anula nada antes de confirmar", findRequest("DELETE"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(() -> "Crear QR".equals(textOf(qr, R.id.add)) && qr.findViewById(R.id.poster) == null);
        assertFalse(listContains(qr, "todavía no funciona"));
    }

    @Test
    public void sharingWithoutProfileAsksToCreateIt() {
        respond("GET /api/projects/3/sharing", 200, sharing(false, false));
        respond("GET /api/profile", 200, "{\"profile\":null,\"moderator\":false}");
        Activity form = open(SharingFormActivity.class, new Intent().putExtra(SharingFormActivity.EXTRA_ID, 3L));
        waitUntil(() -> ShadowDialog.getLatestDialog() != null);

        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        shadowOf(Looper.getMainLooper()).idle();

        assertOpened(form, ProfileFormActivity.class);
    }

    @Test
    public void projectIsSharedWithoutCostsUnlessChosen() {
        respond("GET /api/projects/3/sharing", 200, sharing(false, false));
        respond("GET /api/profile", 200, PROFILE);
        respond("PUT /api/projects/3/sharing", 200, sharing(true, false));
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));
        chooseMenu(project, R.id.share);
        Activity form = open(SharingFormActivity.class, assertOpened(project, SharingFormActivity.class));
        waitUntil(() -> findPath("/api/projects/3/sharing") != null && form.findViewById(R.id.save).isEnabled());

        type(form, R.id.description, "Mi primer build");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("PUT"));
        assertEquals("Mi primer build", body.get("description").getAsString());
        assertFalse(body.get("showCosts").getAsBoolean());
    }

    @Test
    public void editingASharedProjectKeepsItsCostsVisible() {
        respond("GET /api/projects/3/sharing", 200,
                "{\"shared\":true,\"description\":\"Hola\",\"showCosts\":true,\"removed\":false}");
        respond("GET /api/profile", 200, PROFILE);
        respond("PUT /api/projects/3/sharing", 200, sharing(true, false));
        Activity form = open(SharingFormActivity.class, new Intent().putExtra(SharingFormActivity.EXTRA_ID, 3L));
        waitUntil(() -> textOf(form, R.id.description).equals("Hola"));

        assertTrue(((CheckBox) form.findViewById(R.id.show_costs)).isChecked());
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        assertTrue(bodyOf(nextRequest("PUT")).get("showCosts").getAsBoolean());
    }

    @Test
    public void unsharingWarnsFirst() {
        respond("GET /api/projects/3/sharing", 200, sharing(true, false));
        respond("GET /api/profile", 200, PROFILE);
        respond("DELETE /api/projects/3/sharing", 204, "");
        Activity form = open(SharingFormActivity.class, new Intent().putExtra(SharingFormActivity.EXTRA_ID, 3L));
        waitUntil(() -> ((Toolbar) form.findViewById(R.id.toolbar)).getMenu().size() > 0);

        chooseMenu(form, R.id.unshare);
        assertNull("No se deja de compartir antes de confirmar", findRequest("DELETE"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(form::isFinishing);

        assertNotNull(findRequest("DELETE"));
    }

    @Test
    public void removedProjectCannotBeSharedAgain() {
        respond("GET /api/projects/3/sharing", 200, sharing(true, true));
        respond("GET /api/profile", 200, PROFILE);
        Activity form = open(SharingFormActivity.class, new Intent().putExtra(SharingFormActivity.EXTRA_ID, 3L));

        waitUntil(() -> isVisible(form, R.id.error));

        assertEquals(app.getString(R.string.share_removed), textOf(form, R.id.error));
        assertFalse(form.findViewById(R.id.save).isEnabled());
    }

    @Test
    public void profileCanBeCreated() {
        respond("GET /api/profile", 200, "{\"profile\":null,\"moderator\":false}");
        respond("PUT /api/profile", 200, "{\"username\":\"ana_e30\",\"bio\":null,\"removed\":false}");
        Activity profile = open(OwnProfileActivity.class, null);
        waitUntilListContains(profile, app.getString(R.string.own_profile_empty));
        assertFalse(isMenuItemVisible(profile, R.id.reports));
        profile.findViewById(R.id.add).performClick();

        Activity form = open(ProfileFormActivity.class, assertOpened(profile, ProfileFormActivity.class));
        type(form, R.id.username, "ana_e30");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        assertEquals("ana_e30", bodyOf(nextRequest("PUT")).get("username").getAsString());
    }

    @Test
    public void profileShowsItsBuilds() {
        respond("GET /api/profiles/ana_e30", 200, "{\"username\":\"ana_e30\",\"bio\":\"Clásicos\",\"own\":false,"
                + "\"builds\":[" + BUILD_SUMMARY + "]}");
        Activity profile = open(ProfileActivity.class, ProfileActivity.of(app, "ana_e30"));

        waitUntilListContains(profile, "Clásicos");
        waitUntilListContains(profile, "Escape E30");
        assertTrue(isMenuItemVisible(profile, R.id.report));
    }

    @Test
    public void moderatorRemovesAReportedBuild() {
        respond("GET /api/profile", 200, "{\"profile\":null,\"moderator\":true}");
        respond("GET /api/moderation/reports", 200, "[{\"buildId\":40,\"buildName\":\"Escape E30\","
                + "\"username\":\"ana_e30\",\"text\":null,\"removed\":false,"
                + "\"reports\":[{\"reason\":\"SPAM\",\"details\":\"Vende relojes\"}]}]");
        respond("PUT /api/moderation/builds/40", 204, "");
        Activity profile = open(OwnProfileActivity.class, null);
        waitUntil(() -> isMenuItemVisible(profile, R.id.reports));
        chooseMenu(profile, R.id.reports);
        Activity reports = open(ModerationActivity.class, assertOpened(profile, ModerationActivity.class));
        waitUntilListContains(reports, "Es publicidad o spam: Vende relojes");

        row(reports, 0).performClick();
        assertNull(findRequest("PUT"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(() -> findRequest("PUT") != null);

        assertEquals("REMOVE", bodyOf(nextRequest("PUT")).get("decision").getAsString());
    }

    @Test
    public void garageShowsOnlyThePendingReminders() {
        respond("GET /api/maintenance/reminders", 200, "[" + ofCar(OIL) + "," + ofCar(INSURANCE) + "]");
        Activity garage = open(GarageActivity.class, null);

        waitUntilListContains(garage, "Cambio de aceite · SEAT Ibiza");
        assertFalse(listContains(garage, "Seguro"));
        row(garage, 0).performClick();

        Activity maintenance = open(MaintenanceActivity.class, assertOpened(garage, MaintenanceActivity.class));
        waitUntilListContains(maintenance, app.getString(R.string.mileage_missing));
    }

    @Test
    public void carShowsTheNextReminderAndWhatWasSpent() {
        // Sin presupuesto, para que todo quepa en la pantalla.
        respond("GET /api/cars/7/budget", 200, "{\"total\":" + NO_TOTALS + ",\"categories\":[]}");
        respond("GET /api/cars/7/maintenance", 200, maintenance(OIL, RECORD, "45.50"));
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));

        waitUntilListContains(car, "Cambio de aceite: Ya toca · Venció el 3 de marzo de 2020");
        waitUntilListContains(car, "Gastado: 45,50\u00a0€");
        waitUntilListContains(car, "Stage 1");
    }

    @Test
    public void maintenanceShowsRemindersHistoryAndSpending() {
        respond("GET /api/cars/7/maintenance", 200, maintenance(OIL + "," + INSURANCE, RECORD, "45.50"));
        Activity screen = open(MaintenanceActivity.class, MaintenanceActivity.of(app, 7));

        waitUntilListContains(screen, "A los 95.000\u00a0km (faltan 800\u00a0km)");
        waitUntilListContains(screen, "Se repite cada 12 meses o 15.000\u00a0km");
        waitUntilListContains(screen, "Total gastado en el coche: 145,50\u00a0€");
        waitUntilListContains(screen, "15 de enero de 2026 · 94.200\u00a0km");
        row(screen, 1).performClick();
        assertEquals(7, assertOpened(screen, MileageFormActivity.class).getLongExtra(MileageFormActivity.EXTRA_ID, 0));
    }

    @Test
    public void aReminderCanBeMarkedAsDone() {
        respond("GET /api/cars/7/maintenance", 200, maintenance(OIL, "", "0.00"));
        respond("POST /api/maintenance/reminders/31/done", 201, RECORD);
        Activity screen = open(MaintenanceActivity.class, MaintenanceActivity.of(app, 7));
        waitUntilListContains(screen, "Cambio de aceite");
        // 0 gasto, 1 kilómetros, 2 título de los avisos, 3 el aviso.
        row(screen, 3).performClick();
        ((AlertDialog) ShadowDialog.getLatestDialog()).getListView().performItemClick(null, 0, 0);

        Activity form = open(RecordFormActivity.class, assertOpened(screen, RecordFormActivity.class));
        assertFalse("El tipo es el del aviso", isVisible(form, R.id.type_layout));
        type(form, R.id.km, "95.300");
        type(form, R.id.cost, "85,5");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals(95300, body.get("km").getAsInt());
        assertEquals("85.5", body.get("cost").getAsString());
        assertTrue(body.has("doneOn"));
    }

    @Test
    public void newReminderIsSentAndItsFieldsAreMarked() {
        respond("POST /api/cars/7/maintenance/reminders", 400, "{\"detail\":\"Revisa los datos enviados\","
                + "\"errors\":{\"dueKm\":\"Indica a cuántos kilómetros toca la próxima vez\"}}");
        Activity form = open(ReminderFormActivity.class,
                new Intent().putExtra(ReminderFormActivity.EXTRA_PARENT_ID, 7L));

        assertFalse(isVisible(form, R.id.name_layout));
        assertFalse(isVisible(form, R.id.cost_layout));
        choose(form, R.id.type, 10);
        assertTrue(isVisible(form, R.id.name_layout));
        type(form, R.id.name, "Encerar");
        type(form, R.id.every_km, "9.5");
        form.findViewById(R.id.save).performClick();
        assertEquals(app.getString(R.string.invalid_km), errorOf(form, R.id.every_km_layout));
        assertNull(findRequest("POST"));

        type(form, R.id.every_km, "5000");
        form.findViewById(R.id.save).performClick();
        waitUntil(() -> errorOf(form, R.id.km_layout) != null);
        JsonObject body = bodyOf(nextRequest("POST"));
        assertEquals("OTHER", body.get("type").getAsString());
        assertEquals("Encerar", body.get("name").getAsString());
        assertEquals(5000, body.get("everyKm").getAsInt());
    }

    @Test
    public void editingAReminderKeepsItsDataAndTheDateCanBeRemoved() {
        respond("GET /api/maintenance/reminders/31", 200, OIL);
        respond("PUT /api/maintenance/reminders/31", 200, OIL);
        Activity form = open(ReminderFormActivity.class,
                new Intent().putExtra(ReminderFormActivity.EXTRA_ID, 31L));
        waitUntil(() -> textOf(form, R.id.day).equals("3 de marzo de 2020"));

        form.findViewById(R.id.day_layout).findViewById(com.google.android.material.R.id.text_input_end_icon)
                .performClick();
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        JsonObject body = bodyOf(nextRequest("PUT"));
        assertFalse(body.has("dueOn"));
        assertEquals("OIL", body.get("type").getAsString());
        assertEquals(95000, body.get("dueKm").getAsInt());
        assertEquals(12, body.get("everyMonths").getAsInt());
    }

    @Test
    public void kilometresAreUpdated() {
        respond("GET /api/cars/7/mileage", 200, "{\"km\":94200,\"updatedOn\":\"2026-01-15\"}");
        respond("PUT /api/cars/7/mileage", 200, "{\"km\":96000,\"updatedOn\":\"2026-02-01\"}");
        Activity form = open(MileageFormActivity.class, new Intent().putExtra(MileageFormActivity.EXTRA_ID, 7L));
        waitUntil(() -> textOf(form, R.id.km).equals("94200"));

        type(form, R.id.km, "96000");
        form.findViewById(R.id.save).performClick();
        waitUntil(form::isFinishing);

        assertEquals(96000, bodyOf(nextRequest("PUT")).get("km").getAsInt());
    }

    private static String ofCar(String reminder) {
        return "{\"brand\":\"SEAT\",\"model\":\"Ibiza\",\"reminder\":" + reminder + "}";
    }

    private static String maintenance(String reminders, String records, String spent) {
        return "{\"mileage\":{\"km\":null,\"updatedOn\":null},\"reminders\":[" + reminders + "],\"records\":["
                + records + "],\"spending\":{\"maintenance\":" + spent
                + ",\"modifications\":100.00,\"total\":145.50}}";
    }

    private static String build(String budget, String plannedCost) {
        String plannedTotal = plannedCost.equals("null") ? "null" : "901.00";
        return "{\"id\":40,\"name\":\"Escape E30\",\"description\":null,\"username\":\"ana_e30\",\"own\":false,"
                + "\"brand\":\"BMW\",\"model\":\"325i\",\"year\":1989,\"engine\":\"2.5 M20\",\"coverPhotoId\":21,"
                + "\"budget\":" + budget + ",\"modifications\":[{\"name\":\"Colectores\",\"category\":\"EXHAUST\","
                + "\"status\":\"INSTALLED\",\"quantity\":2,\"plannedCost\":" + plannedCost + ",\"actualCost\":null,"
                + "\"plannedTotal\":" + plannedTotal + ",\"actualTotal\":null}],\"photos\":[" + BEFORE_PHOTO + "]}";
    }

    private static String sharing(boolean shared, boolean removed) {
        return "{\"shared\":" + shared + ",\"description\":null,\"showCosts\":false,\"removed\":" + removed + "}";
    }

    private static boolean isMenuItemVisible(Activity screen, int item) {
        return ((Toolbar) screen.findViewById(R.id.toolbar)).getMenu().findItem(item).isVisible();
    }

    private RecordedRequest waitForPath(String path) {
        waitUntil(() -> findPath(path) != null);
        return findPath(path);
    }

    @Test
    public void suggestionsAreAskedForAndOnlyTheChosenOneIsAdded() {
        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 27, null)));
        respond("POST /api/projects/3/ai/suggestions", 200, SUGGESTIONS);
        respond("POST /api/projects/3/parts", 201, MODIFICATION);
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));
        chooseOption(project, 2);
        Activity screen = open(SuggestionsActivity.class, assertOpened(project, SuggestionsActivity.class));
        waitUntil(() -> screen.findViewById(R.id.ask).isShown());

        type(screen, R.id.goal, "Que frene mejor");
        type(screen, R.id.budget, "200,50");
        screen.findViewById(R.id.ask).performClick();
        waitUntilListContains(screen, "2 × 130,00\u00a0€ = 260,00\u00a0€ (estimado)");
        waitUntilListContains(screen, "Empieza por los frenos.");
        waitUntilListContains(screen, "Supera tu presupuesto en 60,00\u00a0€.");
        assertFalse(screen.findViewById(R.id.ask).isShown());
        JsonObject query = bodyOf(nextRequest("POST"));
        assertEquals("Que frene mejor", query.get("goal").getAsString());
        assertEquals("200.50", query.get("budget").getAsString());

        requests.clear();
        row(screen, 1).performClick();
        assertNull("No se añade nada antes de confirmar", findRequest("POST"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntilListContains(screen, "Frenos · Añadida al proyecto");
        JsonObject added = bodyOf(nextRequest("POST"));
        assertEquals(12, added.get("partId").getAsLong());
        assertEquals(2, added.get("quantity").getAsInt());
        row(screen, 1).performClick();
        assertFalse("No se añade dos veces", isShown(ShadowDialog.getLatestDialog(), android.R.id.button1));

        screen.findViewById(R.id.add).performClick();
        assertTrue(screen.findViewById(R.id.ask).isShown());
        assertEquals("Que frene mejor", textOf(screen, R.id.goal));
    }

    @Test
    public void suggestionsWithoutGoalOrWithAWrongBudgetAreNotSent() {
        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 27, null)));
        Activity screen = open(SuggestionsActivity.class, SuggestionsActivity.of(app, 3));
        waitUntil(() -> screen.findViewById(R.id.ask).isShown());

        type(screen, R.id.budget, "0");
        screen.findViewById(R.id.ask).performClick();

        assertEquals(app.getString(R.string.goal_missing), errorOf(screen, R.id.goal_layout));
        assertEquals(app.getString(R.string.invalid_cost), errorOf(screen, R.id.budget_layout));
        assertNull(findRequest("POST"));
    }

    @Test
    public void rotatingKeepsTheSuggestionsWithoutAskingAgain() {
        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 27, null)));
        respond("POST /api/projects/3/ai/suggestions", 200, SUGGESTIONS);
        ActivityController<SuggestionsActivity> controller = Robolectric.buildActivity(
                SuggestionsActivity.class, SuggestionsActivity.of(app, 3)).setup();
        Activity before = controller.get();
        waitUntil(() -> before.findViewById(R.id.ask).isShown());
        type(before, R.id.goal, "Que frene mejor");
        before.findViewById(R.id.ask).performClick();
        waitUntilListContains(before, "EBC Pastillas");

        controller.recreate();

        waitUntilListContains(controller.get(), "EBC Pastillas");
        assertEquals(1, requests.stream().filter(request -> request.getMethod().equals("POST")).count());
    }

    @Test
    public void summaryIsOnlyCreatedOnRequest() {
        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 27, null)));
        respond("POST /api/projects/3/ai/summary", 200, "{\"summary\":\"Vas por buen camino.\"}");
        Activity project = open(ProjectActivity.class, new Intent().putExtra(ProjectActivity.EXTRA_ID, 3L));
        chooseMenu(project, R.id.ai_summary);
        Activity screen = open(SummaryActivity.class, assertOpened(project, SummaryActivity.class));
        waitUntil(() -> isVisible(screen, R.id.add));
        assertNull("Abrir la pantalla no gasta nada", findRequest("POST"));

        screen.findViewById(R.id.add).performClick();

        waitUntilListContains(screen, "Vas por buen camino.");
    }

    @Test
    public void withoutAiTheScreensSaySo() {
        respond("GET /api/ai", 200, "{\"available\":false}");

        Activity suggestions = open(SuggestionsActivity.class, SuggestionsActivity.of(app, 3));
        waitUntilListContains(suggestions, app.getString(R.string.ai_unavailable));
        assertFalse(suggestions.findViewById(R.id.ask).isShown());
        assertFalse(isVisible(suggestions, R.id.add));

        Activity summary = open(SummaryActivity.class, SummaryActivity.of(app, 3));
        waitUntilListContains(summary, app.getString(R.string.ai_unavailable));
        assertFalse(isVisible(summary, R.id.add));
    }

    @Test
    public void withoutSubscriptionTheAiScreensOfferThePlans() {
        respond("GET /api/ai", 200, aiStatus("null"));

        Activity suggestions = open(SuggestionsActivity.class, SuggestionsActivity.of(app, 3));
        waitUntilListContains(suggestions, app.getString(R.string.ai_needs_subscription));
        assertFalse(suggestions.findViewById(R.id.ask).isShown());
        suggestions.findViewById(R.id.add).performClick();
        assertOpened(suggestions, SubscriptionActivity.class);

        Activity summary = open(SummaryActivity.class, SummaryActivity.of(app, 3));
        waitUntilListContains(summary, app.getString(R.string.ai_needs_subscription));
        summary.findViewById(R.id.add).performClick();
        assertOpened(summary, SubscriptionActivity.class);
        assertNull(findRequest("POST"));
    }

    @Test
    public void theCarOpensIn3dWithItsSavedLookAndItsModifications() {
        respond("GET /api/cars/7", 200, CAR.replace("\"notes\"", "\"color\":\"RED\",\"body\":\"ESTATE\",\"notes\""));
        respond("GET /api/car-models", 200,
                "[{\"brand\":\"SEAT\",\"models\":[{\"name\":\"Ibiza\",\"body\":\"HATCHBACK\"}]}]");
        respond("GET /api/cars/7/modifications", 200, "[{\"id\":3,\"projectId\":2,\"name\":\"Llantas\","
                + "\"category\":\"WHEELS\",\"status\":\"PLANNED\",\"quantity\":4,\"plannedCost\":295}]");
        Activity car = open(CarActivity.class, new Intent().putExtra(CarActivity.EXTRA_ID, 7L));
        waitUntilListContains(car, "Stage 1");
        car.findViewById(R.id.open_3d).performClick();

        Activity screen = open(Car3dActivity.class, assertOpened(car, Car3dActivity.class));
        assertEquals("openCar({\"brand\":\"SEAT\",\"model\":\"Ibiza\",\"color\":\"RED\",\"body\":\"ESTATE\"},"
                        + "[{\"brand\":\"SEAT\",\"models\":[{\"name\":\"Ibiza\",\"body\":\"HATCHBACK\"}]}],"
                        + "[{\"name\":\"Llantas\",\"category\":\"WHEELS\",\"status\":\"PLANNED\"}])",
                scriptOnceLoaded(screen));
    }

    @Test
    public void withoutModelsNorModificationsTheCarStillOpensIn3d() {
        Activity screen = open(Car3dActivity.class,
                Car3dActivity.of(app, 7, new Car("SEAT", "Ibiza", 2004, "1.9 TDI", null, null)));

        assertEquals("openCar({\"brand\":\"SEAT\",\"model\":\"Ibiza\"},[],null)", scriptOnceLoaded(screen));
    }

    @Test
    public void theLookChosenIn3dIsSavedWithTheCar() throws Exception {
        respond("PUT /api/cars/7/look", 200, CAR);
        Activity screen = open(Car3dActivity.class,
                Car3dActivity.of(app, 7, new Car("SEAT", "Ibiza", 2004, "1.9 TDI", null, null)));

        Object page = shadowOf((WebView) screen.findViewById(R.id.page)).getJavascriptInterface("app");
        Method save = page.getClass().getMethod("saveLook", String.class, String.class);
        save.setAccessible(true);
        save.invoke(page, "GREEN", null);

        RecordedRequest[] sent = new RecordedRequest[1];
        waitUntil(() -> (sent[0] = findRequest("PUT")) != null);
        JsonObject body = bodyOf(sent[0]);
        assertEquals("GREEN", body.get("color").getAsString());
        assertFalse(body.has("body"));
    }

    /** Robolectric no abre páginas: se avisa a la pantalla de que ya está cargada. */
    private static String scriptOnceLoaded(Activity screen) {
        WebView page = screen.findViewById(R.id.page);
        assertEquals("file:///android_asset/car3d/index.html", page.getUrl());
        page.getWebViewClient().onPageFinished(page, page.getUrl());
        waitUntil(() -> shadowOf(page).getLastEvaluatedJavascript() != null);
        return shadowOf(page).getLastEvaluatedJavascript();
    }

    @Test
    public void requestsLeftAreShownAndWhenSpentThePlansAreOffered() {
        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 27, null)));
        waitUntilListContains(open(SuggestionsActivity.class, SuggestionsActivity.of(app, 3)),
                "Te quedan 27 de 30 consultas este mes.");

        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 0, null)));
        Activity spent = open(SuggestionsActivity.class, SuggestionsActivity.of(app, 3));
        waitUntilListContains(spent, "Has gastado las 30 consultas de este mes.");
        assertFalse(spent.findViewById(R.id.ask).isShown());
    }

    @Test
    public void planIsBoughtAndConfirmedByTheServer() {
        respond("GET /api/ai", 200, aiStatus("null"));
        respond("PUT /api/ai/subscription", 200, subscription("PREMIUM", 70, null));
        Activity garage = open(GarageActivity.class, new Intent());
        chooseMenu(garage, R.id.subscription);
        Activity screen = open(SubscriptionActivity.class, assertOpened(garage, SubscriptionActivity.class));
        waitUntilListContains(screen, "Básico · 4,99\u00a0€ al mes");
        waitUntilListContains(screen, "70 consultas cada mes");
        assertFalse(isVisible(screen, R.id.add));

        row(screen, 2).performClick();
        assertEquals("ai_premium", app.shop.bought);
        assertEquals("cuenta-1", app.shop.buyer);
        assertNull(app.shop.change);
        assertNull("Hasta pagar no se activa nada", findRequest("PUT"));

        respond("GET /api/ai", 200, aiStatus(subscription("PREMIUM", 70, null)));
        app.shop.listener.onBought(new Shop.Owned("ai_premium", "compra-1", "cuenta-1", false));
        waitUntilListContains(screen, "Tienes el plan Premium.");
        assertEquals("compra-1", bodyOf(nextRequest("PUT")).get("purchaseToken").getAsString());
        assertTrue(isVisible(screen, R.id.add));
    }

    @Test
    public void changingPlanReplacesTheCurrentOneAfterAWarning() {
        app.shop.owned.add(new Shop.Owned("ai_basic", "compra-1", "cuenta-1", true));
        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 5, null)));
        Activity screen = open(SubscriptionActivity.class, new Intent());
        waitUntilListContains(screen, "Tu plan");

        row(screen, 2).performClick();
        assertNull(app.shop.bought);
        assertTrue(messageOf(ShadowDialog.getLatestDialog()).contains("Pagas 9,99\u00a0€ ahora"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(() -> app.shop.change != null);

        assertEquals("ai_premium", app.shop.bought);
        assertEquals("compra-1", app.shop.change.from().token());
        assertTrue(app.shop.change.now());
        assertNull("La compra ya estaba confirmada", findRequest("PUT"));
    }

    @Test
    public void goingDownAPlanWaitsUntilItRenews() {
        app.shop.owned.add(new Shop.Owned("ai_premium", "compra-1", "cuenta-1", true));
        respond("GET /api/ai", 200, aiStatus(subscription("PREMIUM", 5, null)));
        Activity screen = open(SubscriptionActivity.class, new Intent());
        waitUntilListContains(screen, "Tu plan");
        row(screen, 1).performClick();
        assertTrue(messageOf(ShadowDialog.getLatestDialog()).contains("hasta el 23 de enero de 2027"));
        ShadowDialog.getLatestDialog().findViewById(android.R.id.button1).performClick();
        waitUntil(() -> app.shop.change != null);
        assertFalse(app.shop.change.now());

        respond("GET /api/ai", 200, aiStatus(subscription("PREMIUM", 5, "BASIC")));
        waitUntilListContains(open(SubscriptionActivity.class, new Intent()),
                "El 23 de enero de 2027 cambia al plan Básico.");
    }

    @Test
    public void nobodyPaysTwice() {
        respond("GET /api/ai", 200, aiStatus("null"));
        app.shop.owned.add(new Shop.Owned("ai_basic", "compra-1", "otra-cuenta", true));
        Activity otherAccount = open(SubscriptionActivity.class, new Intent());
        waitUntilListContains(otherAccount, "Básico");
        row(otherAccount, 2).performClick();
        assertEquals(app.getString(R.string.purchase_of_other_account),
                messageOf(ShadowDialog.getLatestDialog()));

        app.shop.owned.clear();
        respond("GET /api/ai", 200, aiStatus(subscription("BASIC", 5, null)));
        Activity otherPhone = open(SubscriptionActivity.class, new Intent());
        waitUntilListContains(otherPhone, "Tu plan");
        row(otherPhone, 2).performClick();
        assertEquals(app.getString(R.string.purchase_on_other_phone), messageOf(ShadowDialog.getLatestDialog()));

        assertNull(app.shop.bought);
        assertNull(findRequest("PUT"));
    }

    @Test
    public void purchaseThatDidNotReachTheServerIsSentAgain() {
        app.shop.owned.add(new Shop.Owned("ai_basic", "compra-1", "cuenta-1", false));
        respond("GET /api/ai", 200, aiStatus("null"));
        respond("PUT /api/ai/subscription", 200, subscription("BASIC", 30, null));

        open(SubscriptionActivity.class, new Intent());

        waitUntil(() -> findRequest("PUT") != null);
        assertEquals("compra-1", bodyOf(nextRequest("PUT")).get("purchaseToken").getAsString());
    }

    @Test
    public void withoutStoreNoPlanIsOffered() {
        respond("GET /api/ai", 200, "{\"available\":false,\"subscriptionRequired\":true}");

        waitUntilListContains(open(SubscriptionActivity.class, new Intent()),
                app.getString(R.string.subscription_unavailable));
    }

    private static String aiStatus(String subscription) {
        return "{\"available\":true,\"subscriptionRequired\":true,\"subscription\":" + subscription
                + ",\"store\":{\"accountId\":\"cuenta-1\",\"plans\":["
                + "{\"plan\":\"BASIC\",\"productId\":\"ai_basic\",\"monthlyLimit\":30},"
                + "{\"plan\":\"PREMIUM\",\"productId\":\"ai_premium\",\"monthlyLimit\":70}]}}";
    }

    private static String subscription(String plan, int remaining, String nextPlan) {
        return "{\"plan\":\"" + plan + "\",\"monthlyLimit\":" + (plan.equals("BASIC") ? 30 : 70)
                + ",\"remaining\":" + remaining + ",\"until\":\"2027-01-23T12:00:00Z\",\"renews\":true,\"nextPlan\":"
                + (nextPlan == null ? "null" : "\"" + nextPlan + "\"") + "}";
    }

    private static String photo(long id, String stage, String takenOn, String projectName) {
        return "{\"id\":" + id + ",\"carId\":7,\"projectName\":" + projectName + ",\"stage\":\"" + stage
                + "\",\"takenOn\":\"" + takenOn + "\",\"width\":1600,\"height\":1067}";
    }

    /** Foto grande hecha con el móvil girado, con su fecha entre los datos ocultos. */
    private Uri sidewaysPhoto() throws IOException {
        File file = folder.newFile("foto.jpg");
        try (FileOutputStream output = new FileOutputStream(file)) {
            Bitmap.createBitmap(3000, 1500, Bitmap.Config.ARGB_8888)
                    .compress(Bitmap.CompressFormat.JPEG, 90, output);
        }
        ExifInterface exif = new ExifInterface(file.getPath());
        exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, "2025:02:03 18:30:00");
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, String.valueOf(ExifInterface.ORIENTATION_ROTATE_90));
        exif.saveAttributes();
        return Uri.fromFile(file);
    }

    private RecordedRequest findPath(String path) {
        return requests.stream().filter(request -> request.getUrl().encodedPath().equals(path)).findFirst()
                .orElse(null);
    }

    private void respondParts(boolean hasMore, String... parts) {
        respond("GET /api/parts", 200,
                "{\"parts\":[" + String.join(",", parts) + "],\"hasMore\":" + hasMore + "}");
    }

    private static void chooseOption(Activity screen, int option) {
        screen.findViewById(R.id.add).performClick();
        ListView options = ((AlertDialog) ShadowDialog.getLatestDialog()).getListView();
        options.performItemClick(null, option, option);
    }

    /** Pulsa un botón de la última ventana abierta. */
    private static void press(int button) {
        ShadowDialog.getLatestDialog().findViewById(button).performClick();
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static String messageOf(Dialog dialog) {
        return ((TextView) dialog.findViewById(android.R.id.message)).getText().toString();
    }

    private static boolean isShown(Dialog dialog, int id) {
        View view = dialog.findViewById(id);
        return view != null && view.getVisibility() == View.VISIBLE;
    }

    private void respond(String request, int status, String body) {
        responses.put(request, new MockResponse.Builder().code(status).body(body).build());
    }

    private static Activity open(Class<? extends Activity> screen, Intent intent) {
        return Robolectric.buildActivity(screen, intent).setup().get();
    }

    private static Intent assertOpened(Activity from, Class<? extends Activity> expected) {
        Intent intent = shadowOf(from).getNextStartedActivity();
        assertNotNull(intent);
        assertEquals(expected.getName(), intent.getComponent().getClassName());
        return intent;
    }

    private static void type(Activity screen, int id, String text) {
        ((EditText) screen.findViewById(id)).setText(text);
    }

    private static List<String> optionsOf(Activity screen, int id) {
        ListAdapter adapter = ((AutoCompleteTextView) screen.findViewById(id)).getAdapter();
        List<String> options = new ArrayList<>();
        for (int i = 0; adapter != null && i < adapter.getCount(); i++) {
            options.add((String) adapter.getItem(i));
        }
        return options;
    }

    private static void choose(Activity screen, int id, int position) {
        AutoCompleteTextView view = screen.findViewById(id);
        view.setText(view.getAdapter().getItem(position).toString(), false);
        view.getOnItemClickListener().onItemClick(null, null, position, position);
    }

    private static void chooseMenu(Activity screen, int item) {
        Toolbar toolbar = screen.findViewById(R.id.toolbar);
        toolbar.getMenu().performIdentifierAction(item, 0);
    }

    private static String textOf(Activity screen, int id) {
        return ((TextView) screen.findViewById(id)).getText().toString();
    }

    private static CharSequence errorOf(Activity screen, int id) {
        return ((TextInputLayout) screen.findViewById(id)).getError();
    }

    private static boolean isVisible(Activity screen, int id) {
        return screen.findViewById(id).getVisibility() == View.VISIBLE;
    }

    private static View row(Activity screen, int position) {
        return ((RecyclerView) screen.findViewById(R.id.list)).getChildAt(position);
    }

    private static void waitUntilListContains(Activity screen, String text) {
        waitUntil(() -> listContains(screen, text));
    }

    private static boolean listContains(Activity screen, String text) {
        RecyclerView list = screen.findViewById(R.id.list);
        for (int i = 0; i < list.getChildCount(); i++) {
            ArrayList<View> found = new ArrayList<>();
            list.getChildAt(i).findViewsWithText(found, text, View.FIND_VIEWS_WITH_TEXT);
            if (!found.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Las respuestas llegan por otro hilo: deja trabajar a la pantalla hasta que se cumpla la condición. */
    private static void waitUntil(BooleanSupplier condition) {
        Instant limit = Instant.now().plusSeconds(10);
        while (!condition.getAsBoolean()) {
            assertTrue("La pantalla no ha llegado al estado esperado", Instant.now().isBefore(limit));
            shadowOf(Looper.getMainLooper()).idle();
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(10));
        }
    }

    private RecordedRequest findRequest(String method) {
        return requests.stream().filter(request -> request.getMethod().equals(method)).findFirst().orElse(null);
    }

    private RecordedRequest nextRequest(String method) {
        RecordedRequest request = findRequest(method);
        assertNotNull(request);
        return request;
    }

    private static JsonObject bodyOf(RecordedRequest request) {
        return JsonParser.parseString(request.getBody().utf8()).getAsJsonObject();
    }
}
