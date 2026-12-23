package com.buildmycar.app.network;

import com.buildmycar.app.ai.AiStatus;
import com.buildmycar.app.ai.ProjectSummary;
import com.buildmycar.app.ai.Suggestions;
import com.buildmycar.app.ai.SuggestionsQuery;
import com.buildmycar.app.auth.Credentials;
import com.buildmycar.app.auth.Session;
import com.buildmycar.app.budget.Budget;
import com.buildmycar.app.car3d.CarLook;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.garage.CarBrand;
import com.buildmycar.app.homologation.Guide;
import com.buildmycar.app.homologation.PartHomologation;
import com.buildmycar.app.homologation.ProjectHomologation;
import com.buildmycar.app.maintenance.CarReminder;
import com.buildmycar.app.maintenance.Maintenance;
import com.buildmycar.app.maintenance.MaintenanceRecord;
import com.buildmycar.app.maintenance.Mileage;
import com.buildmycar.app.maintenance.Reminder;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.part.Part;
import com.buildmycar.app.part.PartSearch;
import com.buildmycar.app.part.PartToAdd;
import com.buildmycar.app.part.TargetProject;
import com.buildmycar.app.photo.Photo;
import com.buildmycar.app.power.CarPower;
import com.buildmycar.app.power.PowerGain;
import com.buildmycar.app.power.PowerPart;
import com.buildmycar.app.project.Project;
import com.buildmycar.app.project.ProjectOption;
import com.buildmycar.app.social.Build;
import com.buildmycar.app.social.BuildSearch;
import com.buildmycar.app.social.ModerationDecision;
import com.buildmycar.app.social.OwnProfile;
import com.buildmycar.app.social.OwnProfileStatus;
import com.buildmycar.app.social.Profile;
import com.buildmycar.app.social.Qr;
import com.buildmycar.app.social.Report;
import com.buildmycar.app.social.ReportedItem;
import com.buildmycar.app.social.Sharing;
import com.buildmycar.app.social.SimilarBuilds;
import com.buildmycar.app.subscription.PurchaseToSend;
import com.buildmycar.app.subscription.Subscription;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface BuildMyCarApi {

    @POST("api/auth/register")
    Call<Void> register(@Body Credentials credentials);

    @POST("api/auth/login")
    Call<Session> login(@Body Credentials credentials);

    @POST("api/auth/logout")
    Call<Void> logout();

    @GET("api/cars")
    Call<List<Car>> cars();

    @POST("api/cars")
    Call<Car> createCar(@Body Car car);

    @GET("api/cars/{id}")
    Call<Car> car(@Path("id") long id);

    @PUT("api/cars/{id}")
    Call<Car> updateCar(@Path("id") long id, @Body Car car);

    @PUT("api/cars/{id}/look")
    Call<Car> changeCarLook(@Path("id") long id, @Body CarLook look);

    @DELETE("api/cars/{id}")
    Call<Void> deleteCar(@Path("id") long id);

    /** Marcas y modelos que se sugieren al añadir un coche. */
    @GET("api/car-models")
    Call<List<CarBrand>> carBrands();

    @GET("api/cars/{carId}/projects")
    Call<List<Project>> projects(@Path("carId") long carId);

    @POST("api/cars/{carId}/projects")
    Call<Project> createProject(@Path("carId") long carId, @Body Project project);

    /** Todos los del usuario, para elegir uno. */
    @GET("api/projects")
    Call<List<ProjectOption>> allProjects();

    @GET("api/projects/{id}")
    Call<Project> project(@Path("id") long id);

    @PUT("api/projects/{id}")
    Call<Project> updateProject(@Path("id") long id, @Body Project project);

    @DELETE("api/projects/{id}")
    Call<Void> deleteProject(@Path("id") long id);

    @GET("api/projects/{projectId}/modifications")
    Call<List<Modification>> modifications(@Path("projectId") long projectId);

    /** Las de todos los proyectos del coche. */
    @GET("api/cars/{carId}/modifications")
    Call<List<Modification>> carModifications(@Path("carId") long carId);

    @POST("api/projects/{projectId}/modifications")
    Call<Modification> createModification(@Path("projectId") long projectId, @Body Modification modification);

    @GET("api/modifications/{id}")
    Call<Modification> modification(@Path("id") long id);

    @PUT("api/modifications/{id}")
    Call<Modification> updateModification(@Path("id") long id, @Body Modification modification);

    @DELETE("api/modifications/{id}")
    Call<Void> deleteModification(@Path("id") long id);

    /** Todas las del coche, incluidas las de sus proyectos, de la más reciente a la más antigua. */
    @GET("api/cars/{carId}/photos")
    Call<List<Photo>> carPhotos(@Path("carId") long carId);

    @POST("api/cars/{carId}/photos")
    Call<Photo> addCarPhoto(@Path("carId") long carId, @Body MultipartBody photo);

    @GET("api/projects/{projectId}/photos")
    Call<List<Photo>> projectPhotos(@Path("projectId") long projectId);

    @POST("api/projects/{projectId}/photos")
    Call<Photo> addProjectPhoto(@Path("projectId") long projectId, @Body MultipartBody photo);

    @GET("api/photos/{id}")
    Call<Photo> photo(@Path("id") long id);

    @PUT("api/photos/{id}")
    Call<Photo> updatePhoto(@Path("id") long id, @Body Photo photo);

    @DELETE("api/photos/{id}")
    Call<Void> deletePhoto(@Path("id") long id);

    /** Los filtros en null no se envían. */
    @GET("api/parts")
    Call<PartSearch> parts(@Query("search") String search, @Query("category") ModificationCategory category,
            @Query("own") boolean onlyOwn);

    @POST("api/parts")
    Call<Part> createPart(@Body Part part);

    @GET("api/parts/{id}")
    Call<Part> part(@Path("id") long id);

    @PUT("api/parts/{id}")
    Call<Part> updatePart(@Path("id") long id, @Body Part part);

    @DELETE("api/parts/{id}")
    Call<Void> deletePart(@Path("id") long id);

    @POST("api/projects/{projectId}/parts")
    Call<Modification> addPart(@Path("projectId") long projectId, @Body PartToAdd part);

    /** Guía de ITV y homologación. */
    @GET("api/homologation")
    Call<Guide> homologation();

    @GET("api/homologation/part")
    Call<PartHomologation> partHomologation(@Query("name") String name);

    @GET("api/projects/{id}/homologation")
    Call<ProjectHomologation> projectHomologation(@Path("id") long projectId);

    /** De la última guardada a la primera. */
    @GET("api/wishlist")
    Call<List<Part>> wishlist();

    /** Se puede repetir con la misma pieza. */
    @PUT("api/wishlist/{partId}")
    Call<Void> saveWish(@Path("partId") long partId);

    @DELETE("api/wishlist/{partId}")
    Call<Void> removeWish(@Path("partId") long partId);

    /** La pieza sale de la lista y entra en el proyecto. */
    @POST("api/wishlist/{partId}/move")
    Call<Modification> moveWish(@Path("partId") long partId, @Body TargetProject project);

    @GET("api/ai")
    Call<AiStatus> aiStatus();

    /** Se puede repetir con la misma compra. */
    @PUT("api/ai/subscription")
    Call<Subscription> activateSubscription(@Body PurchaseToSend purchase);

    @POST("api/projects/{projectId}/ai/suggestions")
    Call<Suggestions> suggestions(@Path("projectId") long projectId, @Body SuggestionsQuery query);

    @POST("api/projects/{projectId}/ai/summary")
    Call<ProjectSummary> summary(@Path("projectId") long projectId);

    @GET("api/cars/{id}/budget")
    Call<Budget> carBudget(@Path("id") long id);

    @GET("api/projects/{id}/budget")
    Call<Budget> projectBudget(@Path("id") long id);

    @GET("api/cars/{carId}/maintenance")
    Call<Maintenance> maintenance(@Path("carId") long carId);

    @GET("api/cars/{carId}/mileage")
    Call<Mileage> mileage(@Path("carId") long carId);

    @PUT("api/cars/{carId}/mileage")
    Call<Mileage> updateMileage(@Path("carId") long carId, @Body Mileage mileage);

    /** Los de todos los coches del usuario. */
    @GET("api/maintenance/reminders")
    Call<List<CarReminder>> reminders();

    @POST("api/cars/{carId}/maintenance/reminders")
    Call<Reminder> createReminder(@Path("carId") long carId, @Body Reminder reminder);

    @GET("api/maintenance/reminders/{id}")
    Call<Reminder> reminder(@Path("id") long id);

    @PUT("api/maintenance/reminders/{id}")
    Call<Reminder> updateReminder(@Path("id") long id, @Body Reminder reminder);

    @DELETE("api/maintenance/reminders/{id}")
    Call<Void> deleteReminder(@Path("id") long id);

    /** Lo pasa al historial y prepara el siguiente aviso, si se repite. */
    @POST("api/maintenance/reminders/{id}/done")
    Call<MaintenanceRecord> markDone(@Path("id") long id, @Body MaintenanceRecord item);

    @POST("api/cars/{carId}/maintenance/records")
    Call<MaintenanceRecord> createRecord(@Path("carId") long carId, @Body MaintenanceRecord item);

    @GET("api/maintenance/records/{id}")
    Call<MaintenanceRecord> record(@Path("id") long id);

    @PUT("api/maintenance/records/{id}")
    Call<MaintenanceRecord> updateRecord(@Path("id") long id, @Body MaintenanceRecord item);

    @DELETE("api/maintenance/records/{id}")
    Call<Void> deleteRecord(@Path("id") long id);

    @GET("api/cars/{carId}/power-gains")
    Call<CarPower> carPower(@Path("carId") long carId);

    /** Las modificaciones del coche, para elegir a cuáles se debe una mejora. */
    @GET("api/cars/{carId}/power-gains/parts")
    Call<List<PowerPart>> powerParts(@Path("carId") long carId);

    @POST("api/cars/{carId}/power-gains")
    Call<PowerGain> createPowerGain(@Path("carId") long carId, @Body PowerGain gain);

    @GET("api/power-gains/{id}")
    Call<PowerGain> powerGain(@Path("id") long id);

    @PUT("api/power-gains/{id}")
    Call<PowerGain> updatePowerGain(@Path("id") long id, @Body PowerGain gain);

    @DELETE("api/power-gains/{id}")
    Call<Void> deletePowerGain(@Path("id") long id);

    @GET("api/profile")
    Call<OwnProfileStatus> ownProfile();

    @PUT("api/profile")
    Call<OwnProfile> saveProfile(@Body OwnProfile profile);

    @DELETE("api/profile")
    Call<Void> deleteProfile();

    @GET("api/projects/{id}/sharing")
    Call<Sharing> sharing(@Path("id") long projectId);

    @PUT("api/projects/{id}/sharing")
    Call<Sharing> share(@Path("id") long projectId, @Body Sharing sharing);

    @DELETE("api/projects/{id}/sharing")
    Call<Void> unshare(@Path("id") long projectId);

    /** Builds compartidos por los usuarios. Sin texto, los últimos. */
    @GET("api/builds")
    Call<BuildSearch> builds(@Query("search") String search);

    @GET("api/builds/{id}")
    Call<Build> build(@Path("id") long id);

    /** Builds de otros usuarios con el mismo modelo que un coche propio. */
    @GET("api/cars/{id}/similar-builds")
    Call<SimilarBuilds> similarBuilds(@Path("id") long carId);

    @GET("api/projects/{id}/qr")
    Call<Qr> qr(@Path("id") long projectId);

    /** Si ya existe, devuelve el mismo. */
    @PUT("api/projects/{id}/qr")
    Call<Qr> createQr(@Path("id") long projectId);

    @DELETE("api/projects/{id}/qr")
    Call<Void> deleteQr(@Path("id") long projectId);

    @GET("api/profiles/{username}")
    Call<Profile> profile(@Path("username") String username);

    @POST("api/builds/{id}/reports")
    Call<Void> reportBuild(@Path("id") long id, @Body Report report);

    @POST("api/profiles/{username}/reports")
    Call<Void> reportProfile(@Path("username") String username, @Body Report report);

    /** Solo para moderadores, como las dos siguientes. */
    @GET("api/moderation/reports")
    Call<List<ReportedItem>> reports();

    @PUT("api/moderation/builds/{id}")
    Call<Void> decideBuild(@Path("id") long id, @Body ModerationDecision decision);

    @PUT("api/moderation/profiles/{username}")
    Call<Void> decideProfile(@Path("username") String username, @Body ModerationDecision decision);
}
