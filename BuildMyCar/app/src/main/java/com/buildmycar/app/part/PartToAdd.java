package com.buildmycar.app.part;

/** Pieza que se añade a un proyecto. */
public final class PartToAdd {

    private final long partId;
    private final int quantity;

    public PartToAdd(long partId, int quantity) {
        this.partId = partId;
        this.quantity = quantity;
    }
}
