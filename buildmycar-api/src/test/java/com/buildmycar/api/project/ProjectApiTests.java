package com.buildmycar.api.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.buildmycar.api.ApiTestSupport;

class ProjectApiTests extends ApiTestSupport {

	private static final String STAGE_1 = """
			{"name": "Stage 1"}""";

	@Autowired
	private ProjectRepository projects;

	private Long owner;
	private Long stranger;
	private Long car;

	@BeforeEach
	void createCar() throws Exception {
		owner = newUser();
		stranger = newUser();
		car = newCar(owner);
	}

	@Test
	void createdProjectCanBeOpened() throws Exception {
		Long id = newProject(owner, car, "Estética");

		send(get("/api/projects/{id}", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.carId").value(car))
				.andExpect(jsonPath("$.name").value("Estética"))
				.andExpect(jsonPath("$.createdAt").isNotEmpty());
	}

	@Test
	void listShowsOnlyProjectsOfThatCar() throws Exception {
		newProject(owner, car, "Stage 1");
		newProject(owner, car, "Estética");
		newProject(owner, newCar(owner), "Otro coche");

		send(get("/api/cars/{id}/projects", car), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].name").value("Stage 1"))
				.andExpect(jsonPath("$[1].name").value("Estética"));
	}

	@Test
	void allTheProjectsOfTheUserAreListedWithTheirCar() throws Exception {
		newProject(owner, car, "Stage 1");
		newProject(owner, newCar(owner), "Estética");
		newProject(stranger, newCar(stranger), "Ajeno");

		send(get("/api/projects"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].name").value("Stage 1"))
				.andExpect(jsonPath("$[0].carBrand").value("SEAT"))
				.andExpect(jsonPath("$[0].carModel").value("Ibiza"))
				.andExpect(jsonPath("$[1].name").value("Estética"));
	}

	@Test
	void projectCanBeRenamedAndDeleted() throws Exception {
		Long id = newProject(owner, car, "Stage 1");

		send(put("/api/projects/{id}", id), owner, "{\"name\": \" Stage 2 \"}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Stage 2"));
		send(delete("/api/projects/{id}", id), owner).andExpect(status().isNoContent());

		send(get("/api/projects/{id}", id), owner)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("No se ha encontrado el proyecto"));
	}

	@Test
	void otherUsersCannotReachTheProject() throws Exception {
		Long id = newProject(owner, car, "Stage 1");

		send(get("/api/cars/{id}/projects", car), stranger).andExpect(status().isNotFound());
		send(post("/api/cars/{id}/projects", car), stranger, STAGE_1).andExpect(status().isNotFound());
		send(get("/api/projects/{id}", id), stranger).andExpect(status().isNotFound());
		send(put("/api/projects/{id}", id), stranger, "{\"name\": \"Robado\"}").andExpect(status().isNotFound());
		send(delete("/api/projects/{id}", id), stranger).andExpect(status().isNotFound());

		send(get("/api/cars/{id}/projects", car), owner)
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].name").value("Stage 1"));
	}

	@Test
	void deletingTheCarDeletesOnlyItsProjects() throws Exception {
		Long deleted = newProject(owner, car, "Stage 1");
		Long kept = newProject(owner, newCar(owner), "Estética");

		send(delete("/api/cars/{id}", car), owner).andExpect(status().isNoContent());

		assertThat(projects.existsById(deleted)).isFalse();
		assertThat(projects.existsById(kept)).isTrue();
	}

	@Test
	void nameIsRequiredAndLimited() throws Exception {
		for (String name : new String[] { "", "   ", "x".repeat(101) }) {
			send(post("/api/cars/{id}/projects", car), owner, "{\"name\": \"" + name + "\"}")
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.name").isNotEmpty());
		}
		send(post("/api/cars/{id}/projects", car), owner, "{}").andExpect(status().isBadRequest());
		newProject(owner, car, "Ñ".repeat(100));
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/cars/1/projects")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/cars/1/projects").contentType(MediaType.APPLICATION_JSON).content(STAGE_1))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/projects/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/projects/1").contentType(MediaType.APPLICATION_JSON).content(STAGE_1))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/projects/1")).andExpect(status().isUnauthorized());
	}
}
