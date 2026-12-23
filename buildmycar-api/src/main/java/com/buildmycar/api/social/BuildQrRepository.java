package com.buildmycar.api.social;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

interface BuildQrRepository extends JpaRepository<BuildQr, Long> {

	Optional<BuildQr> findByCode(String code);
}
