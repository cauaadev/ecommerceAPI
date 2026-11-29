package com.portfolio.ecommerce.item.dto;

import com.portfolio.ecommerce.item.Item;

import java.math.BigDecimal;

public record ItemResponse(String id, String name, int stock, BigDecimal price) {

	public static ItemResponse from(Item item) {
		return new ItemResponse(item.getId(), item.getName(), item.getStock(), item.getPrice());
	}

}
