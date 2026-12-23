package com.buildmycar.app.network;

import com.buildmycar.app.ai.AiStatus;
import com.buildmycar.app.ai.ProjectSummary;
import com.buildmycar.app.ai.Suggestions;
import com.buildmycar.app.ai.SuggestionsQuery;
import com.buildmycar.app.auth.Credentials;
import com.buildmycar.app.auth.Session;
import com.buildmycar.app.budget.Budget;
import com.buildmycar.app.garage.Car;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.part.Part;
import com.buildmycar.app.part.PartSearch;
import com.buildmycar.app.part.PartToAdd;
import com.buildmycar.app.photo.Photo;
import com.buildmycar.app.project.Project;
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

    @DELETE("api/cars/{id}")
    Call<Void> deleteCar(@Path("id") long id);

    @GET("api/cars/{carId}/projects")
    Call<List<Project>> projects(@Path("carId") long carId);

    @POST("api/cars/{carId}/projects")
    Call<Project> createProject(@Path("carId") long carId, @Body Project project);

    @GET("api/projects/{id}")
    Call<Project> project(@Path("id") long id);

    @PUT("api/projects/{id}")
    Call<Project> updateProject(@Path("id") long id, @Body Project project);

    @DELETE("api/projects/{id}")
    Call<Void> deleteProject(@Path("id") long id);

    @GET("api/projects/{projectId}/modifications")
    Call<List<Modification>> modifications(@Path("projectId") long projectId);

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
}
