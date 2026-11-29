package com.portfolio.ecommerce.order;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {

	@EntityGraph(attributePaths = {"user", "items", "items.item"})
	Optional<Order> findWithItemsById(String id);

	@EntityGraph(attributePaths = {"user", "items", "items.item"})
	List<Order> findByUserIdOrderByCreatedAtDesc(String userId);

}
