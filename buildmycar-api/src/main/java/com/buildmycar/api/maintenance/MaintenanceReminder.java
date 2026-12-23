package com.buildmycar.api.maintenance;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Algo que toca hacer en una fecha, a unos kilómetros o lo que llegue antes. Reglas en documentation/maintenance.md. */
@Entity
@Table(name = "maintenance_reminders")
public class MaintenanceReminder {

	private static final int NOTICE_DAYS = 30;
	private static final int NOTICE_KM = 1000;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long carId;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private MaintenanceType type;

	@Column(length = 100)
	private String name;

	private LocalDate dueOn;

	private Integer dueKm;

	private Integer everyMonths;

	private Integer everyKm;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected MaintenanceReminder() {
	}

	MaintenanceReminder(Long carId, ReminderRequest data) {
		this.carId = carId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	void update(ReminderRequest data) {
		this.type = data.type();
		this.name = data.name();
		this.dueOn = data.dueOn();
		this.dueKm = data.dueKm();
		this.everyMonths = data.everyMonths();
		this.everyKm = data.everyKm();
	}

	/**
	 * Pasa a la próxima vez. Sin los kilómetros a los que se hizo, supone que fue a los previstos.
	 * Devuelve false si no se repite y, por tanto, ya no queda nada que avisar.
	 */
	boolean repeat(LocalDate doneOn, Integer doneKm) {
		if (everyMonths == null) {
			dueOn = null;
		} else {
			boolean onTime = type.keepsItsDate() && !doneOn.isAfter(dueOn) && !doneOn.isBefore(noticeFrom());
			dueOn = (onTime ? dueOn : doneOn).plusMonths(everyMonths);
		}
		dueKm = everyKm == null ? null : Integer.valueOf((doneKm == null ? dueKm : doneKm) + everyKm);
		return dueOn != null || dueKm != null;
	}

	ReminderStatus statusOn(LocalDate today, Integer currentKm) {
		Integer kmLeft = kmLeft(currentKm);
		if ((dueOn != null && today.isAfter(dueOn)) || (kmLeft != null && kmLeft <= 0)) {
			return ReminderStatus.OVERDUE;
		}
		if ((dueOn != null && !today.isBefore(noticeFrom())) || (kmLeft != null && kmLeft <= NOTICE_KM)) {
			return ReminderStatus.SOON;
		}
		return ReminderStatus.OK;
	}

	/** Primer día en que se avisa por la fecha; null si no tiene fecha. */
	LocalDate noticeFrom() {
		return dueOn == null ? null : dueOn.minusDays(NOTICE_DAYS);
	}

	/** Negativo si ya se han pasado; null si no se pueden calcular. */
	Integer kmLeft(Integer currentKm) {
		return dueKm == null || currentKm == null ? null : Integer.valueOf(dueKm - currentKm);
	}

	public Long getId() {
		return id;
	}

	public Long getCarId() {
		return carId;
	}

	public MaintenanceType getType() {
		return type;
	}

	public String getName() {
		return name;
	}

	public LocalDate getDueOn() {
		return dueOn;
	}

	public Integer getDueKm() {
		return dueKm;
	}

	public Integer getEveryMonths() {
		return everyMonths;
	}

	public Integer getEveryKm() {
		return everyKm;
	}
}
