package com.buildmycar.api.wishlist;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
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
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.ApiTestSupport;
import com.buildmycar.api.part.PartRepository;

class WishlistApiTests extends ApiTestSupport {

	@Autowired
	private PartRepository parts;

	private Long owner;
	private Long stranger;
	private Long official;
	private Long own;

	@BeforeEach
	void prepare() throws Exception {
		owner = newUser();
		stranger = newUser();
		official = parts.findByUserIdIsNull().getFirst().getId();
		own = create("/api/parts", owner, part(300));
	}

	@Test
	void savesCatalogAndPersonalPartsWithTheLastOneFirst() throws Exception {
		save(owner, official).andExpect(status().isNoContent());
		save(owner, own).andExpect(status().isNoContent());

		list(owner).andExpect(jsonPath("$[*].id", contains(own.intValue(), official.intValue())))
				.andExpect(jsonPath("$[0].name").value("Suspensión a medida"))
				.andExpect(jsonPath("$[0].own").value(true));
	}

	@Test
	void savingOrRemovingTwiceChangesNothing() throws Exception {
		save(owner, official).andExpect(status().isNoContent());
		save(owner, official).andExpect(status().isNoContent());
		list(owner).andExpect(jsonPath("$", hasSize(1)));

		send(delete("/api/wishlist/{id}", official), owner).andExpect(status().isNoContent());
		send(delete("/api/wishlist/{id}", official), owner).andExpect(status().isNoContent());
		list(owner).andExpect(jsonPath("$", empty()));
	}

	@Test
	void theListFollowsThePart() throws Exception {
		save(owner, own);

		send(put("/api/parts/{id}", own), owner, part(250)).andExpect(status().isOk());
		list(owner).andExpect(jsonPath("$[0].price").value(250.0));

		send(delete("/api/parts/{id}", own), owner).andExpect(status().isNoContent());
		list(owner).andExpect(jsonPath("$", empty()));
	}

	@Test
	void movingAPartPutsItInTheProjectAndItsBudget() throws Exception {
		Long project = newProject(owner, newCar(owner), "Stage 1");
		save(owner, own);
		plannedTotal(project, 0);

		move(owner, own, project)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.projectId").value(project))
				.andExpect(jsonPath("$.name").value("Suspensión a medida"))
				.andExpect(jsonPath("$.status").value("PLANNED"))
				.andExpect(jsonPath("$.quantity").value(1))
				.andExpect(jsonPath("$.plannedCost").value(300.0));

		plannedTotal(project, 300);
		list(owner).andExpect(jsonPath("$", empty()));
		// Ya no está en la lista: repetir la petición no la añade otra vez.
		move(owner, own, project).andExpect(status().isNotFound());
		plannedTotal(project, 300);
	}

	@Test
	void ifItCannotBeMovedItStaysInTheList() throws Exception {
		Long strangersProject = newProject(stranger, newCar(stranger), "Stage 1");
		save(owner, own);

		move(owner, own, strangersProject).andExpect(status().isNotFound());
		send(post("/api/wishlist/{id}/move", own), owner, "{}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.projectId").isNotEmpty());

		list(owner).andExpect(jsonPath("$", hasSize(1)));
		plannedTotal(stranger, strangersProject, 0);
	}

	@Test
	void eachUserHasTheirOwnList() throws Exception {
		Long strangersProject = newProject(stranger, newCar(stranger), "Stage 1");
		save(owner, official);
		save(stranger, own).andExpect(status().isNotFound());

		list(stranger).andExpect(jsonPath("$", empty()));
		send(delete("/api/wishlist/{id}", official), stranger).andExpect(status().isNoContent());
		move(stranger, official, strangersProject).andExpect(status().isNotFound());

		list(owner).andExpect(jsonPath("$", hasSize(1)));
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/wishlist")).andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/wishlist/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/wishlist/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/wishlist/1/move").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnauthorized());
	}

	private static String part(int price) {
		return "{\"name\": \"Suspensión a medida\", \"category\": \"SUSPENSION\", \"price\": " + price + "}";
	}

	private ResultActions save(Long userId, Long part) throws Exception {
		return send(put("/api/wishlist/{id}", part), userId);
	}

	private ResultActions list(Long userId) throws Exception {
		return send(get("/api/wishlist"), userId).andExpect(status().isOk());
	}

	private ResultActions move(Long userId, Long part, Long project) throws Exception {
		return send(post("/api/wishlist/{id}/move", part), userId, "{\"projectId\": " + project + "}");
	}

	private void plannedTotal(Long project, double expected) throws Exception {
		plannedTotal(owner, project, expected);
	}

	private void plannedTotal(Long userId, Long project, double expected) throws Exception {
		send(get("/api/projects/{id}/budget", project), userId)
				.andExpect(jsonPath("$.total.plannedTotal").value(expected));
	}
}
