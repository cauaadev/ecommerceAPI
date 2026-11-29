package com.portfolio.ecommerce.order.dto;

import com.portfolio.ecommerce.order.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(String itemId, String name, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {

	public static OrderItemResponse from(OrderItem orderItem) {
		return new OrderItemResponse(
				orderItem.getItem().getId(),
				orderItem.getItem().getName(),
				orderItem.getQuantity(),
				orderItem.getUnitPrice(),
				orderItem.getSubtotal());
	}

}
