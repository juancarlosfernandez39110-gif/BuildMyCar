package com.buildmycar.app.part;

import android.app.Application;

import androidx.annotation.NonNull;

import com.buildmycar.app.modification.Modification;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.project.ProjectOption;
import com.buildmycar.app.ui.ApiViewModel;

import java.util.List;

public class WishlistViewModel extends ApiViewModel {

    final ApiRequest<List<Part>> wishes = new ApiRequest<>();
    final ApiRequest<List<ProjectOption>> projects = new ApiRequest<>();
    final ApiRequest<Modification> moving = new ApiRequest<>();
    final ApiRequest<Void> removing = new ApiRequest<>();

    /** Evitan que al girar la pantalla se repita lo que ya se hizo con la respuesta. */
    boolean choosingProject;
    boolean openingProject;

    long projectId;
    private long partToMove;
    private long partToRemove;

    public WishlistViewModel(@NonNull Application application) {
        super(application);
    }

    void load() {
        wishes.run(api.wishlist());
    }

    void chooseProject(long partId) {
        partToMove = partId;
        loadProjects();
    }

    void loadProjects() {
        choosingProject = true;
        projects.run(api.allProjects());
    }

    void moveTo(long projectId) {
        this.projectId = projectId;
        retryMove();
    }

    void retryMove() {
        openingProject = true;
        moving.run(api.moveWish(partToMove, new TargetProject(projectId)));
    }

    void remove(long partId) {
        partToRemove = partId;
        retryRemove();
    }

    void retryRemove() {
        removing.run(api.removeWish(partToRemove));
    }
}
