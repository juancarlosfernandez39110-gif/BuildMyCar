package com.buildmycar.api.maintenance;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {

	/** Del más reciente al más antiguo. */
	List<MaintenanceRecord> findByCarIdOrderByDoneOnDescIdDesc(Long carId);

	/** El mantenimiento, solo si su coche es del usuario. */
	@Query("""
			SELECT r FROM MaintenanceRecord r JOIN Car c ON c.id = r.carId
			WHERE r.id = :id AND c.userId = :userId""")
	Optional<MaintenanceRecord> findOwned(Long id, Long userId);
}
