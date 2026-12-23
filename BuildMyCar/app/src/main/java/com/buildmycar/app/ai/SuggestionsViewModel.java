package com.buildmycar.app.ai;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.part.PartToAdd;

import java.util.HashSet;
import java.util.Set;

public class SuggestionsViewModel extends AiViewModel {

    final ApiRequest<Suggestions> suggestions = new ApiRequest<>();
    final ApiRequest<Modification> adding = new ApiRequest<>();
    final Set<Long> added = new HashSet<>();

    /** Con ideas en pantalla, si el usuario ha vuelto al formulario para cambiar el objetivo. */
    boolean changingGoal;
    private SuggestionsQuery query;
    private Suggestions.Suggestion chosen;

    public SuggestionsViewModel(@NonNull Application application) {
        super(application);
    }

    void ask(long projectId, SuggestionsQuery newQuery) {
        query = newQuery;
        retryAsk(projectId);
    }

    void retryAsk(long projectId) {
        if (!suggestions.isRunning()) {
            changingGoal = false;
            added.clear();
            suggestions.run(api.suggestions(projectId, query));
        }
    }

    void add(long projectId, Suggestions.Suggestion suggestion) {
        if (!adding.isRunning()) {
            chosen = suggestion;
            retryAdd(projectId);
        }
    }

    void retryAdd(long projectId) {
        adding.run(api.addPart(projectId, new PartToAdd(chosen.part().id(), chosen.quantity())));
    }

    void markAdded() {
        added.add(chosen.part().id());
    }

    /** Null si todavía no hay ninguna respuesta. */
    @Nullable
    Suggestions result() {
        return suggestions.getValue() == null ? null : suggestions.getValue().data();
    }
}
