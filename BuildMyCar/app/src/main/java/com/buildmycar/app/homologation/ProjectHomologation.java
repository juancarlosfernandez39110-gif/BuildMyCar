package com.buildmycar.app.homologation;

import androidx.annotation.Nullable;

import com.buildmycar.app.modification.ModificationCategory;

import java.util.List;

/** Orientación para cada modificación de un proyecto, sin las descartadas. */
public record ProjectHomologation(List<Item> modifications) {

    /** topic es null si la guía no reconoce la modificación. */
    public record Item(long modificationId, String name, ModificationCategory category, @Nullable Topic topic) {
    }
}
