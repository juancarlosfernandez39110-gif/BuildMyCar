package com.buildmycar.api.part;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import com.buildmycar.api.ApiTestSupport;
import com.buildmycar.api.modification.ModificationCategory;
import com.jayway.jsonpath.JsonPath;

/** El catálogo cargado es el real: las pruebas solo dependen de las piezas que ellas mismas añaden. */
class PartApiTests extends ApiTestSupport {

	private static final String OWN = """
			{"brand": "Taller Pepe", "name": "Suspensión a medida", "category": "SUSPENSION", "price": 300.5,
			 "url": "https://example.com/pieza"}""";

	@Autowired
	private PartRepository parts;

	@Autowired
	private CatalogLoader loader;

	@Autowired
	private TransactionTemplate transaction;

	private Long owner;
	private Long stranger;
	private Part official;

	@BeforeEach
	void prepare() {
		owner = newUser();
		stranger = newUser();
		official = parts.findByUserIdIsNull().getFirst();
	}

	@Test
	void theCatalogIsLoadedAtStartup() {
		assertThat(parts.findByUserIdIsNull()).extracting(Part::getCategory)
				.contains(ModificationCategory.values());
	}

	@Test
	void everyoneSeesTheCatalogButOnlyTheOwnerSeesPersonalParts() throws Exception {
		Long own = create(OWN);

		search(owner, "").andExpect(jsonPath("$.parts[*].id", hasItem(own.intValue())))
				.andExpect(jsonPath("$.parts[*].id", hasItem(official.getId().intValue())));
		search(stranger, "").andExpect(jsonPath("$.parts[*].id", not(hasItem(own.intValue()))))
				.andExpect(jsonPath("$.parts[*].id", hasItem(official.getId().intValue())))
				.andExpect(jsonPath("$.parts[*].own", everyItem(is(false))));
	}

