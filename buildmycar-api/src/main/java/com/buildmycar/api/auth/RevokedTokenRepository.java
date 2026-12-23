package com.buildmycar.api.auth;

import java.time.Instant;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface RevokedTokenRepository extends Repository<RevokedToken, String> {

	boolean existsByTokenId(String tokenId);

	/** IGNORE: cerrar dos veces la misma sesión a la vez no debe dar error. */
	@Modifying
	@Query(value = "INSERT IGNORE INTO revoked_tokens (token_id, expires_at) VALUES (:tokenId, :expiresAt)",
			nativeQuery = true)
	void revoke(String tokenId, Instant expiresAt);

	@Modifying
	@Query("DELETE FROM RevokedToken t WHERE t.expiresAt < :limit")
	void deleteExpiredBefore(Instant limit);
}
