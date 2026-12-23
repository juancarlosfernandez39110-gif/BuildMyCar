package com.buildmycar.api.social;

import java.util.List;

/** {@code hasMore} indica que hay más builds de los enviados y conviene afinar la búsqueda. */
public record BuildSearchResponse(List<BuildSummary> builds, boolean hasMore) {
}