	@ParameterizedTest
	@ValueSource(strings = { "suspension", "SUSPENSIÓN", "medida pepe", "  taller   medida " })
	void searchIgnoresCaseAccentsAndWordOrder(String text) throws Exception {
		Long own = create(OWN);

		send(get("/api/parts").param("own", "true").param("search", text), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.parts[*].id", contains(own.intValue())));
	}

	@ParameterizedTest
	@ValueSource(strings = { "%", "_", "!", "pepe escape" })
	void searchTreatsSymbolsLiterallyAndNeedsEveryWord(String text) throws Exception {
		create(OWN);

		send(get("/api/parts").param("own", "true").param("search", text), owner)
				.andExpect(jsonPath("$.parts", empty()));
	}

	@Test
	void searchFindsPartsWithoutBrand() throws Exception {
		create(without(OWN, "brand"));

		send(get("/api/parts").param("own", "true").param("search", "medida"), owner)
				.andExpect(jsonPath("$.parts", hasSize(1)))
				.andExpect(jsonPath("$.parts[0].brand").value(nullValue()));
	}

	@Test
	void categoryFilterShowsOnlyThatCategory() throws Exception {
		create(OWN);

		send(get("/api/parts").param("category", "BRAKES"), owner)
				.andExpect(jsonPath("$.parts", not(empty())))
				.andExpect(jsonPath("$.parts[*].category", everyItem(is("BRAKES"))));
		send(get("/api/parts").param("category", "TOYS"), owner).andExpect(status().isBadRequest());
	}

	@Test
	void longResultsAreCutAndSaySo() throws Exception {
		PartRequest data = new PartRequest(null, "Pieza", ModificationCategory.OTHER, BigDecimal.ONE, null);
		parts.saveAll(IntStream.range(0, PartService.MAX_RESULTS).mapToObj(i -> new Part(owner, data)).toList());
		send(get("/api/parts").param("own", "true"), owner).andExpect(jsonPath("$.hasMore").value(false));

		create(OWN);

		send(get("/api/parts").param("own", "true"), owner)
				.andExpect(jsonPath("$.hasMore").value(true))
				.andExpect(jsonPath("$.parts", hasSize(PartService.MAX_RESULTS)));
	}

	@Test
	void personalPartCanBeEditedAndDeleted() throws Exception {
		Long id = create(OWN);

		send(put("/api/parts/{id}", id), owner, with(without(OWN, "url"), "price", 99))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.price").value(99.0))
				.andExpect(jsonPath("$.url").value(nullValue()))
				.andExpect(jsonPath("$.own").value(true));
		send(delete("/api/parts/{id}", id), owner).andExpect(status().isNoContent());
		send(get("/api/parts/{id}", id), owner).andExpect(status().isNotFound());
	}

	@Test
	void catalogPartsAreReadOnly() throws Exception {
		send(get("/api/parts/{id}", official.getId()), owner).andExpect(status().isOk());
		send(put("/api/parts/{id}", official.getId()), owner, OWN).andExpect(status().isForbidden());
		send(delete("/api/parts/{id}", official.getId()), owner).andExpect(status().isForbidden());

		assertThat(parts.existsById(official.getId())).isTrue();
	}

	@Test
	void otherUsersCannotReachAPersonalPart() throws Exception {
		Long id = create(OWN);
		Long strangersProject = newProject(stranger, newCar(stranger), "Stage 1");

		send(get("/api/parts/{id}", id), stranger).andExpect(status().isNotFound());
		send(put("/api/parts/{id}", id), stranger, OWN).andExpect(status().isNotFound());
		send(delete("/api/parts/{id}", id), stranger).andExpect(status().isNotFound());
		add(stranger, strangersProject, id, 1).andExpect(status().isNotFound());

		send(get("/api/parts/{id}", id), owner).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "name", "category", "price" })
	void requiredFieldsCannotBeMissing(String field) throws Exception {
		send(post("/api/parts"), owner, without(OWN, field))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isNotEmpty());
	}

	@ParameterizedTest
	@CsvSource({ "price, -1", "price, 1.005", "url, javascript:alert(1)", "url, example.com",
			"brand, una marca con demasiados caracteres" })
	void invalidValuesAreRejected(String field, String value) throws Exception {
		send(post("/api/parts"), owner, with(OWN, field, field.equals("price") ? new BigDecimal(value) : value))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isNotEmpty());
	}

	@Test
	void addingAPartCopiesItsPriceForever() throws Exception {
		Long part = create(OWN);
		Long project = newProject(owner, newCar(owner), "Stage 1");

		String response = add(owner, project, part, 2)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Taller Pepe Suspensión a medida"))
				.andExpect(jsonPath("$.category").value("SUSPENSION"))
				.andExpect(jsonPath("$.status").value("PLANNED"))
				.andExpect(jsonPath("$.quantity").value(2))
				.andExpect(jsonPath("$.plannedCost").value(300.5))
				.andExpect(jsonPath("$.actualCost").value(nullValue()))
				.andReturn().getResponse().getContentAsString();
		Integer modification = JsonPath.read(response, "$.id");

		send(put("/api/parts/{id}", part), owner, with(OWN, "price", 999)).andExpect(status().isOk());
		send(delete("/api/parts/{id}", part), owner).andExpect(status().isNoContent());

		send(get("/api/modifications/{id}", modification), owner)
				.andExpect(jsonPath("$.plannedCost").value(300.5));
	}

	@Test
	void partsCannotBeAddedToSomeoneElsesProject() throws Exception {
		Long project = newProject(owner, newCar(owner), "Stage 1");

		add(stranger, project, official.getId(), 1).andExpect(status().isNotFound());
		add(owner, project, official.getId(), 0).andExpect(status().isBadRequest());
		add(owner, project, null, 1).andExpect(status().isBadRequest());

		send(get("/api/projects/{id}/modifications", project), owner).andExpect(jsonPath("$", empty()));
	}

	@Test
	void reloadingTheCatalogUpdatesItWithoutTouchingPersonalParts() throws Exception {
		Long own = create(OWN);
		List<CatalogRow> original = parts.findByUserIdIsNull().stream().map(PartApiTests::toRow).toList();
		List<CatalogRow> changed = new ArrayList<>(original);
		CatalogRow first = changed.removeFirst();
		CatalogRow second = changed.removeFirst();
		changed.add(new CatalogRow(second.brand(), second.name(), second.category(), new BigDecimal("1.50"), null, null));
		changed.add(new CatalogRow("Marca nueva", "Pieza nueva", ModificationCategory.OTHER, BigDecimal.TEN, null, null));
		Long secondId = idOf(second);

		try {
			reload(changed);

			assertThat(parts.findByUserIdIsNull()).hasSize(original.size())
					.extracting(Part::fullName)
					.contains("Marca nueva Pieza nueva")
					.doesNotContain(first.brand() + " " + first.name());
			assertThat(parts.findById(secondId).orElseThrow().getPrice()).isEqualByComparingTo("1.50");
			assertThat(parts.existsById(own)).isTrue();
		} finally {
			reload(original);
		}
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/parts")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/parts/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/parts/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/parts").contentType(MediaType.APPLICATION_JSON).content(OWN))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/projects/1/parts").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnauthorized());
	}

	private void reload(List<CatalogRow> rows) {
		transaction.executeWithoutResult(status -> loader.synchronize(rows));
	}

	private Long idOf(CatalogRow row) {
		return parts.findByUserIdIsNull().stream()
				.filter(part -> toRow(part).equals(row)).findFirst().orElseThrow().getId();
	}

	private static CatalogRow toRow(Part part) {
		return new CatalogRow(part.getBrand(), part.getName(), part.getCategory(), part.getPrice(),
				part.getPriceCheckedOn(), part.getUrl());
	}

	private Long create(String body) throws Exception {
		return create("/api/parts", owner, body);
	}

	private ResultActions search(Long userId, String text) throws Exception {
		return send(get("/api/parts").param("search", text), userId).andExpect(status().isOk());
	}

	private ResultActions add(Long userId, Long project, Long part, int quantity) throws Exception {
		return send(post("/api/projects/{id}/parts", project), userId,
				"{\"partId\": " + part + ", \"quantity\": " + quantity + "}");
	}

	private static String with(String body, String field, Object value) {
		return JsonPath.parse(body).put("$", field, value).jsonString();
	}

	private static String without(String body, String field) {
		return JsonPath.parse(body).delete("$." + field).jsonString();
	}
}
