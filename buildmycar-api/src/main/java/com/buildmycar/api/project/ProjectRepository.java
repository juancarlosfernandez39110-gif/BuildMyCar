package com.buildmycar.api.project;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProjectRepository extends JpaRepository<Project, Long> {

	List<Project> findByCarIdOrderById(Long carId);

	/** Todos los del usuario, agrupados por coche. */
	@Query("""
			SELECT new com.buildmycar.api.project.ProjectOption(p.id, p.name, c.brand, c.model)
			FROM Project p JOIN Car c ON c.id = p.carId
			WHERE c.userId = :userId ORDER BY c.id, p.id""")
	List<ProjectOption> findOptions(Long userId);

	/** El proyecto, solo si su coche es del usuario. */
	@Query("""
			SELECT p FROM Project p JOIN Car c ON c.id = p.carId
			WHERE p.id = :id AND c.userId = :userId""")
	Optional<Project> findOwned(Long id, Long userId);
}
