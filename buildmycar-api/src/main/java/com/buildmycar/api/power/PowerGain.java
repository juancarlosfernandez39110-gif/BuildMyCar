package com.buildmycar.api.power;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** CV de un coche antes y después de unas modificaciones. */
@Entity
@Table(name = "power_gains")
public class PowerGain {

	private static final int POWER_SCALE = 1;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long carId;

	@Column(nullable = false, precision = 5, scale = POWER_SCALE)
	private BigDecimal powerBefore;

	/** Null hasta que se mide. */
	@Column(precision = 5, scale = POWER_SCALE)
	private BigDecimal powerAfter;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private PowerSource source;

	@Column(nullable = false)
	private LocalDate measuredOn;

	@ElementCollection(fetch = FetchType.EAGER)
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "power_gain_modifications", joinColumns = @JoinColumn(name = "power_gain_id"))
	@Column(name = "modification_id", nullable = false)
	private Set<Long> modificationIds = new HashSet<>();

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected PowerGain() {
	}

	PowerGain(Long carId, PowerGainRequest data) {
		this.carId = carId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	void update(PowerGainRequest data) {
		this.powerBefore = power(data.powerBefore());
		this.powerAfter = power(data.powerAfter());
		this.source = data.source();
		this.measuredOn = data.measuredOn();
		this.modificationIds.retainAll(data.modificationIds());
		this.modificationIds.addAll(data.modificationIds());
	}

	private static BigDecimal power(BigDecimal value) {
		return value == null ? null : value.setScale(POWER_SCALE, RoundingMode.UNNECESSARY);
	}

	public Long getId() {
		return id;
	}

	public Long getCarId() {
		return carId;
	}

	public BigDecimal getPowerBefore() {
		return powerBefore;
	}

	public BigDecimal getPowerAfter() {
		return powerAfter;
	}

	public PowerSource getSource() {
		return source;
	}

	public LocalDate getMeasuredOn() {
		return measuredOn;
	}

	public Set<Long> getModificationIds() {
		return modificationIds;
	}
}
