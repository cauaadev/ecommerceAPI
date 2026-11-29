package com.portfolio.ecommerce.order;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.ecommerce.TestcontainersConfiguration;
import com.portfolio.ecommerce.item.Item;
import com.portfolio.ecommerce.item.ItemRepository;
import com.portfolio.ecommerce.user.User;
import com.portfolio.ecommerce.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderStatusFlowTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ItemRepository itemRepository;

	@Test
	void paysPendingOrder() throws Exception {
		String orderId = newOrder(newItem(5), 2);

		mockMvc.perform(post("/orders/" + orderId + "/pay"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAID"));
	}

	@Test
	void cancelsPendingOrderAndRestoresStock() throws Exception {
		Item item = newItem(5);
		String orderId = newOrder(item, 3);
		assertThat(stockOf(item)).isEqualTo(2);

		mockMvc.perform(post("/orders/" + orderId + "/cancel"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELED"));

		assertThat(stockOf(item)).isEqualTo(5);
	}

	@Test
	void rejectsPayingTwice() throws Exception {
		String orderId = newOrder(newItem(5), 1);
		mockMvc.perform(post("/orders/" + orderId + "/pay")).andExpect(status().isOk());

		mockMvc.perform(post("/orders/" + orderId + "/pay"))
				.andExpect(status().isUnprocessableContent());
	}

	@Test
	void rejectsCancelingPaidOrderWithoutTouchingStock() throws Exception {
		Item item = newItem(5);
		String orderId = newOrder(item, 2);
		mockMvc.perform(post("/orders/" + orderId + "/pay")).andExpect(status().isOk());

		mockMvc.perform(post("/orders/" + orderId + "/cancel"))
				.andExpect(status().isUnprocessableContent());

		assertThat(stockOf(item)).isEqualTo(3);
	}

	@Test
	void rejectsPayingCanceledOrder() throws Exception {
		String orderId = newOrder(newItem(5), 1);
		mockMvc.perform(post("/orders/" + orderId + "/cancel")).andExpect(status().isOk());

		mockMvc.perform(post("/orders/" + orderId + "/pay"))
				.andExpect(status().isUnprocessableContent());
	}

	@Test
	void returns404ForUnknownOrder() throws Exception {
		mockMvc.perform(post("/orders/inexistente/pay")).andExpect(status().isNotFound());
		mockMvc.perform(post("/orders/inexistente/cancel")).andExpect(status().isNotFound());
	}

	private String newOrder(Item item, int quantity) throws Exception {
		User user = userRepository.save(new User("Cliente", "cliente-" + UUID.randomUUID() + "@email.com"));
		String json = """
				{"userId": "%s", "paymentMethod": "PIX", "items": [{"itemId": "%s", "quantity": %d}]}
				""".formatted(user.getId(), item.getId(), quantity);
		String body = mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private Item newItem(int stock) {
		return itemRepository.save(new Item("Produto", stock, new BigDecimal("10.00")));
	}

	private int stockOf(Item item) {
		return itemRepository.findById(item.getId()).orElseThrow().getStock();
	}

}
