package com.buildmycar.app.part;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.buildmycar.app.homologation.PartHomologation;
import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

public class CatalogViewModel extends ApiViewModel {

    final ApiRequest<PartSearch> parts = new ApiRequest<>();
    final ApiRequest<Modification> adding = new ApiRequest<>();
    final ApiRequest<PartHomologation> homologation = new ApiRequest<>();

    String text = "";
    @Nullable
    ModificationCategory category;
    boolean onlyOwn;
    /** Han cambiado los filtros: los resultados se muestran desde el principio. */
    boolean filtersChanged;
    private long partToAdd;

    public CatalogViewModel(@NonNull Application application) {
        super(application);
    }

    void load() {
        parts.run(api.parts(text.isEmpty() ? null : text, category, onlyOwn));
    }

    void loadHomologation(Part part) {
        homologation.run(api.partHomologation(part.fullName()));
    }

    void add(long projectId, long partId) {
        partToAdd = partId;
        retryAdd(projectId);
    }

    void retryAdd(long projectId) {
        // Con una petición en marcha no se lanza otra, para no añadir la pieza dos veces.
        if (!adding.isRunning()) {
            adding.run(api.addPart(projectId, new PartToAdd(partToAdd, 1)));
        }
    }
}
