package com.buildmycar.api.photo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Cada consulta lee un solo tamaño, y solo si el coche de la foto es del usuario. */
interface PhotoFileRepository extends JpaRepository<PhotoFile, Long> {

	@Query("""
			SELECT f.image FROM PhotoFile f JOIN Photo p ON p.id = f.photoId JOIN Car c ON c.id = p.carId
			WHERE f.photoId = :photoId AND c.userId = :userId""")
	Optional<byte[]> findOwnedImage(Long photoId, Long userId);

	@Query("""
			SELECT f.thumbnail FROM PhotoFile f JOIN Photo p ON p.id = f.photoId JOIN Car c ON c.id = p.carId
			WHERE f.photoId = :photoId AND c.userId = :userId""")
	Optional<byte[]> findOwnedThumbnail(Long photoId, Long userId);
}
