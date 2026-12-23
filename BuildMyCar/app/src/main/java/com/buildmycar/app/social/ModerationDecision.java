package com.buildmycar.app.social;

/** Lo que decide un moderador sobre algo denunciado. */
public record ModerationDecision(Decision decision) {

    /** Los nombres son los de la API. KEEP también vuelve a mostrar lo retirado. */
    public enum Decision { REMOVE, KEEP }
}
