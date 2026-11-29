package com.portfolio.ecommerce.user;

import com.portfolio.ecommerce.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsUserWithSixteenCharacterAlphanumericId() throws Exception {
		String email = uniqueEmail();

		mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
						.content(json("Maria Silva", email)))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.id").value(matchesPattern("[A-Za-z0-9]{16}")))
				.andExpect(jsonPath("$.name").value("Maria Silva"))
				.andExpect(jsonPath("$.email").value(email));
	}

	@Test
	void rejectsDuplicatedEmailIgnoringCase() throws Exception {
		String email = uniqueEmail();
		mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(json("João", email)))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(json("João", email.toUpperCase())))
				.andExpect(status().isConflict());
	}

	@Test
	void rejectsInvalidEmail() throws Exception {
		mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(json("Ana", "nao-e-email")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.email").exists());
	}

	@Test
	void returns404ForUnknownUser() throws Exception {
		mockMvc.perform(get("/users/inexistente12345"))
				.andExpect(status().isNotFound());
	}

	private static String uniqueEmail() {
		return "user-" + UUID.randomUUID() + "@email.com";
	}

	private static String json(String name, String email) {
		return """
				{"name": "%s", "email": "%s"}
				""".formatted(name, email);
	}

}
