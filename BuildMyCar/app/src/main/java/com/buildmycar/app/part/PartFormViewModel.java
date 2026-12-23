package com.buildmycar.app.part;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.ui.FormViewModel;

import retrofit2.Call;

public class PartFormViewModel extends FormViewModel<Part> {

    @Nullable
    ModificationCategory category;

    public PartFormViewModel(@NonNull Application application) {
        super(application);
    }

    void delete(long id) {
        deleting.run(api.deletePart(id));
    }

    @Override
    protected Call<Part> loadCall(long id) {
        return api.part(id);
    }

    /** Una pieza personal no pertenece a ningún otro dato: es del usuario. */
    @Override
    protected Call<Part> createCall(long parentId, Part part) {
        return api.createPart(part);
    }

    @Override
    protected Call<Part> updateCall(long id, Part part) {
        return api.updatePart(id, part);
    }
}
