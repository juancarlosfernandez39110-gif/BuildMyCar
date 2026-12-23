package com.buildmycar.api.modification;

import java.math.BigDecimal;
import java.time.Instant;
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

@Entity
@Table(name = "modifications")
public class Modification {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long projectId;

	@Column(nullable = false, length = 100)
	private String name;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private ModificationCategory category;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private ModificationStatus status;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false, precision = 10, scale = Money.SCALE)
	private BigDecimal plannedCost;

	@Column(precision = 10, scale = Money.SCALE)
	private BigDecimal actualCost;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected Modification() {
	}

	public Modification(Long projectId, ModificationRequest data) {
		this.projectId = projectId;
		// MySQL guarda microsegundos: así la respuesta coincide siempre con lo guardado.
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
		update(data);
	}

	public void update(ModificationRequest data) {
		this.name = data.name();
		this.category = data.category();
		this.status = data.status();
		this.quantity = data.quantity();
		this.plannedCost = cost(data.plannedCost());
		// Lo ya pagado sigue contando como gastado: descartar sin indicar coste real no lo borra.
		if (data.actualCost() != null || data.status() != ModificationStatus.DISCARDED) {
			this.actualCost = cost(data.actualCost());
		}
	}

	private static BigDecimal cost(BigDecimal value) {
		return value == null ? null : Money.exact(value);
	}

	public Long getId() {
		return id;
	}

	public Long getProjectId() {
		return projectId;
	}

	public String getName() {
		return name;
	}

	public ModificationCategory getCategory() {
		return category;
	}

	public ModificationStatus getStatus() {
		return status;
	}

	public int getQuantity() {
		return quantity;
	}

	public BigDecimal getPlannedCost() {
		return plannedCost;
	}

	public BigDecimal getActualCost() {
		return actualCost;
	}

	/** Coste previsto de todas las unidades. */
	public BigDecimal plannedTotal() {
		return plannedCost.multiply(BigDecimal.valueOf(quantity));
	}

	/** Coste real de todas las unidades, o null si no se ha pagado nada. */
	public BigDecimal actualTotal() {
		return actualCost == null ? null : actualCost.multiply(BigDecimal.valueOf(quantity));
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
