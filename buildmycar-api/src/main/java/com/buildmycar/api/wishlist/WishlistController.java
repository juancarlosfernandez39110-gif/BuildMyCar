package com.buildmycar.api.wishlist;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buildmycar.api.config.CurrentUserId;
import com.buildmycar.api.modification.ModificationResponse;
import com.buildmycar.api.part.PartResponse;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

	private final WishlistService wishlist;

	public WishlistController(WishlistService wishlist) {
		this.wishlist = wishlist;
	}

	@GetMapping
	public List<PartResponse> list(@CurrentUserId Long userId) {
		return wishlist.list(userId);
	}

	@PutMapping("/{partId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void add(@CurrentUserId Long userId, @PathVariable Long partId) {
		wishlist.add(userId, partId);
	}

	@DeleteMapping("/{partId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remove(@CurrentUserId Long userId, @PathVariable Long partId) {
		wishlist.remove(userId, partId);
	}

	@PostMapping("/{partId}/move")
	@ResponseStatus(HttpStatus.CREATED)
	public ModificationResponse moveToProject(@CurrentUserId Long userId, @PathVariable Long partId,
			@Valid @RequestBody MoveToProjectRequest request) {
		return wishlist.moveToProject(userId, partId, request.projectId());
	}
}
