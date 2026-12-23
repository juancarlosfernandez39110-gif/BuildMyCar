package com.buildmycar.api.homologation;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import com.buildmycar.api.ApiTestSupport;

class HomologationApiTests extends ApiTestSupport {

	@Test
	void theGuideSaysWhereItComesFrom() throws Exception {
		send(get("/api/homologation"), newUser())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.checkedOn").value("2026-12-23"))
				.andExpect(jsonPath("$.sources[0].url").isNotEmpty())
				.andExpect(jsonPath("$.topics[*].id", hasItem("suspension")))
				.andExpect(jsonPath("$.topics[0].words").doesNotExist());
	}

	@Test
	void aPartShowsItsPapers() throws Exception {
		send(get("/api/homologation/part").param("name", "Bilstein Amortiguador B8"), newUser())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topic.level").value("REFORM"))
				.andExpect(jsonPath("$.topic.codes", contains("5.1")))
				.andExpect(jsonPath("$.topic.papers[*].id",
						contains("PROJECT", "FINAL_CERTIFICATE", "CONFORMITY_REPORT", "WORKSHOP_CERTIFICATE")));
		send(get("/api/homologation/part").param("name", "Ambientador"), newUser())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.topic").value(nullValue()));
	}

	@Test
	void aProjectListsItsModificationsExceptTheDiscardedOnes() throws Exception {
		Long owner = newUser();
		Long project = newProject(owner, newCar(owner), "Stage 1");
		add(owner, project, "Muelles deportivos", "PLANNED");
		add(owner, project, "Cosa rara", "PLANNED");
		add(owner, project, "Alerón", "DISCARDED");

		send(get("/api/projects/{id}/homologation", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.modifications[*].name", contains("Muelles deportivos", "Cosa rara")))
				.andExpect(jsonPath("$.modifications[*].name", not(hasItem("Alerón"))))
				.andExpect(jsonPath("$.modifications[0].topic.id").value("suspension"))
				.andExpect(jsonPath("$.modifications[1].topic").value(nullValue()));
	}

	@Test
	void otherUsersCannotSeeTheProject() throws Exception {
		Long owner = newUser();
		Long project = newProject(owner, newCar(owner), "Stage 1");

		send(get("/api/projects/{id}/homologation", project), newUser()).andExpect(status().isNotFound());
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/homologation")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/homologation/part").param("name", "Turbo")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/projects/1/homologation")).andExpect(status().isUnauthorized());
	}

	private void add(Long owner, Long project, String name, String status) throws Exception {
		create("/api/projects/" + project + "/modifications", owner, """
				{"name": "%s", "category": "OTHER", "status": "%s", "quantity": 1, "plannedCost": 100}"""
				.formatted(name, status));
	}
}
