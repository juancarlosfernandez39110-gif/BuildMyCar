package com.buildmycar.app.social;

import java.util.List;

/** Hay más builds que los enviados si hasMore es true. */
public record BuildSearch(List<BuildSummary> builds, boolean hasMore) {
}
