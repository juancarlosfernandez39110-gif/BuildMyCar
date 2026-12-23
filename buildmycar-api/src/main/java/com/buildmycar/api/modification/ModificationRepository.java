package com.buildmycar.api.modification;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ModificationRepository extends JpaRepository<Modification, Long> {

	List<Modification> findByProjectIdOrderById(Long projectId);

	List<Modification> findByProjectIdInOrderById(Collection<Long> projectIds);

	@Query("SELECT m FROM Modification m JOIN Project p ON p.id = m.projectId WHERE p.carId = :carId ORDER BY m.id")
	List<Modification> findByCarId(Long carId);

	/** La modificación, solo si el coche de su proyecto es del usuario. */
	@Query("""
			SELECT m FROM Modification m
			JOIN Project p ON p.id = m.projectId
			JOIN Car c ON c.id = p.carId
			WHERE m.id = :id AND c.userId = :userId""")
	Optional<Modification> findOwned(Long id, Long userId);
}
