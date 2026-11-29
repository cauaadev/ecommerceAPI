package com.portfolio.ecommerce.shared.id;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RandomIdsTest {

	@Test
	void generatesAlphanumericIdWithRequestedLength() {
		assertThat(RandomIds.generate(8)).matches("[A-Za-z0-9]{8}");
		assertThat(RandomIds.generate(16)).matches("[A-Za-z0-9]{16}");
	}

	@Test
	void generatesGroupedIdSeparatedByHyphen() {
		String id = RandomIds.generate(64, 16);

		assertThat(id).matches("[A-Za-z0-9]{16}(-[A-Za-z0-9]{16}){3}");
		assertThat(id.replace("-", "")).hasSize(64);
	}

	@Test
	void generatesDifferentIds() {
		Set<String> ids = new HashSet<>();
		for (int i = 0; i < 10_000; i++) {
			ids.add(RandomIds.generate(16));
		}
		assertThat(ids).hasSize(10_000);
	}

	@Test
	void rejectsInvalidSizes() {
		assertThatThrownBy(() -> RandomIds.generate(0)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> RandomIds.generate(10, 3)).isInstanceOf(IllegalArgumentException.class);
	}

}
