package com.buildmycar.api.power;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PowerGainRepository extends JpaRepository<PowerGain, Long> {

	List<PowerGain> findByCarIdOrderByMeasuredOnDescIdDesc(Long carId);

	/** La mejora, solo si el coche es del usuario. */
	@Query("""
			SELECT g FROM PowerGain g JOIN Car c ON c.id = g.carId
			WHERE g.id = :id AND c.userId = :userId""")
	Optional<PowerGain> findOwned(Long id, Long userId);
}
