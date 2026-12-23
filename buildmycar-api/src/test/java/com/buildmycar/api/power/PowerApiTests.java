package com.buildmycar.api.power;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.ApiTestSupport;

class PowerApiTests extends ApiTestSupport {

	private Long owner;
	private Long car;
	private Long project;

	@BeforeEach
	void createProject() throws Exception {
		owner = newUser();
		car = newCar(owner);
		project = newProject(owner, car, "Stage 1");
	}

	/** El ejemplo de documentation/power-rules.md. */
	@Test
	void exampleOfTheRules() throws Exception {
		Long remap = part("Reprogramación", "INSTALLED", 1, "300");
		Long exhaust = part("Escape", "INSTALLED", 1, "600");
		Long first = add("150", "180", "2026-03-01", remap);
		add("180", "190", "2026-05-01", exhaust);

		power().andExpect(status().isOk())
				.andExpect(jsonPath("$.gains[1].result.gain").value(30.0))
				.andExpect(jsonPath("$.gains[1].result.costPerHp").value(10.0))
				.andExpect(jsonPath("$.gains[1].result.hpPer100Euros").value(10.0))
				.andExpect(jsonPath("$.gains[0].result.costPerHp").value(60.0))
				.andExpect(jsonPath("$.gains[0].result.hpPer100Euros").value(1.7))
				.andExpect(jsonPath("$.total.gain").value(40.0))
				.andExpect(jsonPath("$.total.cost").value(900.0))
				.andExpect(jsonPath("$.total.costPerHp").value(22.5))
				.andExpect(jsonPath("$.bestId").value(first));
	}

	@Test
	void costIsWhatWasPaidForAllTheUnits() throws Exception {
		Long injectors = part("Inyectores", "INSTALLED", 4, "49.99");
		Long returned = part("Colector", "DISCARDED", 1, "100.04");

		send(get("/api/power-gains/{id}", add("150.5", "165.5", "2026-03-01", injectors, returned)), owner)
				.andExpect(jsonPath("$.result.gain").value(15.0))
				.andExpect(jsonPath("$.result.cost").value(300.0))
				.andExpect(jsonPath("$.result.costPerHp").value(20.0))
				.andExpect(jsonPath("$.parts[*].name", contains("Inyectores", "Colector")))
				.andExpect(jsonPath("$.parts[0].projectName").value("Stage 1"));
	}

	@Test
	void totalNeverCountsPowerOrPartsTwice() throws Exception {
		Long intake = part("Admisión", "INSTALLED", 1, "200");
		Long remap = part("Reprogramación", "INSTALLED", 1, "400");
		add("150", "160", "2026-03-01", intake);
		add("150", "190", "2026-04-01", intake, remap);

		power().andExpect(jsonPath("$.total.gain").value(40.0))
				.andExpect(jsonPath("$.total.cost").value(600.0))
				.andExpect(jsonPath("$.total.costPerHp").value(15.0));
	}

