package com.portfolio.ecommerce.item;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.ecommerce.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ItemControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsItemWithEightCharacterAlphanumericId() throws Exception {
		mockMvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON).content(json("Teclado", 10, "199.90")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(matchesPattern("[A-Za-z0-9]{8}")))
				.andExpect(jsonPath("$.name").value("Teclado"))
				.andExpect(jsonPath("$.stock").value(10))
				.andExpect(jsonPath("$.price").value(199.90));
	}

	@Test
	void updatesItem() throws Exception {
		String body = mockMvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON).content(json("Mouse", 5, "89.90")))
				.andReturn().getResponse().getContentAsString();
		String id = JsonPath.read(body, "$.id");

		mockMvc.perform(put("/items/" + id).contentType(MediaType.APPLICATION_JSON).content(json("Mouse sem fio", 7, "99.90")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Mouse sem fio"))
				.andExpect(jsonPath("$.stock").value(7));

		mockMvc.perform(get("/items/" + id))
				.andExpect(jsonPath("$.price").value(99.90));
	}

	@Test
	void rejectsNegativeStockAndInvalidPrice() throws Exception {
		mockMvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON).content(json("Monitor", -1, "0")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.stock").exists())
				.andExpect(jsonPath("$.errors.price").exists());
	}

	@Test
	void returns404ForUnknownItem() throws Exception {
		mockMvc.perform(get("/items/zzzzzzzz"))
				.andExpect(status().isNotFound());
	}

	private static String json(String name, int stock, String price) {
		return """
				{"name": "%s", "stock": %d, "price": %s}
				""".formatted(name, stock, price);
	}

}
