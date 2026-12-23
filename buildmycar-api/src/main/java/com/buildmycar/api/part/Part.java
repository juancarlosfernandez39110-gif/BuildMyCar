package com.buildmycar.api.part;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.buildmycar.api.modification.ModificationCategory;
import com.buildmycar.api.money.Money;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Pieza del catálogo si no tiene usuario, o personal si lo tiene. */
@Entity
@Table(name = "parts")
public class Part {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(updatable = false)
	private Long userId;

	@Column(length = 30)
	private String brand;

	@Column(nullable = false, length = 60)
	private String name;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private ModificationCategory category;

	@Column(nullable = false, precision = 10, scale = Money.SCALE)
	private BigDecimal price;

	private LocalDate priceCheckedOn;

	@Column(length = 500)
	private String url;

	protected Part() {
	}

	/** Pieza personal. */
	public Part(Long userId, PartRequest data) {
		this.userId = userId;
		update(data);
	}

	/** Pieza del catálogo. */
	Part(CatalogRow row) {
		update(row);
	}

	public void update(PartRequest data) {
		this.brand = data.brand();
		this.name = data.name();
		this.category = data.category();
		this.price = Money.exact(data.price());
		this.url = data.url();
	}

	void update(CatalogRow row) {
		this.brand = row.brand();
		this.name = row.name();
		this.category = row.category();
		this.price = Money.exact(row.price());
		this.priceCheckedOn = row.priceCheckedOn();
		this.url = row.url();
	}

	/** Marca y nombre juntos, o solo el nombre si no tiene marca. */
	public String fullName() {
		return brand == null ? name : brand + " " + name;
	}

	public boolean isOfficial() {
		return userId == null;
	}

	public Long getId() {
		return id;
	}

	public String getBrand() {
		return brand;
	}

	public String getName() {
		return name;
	}

	public ModificationCategory getCategory() {
		return category;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public LocalDate getPriceCheckedOn() {
		return priceCheckedOn;
	}

	public String getUrl() {
		return url;
	}
}
