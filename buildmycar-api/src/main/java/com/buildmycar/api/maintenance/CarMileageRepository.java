package com.buildmycar.api.maintenance;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CarMileageRepository extends JpaRepository<CarMileage, Long> {
}
