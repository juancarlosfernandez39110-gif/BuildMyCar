package com.buildmycar.api.budget;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.buildmycar.api.ApiTestSupport;

class BudgetApiTests extends ApiTestSupport {

	private Long owner;
	private Long car;
	private Long project;

	@BeforeEach
	void createProject() throws Exception {
		owner = newUser();
		car = newCar(owner);
		project = newProject(owner, car, "Stage 1");
	}

	/** El ejemplo de documentation/budget-rules.md. */
	@Test
	void exampleOfTheRules() throws Exception {
		add(project, "WHEELS", "PLANNED", 1, "100", null);
		add(project, "WHEELS", "PURCHASED", 1, "100", "150");

		assertThat(projectBudget()).contains(
				"\"total\":{\"plannedTotal\":200.00,\"spentTotal\":150.00,\"margin\":50.00,"
						+ "\"remainingToBuy\":100.00,\"usedPercent\":75.0}");
	}

	@Test
	void costsAreMultipliedByQuantity() throws Exception {
		add(project, "BRAKES", "PLANNED", 4, "10.05", null);
		add(project, "BRAKES", "INSTALLED", 3, "20.10", "19.99");

		assertThat(projectBudget()).contains("\"plannedTotal\":100.50,\"spentTotal\":59.97,\"margin\":40.53,"
				+ "\"remainingToBuy\":40.20,\"usedPercent\":59.7");
	}

	@Test
	void discardedLeavesThePlanButWhatWasPaidStillCounts() throws Exception {
		add(project, "ENGINE", "PURCHASED", 1, "100", "80");
		add(project, "ENGINE", "DISCARDED", 1, "500", "50");
		add(project, "ENGINE", "DISCARDED", 1, "900", null);

		assertThat(projectBudget()).contains("\"plannedTotal\":100.00,\"spentTotal\":130.00,\"margin\":-30.00,"
				+ "\"remainingToBuy\":0.00,\"usedPercent\":130.0");
	}

	@Test
	void nothingPlannedHasNoPercentage() throws Exception {
		send(get("/api/projects/{id}/budget", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total.plannedTotal").value(0.0))
				.andExpect(jsonPath("$.total.usedPercent").value(nullValue()))
				.andExpect(jsonPath("$.categories", empty()));

		add(project, "OTHER", "INSTALLED", 1, "0", "25");

		send(get("/api/projects/{id}/budget", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total.margin").value(-25.0))
				.andExpect(jsonPath("$.total.usedPercent").value(nullValue()));
	}

	@Test
	void categoriesAreCalculatedSeparately() throws Exception {
		add(project, "SUSPENSION", "PURCHASED", 1, "400", "420");
		add(project, "ENGINE", "PLANNED", 1, "300", null);

		send(get("/api/projects/{id}/budget", project), owner)
				.andExpect(jsonPath("$.categories[*].category", contains("ENGINE", "SUSPENSION")))
				.andExpect(jsonPath("$.categories[0].total.remainingToBuy").value(300.0))
				.andExpect(jsonPath("$.categories[0].total.usedPercent").value(0.0))
				.andExpect(jsonPath("$.categories[1].total.margin").value(-20.0))
				.andExpect(jsonPath("$.categories[1].total.usedPercent").value(105.0));
	}

	@Test
	void carAddsUpItsProjectsAndNothingElse() throws Exception {
		add(project, "ENGINE", "PLANNED", 1, "300", null);
		add(newProject(owner, car, "Estética"), "ENGINE", "PURCHASED", 1, "100", "90");
		add(newProject(owner, newCar(owner), "Otro coche"), "ENGINE", "PLANNED", 1, "999", null);

		send(get("/api/cars/{id}/budget", car), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total.plannedTotal").value(400.0))
				.andExpect(jsonPath("$.total.spentTotal").value(90.0))
				.andExpect(jsonPath("$.categories[*].category", contains("ENGINE")));
		send(get("/api/projects/{id}/budget", project), owner)
				.andExpect(jsonPath("$.total.plannedTotal").value(300.0));
	}

	@Test
	void largestAmountsAreExact() throws Exception {
		add(project, "ENGINE", "PLANNED", 9999, "99999999.99", null);
		add(project, "ENGINE", "PLANNED", 9999, "99999999.99", null);

		assertThat(projectBudget()).contains("\"plannedTotal\":1999799999800.02");
	}

	@Test
	void modificationsShowTheirOwnTotals() throws Exception {
		add(project, "BRAKES", "PURCHASED", 2, "450.50", "399.99");
		add(project, "BRAKES", "PLANNED", 3, "10", null);

		send(get("/api/projects/{id}/modifications", project), owner)
				.andExpect(jsonPath("$[0].plannedTotal").value(901.0))
				.andExpect(jsonPath("$[0].actualTotal").value(799.98))
				.andExpect(jsonPath("$[1].plannedTotal").value(30.0))
				.andExpect(jsonPath("$[1].actualTotal").value(nullValue()));
	}

	@Test
	void otherUsersCannotSeeTheBudget() throws Exception {
		Long stranger = newUser();

		send(get("/api/projects/{id}/budget", project), stranger).andExpect(status().isNotFound());
		send(get("/api/cars/{id}/budget", car), stranger).andExpect(status().isNotFound());
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/projects/1/budget")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/cars/1/budget")).andExpect(status().isUnauthorized());
	}

	private String projectBudget() throws Exception {
		return send(get("/api/projects/{id}/budget", project), owner)
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
	}

	private void add(Long projectId, String category, String status, int quantity, String planned, String actual)
			throws Exception {
		create("/api/projects/" + projectId + "/modifications", owner, """
				{"name": "Pieza", "category": "%s", "status": "%s", "quantity": %d, "plannedCost": %s, "actualCost": %s}"""
				.formatted(category, status, quantity, planned, actual));
	}
}
