package com.buildmycar.api.modification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.ApiTestSupport;
import com.jayway.jsonpath.JsonPath;

class ModificationApiTests extends ApiTestSupport {

	private static final String PLANNED = """
			{"name": "Coilovers", "category": "SUSPENSION", "status": "PLANNED", "quantity": 2,
			 "plannedCost": 450.5}""";

	private static final String PURCHASED = """
			{"name": "Coilovers", "category": "SUSPENSION", "status": "PURCHASED", "quantity": 2,
			 "plannedCost": 450.5, "actualCost": 399.99}""";

	@Autowired
	private ModificationRepository modifications;

	private Long owner;
	private Long stranger;
	private Long car;
	private Long project;

	@BeforeEach
	void createProject() throws Exception {
		owner = newUser();
		stranger = newUser();
		car = newCar(owner);
		project = newProject(owner, car, "Stage 1");
	}

	@Test
	void createdModificationCanBeOpened() throws Exception {
		Long id = create(PURCHASED);

		String body = send(get("/api/modifications/{id}", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.projectId").value(project))
				.andExpect(jsonPath("$.name").value("Coilovers"))
				.andExpect(jsonPath("$.category").value("SUSPENSION"))
				.andExpect(jsonPath("$.status").value("PURCHASED"))
				.andExpect(jsonPath("$.quantity").value(2))
				.andReturn().getResponse().getContentAsString();

		assertThat(body).contains("\"plannedCost\":450.50", "\"actualCost\":399.99");
	}

	@Test
	void quantityIsOneByDefault() throws Exception {
		submit(without(PLANNED, "quantity"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.quantity").value(1))
				.andExpect(jsonPath("$.actualCost").value(nullValue()));
	}

	@Test
	void listShowsOnlyModificationsOfThatProject() throws Exception {
		create(PLANNED);
		create("/api/projects/" + newProject(owner, car, "Estética") + "/modifications", owner, PURCHASED);

		send(get("/api/projects/{id}/modifications", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].status").value("PLANNED"));
	}

	@Test
	void carListShowsModificationsOfAllItsProjectsAndOnlyToItsOwner() throws Exception {
		create(PLANNED);
		create("/api/projects/" + newProject(owner, car, "Estética") + "/modifications", owner, PURCHASED);
		create("/api/projects/" + newProject(owner, newCar(owner), "Otro coche") + "/modifications", owner, PLANNED);

		send(get("/api/cars/{id}/modifications", car), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].status").value("PLANNED"))
				.andExpect(jsonPath("$[1].status").value("PURCHASED"));
		send(get("/api/cars/{id}/modifications", car), stranger).andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@EnumSource(value = ModificationStatus.class, names = { "PURCHASED", "INSTALLED" })
	void actualCostIsRequiredOncePaid(ModificationStatus status) throws Exception {
		String withoutCost = with(PLANNED, "status", status.name());
		Long id = create(PLANNED);

		submit(withoutCost).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.actualCost").isNotEmpty());
		update(id, withoutCost).andExpect(status().isBadRequest());
		update(id, with(withoutCost, "actualCost", 0)).andExpect(status().isOk());
		update(id, withoutCost).andExpect(status().isBadRequest());
	}

	@Test
	void plannedModificationCannotHaveActualCost() throws Exception {
		submit(with(PURCHASED, "status", "PLANNED"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.actualCost").isNotEmpty());
	}

	@Test
	void discardingKeepsWhatWasAlreadyPaid() throws Exception {
		Long id = create(PURCHASED);

		update(id, with(PLANNED, "status", "DISCARDED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("DISCARDED"))
				.andExpect(jsonPath("$.actualCost").value(399.99));
	}

	@Test
	void discardingSomethingNeverBoughtNeedsNoActualCost() throws Exception {
		Long id = create(PLANNED);

		update(id, with(PLANNED, "status", "DISCARDED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.actualCost").value(nullValue()));
	}

	@Test
	void otherUsersCannotReachTheModification() throws Exception {
		Long id = create(PLANNED);

		send(get("/api/projects/{id}/modifications", project), stranger).andExpect(status().isNotFound());
		send(post("/api/projects/{id}/modifications", project), stranger, PLANNED).andExpect(status().isNotFound());
		send(get("/api/modifications/{id}", id), stranger).andExpect(status().isNotFound());
		send(put("/api/modifications/{id}", id), stranger, PURCHASED).andExpect(status().isNotFound());
		send(delete("/api/modifications/{id}", id), stranger).andExpect(status().isNotFound());

		send(get("/api/projects/{id}/modifications", project), owner)
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].status").value("PLANNED"));
	}

	@Test
	void modificationCanBeDeleted() throws Exception {
		Long id = create(PLANNED);

		send(delete("/api/modifications/{id}", id), owner).andExpect(status().isNoContent());

		send(get("/api/modifications/{id}", id), owner).andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@ValueSource(strings = { "/api/projects/", "/api/cars/" })
	void deletingTheProjectOrTheCarDeletesModifications(String parent) throws Exception {
		Long id = create(PLANNED);

		send(delete(parent + (parent.contains("cars") ? car : project)), owner).andExpect(status().isNoContent());

		assertThat(modifications.existsById(id)).isFalse();
	}

	@ParameterizedTest
	@ValueSource(strings = { "name", "category", "status", "plannedCost" })
	void requiredFieldsCannotBeMissing(String field) throws Exception {
		submit(without(PLANNED, field))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isNotEmpty());
	}

	@ParameterizedTest
	@CsvSource({ "plannedCost, -0.01", "plannedCost, 1.005", "plannedCost, 100000000", "actualCost, -1",
			"actualCost, 9.999", "quantity, 0", "quantity, 10000" })
	void numbersOutOfRangeAreRejected(String field, String value) throws Exception {
		submit(PURCHASED.replaceAll("\"" + field + "\": [0-9.]+", "\"" + field + "\": " + value))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isNotEmpty());
	}

	@Test
	void unknownValuesAndFractionalQuantitiesAreRejected() throws Exception {
		submit(with(PLANNED, "status", "SOLD")).andExpect(status().isBadRequest());
		submit(with(PLANNED, "category", "TOYS")).andExpect(status().isBadRequest());
		submit(with(PLANNED, "quantity", 1.5)).andExpect(status().isBadRequest());
	}

	@Test
	void largestAmountIsStoredExactly() throws Exception {
		Long id = create(PLANNED.replace("450.5", "99999999.99"));

		assertThat(modifications.findById(id).orElseThrow().getPlannedCost()).isEqualByComparingTo("99999999.99");
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/projects/1/modifications")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/projects/1/modifications").contentType(MediaType.APPLICATION_JSON).content(PLANNED))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/modifications/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/modifications/1").contentType(MediaType.APPLICATION_JSON).content(PLANNED))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/modifications/1")).andExpect(status().isUnauthorized());
	}

	private Long create(String body) throws Exception {
		return create("/api/projects/" + project + "/modifications", owner, body);
	}

	private ResultActions submit(String body) throws Exception {
		return send(post("/api/projects/{id}/modifications", project), owner, body);
	}

	private ResultActions update(Long id, String body) throws Exception {
		return send(put("/api/modifications/{id}", id), owner, body);
	}

	private static String with(String body, String field, Object value) {
		return JsonPath.parse(body).put("$", field, value).jsonString();
	}

	private static String without(String body, String field) {
		return JsonPath.parse(body).delete("$." + field).jsonString();
	}
}
