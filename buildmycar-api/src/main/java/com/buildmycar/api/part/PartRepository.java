package com.buildmycar.api.part;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface PartRepository extends JpaRepository<Part, Long>, JpaSpecificationExecutor<Part> {

	List<Part> findByUserIdIsNull();

	/** Las piezas personales más recientes. */
	List<Part> findTop100ByUserIdOrderByIdDesc(Long userId);

	/** La pieza, solo si es del catálogo o del usuario. */
	@Query("SELECT p FROM Part p WHERE p.id = :id AND (p.userId IS NULL OR p.userId = :userId)")
	Optional<Part> findVisible(Long id, Long userId);
}
