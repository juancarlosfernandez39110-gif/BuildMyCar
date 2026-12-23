package com.buildmycar.api.social;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.buildmycar.api.ApiTestSupport;
import com.buildmycar.api.user.User;
import com.buildmycar.api.user.UserRepository;
import com.jayway.jsonpath.JsonPath;

class SocialApiTests extends ApiTestSupport {

	/** El de src/test/resources/config/application.yaml. */
	private static final String MODERATOR_EMAIL = "moderador@example.com";

	private static final String REPORT = """
			{"reason": "PERSONAL_DATA", "details": "Se ve la matrícula"}""";

	@Autowired
	private UserRepository userRepository;

	private Long owner;
	private Long viewer;
	private Long moderator;
	private Long project;
	private String username;

	@BeforeEach
	void createProject() throws Exception {
		owner = newUser();
		viewer = newUser();
		moderator = userRepository.findByEmail(MODERATOR_EMAIL)
				.orElseGet(() -> userRepository.save(new User(MODERATOR_EMAIL, "sin-uso"))).getId();
		Long car = create("/api/cars", owner, """
				{"brand": "SEAT", "model": "León", "year": 2004, "engine": "1.9 TDI",
				 "licensePlate": "1234BCD", "notes": "Nota privada"}""");
		project = newProject(owner, car, "Stage 1");
		username = newUsername();
	}

	@Test
	void profileIsOptionalAndCanBeEditedAndDeleted() throws Exception {
		send(get("/api/profile"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.profile").value(nullValue()))
				.andExpect(jsonPath("$.moderator").value(false));

		saveProfile(owner, " " + username.toUpperCase() + " ", "Me gustan los León")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(username))
				.andExpect(jsonPath("$.removed").value(false));
		send(get("/api/profiles/{name}", username), viewer)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bio").value("Me gustan los León"))
				.andExpect(jsonPath("$.own").value(false))
				.andExpect(jsonPath("$.builds", hasSize(0)));

		String renamed = newUsername();
		saveProfile(owner, renamed, "").andExpect(jsonPath("$.bio").value(nullValue()));
		send(get("/api/profiles/{name}", username), viewer).andExpect(status().isNotFound());
		send(get("/api/profiles/{name}", renamed), owner).andExpect(jsonPath("$.own").value(true));

		send(delete("/api/profile"), owner).andExpect(status().isNoContent());
		send(get("/api/profiles/{name}", renamed), viewer).andExpect(status().isNotFound());
	}

	@Test
	void usernameIsUniqueAndValidated() throws Exception {
		saveProfile(owner, username, null).andExpect(status().isOk());
		saveProfile(owner, username, "Otra").andExpect(status().isOk());
		saveProfile(viewer, username, null)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Ese nombre de usuario ya está en uso"));

		for (String invalid : new String[] { "", "ab", "con espacio", "leñador", "a".repeat(21), "../admin" }) {
			saveProfile(viewer, invalid, null)
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.username").isNotEmpty());
		}
		saveProfile(viewer, newUsername(), "x".repeat(301))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.bio").isNotEmpty());
	}

	@Test
	void projectsArePrivateUntilShared() throws Exception {
		send(get("/api/projects/{id}/sharing", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.shared").value(false));
		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());

		send(put("/api/projects/{id}/sharing", project), owner, "{}")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Crea tu perfil público antes de compartir un proyecto"));

		saveProfile(owner, username, null);
		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());
		share(false);
		send(get("/api/builds/{id}", project), viewer).andExpect(status().isOk());

		send(delete("/api/projects/{id}/sharing", project), owner).andExpect(status().isNoContent());
		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());
		send(get("/api/projects/{id}", project), owner).andExpect(status().isOk());
	}

