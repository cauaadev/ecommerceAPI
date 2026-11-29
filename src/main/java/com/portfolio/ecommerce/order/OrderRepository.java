package com.portfolio.ecommerce.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {

	@EntityGraph(attributePaths = {"user", "items", "items.item"})
	Optional<Order> findWithItemsById(String id);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Order> findLockedById(String id);

	@EntityGraph(attributePaths = {"user", "items", "items.item"})
	List<Order> findByUserIdOrderByCreatedAtDesc(String userId);

}
