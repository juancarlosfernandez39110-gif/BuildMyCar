package com.buildmycar.api.maintenance;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.buildmycar.api.money.Money;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Un mantenimiento ya hecho y lo que costó. */
@Entity
@Table(name = "maintenance_records")
public class MaintenanceRecord {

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

	@Column(nullable = false)
	private LocalDate doneOn;

	private Integer km;

	@Column(nullable = false, precision = 10, scale = Money.SCALE)
	private BigDecimal cost;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected MaintenanceRecord() {
	}

	MaintenanceRecord(Long carId, RecordRequest data) {
		this.carId = carId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	void update(RecordRequest data) {
		this.type = data.type();
		this.name = data.name();
		this.doneOn = data.doneOn();
		this.km = data.km();
		this.cost = Money.exact(data.cost());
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

	public LocalDate getDoneOn() {
		return doneOn;
	}

	public Integer getKm() {
		return km;
	}

	public BigDecimal getCost() {
		return cost;
	}
}
