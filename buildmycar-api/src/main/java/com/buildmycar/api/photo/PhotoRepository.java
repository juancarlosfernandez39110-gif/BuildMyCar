package com.buildmycar.api.photo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PhotoRepository extends JpaRepository<Photo, Long> {

	/** De la más reciente a la más antigua. */
	List<Photo> findByCarIdOrderByTakenOnDescIdDesc(Long carId);

	/** De la más reciente a la más antigua. */
	List<Photo> findByProjectIdOrderByTakenOnDescIdDesc(Long projectId);

	/** La foto, solo si su coche es del usuario. */
	@Query("""
			SELECT p FROM Photo p JOIN Car c ON c.id = p.carId
			WHERE p.id = :id AND c.userId = :userId""")
	Optional<Photo> findOwned(Long id, Long userId);
}
