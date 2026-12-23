package com.buildmycar.api.social;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Denuncia de un build o de un perfil: solo uno de los dos tiene valor. */
@Entity
@Table(name = "reports")
public class Report {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long reporterId;

	@Column(updatable = false)
	private Long projectId;

	@Column(updatable = false)
	private Long profileUserId;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private ReportReason reason;

	@Column(length = 500)
	private String details;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected Report() {
	}

	private Report(Long reporterId, Long projectId, Long profileUserId, ReportRequest data) {
		this.reporterId = reporterId;
		this.projectId = projectId;
		this.profileUserId = profileUserId;
		this.reason = data.reason();
		this.details = data.details();
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
	}

	static Report ofBuild(Long reporterId, Long projectId, ReportRequest data) {
		return new Report(reporterId, projectId, null, data);
	}

	static Report ofProfile(Long reporterId, Long profileUserId, ReportRequest data) {
		return new Report(reporterId, null, profileUserId, data);
	}

	public Long getProjectId() {
		return projectId;
	}

	public Long getProfileUserId() {
		return profileUserId;
	}

	public ReportReason getReason() {
		return reason;
	}

	public String getDetails() {
		return details;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
