package com.buildmycar.api.maintenance;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.buildmycar.api.ApiTestSupport;

class MaintenanceApiTests extends ApiTestSupport {

	private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Madrid"));

	private Long owner;
	private Long car;

	@BeforeEach
	void createCar() throws Exception {
		owner = newUser();
		car = newCar(owner);
	}

	@Test
	void aNewCarHasNothing() throws Exception {
		ofCar().andExpect(status().isOk())
				.andExpect(jsonPath("$.mileage.km").value(nullValue()))
				.andExpect(jsonPath("$.reminders", empty()))
				.andExpect(jsonPath("$.records", empty()))
				.andExpect(jsonPath("$.spending.total").value(0.0));
	}

	@Test
	void remindersAreSortedByUrgency() throws Exception {
		newReminder("SERVICE", TODAY.plusDays(31), null, null, null);
		newReminder("ITV", TODAY.plusDays(30), null, null, null);
		newReminder("INSURANCE", TODAY.minusDays(1), null, null, null);
		newReminder("ROAD_TAX", TODAY, null, null, null);

		ofCar().andExpect(jsonPath("$.reminders[*].type", contains("INSURANCE", "ROAD_TAX", "ITV", "SERVICE")))
				.andExpect(jsonPath("$.reminders[*].status", contains("OVERDUE", "SOON", "SOON", "OK")))
				.andExpect(jsonPath("$.reminders[3].noticeFrom").value(TODAY.plusDays(1).toString()));
	}

	@Test
	void kilometresAlsoGiveNotice() throws Exception {
		newReminder("OIL", null, 100_000, null, null);
		ofCar().andExpect(jsonPath("$.reminders[0].status").value("OK"))
				.andExpect(jsonPath("$.reminders[0].kmLeft").value(nullValue()));

		setMileage(98_999);
		ofCar().andExpect(jsonPath("$.reminders[0].status").value("OK"))
				.andExpect(jsonPath("$.reminders[0].kmLeft").value(1001));
		setMileage(99_000);
		ofCar().andExpect(jsonPath("$.reminders[0].status").value("SOON"));
		setMileage(100_000);
		ofCar().andExpect(jsonPath("$.reminders[0].status").value("OVERDUE"))
				.andExpect(jsonPath("$.mileage.updatedOn").value(TODAY.toString()));
	}

	@Test
	void doneOilStartsCountingAgainAndIsAddedToTheHistory() throws Exception {
		setMileage(90_000);
		Long oil = newReminder("OIL", TODAY.plusDays(20), 95_000, 12, 15_000);

		done(oil, TODAY.minusDays(3), 94_000, "85.50").andExpect(status().isCreated())
				.andExpect(jsonPath("$.type").value("OIL"));

		ofCar().andExpect(jsonPath("$.reminders[0].dueOn").value(TODAY.minusDays(3).plusMonths(12).toString()))
				.andExpect(jsonPath("$.reminders[0].dueKm").value(109_000))
				.andExpect(jsonPath("$.reminders[0].status").value("OK"))
				.andExpect(jsonPath("$.records[0].cost").value(85.5))
				.andExpect(jsonPath("$.mileage.km").value(94_000));
	}

	@Test
	void theItvKeepsItsDateIfDoneUpToAMonthBefore() throws Exception {
		LocalDate due = TODAY.plusDays(30);
		Long onTime = newReminder("ITV", due, null, 12, null);
		done(onTime, TODAY, null, "45");
		reminder(onTime).andExpect(jsonPath("$.dueOn").value(due.plusMonths(12).toString()));

		Long early = newReminder("ITV", TODAY.plusDays(31), null, 12, null);
		done(early, TODAY, null, "45");
		reminder(early).andExpect(jsonPath("$.dueOn").value(TODAY.plusMonths(12).toString()));

		Long late = newReminder("ITV", TODAY.minusDays(5), null, 12, null);
		done(late, TODAY, null, "45");
		reminder(late).andExpect(jsonPath("$.dueOn").value(TODAY.plusMonths(12).toString()));
	}

	@Test
	void withoutKilometresItAssumesThePlannedOnes() throws Exception {
		Long tyres = newReminder("TYRES", null, 60_000, null, 40_000);

		done(tyres, TODAY, null, "0");

		reminder(tyres).andExpect(jsonPath("$.dueKm").value(100_000));
	}

	@Test
	void whatIsNotRepeatedDisappearsWhenDone() throws Exception {
		Long battery = newReminder("BATTERY", TODAY, 80_000, null, null);

		done(battery, TODAY, 79_000, "110");

		reminder(battery).andExpect(status().isNotFound());
		ofCar().andExpect(jsonPath("$.reminders", empty())).andExpect(jsonPath("$.records", hasSize(1)));
	}

