package com.portfolio.ecommerce.order.dto;

import com.portfolio.ecommerce.order.Order;
import com.portfolio.ecommerce.order.OrderStatus;
import com.portfolio.ecommerce.order.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
		String id,
		String userId,
		OrderStatus status,
		PaymentMethod paymentMethod,
		BigDecimal total,
		List<OrderItemResponse> items,
		Instant createdAt,
		Instant updatedAt
) {

	public static OrderResponse from(Order order) {
		return new OrderResponse(
				order.getId(),
				order.getUser().getId(),
				order.getStatus(),
				order.getPaymentMethod(),
				order.getTotal(),
				order.getItems().stream().map(OrderItemResponse::from).toList(),
				order.getCreatedAt(),
				order.getUpdatedAt());
	}

}
