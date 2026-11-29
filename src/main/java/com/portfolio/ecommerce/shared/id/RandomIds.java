package com.portfolio.ecommerce.shared.id;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class RandomIds {

	private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
	private static final SecureRandom RANDOM = new SecureRandom();

	private RandomIds() {
	}

	public static String generate(int length) {
		if (length <= 0) {
			throw new IllegalArgumentException("length deve ser maior que zero");
		}
		StringBuilder id = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			id.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
		}
		return id.toString();
	}

	public static String generate(int length, int groupSize) {
		if (groupSize <= 0 || length % groupSize != 0) {
			throw new IllegalArgumentException("length deve ser múltiplo de groupSize");
		}
		return IntStream.range(0, length / groupSize)
				.mapToObj(i -> generate(groupSize))
				.collect(Collectors.joining("-"));
	}

}