	@Test
	void sharedBuildNeverShowsPrivateData() throws Exception {
		addModification("Llantas BBS", "INSTALLED", "300", "280.50");
		saveProfile(owner, username, null);
		share(false);

		String response = send(get("/api/builds/{id}", project), viewer)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Stage 1"))
				.andExpect(jsonPath("$.username").value(username))
				.andExpect(jsonPath("$.model").value("León"))
				.andExpect(jsonPath("$.description").value("Mi primer build"))
				.andExpect(jsonPath("$.own").value(false))
				.andExpect(jsonPath("$.budget").value(nullValue()))
				.andExpect(jsonPath("$.modifications[0].name").value("Llantas BBS"))
				.andExpect(jsonPath("$.modifications[0].plannedCost").value(nullValue()))
				.andExpect(jsonPath("$.modifications[0].actualCost").value(nullValue()))
				.andExpect(jsonPath("$.modifications[0].plannedTotal").value(nullValue()))
				.andExpect(jsonPath("$.modifications[0].actualTotal").value(nullValue()))
				.andReturn().getResponse().getContentAsString();
		assertThat(response).doesNotContain("1234BCD", "Nota privada", "@example.com", "280.5", "300");
	}

	@Test
	void costsAreShownOnlyIfTheOwnerWantsAndSkipDiscardedParts() throws Exception {
		addModification("Llantas BBS", "INSTALLED", "300", "280.50");
		addModification("Alerón", "DISCARDED", "90", "90");
		saveProfile(owner, username, null);
		share(true);

		send(get("/api/builds/{id}", project), viewer)
				.andExpect(jsonPath("$.modifications", hasSize(1)))
				.andExpect(jsonPath("$.modifications[0].actualTotal").value(280.5))
				.andExpect(jsonPath("$.budget.plannedTotal").value(300))
				.andExpect(jsonPath("$.budget.spentTotal").value(280.5));

		share(false);
		send(get("/api/builds/{id}", project), viewer).andExpect(jsonPath("$.budget").value(nullValue()));
	}

	@Test
	void onlyPhotosOfTheSharedProjectCanBeSeen() throws Exception {
		Long carId = ((Number) JsonPath.read(send(get("/api/projects/{id}", project), owner)
				.andReturn().getResponse().getContentAsString(), "$.carId")).longValue();
		Long shared = newPhoto("/api/projects/" + project + "/photos");
		Long ofTheCar = newPhoto("/api/cars/" + carId + "/photos");
		String url = "/api/builds/" + project + "/photos/";
		send(get(url + shared + "/image"), viewer).andExpect(status().isNotFound());

		saveProfile(owner, username, null);
		share(false);

		send(get("/api/builds/{id}", project), viewer)
				.andExpect(jsonPath("$.photos[*].id", contains(shared.intValue())))
				.andExpect(jsonPath("$.coverPhotoId").value(shared));
		for (String size : new String[] { "/image", "/thumbnail" }) {
			send(get(url + shared + size), viewer)
					.andExpect(status().isOk())
					.andExpect(content().contentType(MediaType.IMAGE_JPEG));
			send(get(url + ofTheCar + size), viewer).andExpect(status().isNotFound());
			send(get("/api/photos/" + shared + size), viewer).andExpect(status().isNotFound());
		}
	}

	@Test
	void sharingDoesNotLetOthersChangeAnything() throws Exception {
		saveProfile(owner, username, null);
		saveProfile(viewer, newUsername(), null);
		share(false);

		send(get("/api/projects/{id}/sharing", project), viewer).andExpect(status().isNotFound());
		send(put("/api/projects/{id}/sharing", project), viewer, "{\"showCosts\": true}")
				.andExpect(status().isNotFound());
		send(delete("/api/projects/{id}/sharing", project), viewer).andExpect(status().isNotFound());
		send(get("/api/projects/{id}", project), viewer).andExpect(status().isNotFound());
		send(get("/api/projects/{id}/budget", project), viewer).andExpect(status().isNotFound());
		send(get("/api/projects/{id}/modifications", project), viewer).andExpect(status().isNotFound());
	}

	@Test
	void searchFindsSharedBuildsByAnyWord() throws Exception {
		saveProfile(owner, username, null);
		share(false);

		assertThat(search("leon stage " + username)).containsExactly(project.intValue());
		assertThat(search(username + " ibiza")).isEmpty();
		assertThat(search(username + " %")).isEmpty();
		send(get("/api/profiles/{name}", username), viewer)
				.andExpect(jsonPath("$.builds[*].id", contains(project.intValue())));
		send(get("/api/builds").param("search", "x".repeat(101)), viewer).andExpect(status().isBadRequest());
	}

