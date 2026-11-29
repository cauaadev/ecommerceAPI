package com.portfolio.ecommerce.order;

import com.portfolio.ecommerce.order.dto.CreateOrderRequest;
import com.portfolio.ecommerce.order.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping("/orders")
	public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
		OrderResponse response = orderService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(response.id()).toUri();
		return ResponseEntity.created(location).body(response);
	}

	@PostMapping("/orders/{id}/pay")
	public OrderResponse pay(@PathVariable String id) {
		return orderService.pay(id);
	}

	@PostMapping("/orders/{id}/cancel")
	public OrderResponse cancel(@PathVariable String id) {
		return orderService.cancel(id);
	}

	@GetMapping("/orders/{id}")
	public OrderResponse findById(@PathVariable String id) {
		return orderService.findById(id);
	}

	@GetMapping("/users/{userId}/orders")
	public List<OrderResponse> findByUser(@PathVariable String userId) {
		return orderService.findByUser(userId);
	}

}
