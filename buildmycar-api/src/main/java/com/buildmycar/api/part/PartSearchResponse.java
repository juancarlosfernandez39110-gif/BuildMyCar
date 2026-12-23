package com.buildmycar.api.part;

import java.util.List;

/** {@code hasMore} indica que hay más resultados de los enviados y conviene afinar la búsqueda. */
public record PartSearchResponse(List<PartResponse> parts, boolean hasMore) {
}
