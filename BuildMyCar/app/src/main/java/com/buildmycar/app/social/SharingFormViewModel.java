package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.FormViewModel;

import retrofit2.Call;

public class SharingFormViewModel extends FormViewModel<Sharing> {

    final ApiRequest<OwnProfileStatus> profile = new ApiRequest<>();

    public SharingFormViewModel(@NonNull Application application) {
        super(application);
    }

    void loadProfile() {
        profile.run(api.ownProfile());
    }

    void unshare(long projectId) {
        deleting.run(api.unshare(projectId));
    }

    @Override
    protected Call<Sharing> loadCall(long projectId) {
        return api.sharing(projectId);
    }

    @Override
    protected Call<Sharing> updateCall(long projectId, Sharing sharing) {
        return api.share(projectId, sharing);
    }

    /** Siempre se edita: el proyecto ya existe. */
    @Override
    protected Call<Sharing> createCall(long parentId, Sharing sharing) {
        throw new UnsupportedOperationException();
    }
}
