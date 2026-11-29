package com.portfolio.ecommerce.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, String> {

	@Modifying
	@Query("update Item i set i.stock = i.stock - :quantity where i.id = :id and i.stock >= :quantity")
	int decreaseStock(@Param("id") String id, @Param("quantity") int quantity);

	@Modifying
	@Query("update Item i set i.stock = i.stock + :quantity where i.id = :id")
	int increaseStock(@Param("id") String id, @Param("quantity") int quantity);

}
