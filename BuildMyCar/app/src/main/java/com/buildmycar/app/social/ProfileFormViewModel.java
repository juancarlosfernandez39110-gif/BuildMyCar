package com.buildmycar.app.social;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.ui.FormViewModel;

import retrofit2.Call;

public class ProfileFormViewModel extends FormViewModel<OwnProfile> {

    public ProfileFormViewModel(@NonNull Application application) {
        super(application);
    }

    /** Cada usuario tiene un perfil como máximo: crear y editar son la misma petición y no hay id que cargar. */
    @Override
    protected Call<OwnProfile> createCall(long parentId, OwnProfile profile) {
        return api.saveProfile(profile);
    }

    @Override
    protected Call<OwnProfile> loadCall(long id) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected Call<OwnProfile> updateCall(long id, OwnProfile profile) {
        throw new UnsupportedOperationException();
    }
}
