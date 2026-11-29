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
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderControllerTest {

	private static final String ORDER_ID_PATTERN = "[A-Za-z0-9]{16}(-[A-Za-z0-9]{16}){3}";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ItemRepository itemRepository;

	@Test
	void createsPendingOrderCalculatingTotalAndDecreasingStock() throws Exception {
		User user = newUser();
		Item keyboard = newItem("Teclado", 10, "150.00");
		Item mouse = newItem("Mouse", 5, "49.90");

		createOrder(user.getId(), "PIX", item(keyboard.getId(), 2), item(mouse.getId(), 1))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(matchesPattern(ORDER_ID_PATTERN)))
				.andExpect(jsonPath("$.userId").value(user.getId()))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.paymentMethod").value("PIX"))
				.andExpect(jsonPath("$.total").value(349.90))
				.andExpect(jsonPath("$.items", hasSize(2)))
				.andExpect(jsonPath("$.items[0].subtotal").value(300.00));

		assertThat(stockOf(keyboard)).isEqualTo(8);
		assertThat(stockOf(mouse)).isEqualTo(4);
	}

	@Test
	void mergesRepeatedItemsIntoOneLine() throws Exception {
		User user = newUser();
		Item item = newItem("Cabo USB", 10, "20.00");

		createOrder(user.getId(), "CARD", item(item.getId(), 1), item(item.getId(), 2))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.items", hasSize(1)))
				.andExpect(jsonPath("$.items[0].quantity").value(3))
				.andExpect(jsonPath("$.total").value(60.00));
	}

	@Test
	void rejectsOrderWithoutStockAndRollsBackOtherItems() throws Exception {
		User user = newUser();
		Item available = newItem("Headset", 10, "300.00");
		Item scarce = newItem("Webcam", 1, "250.00");

		createOrder(user.getId(), "PIX", item(available.getId(), 3), item(scarce.getId(), 2))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detail").value("Estoque insuficiente para o item " + scarce.getId()));

		assertThat(stockOf(available)).isEqualTo(10);
		assertThat(stockOf(scarce)).isEqualTo(1);
	}

	@Test
	void returns404ForUnknownUserOrItem() throws Exception {
		Item item = newItem("Monitor", 3, "900.00");
		User user = newUser();

		createOrder("usuarioInexist", "PIX", item(item.getId(), 1))
				.andExpect(status().isNotFound());
		createOrder(user.getId(), "PIX", item("itemNope", 1))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsInvalidPaymentMethodAndEmptyItems() throws Exception {
		User user = newUser();
		Item item = newItem("Notebook", 2, "4500.00");

		createOrder(user.getId(), "BOLETO", item(item.getId(), 1))
				.andExpect(status().isBadRequest());
		createOrder(user.getId(), "PIX")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.items").exists());
	}

	@Test
	void findsOrderByIdAndListsUserOrders() throws Exception {
		User user = newUser();
		Item item = newItem("Cadeira", 4, "799.00");

		String body = createOrder(user.getId(), "CARD", item(item.getId(), 1))
				.andReturn().getResponse().getContentAsString();
		String orderId = JsonPath.read(body, "$.id");
		createOrder(user.getId(), "PIX", item(item.getId(), 1));

		mockMvc.perform(get("/orders/" + orderId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].name").value("Cadeira"));

		mockMvc.perform(get("/users/" + user.getId() + "/orders"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));
	}

	private ResultActions createOrder(String userId, String paymentMethod, String... items) throws Exception {
		String json = """
				{"userId": "%s", "paymentMethod": "%s", "items": [%s]}
				""".formatted(userId, paymentMethod, String.join(",", items));
		return mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private static String item(String itemId, int quantity) {
		return """
				{"itemId": "%s", "quantity": %d}""".formatted(itemId, quantity);
	}

	private User newUser() {
		return userRepository.save(new User("Cliente", "cliente-" + UUID.randomUUID() + "@email.com"));
	}

	private Item newItem(String name, int stock, String price) {
		return itemRepository.save(new Item(name, stock, new BigDecimal(price)));
	}

	private int stockOf(Item item) {
		return itemRepository.findById(item.getId()).orElseThrow().getStock();
	}

}
