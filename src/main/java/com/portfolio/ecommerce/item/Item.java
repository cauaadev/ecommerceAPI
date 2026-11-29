package com.portfolio.ecommerce.item;

import com.portfolio.ecommerce.shared.id.RandomId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "items")
public class Item {

	@Id
	@RandomId(length = 8)
	@Column(length = 8)
	private String id;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false)
	private int stock;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected Item() {
	}

	public Item(String name, int stock, BigDecimal price) {
		this.name = name;
		this.stock = stock;
		this.price = price;
	}

	public void update(String name, int stock, BigDecimal price) {
		this.name = name;
		this.stock = stock;
		this.price = price;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public int getStock() {
		return stock;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