	@Test
	void withoutTheSecondMeasureThereIsNoResultYet() throws Exception {
		Long id = add("150", null, "2026-03-01", part("Turbo", "INSTALLED", 1, "900"));

		power().andExpect(jsonPath("$.total").value(nullValue()))
				.andExpect(jsonPath("$.gains[0].result.gain").value(nullValue()))
				.andExpect(jsonPath("$.gains[0].result.cost").value(900.0))
				.andExpect(jsonPath("$.gains[0].result.costPerHp").value(nullValue()));

		send(put("/api/power-gains/{id}", id), owner, body("150", "200", "2026-03-01"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.gain").value(50.0))
				.andExpect(jsonPath("$.parts", empty()));
	}

	@Test
	void whatCannotBeDividedHasNoRatio() throws Exception {
		Long gift = part("Regalo", "INSTALLED", 1, "0");
		Long paid = part("Filtro", "INSTALLED", 1, "50");
		Long unpaid = part("Turbo", "PLANNED", 1, null);

		noRatio("150", "160").andExpect(jsonPath("$.result.cost").value(0.0));
		noRatio("150", "160", gift).andExpect(jsonPath("$.result.cost").value(0.0));
		noRatio("150", "150", paid).andExpect(jsonPath("$.result.gain").value(0.0));
		noRatio("150", "140", paid).andExpect(jsonPath("$.result.gain").value(-10.0));
		// Sin el coste del turbo, la suma sería demasiado baja.
		noRatio("150", "250", paid, unpaid).andExpect(jsonPath("$.result.cost").value(nullValue()));
		power().andExpect(jsonPath("$.bestId").value(nullValue()));
	}

	@Test
	void theCostFollowsTheModification() throws Exception {
		Long remap = part("Reprogramación", "INSTALLED", 1, "300");
		Long id = add("150", "180", "2026-03-01", remap);

		send(put("/api/modifications/{id}", remap), owner, modification("Reprogramación", "INSTALLED", 1, "450"))
				.andExpect(status().isOk());
		send(get("/api/power-gains/{id}", id), owner).andExpect(jsonPath("$.result.costPerHp").value(15.0));

		send(delete("/api/modifications/{id}", remap), owner).andExpect(status().isNoContent());
		send(get("/api/power-gains/{id}", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.parts", empty()));
	}

	@Test
	void partsOfAllTheProjectsCanBeChosen() throws Exception {
		part("Reprogramación", "INSTALLED", 1, "300");
		newModification(newProject(owner, car, "Stage 2"), "Turbo", "PLANNED", 1, null);
		newModification(newProject(owner, newCar(owner), "Otro coche"), "Escape", "PLANNED", 1, null);

		send(get("/api/cars/{id}/power-gains/parts", car), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].name", contains("Reprogramación", "Turbo")))
				.andExpect(jsonPath("$[*].projectName", contains("Stage 1", "Stage 2")))
				.andExpect(jsonPath("$[0].actualTotal").value(300.0))
				.andExpect(jsonPath("$[1].actualTotal").value(nullValue()));
	}

	@Test
	void invalidDataIsExplained() throws Exception {
		send(post("/api/cars/{id}/power-gains", car), owner, "{\"powerAfter\": 0, \"source\": \"DYNO\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.powerBefore").value("La potencia de antes es obligatoria"))
				.andExpect(jsonPath("$.errors.powerAfter").value("La potencia debe ser al menos 1 CV"))
				.andExpect(jsonPath("$.errors.measuredOn").value("La fecha es obligatoria"));
		send(post("/api/cars/{id}/power-gains", car), owner,
				body("150.55", "10000", LocalDate.now().plusDays(5).toString()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.powerBefore").value("La potencia admite hasta 4 cifras y 1 decimal"))
				.andExpect(jsonPath("$.errors.powerAfter").value("La potencia admite hasta 4 cifras y 1 decimal"))
				.andExpect(jsonPath("$.errors.measuredOn").exists());
	}

	@Test
	void onlyPartsOfTheSameCarAreAccepted() throws Exception {
		Long otherCar = newModification(newProject(owner, newCar(owner), "Otro"), "Escape", "INSTALLED", 1, "100");

		send(post("/api/cars/{id}/power-gains", car), owner, body("150", "160", "2026-03-01", otherCar))
				.andExpect(status().isNotFound());
	}

	@Test
	void deletingTheCarDeletesItsPower() throws Exception {
		Long id = add("150", "180", "2026-03-01", part("Reprogramación", "INSTALLED", 1, "300"));

		send(delete("/api/cars/{id}", car), owner).andExpect(status().isNoContent());

		send(get("/api/power-gains/{id}", id), owner).andExpect(status().isNotFound());
	}

	@Test
	void otherUsersCannotSeeOrChangeAnything() throws Exception {
		Long remap = part("Reprogramación", "INSTALLED", 1, "300");
		Long id = add("150", "180", "2026-03-01", remap);
		Long stranger = newUser();
		String body = body("1", "2", "2026-03-01");

		send(get("/api/cars/{id}/power-gains", car), stranger).andExpect(status().isNotFound());
		send(get("/api/cars/{id}/power-gains/parts", car), stranger).andExpect(status().isNotFound());
		send(post("/api/cars/{id}/power-gains", car), stranger, body).andExpect(status().isNotFound());
		send(get("/api/power-gains/{id}", id), stranger).andExpect(status().isNotFound());
		send(put("/api/power-gains/{id}", id), stranger, body).andExpect(status().isNotFound());
		send(delete("/api/power-gains/{id}", id), stranger).andExpect(status().isNotFound());
		// Tampoco puede usar piezas ajenas en su propio coche para ver lo que costaron.
		send(post("/api/cars/{id}/power-gains", newCar(stranger)), stranger, body("1", "2", "2026-03-01", remap))
				.andExpect(status().isNotFound());

		send(get("/api/power-gains/{id}", id), owner).andExpect(jsonPath("$.result.gain").value(30.0));
		send(delete("/api/power-gains/{id}", id), owner).andExpect(status().isNoContent());
		power().andExpect(jsonPath("$.gains", empty()));
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/cars/1/power-gains")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/power-gains/1")).andExpect(status().isUnauthorized());
	}

	private ResultActions power() throws Exception {
		return send(get("/api/cars/{id}/power-gains", car), owner);
	}

	private ResultActions noRatio(String before, String after, Long... parts) throws Exception {
		return send(get("/api/power-gains/{id}", add(before, after, "2026-03-01", parts)), owner)
				.andExpect(jsonPath("$.result.costPerHp").value(nullValue()))
				.andExpect(jsonPath("$.result.hpPer100Euros").value(nullValue()));
	}

	private Long add(String before, String after, String date, Long... parts) throws Exception {
		return create("/api/cars/" + car + "/power-gains", owner, body(before, after, date, parts));
	}

	private static String body(String before, String after, String date, Long... parts) {
		return """
				{"powerBefore": %s, "powerAfter": %s, "source": "DYNO", "measuredOn": "%s", "modificationIds": %s}"""
				.formatted(before, after, date, Arrays.toString(parts));
	}

	private Long part(String name, String status, int quantity, String actual) throws Exception {
		return newModification(project, name, status, quantity, actual);
	}

	private Long newModification(Long projectId, String name, String status, int quantity, String actual)
			throws Exception {
		return create("/api/projects/" + projectId + "/modifications", owner,
				modification(name, status, quantity, actual));
	}

	private static String modification(String name, String status, int quantity, String actual) {
		return """
				{"name": "%s", "category": "ENGINE", "status": "%s", "quantity": %d, "plannedCost": 1, "actualCost": %s}"""
				.formatted(name, status, quantity, actual);
	}
}