	@Test
	void anOldRecordDoesNotLowerTheKilometres() throws Exception {
		setMileage(90_000);

		newRecord("OIL", TODAY.minusYears(1), 75_000, "80");

		ofCar().andExpect(jsonPath("$.mileage.km").value(90_000));
	}

	@Test
	void maintenanceIsAddedApartFromTheProjects() throws Exception {
		Long project = newProject(owner, car, "Stage 1");
		create("/api/projects/" + project + "/modifications", owner, """
				{"name": "Llantas", "category": "WHEELS", "status": "PURCHASED", "plannedCost": 500, "actualCost": 450.10}""");
		newRecord("OIL", TODAY, null, "85.05");
		newRecord("INSURANCE", TODAY.minusDays(1), null, "300");

		ofCar().andExpect(jsonPath("$.spending.maintenance").value(385.05))
				.andExpect(jsonPath("$.spending.modifications").value(450.1))
				.andExpect(jsonPath("$.spending.total").value(835.15))
				.andExpect(jsonPath("$.records[*].type", contains("OIL", "INSURANCE")));
		send(get("/api/cars/{id}/budget", car), owner)
				.andExpect(jsonPath("$.total.spentTotal").value(450.1))
				.andExpect(jsonPath("$.total.margin").value(49.9));
	}

	@Test
	void editingAndDeleting() throws Exception {
		Long reminder = newReminder("ITV", TODAY, null, 12, null);
		send(put("/api/maintenance/reminders/{id}", reminder), owner, """
				{"type": "OTHER", "name": " Limpiar inyectores ", "dueKm": 120000}""")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Limpiar inyectores"))
				.andExpect(jsonPath("$.dueOn").value(nullValue()))
				.andExpect(jsonPath("$.everyMonths").value(nullValue()));
		send(delete("/api/maintenance/reminders/{id}", reminder), owner).andExpect(status().isNoContent());

		Long record = newRecord("OIL", TODAY, null, "80");
		send(put("/api/maintenance/records/{id}", record), owner, """
				{"type": "SERVICE", "name": "sobra", "doneOn": "2026-01-15", "cost": 210}""")
				.andExpect(status().isOk());
		send(get("/api/maintenance/records/{id}", record), owner)
				.andExpect(jsonPath("$.type").value("SERVICE"))
				.andExpect(jsonPath("$.name").value(nullValue()))
				.andExpect(jsonPath("$.cost").value(210.0));
		send(delete("/api/maintenance/records/{id}", record), owner).andExpect(status().isNoContent());
		ofCar().andExpect(jsonPath("$.reminders", empty())).andExpect(jsonPath("$.records", empty()));
	}

