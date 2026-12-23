package com.buildmycar.app.part;

import android.app.Application;
import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.buildmycar.app.R;
import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.ApiViewModel;

/** Guarda una pieza en la lista de deseos. */
public class SaveWishViewModel extends ApiViewModel {

    final ApiRequest<Void> saving = new ApiRequest<>();

    private long partId;
    private boolean confirmed;

    public SaveWishViewModel(@NonNull Application application) {
        super(application);
    }

    void save(long partId) {
        this.partId = partId;
        retry();
    }

    void retry() {
        confirmed = false;
        saving.run(api.saveWish(partId));
    }

    /** Avisa una sola vez, aunque después se gire la pantalla. */
    void confirm(Context context) {
        if (!confirmed) {
            confirmed = true;
            Toast.makeText(context, R.string.wish_saved, Toast.LENGTH_SHORT).show();
        }
    }
}
