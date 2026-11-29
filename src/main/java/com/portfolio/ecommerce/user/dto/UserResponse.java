package com.portfolio.ecommerce.user.dto;

import com.portfolio.ecommerce.user.User;

import java.time.Instant;

public record UserResponse(String id, String name, String email, Instant createdAt) {

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
	}

}
