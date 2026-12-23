package com.buildmycar.api.social;

import java.time.Duration;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;
import com.buildmycar.api.social.OwnProfileResponse.OwnProfile;

/** Perfil público, proyectos compartidos y denuncias. Todo exige haber iniciado sesión. */
@RestController
@RequestMapping("/api")
public class SocialController {

	private final ProfileService profiles;
	private final SharingService sharing;
	private final BuildService builds;
	private final ModerationService moderation;

	public SocialController(ProfileService profiles, SharingService sharing, BuildService builds,
			ModerationService moderation) {
		this.profiles = profiles;
		this.sharing = sharing;
		this.builds = builds;
		this.moderation = moderation;
	}

	@GetMapping("/profile")
	public OwnProfileResponse ownProfile(@CurrentUserId Long userId) {
		return profiles.getOwn(userId);
	}

	@PutMapping("/profile")
	public OwnProfile saveProfile(@CurrentUserId Long userId, @Valid @RequestBody ProfileRequest request) {
		return profiles.save(userId, request);
	}

	@DeleteMapping("/profile")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteProfile(@CurrentUserId Long userId) {
		profiles.delete(userId);
	}

	@GetMapping("/projects/{projectId}/sharing")
	public SharingResponse sharing(@CurrentUserId Long userId, @PathVariable Long projectId) {
		return sharing.get(userId, projectId);
	}

	@PutMapping("/projects/{projectId}/sharing")
	public SharingResponse share(@CurrentUserId Long userId, @PathVariable Long projectId,
			@Valid @RequestBody SharingRequest request) {
		return sharing.share(userId, projectId, request);
	}

	@DeleteMapping("/projects/{projectId}/sharing")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unshare(@CurrentUserId Long userId, @PathVariable Long projectId) {
		sharing.unshare(userId, projectId);
	}

	@GetMapping("/profiles/{username}")
	public ProfileResponse profile(@CurrentUserId Long userId, @PathVariable String username) {
		return profiles.get(userId, username);
	}

	@GetMapping("/builds")
	public BuildSearchResponse search(@RequestParam(required = false) @Size(max = 100) String search) {
		return builds.search(search);
	}

	@GetMapping("/builds/{id}")
	public BuildResponse build(@CurrentUserId Long userId, @PathVariable Long id) {
		return builds.get(userId, id);
	}

	@GetMapping("/builds/{id}/photos/{photoId}/image")
	public ResponseEntity<byte[]> image(@CurrentUserId Long userId, @PathVariable Long id,
			@PathVariable Long photoId) {
		return jpeg(builds.image(userId, id, photoId));
	}

	@GetMapping("/builds/{id}/photos/{photoId}/thumbnail")
	public ResponseEntity<byte[]> thumbnail(@CurrentUserId Long userId, @PathVariable Long id,
			@PathVariable Long photoId) {
		return jpeg(builds.thumbnail(userId, id, photoId));
	}

	@PostMapping("/builds/{id}/reports")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reportBuild(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody ReportRequest request) {
		moderation.reportBuild(userId, id, request);
	}

	@PostMapping("/profiles/{username}/reports")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reportProfile(@CurrentUserId Long userId, @PathVariable String username,
			@Valid @RequestBody ReportRequest request) {
		moderation.reportProfile(userId, username, request);
	}

	@GetMapping("/moderation/reports")
	public List<ReportedItem> reports(@CurrentUserId Long userId) {
		return moderation.list(userId);
	}

	@PutMapping("/moderation/builds/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void decideBuild(@CurrentUserId Long userId, @PathVariable Long id,
			@Valid @RequestBody ModerationRequest request) {
		moderation.decideBuild(userId, id, request.decision());
	}

	@PutMapping("/moderation/profiles/{username}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void decideProfile(@CurrentUserId Long userId, @PathVariable String username,
			@Valid @RequestBody ModerationRequest request) {
		moderation.decideProfile(userId, username, request.decision());
	}

	/** Copia corta, a diferencia de las fotos propias: el dueño puede dejar de compartirlas en cualquier momento. */
	private static ResponseEntity<byte[]> jpeg(byte[] image) {
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_JPEG)
				.cacheControl(CacheControl.maxAge(Duration.ofMinutes(10)).cachePrivate())
				.varyBy(HttpHeaders.AUTHORIZATION)
				.body(image);
	}
}
