package com.buildmycar.api.car;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Year;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.buildmycar.api.TestcontainersConfiguration;
import com.buildmycar.api.user.User;
import com.buildmycar.api.user.UserRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CarApiTests {

	private static final String IBIZA = """
			{"brand": "SEAT", "model": "Ibiza", "year": 2004, "engine": "1.9 TDI",
			 "licensePlate": "1234 BCD", "notes": "Suspensión pendiente"}""";

	private static final String CIVIC = """
			{"brand": "Honda", "model": "Civic", "year": 1998, "engine": "1.6 VTi"}""";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository users;

	@Autowired
	private CarRepository cars;

	private Long owner;
	private Long stranger;

	@BeforeEach
	void createUsers() {
		owner = newUser();
		stranger = newUser();
	}

	@Test
	void createdCarCanBeOpened() throws Exception {
		Long id = create(owner, IBIZA);

		send(get("/api/cars/{id}", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.brand").value("SEAT"))
				.andExpect(jsonPath("$.model").value("Ibiza"))
				.andExpect(jsonPath("$.year").value(2004))
				.andExpect(jsonPath("$.engine").value("1.9 TDI"))
				.andExpect(jsonPath("$.licensePlate").value("1234 BCD"))
				.andExpect(jsonPath("$.notes").value("Suspensión pendiente"))
				.andExpect(jsonPath("$.createdAt").isNotEmpty())
				.andExpect(jsonPath("$.userId").doesNotExist());
	}

	@Test
	void listShowsOnlyOwnCars() throws Exception {
		send(get("/api/cars"), owner).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
		create(owner, IBIZA);
		create(owner, CIVIC);
		create(stranger, CIVIC);

		send(get("/api/cars"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].model").value("Ibiza"))
				.andExpect(jsonPath("$[1].model").value("Civic"));
	}

	@Test
	void ownerSentByClientIsIgnored() throws Exception {
		Long id = create(owner, """
				{"brand": "Honda", "model": "Civic", "year": 1998, "engine": "1.6", "userId": %d}""".formatted(stranger));

		assertThat(cars.findByIdAndUserId(id, owner)).isPresent();
		assertThat(cars.findByIdAndUserId(id, stranger)).isEmpty();
	}

	@Test
	void updateReplacesAllData() throws Exception {
		Long id = create(owner, IBIZA);

		send(put("/api/cars/{id}", id), owner, CIVIC).andExpect(status().isOk());

		send(get("/api/cars/{id}", id), owner)
				.andExpect(jsonPath("$.brand").value("Honda"))
				.andExpect(jsonPath("$.year").value(1998))
				.andExpect(jsonPath("$.licensePlate").value(nullValue()))
				.andExpect(jsonPath("$.notes").value(nullValue()));
	}

	@Test
	void lookIsSavedAndEditingTheCarKeepsIt() throws Exception {
		Long id = create(owner, IBIZA);
		send(get("/api/cars/{id}", id), owner)
				.andExpect(jsonPath("$.color").value(nullValue()))
				.andExpect(jsonPath("$.body").value(nullValue()));

		send(put("/api/cars/{id}/look", id), owner, """
				{"color": "RED", "body": "ESTATE"}""").andExpect(status().isOk());
		send(put("/api/cars/{id}", id), owner, IBIZA).andExpect(status().isOk());

		send(get("/api/cars/{id}", id), owner)
				.andExpect(jsonPath("$.model").value("Ibiza"))
				.andExpect(jsonPath("$.color").value("RED"))
				.andExpect(jsonPath("$.body").value("ESTATE"));
	}

	@Test
	void changingTheModelForgetsTheChosenBody() throws Exception {
		Long id = create(owner, IBIZA);
		send(put("/api/cars/{id}/look", id), owner, """
				{"color": "RED", "body": "ESTATE"}""").andExpect(status().isOk());

		send(put("/api/cars/{id}", id), owner, CIVIC)
				.andExpect(jsonPath("$.color").value("RED"))
				.andExpect(jsonPath("$.body").value(nullValue()));
	}

	@Test
	void lookNeedsAKnownColorAndTheOwner() throws Exception {
		Long id = create(owner, IBIZA);

		send(put("/api/cars/{id}/look", id), owner, "{}").andExpect(status().isBadRequest());
		send(put("/api/cars/{id}/look", id), owner, """
				{"color": "PINK"}""").andExpect(status().isBadRequest());
		send(put("/api/cars/{id}/look", id), stranger, """
				{"color": "RED"}""").andExpect(status().isNotFound());
		mockMvc.perform(put("/api/cars/{id}/look", id).contentType(MediaType.APPLICATION_JSON).content("""
				{"color": "RED"}""")).andExpect(status().isUnauthorized());

		send(get("/api/cars/{id}", id), owner).andExpect(jsonPath("$.color").value(nullValue()));
	}

	@Test
	void deletedCarDisappears() throws Exception {
		Long id = create(owner, IBIZA);

		send(delete("/api/cars/{id}", id), owner).andExpect(status().isNoContent());

		send(get("/api/cars/{id}", id), owner)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("No se ha encontrado el coche"));
	}

	@Test
	void otherUsersCannotOpenEditOrDeleteTheCar() throws Exception {
		Long id = create(owner, IBIZA);

		send(get("/api/cars/{id}", id), stranger).andExpect(status().isNotFound());
		send(put("/api/cars/{id}", id), stranger, CIVIC).andExpect(status().isNotFound());
		send(delete("/api/cars/{id}", id), stranger).andExpect(status().isNotFound());

		send(get("/api/cars/{id}", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.model").value("Ibiza"));
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/cars")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/cars/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/cars").contentType(MediaType.APPLICATION_JSON).content(IBIZA))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/cars/1").contentType(MediaType.APPLICATION_JSON).content(IBIZA))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/cars/1")).andExpect(status().isUnauthorized());
	}

	@Test
	void textIsCleanedBeforeSaving() throws Exception {
		send(post("/api/cars"), owner, """
				{"brand": " SEAT ", "model": "León", "year": 2010, "engine": "2.0 TFSI",
				 "licensePlate": " 1234 bcd ", "notes": "  "}""")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.brand").value("SEAT"))
				.andExpect(jsonPath("$.licensePlate").value("1234 BCD"))
				.andExpect(jsonPath("$.notes").value(nullValue()));
	}

	@ParameterizedTest
	@ValueSource(strings = { "brand", "model", "year", "engine" })
	void requiredFieldsCannotBeMissing(String field) throws Exception {
		String car = JsonPath.parse(IBIZA).delete("$." + field).jsonString();

		send(post("/api/cars"), owner, car)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isNotEmpty());
	}

	@ParameterizedTest
	@CsvSource({ "brand, 50", "model, 100", "engine, 100", "licensePlate, 15", "notes, 2000" })
	void textsHaveAMaximumLength(String field, int max) throws Exception {
		send(post("/api/cars"), owner, JsonPath.parse(IBIZA).set("$." + field, "Ñ".repeat(max)).jsonString())
				.andExpect(status().isCreated());

		send(post("/api/cars"), owner, JsonPath.parse(IBIZA).set("$." + field, "Ñ".repeat(max + 1)).jsonString())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isNotEmpty());
	}

	@Test
	void yearMustBeRealistic() throws Exception {
		int nextYear = Year.now().getValue() + 1;

		createWithYear(1886).andExpect(status().isCreated());
		createWithYear(nextYear).andExpect(status().isCreated());
		createWithYear(1885).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.year").value("El año no es válido"));
		createWithYear(nextYear + 1).andExpect(status().isBadRequest());
	}

	@Test
	void updateAlsoValidates() throws Exception {
		Long id = create(owner, IBIZA);

		send(put("/api/cars/{id}", id), owner, "{}").andExpect(status().isBadRequest());
	}

	private ResultActions createWithYear(int year) throws Exception {
		return send(post("/api/cars"), owner, JsonPath.parse(IBIZA).set("$.year", year).jsonString());
	}

	private Long create(Long userId, String car) throws Exception {
		String body = send(post("/api/cars"), userId, car)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

	private ResultActions send(MockHttpServletRequestBuilder request, Long userId, String body) throws Exception {
		return send(request.contentType(MediaType.APPLICATION_JSON).content(body), userId);
	}

	private ResultActions send(MockHttpServletRequestBuilder request, Long userId) throws Exception {
		return mockMvc.perform(request.with(jwt().jwt(token -> token.subject(userId.toString()))));
	}

	private Long newUser() {
		return users.save(new User("user-" + UUID.randomUUID() + "@example.com", "sin-uso")).getId();
	}
}
