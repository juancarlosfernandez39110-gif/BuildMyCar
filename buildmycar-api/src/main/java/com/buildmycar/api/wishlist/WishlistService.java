package com.buildmycar.api.wishlist;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.modification.ModificationResponse;
import com.buildmycar.api.part.AddPartRequest;
import com.buildmycar.api.part.PartNotFoundException;
import com.buildmycar.api.part.PartResponse;
import com.buildmycar.api.part.PartService;

/** Piezas que el usuario del token quiere. No cuentan en ningún presupuesto hasta que pasan a un proyecto. */
@Service
public class WishlistService {

	private final WishlistRepository wishlist;
	private final PartService parts;

	public WishlistService(WishlistRepository wishlist, PartService parts) {
		this.wishlist = wishlist;
		this.parts = parts;
	}

	public List<PartResponse> list(Long userId) {
		return wishlist.findParts(userId).stream().map(PartResponse::from).toList();
	}

	@Transactional
	public void add(Long userId, Long partId) {
		// Falla si la pieza no existe o es personal de otro usuario.
		parts.get(userId, partId);
		wishlist.add(userId, partId);
	}

	@Transactional
	public void remove(Long userId, Long partId) {
		wishlist.remove(userId, partId);
	}

	/**
	 * Saca la pieza de la lista y la añade al proyecto, o no hace ninguna de las dos cosas. Quitarla primero impide que
	 * dos peticiones a la vez la añadan dos veces.
	 */
	@Transactional
	public ModificationResponse moveToProject(Long userId, Long partId, Long projectId) {
		if (wishlist.remove(userId, partId) == 0) {
			throw new PartNotFoundException();
		}
		return parts.addToProject(userId, projectId, new AddPartRequest(partId, 1));
	}
}
