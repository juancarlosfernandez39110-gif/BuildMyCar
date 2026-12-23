package com.buildmycar.app.part;

import java.util.List;

/** Resultado del buscador. */
public final class PartSearch {

    private List<Part> parts;
    private boolean hasMore;

    public List<Part> parts() {
        return parts;
    }

    /** Hay más piezas de las recibidas. */
    public boolean hasMore() {
        return hasMore;
    }
}
