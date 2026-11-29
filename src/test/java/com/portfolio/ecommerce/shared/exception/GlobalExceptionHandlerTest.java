package com.portfolio.ecommerce.shared.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GlobalExceptionHandlerTest.FakeController.class)
@Import(GlobalExceptionHandlerTest.FakeController.class)
class GlobalExceptionHandlerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void returns404ForNotFound() throws Exception {
		mockMvc.perform(get("/fake/not-found/abc"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Recurso não encontrado: abc"));
	}

	@Test
	void returns409ForConflict() throws Exception {
		mockMvc.perform(get("/fake/conflict"))
				.andExpect(status().isConflict());
	}

	@Test
	void returns422ForBusinessRule() throws Exception {
		mockMvc.perform(get("/fake/business"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detail").value("Regra violada"));
	}

	@Test
	void returns400WithFieldErrorsForInvalidBody() throws Exception {
		mockMvc.perform(post("/fake/validate").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists());
	}

	@Test
	void returns400ForMalformedBody() throws Exception {
		mockMvc.perform(post("/fake/validate").contentType(MediaType.APPLICATION_JSON).content("{invalid"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Corpo da requisição inválido"));
	}

	@RestController
	static class FakeController {

		@GetMapping("/fake/not-found/{id}")
		void notFound(@PathVariable String id) {
			throw new NotFoundException("Recurso", id);
		}

		@GetMapping("/fake/conflict")
		void conflict() {
			throw new ConflictException("Conflito");
		}

		@GetMapping("/fake/business")
		void business() {
			throw new BusinessRuleException("Regra violada");
		}

		@PostMapping("/fake/validate")
		void validate(@Valid @RequestBody FakeRequest request) {
		}

	}

	record FakeRequest(@NotBlank String name) {
	}

}