	@Test
	void deletingTheProfileStopsSharingEverything() throws Exception {
		saveProfile(owner, username, null);
		share(false);
		send(delete("/api/profile"), owner).andExpect(status().isNoContent());
		assertThat(search(username)).isEmpty();

		saveProfile(owner, username, null);

		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());
		send(get("/api/projects/{id}/sharing", project), owner).andExpect(jsonPath("$.shared").value(false));
	}

	@Test
	void deletingTheProjectStopsSharingIt() throws Exception {
		saveProfile(owner, username, null);
		share(false);
		report("/api/builds/" + project).andExpect(status().isNoContent());

		send(delete("/api/projects/{id}", project), owner).andExpect(status().isNoContent());

		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());
	}

	@Test
	void onlyModeratorsSeeReportsAndDecide() throws Exception {
		saveProfile(owner, username, null);
		share(false);
		report("/api/builds/" + project).andExpect(status().isNoContent());
		String decision = "{\"decision\": \"REMOVE\"}";

		for (Long user : List.of(owner, viewer)) {
			send(get("/api/moderation/reports"), user).andExpect(status().isForbidden());
			send(put("/api/moderation/builds/{id}", project), user, decision).andExpect(status().isForbidden());
			send(put("/api/moderation/profiles/{name}", username), user, decision).andExpect(status().isForbidden());
		}
		send(get("/api/builds/{id}", project), viewer).andExpect(status().isOk());
		send(get("/api/profile"), moderator).andExpect(jsonPath("$.moderator").value(true));
	}

	@Test
	void reportedBuildCanBeRemovedAndRestored() throws Exception {
		saveProfile(owner, username, null);
		share(false);
		report("/api/builds/" + project).andExpect(status().isNoContent());
		report("/api/builds/" + project).andExpect(status().isNoContent());
		String item = "$[?(@.buildId == " + project + ")]";
		send(get("/api/moderation/reports"), moderator)
				.andExpect(jsonPath(item + ".reports.length()").value(1))
				.andExpect(jsonPath(item + ".reports[0].reason").value("PERSONAL_DATA"))
				.andExpect(jsonPath(item + ".reports[0].details").value("Se ve la matrícula"))
				.andExpect(jsonPath(item + ".removed").value(false));

		decide("builds/" + project, "REMOVE");

		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());
		assertThat(search(username)).isEmpty();
		send(get("/api/builds/{id}", project), moderator).andExpect(status().isOk());
		send(get("/api/projects/{id}/sharing", project), owner).andExpect(jsonPath("$.removed").value(true));
		// El dueño no puede volver a publicarlo por su cuenta, ni siquiera borrando su perfil.
		send(put("/api/projects/{id}/sharing", project), owner, "{}").andExpect(status().isForbidden());
		send(delete("/api/projects/{id}/sharing", project), owner).andExpect(status().isForbidden());
		send(delete("/api/profile"), owner).andExpect(status().isNoContent());
		saveProfile(owner, username, null).andExpect(status().isOk());
		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());

		decide("builds/" + project, "KEEP");

		send(get("/api/builds/{id}", project), viewer).andExpect(status().isOk());
		send(get("/api/moderation/reports"), moderator).andExpect(jsonPath(item).isEmpty());
	}

	@Test
	void unsharingDoesNotEraseReports() throws Exception {
		saveProfile(owner, username, null);
		share(false);
		report("/api/builds/" + project);
		String item = "$[?(@.buildId == " + project + ")]";

		send(delete("/api/projects/{id}/sharing", project), owner).andExpect(status().isNoContent());
		send(get("/api/moderation/reports"), moderator).andExpect(jsonPath(item).isEmpty());

		share(false);
		send(get("/api/moderation/reports"), moderator).andExpect(jsonPath(item).isNotEmpty());
	}

	@Test
	void removedProfileHidesEverythingOfItsOwner() throws Exception {
		saveProfile(owner, username, "Presentación ofensiva");
		share(false);
		report("/api/profiles/" + username).andExpect(status().isNoContent());

		decide("profiles/" + username, "REMOVE");

		send(get("/api/profiles/{name}", username), viewer).andExpect(status().isNotFound());
		send(get("/api/builds/{id}", project), viewer).andExpect(status().isNotFound());
		assertThat(search(username)).isEmpty();
		send(get("/api/profile"), owner).andExpect(jsonPath("$.profile.removed").value(true));
		saveProfile(owner, newUsername(), null).andExpect(status().isForbidden());
		send(delete("/api/profile"), owner).andExpect(status().isForbidden());
		send(put("/api/projects/{id}/sharing", project), owner, "{}").andExpect(status().isForbidden());

		decide("profiles/" + username, "KEEP");
		send(get("/api/profiles/{name}", username), viewer).andExpect(status().isOk());
	}

	@Test
	void reportsAreValidated() throws Exception {
		saveProfile(owner, username, null);
		share(false);
		send(post("/api/builds/{id}/reports", project), viewer, "{}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.reason").value("El motivo es obligatorio"));
		send(post("/api/builds/{id}/reports", project), owner, REPORT).andExpect(status().isConflict());
		send(post("/api/profiles/{name}/reports", username), owner, REPORT).andExpect(status().isConflict());
		send(post("/api/builds/{id}/reports", Long.MAX_VALUE), viewer, REPORT).andExpect(status().isNotFound());
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		saveProfile(owner, username, null);
		share(false);
		for (String url : List.of("/api/profile", "/api/profiles/" + username, "/api/builds", "/api/builds/" + project,
				"/api/builds/" + project + "/photos/1/image", "/api/builds/" + project + "/photos/1/thumbnail",
				"/api/projects/" + project + "/sharing", "/api/moderation/reports")) {
			mockMvc.perform(get(url)).andExpect(status().isUnauthorized());
		}
		for (String request : List.of("PUT /api/profile", "DELETE /api/profile",
				"PUT /api/projects/" + project + "/sharing", "DELETE /api/projects/" + project + "/sharing",
				"POST /api/builds/" + project + "/reports", "POST /api/profiles/" + username + "/reports",
				"PUT /api/moderation/builds/" + project, "PUT /api/moderation/profiles/" + username)) {
			String[] parts = request.split(" ");
			mockMvc.perform(MockMvcRequestBuilders.request(HttpMethod.valueOf(parts[0]), parts[1])
					.contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isUnauthorized());
		}
	}

	private static String newUsername() {
		return "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 15);
	}

	private ResultActions saveProfile(Long userId, String name, String bio) throws Exception {
		return send(put("/api/profile"), userId,
				"{\"username\": \"" + name + "\", \"bio\": " + (bio == null ? null : "\"" + bio + "\"") + "}");
	}

	private void share(boolean showCosts) throws Exception {
		send(put("/api/projects/{id}/sharing", project), owner,
				"{\"description\": \"Mi primer build\", \"showCosts\": " + showCosts + "}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.shared").value(true))
				.andExpect(jsonPath("$.showCosts").value(showCosts));
	}

	private ResultActions report(String url) throws Exception {
		return send(post(url + "/reports"), viewer, REPORT);
	}

	private void decide(String target, String decision) throws Exception {
		send(put("/api/moderation/" + target), moderator, "{\"decision\": \"" + decision + "\"}")
				.andExpect(status().isNoContent());
	}

	private List<Integer> search(String text) throws Exception {
		return JsonPath.read(send(get("/api/builds").param("search", text), viewer)
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(), "$.builds[*].id");
	}

	private void addModification(String name, String status, String planned, String actual) throws Exception {
		create("/api/projects/" + project + "/modifications", owner, """
				{"name": "%s", "category": "WHEELS", "status": "%s", "plannedCost": %s, "actualCost": %s}"""
				.formatted(name, status, planned, actual));
	}

	private Long newPhoto(String url) throws Exception {
		ByteArrayOutputStream file = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(40, 30, BufferedImage.TYPE_INT_RGB), "png", file);
		String response = send(multipart(url)
				.file(new MockMultipartFile("file", "foto.png", "image/png", file.toByteArray()))
				.param("stage", "BEFORE")
				.param("takenOn", "2026-01-15"), owner)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(response, "$.id")).longValue();
	}
}
