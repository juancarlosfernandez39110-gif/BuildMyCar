package com.buildmycar.app.photo;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class PhotosViewModel extends ApiViewModel {

    final ApiRequest<List<Photo>> photos = new ApiRequest<>();

    public PhotosViewModel(@NonNull Application application) {
        super(application);
    }

    void loadCar(long carId) {
        photos.run(api.carPhotos(carId));
    }

    void loadProject(long projectId) {
        photos.run(api.projectPhotos(projectId));
    }
}
