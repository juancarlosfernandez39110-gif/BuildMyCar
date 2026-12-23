package com.buildmycar.app.power;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.buildmycar.app.network.ApiRequest;
import com.buildmycar.app.ui.FormViewModel;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;

public class PowerFormViewModel extends FormViewModel<PowerGain> {

    /** Las piezas del coche entre las que se elige. */
    final ApiRequest<List<PowerPart>> parts = new ApiRequest<>();
    final MutableLiveData<LocalDate> measuredOn = new MutableLiveData<>(LocalDate.now());
    final Set<Long> chosen = new HashSet<>();
    PowerSource source = PowerSource.DYNO;

    public PowerFormViewModel(@NonNull Application application) {
        super(application);
    }

    void loadParts(long carId) {
        parts.run(api.powerParts(carId));
    }

    void delete(long id) {
        deleting.run(api.deletePowerGain(id));
    }

    @Override
    protected Call<PowerGain> loadCall(long id) {
        return api.powerGain(id);
    }

    @Override
    protected Call<PowerGain> createCall(long carId, PowerGain gain) {
        return api.createPowerGain(carId, gain);
    }

    @Override
    protected Call<PowerGain> updateCall(long id, PowerGain gain) {
        return api.updatePowerGain(id, gain);
    }
}
