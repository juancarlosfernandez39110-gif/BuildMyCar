package com.buildmycar.api.social;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.ApiTestSupport;
import com.jayway.jsonpath.JsonPath;

class SimilarBuildsApiTests extends ApiTestSupport {

	/** Distinta en cada prueba: la base de datos conserva los builds de las demás. */
	private String brand;
	private Long viewer;
	private Long owner;

	@BeforeEach
	void createUsers() throws Exception {
		brand = "Marca" + UUID.randomUUID().toString().substring(0, 8);
		viewer = newUser();
		owner = newUser();
		for (Long user : List.of(viewer, owner)) {
			send(put("/api/profile"), user,
					"{\"username\": \"u" + UUID.randomUUID().toString().replace("-", "").substring(0, 15) + "\"}")
					.andExpect(status().isOk());
		}
	}

	@Test
	void findsTheSameModelHoweverItIsWritten() throws Exception {
		Long car = car(viewer, brand, "León");
		int same = sharedBuild(owner, brand.toUpperCase(), "leon", false);
		int longer = sharedBuild(owner, brand, "León Cupra", false);
		sharedBuild(owner, brand, "Leonardo", false);
		sharedBuild(owner, brand, "Ibiza", false);
		sharedBuild(owner, "Otra", "León", false);
		sharedBuild(viewer, brand, "León", false);
		newProject(owner, car(owner, brand, "León"), "Sin compartir");

		assertThat(similarTo(car)).containsExactly(longer, same);
		assertThat(similarTo(car(viewer, brand, "León Cupra R"))).containsExactly(longer, same);
		// Los comodines de una búsqueda no lo son aquí.
		assertThat(similarTo(car(viewer, brand, "%"))).isEmpty();
	}

	@Test
	void showsPartsAndCostsOnlyIfTheOwnerWants() throws Exception {
		Long car = car(viewer, brand, "A4");
		int hidden = sharedBuild(owner, brand, "A4", false);
		addParts(hidden);
		list(car)
				.andExpect(jsonPath("$.builds[0].modifications", contains("Llantas")))
				.andExpect(jsonPath("$.builds[0].budget").value(nullValue()))
				.andExpect(jsonPath("$.hasMore").value(false));

		int shown = sharedBuild(owner, brand, "A4", true);
		addParts(shown);
		String response = list(car)
				.andExpect(jsonPath("$.builds[0].id").value(shown))
				.andExpect(jsonPath("$.builds[0].budget.spentTotal").value(280.5))
				.andExpect(jsonPath("$.builds[0].budget.plannedTotal").value(300))
				.andReturn().getResponse().getContentAsString();
		assertThat(response).doesNotContain("1234BCD", "Nota privada", "@example.com");
	}

	@Test
	void onlyForOwnCarsAndWithLogin() throws Exception {
		Long car = car(viewer, brand, "A4");
		send(get("/api/cars/{id}/similar-builds", car), owner).andExpect(status().isNotFound());
		mockMvc.perform(get("/api/cars/{id}/similar-builds", car)).andExpect(status().isUnauthorized());
	}

	private Long car(Long user, String carBrand, String model) throws Exception {
		return create("/api/cars", user, """
				{"brand": "%s", "model": "%s", "year": 2004, "engine": "1.9 TDI",
				 "licensePlate": "1234BCD", "notes": "Nota privada"}""".formatted(carBrand, model));
	}

	private int sharedBuild(Long user, String carBrand, String model, boolean showCosts) throws Exception {
		Long project = newProject(user, car(user, carBrand, model), "Stage 1");
		send(put("/api/projects/{id}/sharing", project), user, "{\"showCosts\": " + showCosts + "}")
				.andExpect(status().isOk());
		return project.intValue();
	}

	private void addParts(int project) throws Exception {
		String url = "/api/projects/" + project + "/modifications";
		create(url, owner, """
				{"name": "Llantas", "category": "WHEELS", "status": "INSTALLED", "plannedCost": 300, "actualCost": 280.50}""");
		create(url, owner, """
				{"name": "Alerón", "category": "EXTERIOR", "status": "DISCARDED", "plannedCost": 90, "actualCost": 90}""");
	}

	private ResultActions list(Long car) throws Exception {
		return send(get("/api/cars/{id}/similar-builds", car), viewer).andExpect(status().isOk());
	}

	private List<Integer> similarTo(Long car) throws Exception {
		return JsonPath.read(list(car).andReturn().getResponse().getContentAsString(), "$.builds[*].id");
	}
}
