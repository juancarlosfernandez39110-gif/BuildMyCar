package com.buildmycar.api.social;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;

/** El dueño gestiona el QR de su build, y cualquiera que lo escanee ve ese build, también sin cuenta. */
@RestController
@RequestMapping("/api")
public class QrController {

	private final QrService qr;
	private final BuildService builds;

	public QrController(QrService qr, BuildService builds) {
		this.qr = qr;
		this.builds = builds;
	}

	@GetMapping("/projects/{projectId}/qr")
	public QrResponse get(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return qr.get(userId, projectId);
	}

	@PutMapping("/projects/{projectId}/qr")
	public QrResponse create(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return qr.create(userId, projectId);
	}

	@DeleteMapping("/projects/{projectId}/qr")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@CurrentUserId Long userId, @PathVariable Long projectId) {
		qr.delete(userId, projectId);
	}

	@GetMapping("/public/builds/{code}")
	public BuildResponse build(@PathVariable String code) {
		return builds.get(null, qr.projectOf(code));
	}

	@GetMapping("/public/builds/{code}/photos/{photoId}/image")
	public ResponseEntity<byte[]> image(@PathVariable String code, @PathVariable Long photoId) {
		return SocialController.jpeg(builds.image(null, qr.projectOf(code), photoId));
	}

	@GetMapping("/public/builds/{code}/photos/{photoId}/thumbnail")
	public ResponseEntity<byte[]> thumbnail(@PathVariable String code, @PathVariable Long photoId) {
		return SocialController.jpeg(builds.thumbnail(null, qr.projectOf(code), photoId));
	}
}
