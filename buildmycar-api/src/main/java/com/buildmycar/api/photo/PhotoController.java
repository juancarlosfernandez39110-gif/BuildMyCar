package com.buildmycar.api.photo;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.buildmycar.api.config.CurrentUserId;

@RestController
@RequestMapping("/api")
public class PhotoController {

	private final PhotoService photos;

	public PhotoController(PhotoService photos) {
		this.photos = photos;
	}

	@GetMapping("/cars/{carId}/photos")
	public List<PhotoResponse> listOfCar(@CurrentUserId Long userId, @PathVariable Long carId) {
		return photos.listOfCar(userId, carId);
	}

	@PostMapping("/cars/{carId}/photos")
	@ResponseStatus(HttpStatus.CREATED)
	public PhotoResponse addToCar(@CurrentUserId Long userId, @PathVariable Long carId,
			@Valid @ModelAttribute PhotoRequest request, @RequestPart MultipartFile file) throws IOException {
		return photos.addToCar(userId, carId, request, file.getBytes());
	}

	@GetMapping("/projects/{projectId}/photos")
	public List<PhotoResponse> listOfProject(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return photos.listOfProject(userId, projectId);
	}

	@PostMapping("/projects/{projectId}/photos")
	@ResponseStatus(HttpStatus.CREATED)
	public PhotoResponse addToProject(@CurrentUserId Long userId, @PathVariable Long projectId,
			@Valid @ModelAttribute PhotoRequest request, @RequestPart MultipartFile file) throws IOException {
		return photos.addToProject(userId, projectId, request, file.getBytes());
	}

	@GetMapping("/photos/{id}")
	public PhotoResponse get(@CurrentUserId Long userId, @PathVariable Long id) {
		return photos.get(userId, id);
	}

	@GetMapping("/photos/{id}/image")
	public ResponseEntity<byte[]> image(@CurrentUserId Long userId, @PathVariable Long id) {
		return jpeg(photos.image(userId, id));
	}

	@GetMapping("/photos/{id}/thumbnail")
	public ResponseEntity<byte[]> thumbnail(@CurrentUserId Long userId, @PathVariable Long id) {
		return jpeg(photos.thumbnail(userId, id));
	}

	@PutMapping("/photos/{id}")
	public PhotoResponse update(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody PhotoRequest request) {
		return photos.update(userId, id, request);
	}

	@DeleteMapping("/photos/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
		photos.delete(userId, id);
	}

	/** La imagen de una foto nunca cambia. Es privada: solo puede guardarla el dispositivo del usuario. */
	private static ResponseEntity<byte[]> jpeg(byte[] image) {
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_JPEG)
				.cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
				// Si otro usuario entra en el mismo navegador, no le sirve la copia guardada.
				.varyBy(HttpHeaders.AUTHORIZATION)
				.body(image);
	}
}
