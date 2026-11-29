package com.portfolio.ecommerce.order;

import com.portfolio.ecommerce.item.Item;
import com.portfolio.ecommerce.item.ItemRepository;
import com.portfolio.ecommerce.order.dto.CreateOrderRequest;
import com.portfolio.ecommerce.order.dto.OrderItemRequest;
import com.portfolio.ecommerce.order.dto.OrderResponse;
import com.portfolio.ecommerce.shared.exception.BusinessRuleException;
import com.portfolio.ecommerce.shared.exception.NotFoundException;
import com.portfolio.ecommerce.user.User;
import com.portfolio.ecommerce.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final UserRepository userRepository;
	private final ItemRepository itemRepository;

	public OrderService(OrderRepository orderRepository, UserRepository userRepository, ItemRepository itemRepository) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
		this.itemRepository = itemRepository;
	}

	@Transactional
	public OrderResponse create(CreateOrderRequest request) {
		User user = userRepository.findById(request.userId())
				.orElseThrow(() -> new NotFoundException("Usuário", request.userId()));
		Order order = new Order(user, request.paymentMethod());

		quantitiesByItem(request.items()).forEach((itemId, quantity) -> {
			Item item = itemRepository.findById(itemId)
					.orElseThrow(() -> new NotFoundException("Item", itemId));
			if (itemRepository.decreaseStock(itemId, quantity) == 0) {
				throw new BusinessRuleException("Estoque insuficiente para o item " + itemId);
			}
			order.addItem(item, quantity);
		});

		return OrderResponse.from(orderRepository.save(order));
	}

	@Transactional
	public OrderResponse pay(String id) {
		Order order = findOrderForUpdate(id);
		order.markAsPaid();
		return OrderResponse.from(order);
	}

	@Transactional
	public OrderResponse cancel(String id) {
		Order order = findOrderForUpdate(id);
		order.cancel();
		order.getItems().forEach(orderItem ->
				itemRepository.increaseStock(orderItem.getItem().getId(), orderItem.getQuantity()));
		return OrderResponse.from(order);
	}

	@Transactional(readOnly = true)
	public OrderResponse findById(String id) {
		return OrderResponse.from(findOrder(id));
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> findByUser(String userId) {
		if (!userRepository.existsById(userId)) {
			throw new NotFoundException("Usuário", userId);
		}
		return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
				.map(OrderResponse::from)
				.toList();
	}

	private Order findOrderForUpdate(String id) {
		return orderRepository.findLockedById(id).orElseThrow(() -> new NotFoundException("Pedido", id));
	}

	private Order findOrder(String id) {
		return orderRepository.findWithItemsById(id).orElseThrow(() -> new NotFoundException("Pedido", id));
	}

	private static Map<String, Integer> quantitiesByItem(List<OrderItemRequest> items) {
		Map<String, Integer> quantities = new LinkedHashMap<>();
		items.forEach(item -> quantities.merge(item.itemId(), item.quantity(), Integer::sum));
		return quantities;
	}

}
