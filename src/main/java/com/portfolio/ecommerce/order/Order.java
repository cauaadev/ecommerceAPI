package com.portfolio.ecommerce.order;

import com.portfolio.ecommerce.item.Item;
import com.portfolio.ecommerce.shared.exception.BusinessRuleException;
import com.portfolio.ecommerce.shared.id.RandomId;
import com.portfolio.ecommerce.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	@RandomId(length = 64, groupSize = 16)
	@Column(length = 67)
	private String id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> items = new ArrayList<>();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OrderStatus status;

	@Enumerated(EnumType.STRING)
	@Column(name = "payment_method", nullable = false, length = 20)
	private PaymentMethod paymentMethod;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal total;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Order() {
	}

	public Order(User user, PaymentMethod paymentMethod) {
		this.user = user;
		this.paymentMethod = paymentMethod;
		this.status = OrderStatus.PENDING;
		this.total = BigDecimal.ZERO;
	}

	public void addItem(Item item, int quantity) {
		OrderItem orderItem = new OrderItem(this, item, quantity);
		items.add(orderItem);
		total = total.add(orderItem.getSubtotal());
	}

	public void markAsPaid() {
		requirePending("pago");
		status = OrderStatus.PAID;
	}

	public void cancel() {
		requirePending("cancelado");
		status = OrderStatus.CANCELED;
	}

	private void requirePending(String action) {
		if (status != OrderStatus.PENDING) {
			throw new BusinessRuleException("Pedido " + id + " não pode ser " + action + " com status " + status);
		}
	}

	public String getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public List<OrderItem> getItems() {
		return Collections.unmodifiableList(items);
	}

	public OrderStatus getStatus() {
		return status;
	}

	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
