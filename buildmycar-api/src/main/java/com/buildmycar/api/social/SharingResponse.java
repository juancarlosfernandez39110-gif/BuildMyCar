package com.buildmycar.api.social;

/** Si un proyecto propio está compartido y cómo. {@code removed} indica que lo ha retirado la moderación. */
public record SharingResponse(boolean shared, String description, boolean showCosts, boolean removed) {

	static final SharingResponse NOT_SHARED = new SharingResponse(false, null, false, false);

	static SharingResponse from(SharedBuild build) {
		return new SharingResponse(true, build.getDescription(), build.isShowCosts(), build.isRemoved());
	}
}
