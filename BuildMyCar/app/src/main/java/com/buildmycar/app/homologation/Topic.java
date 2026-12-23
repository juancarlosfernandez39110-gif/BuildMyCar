package com.buildmycar.app.homologation;

import com.buildmycar.app.modification.ModificationCategory;

import java.util.List;

/** Orientación para un tipo de pieza. Los códigos son los del Manual de Reformas de Vehículos. */
public record Topic(String id, String title, ModificationCategory category, HomologationLevel level,
        List<String> codes, String summary, List<String> notes, List<Paper> papers) {

    /** Documento que suele pedir la ITV y quién lo hace. */
    public record Paper(String id, String name, String help) {
    }
}
