package com.buildmycar.api.photo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.zip.CRC32;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import com.buildmycar.api.ApiTestSupport;
import com.jayway.jsonpath.JsonPath;

class PhotoApiTests extends ApiTestSupport {

	private static final String EDITED = """
			{"stage": "AFTER", "takenOn": "2026-03-01"}""";

	@Autowired
	private PhotoRepository photos;

	@Autowired
	private PhotoFileRepository files;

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
	void uploadedPhotoCanBeSeenInBothSizes() throws Exception {
		Long id = newPhoto("/api/cars/" + car + "/photos", "BEFORE", "2026-01-15");

		send(get("/api/photos/{id}", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.carId").value(car))
				.andExpect(jsonPath("$.projectId").value(nullValue()))
				.andExpect(jsonPath("$.stage").value("BEFORE"))
				.andExpect(jsonPath("$.takenOn").value("2026-01-15"))
				.andExpect(jsonPath("$.width").value(2048))
				.andExpect(jsonPath("$.height").value(1024));

		assertThat(download(id, "image").getWidth()).isEqualTo(2048);
		assertThat(download(id, "thumbnail").getWidth()).isEqualTo(640);
	}

	@Test
	void smallAndTransparentImagesAreNotEnlarged() throws Exception {
		byte[] png = encode(new BufferedImage(40, 30, BufferedImage.TYPE_INT_ARGB), "png");

		send(upload("/api/cars/" + car + "/photos", png, "BEFORE", "2026-01-15"), owner)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.width").value(40))
				.andExpect(jsonPath("$.height").value(30));
	}

	@Test
	void hiddenDataOfTheFileIsNotKept() throws Exception {
		byte[] original = photo();
		byte[] comment = "GPS-SECRETO".getBytes(StandardCharsets.US_ASCII);
		ByteArrayOutputStream file = new ByteArrayOutputStream();
		file.write(original, 0, 2);
		file.write(new byte[] { (byte) 0xFF, (byte) 0xFE, 0, (byte) (comment.length + 2) });
		file.write(comment);
		file.write(original, 2, original.length - 2);

		String response = send(upload("/api/cars/" + car + "/photos", file.toByteArray(), "BEFORE", "2026-01-15"),
				owner).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

		byte[] saved = send(get("/api/photos/{id}/image", (Object) JsonPath.read(response, "$.id")), owner)
				.andReturn().getResponse().getContentAsByteArray();
		assertThat(new String(saved, StandardCharsets.ISO_8859_1)).doesNotContain("GPS-SECRETO");
	}

	@Test
	void listsGoFromNewestToOldest() throws Exception {
		Long oldest = newPhoto("/api/projects/" + project + "/photos", "BEFORE", "2026-01-15");
		Long newest = newPhoto("/api/projects/" + project + "/photos", "AFTER", "2026-03-20");
		Long ofTheCar = newPhoto("/api/cars/" + car + "/photos", "DURING", "2026-02-10");
		newPhoto("/api/cars/" + newCar(owner) + "/photos", "BEFORE", "2026-02-10");

		send(get("/api/cars/{id}/photos", car), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id",
						contains(newest.intValue(), ofTheCar.intValue(), oldest.intValue())));
		send(get("/api/projects/{id}/photos", project), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", contains(newest.intValue(), oldest.intValue())))
				.andExpect(jsonPath("$[0].projectId").value(project))
				.andExpect(jsonPath("$[0].projectName").value("Stage 1"));
	}

	@Test
	void newestPhotoIsTheCover() throws Exception {
		send(get("/api/cars/{id}", car), owner).andExpect(jsonPath("$.coverPhotoId").value(nullValue()));

		Long ofTheProject = newPhoto("/api/projects/" + project + "/photos", "BEFORE", "2026-01-15");
		Long ofTheCar = newPhoto("/api/cars/" + car + "/photos", "AFTER", "2026-03-20");
		newPhoto("/api/cars/" + car + "/photos", "DURING", "2026-02-10");

		send(get("/api/cars"), owner).andExpect(jsonPath("$[0].coverPhotoId").value(ofTheCar));
		send(get("/api/cars/{id}", car), owner).andExpect(jsonPath("$.coverPhotoId").value(ofTheCar));
		send(get("/api/cars/{id}/projects", car), owner)
				.andExpect(jsonPath("$[0].coverPhotoId").value(ofTheProject));
	}

	@Test
	void photoCanBeEditedAndDeleted() throws Exception {
		Long id = newPhoto("/api/projects/" + project + "/photos", "BEFORE", "2026-01-15");

		send(put("/api/photos/{id}", id), owner, EDITED)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stage").value("AFTER"))
				.andExpect(jsonPath("$.takenOn").value("2026-03-01"))
				.andExpect(jsonPath("$.projectId").value(project));
		send(delete("/api/photos/{id}", id), owner).andExpect(status().isNoContent());

		send(get("/api/photos/{id}", id), owner)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("No se ha encontrado la foto"));
		assertThat(files.existsById(id)).isFalse();
	}

	@Test
	void deletingTheProjectKeepsItsPhotosInTheCar() throws Exception {
		Long id = newPhoto("/api/projects/" + project + "/photos", "BEFORE", "2026-01-15");

		send(delete("/api/projects/{id}", project), owner).andExpect(status().isNoContent());

		send(get("/api/cars/{id}/photos", car), owner)
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(id))
				.andExpect(jsonPath("$[0].projectId").value(nullValue()));
	}

