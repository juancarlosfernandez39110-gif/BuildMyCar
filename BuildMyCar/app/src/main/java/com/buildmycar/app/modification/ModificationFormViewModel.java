package com.buildmycar.app.modification;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.buildmycar.app.ui.FormViewModel;

import retrofit2.Call;

public class ModificationFormViewModel extends FormViewModel<Modification> {

    @Nullable
    ModificationCategory category;
    ModificationStatus status = ModificationStatus.PLANNED;

    public ModificationFormViewModel(@NonNull Application application) {
        super(application);
    }

    void delete(long id) {
        deleting.run(api.deleteModification(id));
    }

    @Override
    protected Call<Modification> loadCall(long id) {
        return api.modification(id);
    }

    @Override
    protected Call<Modification> createCall(long projectId, Modification modification) {
        return api.createModification(projectId, modification);
    }

    @Override
    protected Call<Modification> updateCall(long id, Modification modification) {
        return api.updateModification(id, modification);
    }
}
