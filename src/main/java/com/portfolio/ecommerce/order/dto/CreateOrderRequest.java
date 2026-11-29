package com.portfolio.ecommerce.order.dto;

import com.portfolio.ecommerce.order.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
		@NotBlank String userId,
		@NotNull PaymentMethod paymentMethod,
		@NotEmpty List<@Valid @NotNull OrderItemRequest> items
) {
}