	@Test
	void deletingTheCarDeletesItsPhotosAndImages() throws Exception {
		Long id = newPhoto("/api/projects/" + project + "/photos", "BEFORE", "2026-01-15");

		send(delete("/api/cars/{id}", car), owner).andExpect(status().isNoContent());

		assertThat(photos.existsById(id)).isFalse();
		assertThat(files.existsById(id)).isFalse();
	}

	@Test
	void otherUsersCannotReachThePhotos() throws Exception {
		Long id = newPhoto("/api/projects/" + project + "/photos", "BEFORE", "2026-01-15");

		send(get("/api/cars/{id}/photos", car), stranger).andExpect(status().isNotFound());
		send(get("/api/projects/{id}/photos", project), stranger).andExpect(status().isNotFound());
		send(upload("/api/cars/" + car + "/photos", photo(), "AFTER", "2026-01-15"), stranger)
				.andExpect(status().isNotFound());
		send(upload("/api/projects/" + project + "/photos", photo(), "AFTER", "2026-01-15"), stranger)
				.andExpect(status().isNotFound());
		send(get("/api/photos/{id}", id), stranger).andExpect(status().isNotFound());
		send(get("/api/photos/{id}/image", id), stranger).andExpect(status().isNotFound());
		send(get("/api/photos/{id}/thumbnail", id), stranger).andExpect(status().isNotFound());
		send(put("/api/photos/{id}", id), stranger, EDITED).andExpect(status().isNotFound());
		send(delete("/api/photos/{id}", id), stranger).andExpect(status().isNotFound());

		send(get("/api/cars/{id}/photos", car), owner)
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].stage").value("BEFORE"));
	}

	@Test
	void filesThatAreNotPhotosAreRejected() throws Exception {
		byte[] damaged = Arrays.copyOf(encode(new BufferedImage(40, 30, BufferedImage.TYPE_INT_RGB), "png"), 45);
		byte[] gif = encode(new BufferedImage(40, 30, BufferedImage.TYPE_INT_RGB), "gif");
		for (byte[] file : new byte[][] { {}, "<script>alert(1)</script>".getBytes(), damaged, gif }) {
			send(upload("/api/cars/" + car + "/photos", file, "BEFORE", "2026-01-15"), owner)
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.detail").value("El archivo no es una foto JPEG o PNG válida"));
		}
		assertThat(photos.findByCarIdOrderByTakenOnDescIdDesc(car)).isEmpty();
	}

	@Test
	void hugeImagesAreRejectedWithoutOpeningThem() throws Exception {
		send(upload("/api/cars/" + car + "/photos", pngHeader(60_000, 60_000), "BEFORE", "2026-01-15"), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail")
						.value("La foto tiene demasiada resolución. El máximo son 25 megapíxeles"));
	}

	@Test
	void stageAndDateAreChecked() throws Exception {
		String url = "/api/cars/" + car + "/photos";
		String future = LocalDate.now().plusDays(2).toString();

		send(upload(url, photo(), "", ""), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.stage").value("El momento es obligatorio"))
				.andExpect(jsonPath("$.errors.takenOn").value("La fecha es obligatoria"));
		send(upload(url, photo(), "SOMEDAY", "ayer"), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.stage").value("El valor no es válido"))
				.andExpect(jsonPath("$.errors.takenOn").value("El valor no es válido"));
		send(upload(url, photo(), "BEFORE", future), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.takenOn").isNotEmpty());
		send(multipart(url).param("stage", "BEFORE").param("takenOn", "2026-01-15"), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Falta la foto"));
	}

	@Test
	void everythingRequiresLogin() throws Exception {
		mockMvc.perform(get("/api/cars/1/photos")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/projects/1/photos")).andExpect(status().isUnauthorized());
		mockMvc.perform(upload("/api/cars/1/photos", photo(), "BEFORE", "2026-01-15"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(upload("/api/projects/1/photos", photo(), "BEFORE", "2026-01-15"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/photos/1")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/photos/1/image")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/photos/1/thumbnail")).andExpect(status().isUnauthorized());
		mockMvc.perform(put("/api/photos/1").contentType(MediaType.APPLICATION_JSON).content(EDITED))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/api/photos/1")).andExpect(status().isUnauthorized());
	}

	private Long newPhoto(String url, String stage, String takenOn) throws Exception {
		String response = send(upload(url, photo(), stage, takenOn), owner)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(response, "$.id")).longValue();
	}

	private BufferedImage download(Long id, String size) throws Exception {
		byte[] image = send(get("/api/photos/{id}/{size}", id, size), owner)
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.IMAGE_JPEG))
				.andExpect(header().stringValues(HttpHeaders.VARY, hasItem(HttpHeaders.AUTHORIZATION)))
				.andReturn().getResponse().getContentAsByteArray();
		return ImageIO.read(new ByteArrayInputStream(image));
	}

	private static MockMultipartHttpServletRequestBuilder upload(String url, byte[] file, String stage,
			String takenOn) {
		MockMultipartHttpServletRequestBuilder request = multipart(url);
		request.file(new MockMultipartFile("file", "foto.jpg", MediaType.IMAGE_JPEG_VALUE, file));
		request.param("stage", stage).param("takenOn", takenOn);
		return request;
	}

	private static byte[] photo() throws IOException {
		return encode(new BufferedImage(3000, 1500, BufferedImage.TYPE_INT_RGB), "jpeg");
	}

	private static byte[] encode(BufferedImage image, String format) throws IOException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		assertThat(ImageIO.write(image, format, bytes)).isTrue();
		return bytes.toByteArray();
	}

	/** Un PNG de pocos bytes que dice medir lo indicado. */
	private static byte[] pngHeader(int width, int height) {
		byte[] header = ByteBuffer.allocate(17).put("IHDR".getBytes(StandardCharsets.US_ASCII))
				.putInt(width).putInt(height).put(new byte[] { 8, 2, 0, 0, 0 }).array();
		CRC32 crc = new CRC32();
		crc.update(header);
		return ByteBuffer.allocate(33)
				.put(new byte[] { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n' })
				.putInt(13).put(header).putInt((int) crc.getValue()).array();
	}
}
