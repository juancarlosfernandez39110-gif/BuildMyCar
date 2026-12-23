package com.buildmycar.api.social;

import java.time.Instant;
import java.util.List;

/**
 * Un build o un perfil con denuncias. En un perfil, {@code buildId} y {@code buildName} son null.
 * No dice quién ha denunciado.
 */
public record ReportedItem(Long buildId, String buildName, String username, String text, boolean removed,
		List<ReportDetail> reports) {

	public record ReportDetail(ReportReason reason, String details, Instant createdAt) {

		static ReportDetail from(Report report) {
			return new ReportDetail(report.getReason(), report.getDetails(), report.getCreatedAt());
		}
	}
}
