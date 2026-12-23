package com.buildmycar.api.social;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

interface ProfileRepository extends JpaRepository<Profile, Long> {

	Optional<Profile> findByUsername(String username);

	boolean existsByUsernameAndUserIdNot(String username, Long userId);
}
