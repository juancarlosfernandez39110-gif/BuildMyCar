package com.buildmycar.api.social;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.ApiTestSupport;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.Decoder;
import com.jayway.jsonpath.JsonPath;

class QrApiTests extends ApiTestSupport {

	@Autowired
	private SharedBuildRepository builds;

	private Long owner;
	private Long car;
	private Long project;

	@BeforeEach
	void createProject() throws Exception {
		owner = newUser();
		car = create("/api/cars", owner, """
				{"brand": "SEAT", "model": "León", "year": 2004, "engine": "1.9 TDI",
				 "licensePlate": "1234BCD", "notes": "Nota privada"}""");
		project = newProject(owner, car, "Stage 1");
		send(put("/api/profile"), owner,
				"{\"username\": \"u" + UUID.randomUUID().toString().replace("-", "").substring(0, 15) + "\"}")
				.andExpect(status().isOk());
	}

	@Test
	void onlyASharedProjectCanHaveAQr() throws Exception {
		send(get("/api/projects/{id}/qr", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(false))
				.andExpect(jsonPath("$.url").value(nullValue()))
				.andExpect(jsonPath("$.modules").value(nullValue()));
		send(put("/api/projects/{id}/qr", project), owner)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Comparte el proyecto antes de crear su QR"));
	}

	@Test
	void theDrawingContainsTheAddressAndDoesNotChange() throws Exception {
		share(false);
		String created = send(put("/api/projects/{id}/qr", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.local").value(true))
				.andReturn().getResponse().getContentAsString();

		String url = JsonPath.read(created, "$.url");
		assertThat(url).matches("http://localhost:5173/qr/[A-Za-z0-9_-]{22}");
		assertThat(read(JsonPath.read(created, "$.modules"))).isEqualTo(url);
		send(put("/api/projects/{id}/qr", project), owner).andExpect(jsonPath("$.url").value(url));
		send(get("/api/projects/{id}/qr", project), owner).andExpect(jsonPath("$.url").value(url));
	}

	@Test
	void whoeverScansSeesTheBuildWithoutAnAccountButNothingPrivate() throws Exception {
		create("/api/projects/" + project + "/modifications", owner, """
				{"name": "Llantas", "category": "WHEELS", "status": "INSTALLED", "plannedCost": 300, "actualCost": 280.50}""");
		Long shared = newPhoto("/api/projects/" + project + "/photos");
		Long ofTheCar = newPhoto("/api/cars/" + car + "/photos");
		share(false);
		String url = "/api/public/builds/" + createQr();

		String response = mockMvc.perform(get(url))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Stage 1"))
				.andExpect(jsonPath("$.own").value(false))
				.andExpect(jsonPath("$.modifications[0].name").value("Llantas"))
				.andExpect(jsonPath("$.photos", hasSize(1)))
				.andExpect(jsonPath("$.budget").value(nullValue()))
				.andReturn().getResponse().getContentAsString();
		assertThat(response).doesNotContain("1234BCD", "Nota privada", "@example.com", "280.5", "300");
		for (String size : List.of("/image", "/thumbnail")) {
			mockMvc.perform(get(url + "/photos/" + shared + size))
					.andExpect(status().isOk())
					.andExpect(content().contentType(MediaType.IMAGE_JPEG));
			mockMvc.perform(get(url + "/photos/" + ofTheCar + size)).andExpect(status().isNotFound());
		}
		// Una sesión caducada en ese móvil no impide verlo.
		mockMvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, "Bearer caducado")).andExpect(status().isOk());

		share(true);
		mockMvc.perform(get(url)).andExpect(jsonPath("$.budget.spentTotal").value(280.5));
	}

	@Test
	void theQrOpensOnlyThatBuildAndEverythingElseStillNeedsAnAccount() throws Exception {
		share(false);
		String code = createQr();
		for (String url : List.of("/api/public/builds/" + project, "/api/public/builds/" + code.toLowerCase() + "x",
				"/api/public/builds/" + swapCase(code))) {
			mockMvc.perform(get(url)).andExpect(status().isNotFound());
		}
		for (String url : List.of("/api/builds", "/api/builds/" + project, "/api/projects/" + project + "/qr")) {
			mockMvc.perform(get(url)).andExpect(status().isUnauthorized());
		}
		mockMvc.perform(put("/api/projects/{id}/qr", project)).andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/projects/{id}/qr", project)).andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/public/builds/" + code)).andExpect(status().isUnauthorized());
	}

	@Test
	void aCancelledQrNeverWorksAgain() throws Exception {
		share(false);
		String old = createQr();
		send(delete("/api/projects/{id}/qr", project), owner).andExpect(status().isNoContent());
		send(delete("/api/projects/{id}/qr", project), owner).andExpect(status().isNoContent());
		open(old).andExpect(status().isNotFound());

		String renewed = createQr();

		assertThat(renewed).isNotEqualTo(old);
		open(old).andExpect(status().isNotFound());
		open(renewed).andExpect(status().isOk());
	}

	@Test
	void theQrShowsNothingWhileTheBuildIsNotVisible() throws Exception {
		share(false);
		String code = createQr();
		send(delete("/api/projects/{id}/sharing", project), owner).andExpect(status().isNoContent());
		open(code).andExpect(status().isNotFound());

		share(false);
		open(code).andExpect(status().isOk());

		SharedBuild build = builds.findById(project).orElseThrow();
		build.setRemoved(true);
		builds.save(build);
		open(code).andExpect(status().isNotFound());
		send(put("/api/projects/{id}/qr", project), owner).andExpect(status().isForbidden());

		send(delete("/api/projects/{id}", project), owner).andExpect(status().isNoContent());
		open(code).andExpect(status().isNotFound());
	}

	@Test
	void onlyTheOwnerManagesTheQr() throws Exception {
		share(false);
		String code = createQr();
		Long other = newUser();
		send(get("/api/projects/{id}/qr", project), other).andExpect(status().isNotFound());
		send(put("/api/projects/{id}/qr", project), other).andExpect(status().isNotFound());
		send(delete("/api/projects/{id}/qr", project), other).andExpect(status().isNotFound());
		open(code).andExpect(status().isOk());
	}

	private void share(boolean showCosts) throws Exception {
		send(put("/api/projects/{id}/sharing", project), owner, "{\"showCosts\": " + showCosts + "}")
				.andExpect(status().isOk());
	}

	private String createQr() throws Exception {
		String url = JsonPath.read(send(put("/api/projects/{id}/qr", project), owner)
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(), "$.url");
		return url.substring(url.lastIndexOf('/') + 1);
	}

	private ResultActions open(String code) throws Exception {
		return mockMvc.perform(get("/api/public/builds/{code}", code));
	}

	private static String swapCase(String code) {
		String upper = code.toUpperCase();
		return upper.equals(code) ? code.toLowerCase() : upper;
	}

	/** Lee el QR como lo haría un móvil. */
	private static String read(List<String> modules) throws Exception {
		BitMatrix matrix = new BitMatrix(modules.size());
		for (int y = 0; y < modules.size(); y++) {
			for (int x = 0; x < modules.size(); x++) {
				if (modules.get(y).charAt(x) == '1') {
					matrix.set(x, y);
				}
			}
		}
		return new Decoder().decode(matrix).getText();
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
