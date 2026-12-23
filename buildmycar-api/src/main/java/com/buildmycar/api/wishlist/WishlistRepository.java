package com.buildmycar.api.wishlist;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.buildmycar.api.part.Part;

public interface WishlistRepository extends Repository<WishlistItem, Long> {

	/** De la última guardada a la primera. */
	@Query("""
			SELECT p FROM WishlistItem w JOIN Part p ON p.id = w.partId
			WHERE w.userId = :userId ORDER BY w.id DESC""")
	List<Part> findParts(Long userId);

	/** Si ya estaba en la lista, no cambia nada, aunque lleguen dos peticiones a la vez. */
	@Modifying
	@Query(value = """
			INSERT INTO wishlist_items (user_id, part_id) VALUES (:userId, :partId)
			ON DUPLICATE KEY UPDATE part_id = part_id""", nativeQuery = true)
	void add(Long userId, Long partId);

	/** Devuelve cuántas ha quitado: 0 si no estaba en la lista. */
	@Modifying
	@Query("DELETE FROM WishlistItem w WHERE w.userId = :userId AND w.partId = :partId")
	int remove(Long userId, Long partId);
}