	@Test
	void allRemindersComeWithTheirCar() throws Exception {
		Long other = newCar(owner);
		newReminder("OIL", null, 50_000, null, null);
		create("/api/cars/" + other + "/maintenance/reminders", owner,
				"{\"type\": \"ITV\", \"dueOn\": \"" + TODAY.minusDays(2) + "\"}");
		setMileage(49_500);

		send(get("/api/maintenance/reminders"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].reminder.type", contains("ITV", "OIL")))
				.andExpect(jsonPath("$[*].reminder.status", contains("OVERDUE", "SOON")))
				.andExpect(jsonPath("$[0].reminder.carId").value(other))
				.andExpect(jsonPath("$[0].model").value("Ibiza"));
		send(get("/api/maintenance/reminders"), newUser()).andExpect(jsonPath("$", empty()));
	}

	@Test
	void wrongDataIsExplainedFieldByField() throws Exception {
		String reminders = "/api/cars/" + car + "/maintenance/reminders";
		send(post(reminders), owner, "{}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.type").value("El tipo es obligatorio"))
				.andExpect(jsonPath("$.errors.dueOn").value("Indica una fecha, unos kilómetros o las dos cosas"));
		send(post(reminders), owner, "{\"type\": \"OTHER\", \"name\": \" \", \"everyMonths\": 0, \"everyKm\": 0}")
				.andExpect(jsonPath("$.errors.name").value("Escribe de qué se trata"))
				.andExpect(jsonPath("$.errors.dueOn").value("Indica la fecha en que toca la próxima vez"))
				.andExpect(jsonPath("$.errors.dueKm").value("Indica a cuántos kilómetros toca la próxima vez"))
				.andExpect(jsonPath("$.errors.everyMonths").exists())
				.andExpect(jsonPath("$.errors.everyKm").exists());
		send(post(reminders), owner, "{\"type\": \"ITV\", \"dueOn\": \"9999-12-31\"}")
				.andExpect(jsonPath("$.errors.dueOn").value("La fecha no es válida"));

		send(post("/api/cars/" + car + "/maintenance/records"), owner,
				"{\"type\": \"OIL\", \"doneOn\": \"" + TODAY.plusDays(3) + "\", \"km\": -1}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.doneOn").exists())
				.andExpect(jsonPath("$.errors.km").exists())
				.andExpect(jsonPath("$.errors.cost").value("El coste es obligatorio (puede ser 0)"));
		send(put("/api/cars/" + car + "/mileage"), owner, "{}").andExpect(status().isBadRequest());
	}

	@Test
	void deletingTheCarDeletesItsMaintenance() throws Exception {
		setMileage(1000);
		Long reminder = newReminder("ITV", TODAY, null, null, null);
		Long record = newRecord("OIL", TODAY, null, "80");

		send(delete("/api/cars/{id}", car), owner).andExpect(status().isNoContent());

		reminder(reminder).andExpect(status().isNotFound());
		send(get("/api/maintenance/records/{id}", record), owner).andExpect(status().isNotFound());
	}

	@Test
	void otherUsersCannotReachAnything() throws Exception {
		Long stranger = newUser();
		Long reminder = newReminder("ITV", TODAY, null, null, null);
		Long record = newRecord("OIL", TODAY, null, "80");
		String validReminder = "{\"type\": \"OIL\", \"dueKm\": 5}";
		String validDone = "{\"type\": \"OIL\", \"doneOn\": \"2026-01-15\", \"cost\": 1}";

		for (MockHttpServletRequestBuilder request : List.of(get("/api/cars/{id}/maintenance", car),
				get("/api/cars/{id}/mileage", car), get("/api/maintenance/reminders/{id}", reminder),
				delete("/api/maintenance/reminders/{id}", reminder), get("/api/maintenance/records/{id}", record),
				delete("/api/maintenance/records/{id}", record))) {
			send(request, stranger).andExpect(status().isNotFound());
		}
		send(put("/api/cars/{id}/mileage", car), stranger, "{\"km\": 5}").andExpect(status().isNotFound());
		send(post("/api/cars/{id}/maintenance/reminders", car), stranger, validReminder)
				.andExpect(status().isNotFound());
		send(put("/api/maintenance/reminders/{id}", reminder), stranger, validReminder)
				.andExpect(status().isNotFound());
		send(post("/api/maintenance/reminders/{id}/done", reminder), stranger, validDone)
				.andExpect(status().isNotFound());
		send(post("/api/cars/{id}/maintenance/records", car), stranger, validDone).andExpect(status().isNotFound());
		send(put("/api/maintenance/records/{id}", record), stranger, validDone).andExpect(status().isNotFound());

		ofCar().andExpect(jsonPath("$.reminders", hasSize(1))).andExpect(jsonPath("$.records[0].cost").value(80.0))
				.andExpect(jsonPath("$.mileage.km").value(nullValue()));
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/cars/1/maintenance")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/maintenance/reminders")).andExpect(status().isUnauthorized());
	}

	private ResultActions ofCar() throws Exception {
		return send(get("/api/cars/{id}/maintenance", car), owner);
	}

	private ResultActions reminder(Long id) throws Exception {
		return send(get("/api/maintenance/reminders/{id}", id), owner);
	}

	private void setMileage(int km) throws Exception {
		send(put("/api/cars/{id}/mileage", car), owner, "{\"km\": " + km + "}").andExpect(status().isOk());
	}

	private ResultActions done(Long id, LocalDate day, Integer km, String cost) throws Exception {
		return send(post("/api/maintenance/reminders/{id}/done", id), owner,
				"{\"doneOn\": \"%s\", \"km\": %s, \"cost\": %s}".formatted(day, km, cost))
				.andExpect(status().isCreated());
	}

	private Long newReminder(String type, LocalDate day, Integer km, Integer months, Integer everyKm)
			throws Exception {
		return create("/api/cars/" + car + "/maintenance/reminders", owner,
				"{\"type\": \"%s\", \"dueOn\": %s, \"dueKm\": %s, \"everyMonths\": %s, \"everyKm\": %s}".formatted(type,
						day == null ? null : "\"" + day + "\"", km, months, everyKm));
	}

	private Long newRecord(String type, LocalDate day, Integer km, String cost) throws Exception {
		return create("/api/cars/" + car + "/maintenance/records", owner,
				"{\"type\": \"%s\", \"doneOn\": \"%s\", \"km\": %s, \"cost\": %s}".formatted(type, day, km, cost));
	}
}
