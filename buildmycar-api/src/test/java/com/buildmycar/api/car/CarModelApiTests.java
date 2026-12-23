package com.buildmycar.api.car;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import com.buildmycar.api.ApiTestSupport;

class CarModelApiTests extends ApiTestSupport {

	@Test
	void listsTheBrandsWithTheirModels() throws Exception {
		send(get("/api/car-models"), newUser())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.brand == 'Audi')].models[?(@.name == 'A4')].body", contains("SEDAN")))
				.andExpect(jsonPath("$[?(@.brand == 'SEAT')].models[?(@.name == 'León')].body",
						contains("HATCHBACK")));
	}

	@Test
	void requiresASession() throws Exception {
		mockMvc.perform(get("/api/car-models")).andExpect(status().isUnauthorized());
	}
}
