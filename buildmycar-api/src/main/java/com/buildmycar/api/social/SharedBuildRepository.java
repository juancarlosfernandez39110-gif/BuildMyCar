package com.buildmycar.api.social;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface SharedBuildRepository extends JpaRepository<SharedBuild, Long> {

	/** Lo retirado por la moderación se conserva: borrar el perfil y crear otro no lo vuelve a publicar. */
	@Modifying
	@Query("""
			DELETE FROM SharedBuild b WHERE b.removedAt IS NULL AND b.projectId IN (
				SELECT p.id FROM Project p JOIN Car c ON c.id = p.carId WHERE c.userId = :userId)""")
	void unshareAllOf(Long userId);

	/** Solo comprueba que la foto es del proyecto; que el build se pueda ver se comprueba antes. */
	@Query("""
			SELECT f.image FROM PhotoFile f JOIN Photo p ON p.id = f.photoId
			WHERE p.id = :photoId AND p.projectId = :projectId""")
	Optional<byte[]> findImage(Long projectId, Long photoId);

	/** Igual que {@link #findImage}, con la imagen reducida. */
	@Query("""
			SELECT f.thumbnail FROM PhotoFile f JOIN Photo p ON p.id = f.photoId
			WHERE p.id = :photoId AND p.projectId = :projectId""")
	Optional<byte[]> findThumbnail(Long projectId, Long photoId);
}
