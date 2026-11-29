package com.portfolio.ecommerce.user;

import com.portfolio.ecommerce.order.Order;
import com.portfolio.ecommerce.shared.id.RandomId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

	@Id
	@RandomId(length = 16)
	@Column(length = 16)
	private String id;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false, length = 160, unique = true)
	private String email;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@OneToMany(mappedBy = "user")
	private List<Order> orders = new ArrayList<>();

	protected User() {
	}

	public User(String name, String email) {
		this.name = name;
		this.email = email;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public List<Order> getOrders() {
		return Collections.unmodifiableList(orders);
	}

}
