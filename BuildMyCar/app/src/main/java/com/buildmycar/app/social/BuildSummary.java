package com.buildmycar.app.social;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.ui.Row;

/** Un build compartido, para las listas. */
public record BuildSummary(long id, String name, String brand, String model, int year, String username,
        @Nullable Long coverPhotoId) {

    /** En la pantalla de un perfil sobra repetir de quién es cada build. */
    Row toRow(Context context, boolean showOwner) {
        return new Row(id, name, context.getString(R.string.build_car, brand, model, year),
                showOwner ? context.getString(R.string.username_shown, username) : null,
                new Row.Cover(coverPhotoId, true, id));
    }
}
