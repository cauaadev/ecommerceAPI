package com.portfolio.ecommerce;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OpenApiDocumentationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void exposesOpenApiSpecificationWithAllEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/users']").exists())
				.andExpect(jsonPath("$.paths['/items/{id}']").exists())
				.andExpect(jsonPath("$.paths['/orders']").exists())
				.andExpect(jsonPath("$.paths['/orders/{id}/pay']").exists())
				.andExpect(jsonPath("$.paths['/orders/{id}/cancel']").exists())
				.andExpect(jsonPath("$.paths['/users/{userId}/orders']").exists());
	}

}
