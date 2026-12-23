package com.buildmycar.api.maintenance;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MaintenanceReminderRepository extends JpaRepository<MaintenanceReminder, Long> {

	List<MaintenanceReminder> findByCarId(Long carId);

	@Query("SELECT r FROM MaintenanceReminder r JOIN Car c ON c.id = r.carId WHERE c.userId = :userId")
	List<MaintenanceReminder> findByUserId(Long userId);

	/** El aviso, solo si su coche es del usuario. */
	@Query("""
			SELECT r FROM MaintenanceReminder r JOIN Car c ON c.id = r.carId
			WHERE r.id = :id AND c.userId = :userId""")
	Optional<MaintenanceReminder> findOwned(Long id, Long userId);
}
