package com.buildmycar.api.auth;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.config.JwtProperties;

@Service
public class TokenService {

	/** Mayor que el margen de reloj con el que se acepta un token recién caducado. */
	private static final Duration CLEANUP_MARGIN = Duration.ofMinutes(5);

	private final JwtEncoder encoder;
	private final JwtProperties properties;
	private final RevokedTokenRepository revokedTokens;

	public TokenService(JwtEncoder encoder, JwtProperties properties, RevokedTokenRepository revokedTokens) {
		this.encoder = encoder;
		this.properties = properties;
		this.revokedTokens = revokedTokens;
	}

	public LoginResponse issue(Long userId) {
		Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.id(UUID.randomUUID().toString())
				.subject(userId.toString())
				.issuedAt(now)
				.expiresAt(now.plus(properties.expiration()))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		Jwt jwt = encoder.encode(JwtEncoderParameters.from(header, claims));
		return new LoginResponse(jwt.getTokenValue(), "Bearer", jwt.getExpiresAt());
	}

	/** Anula solo este token: las sesiones en otros dispositivos siguen abiertas. */
	@Transactional
	public void revoke(Jwt jwt) {
		revokedTokens.deleteExpiredBefore(Instant.now().minus(CLEANUP_MARGIN));
		revokedTokens.revoke(jwt.getId(), jwt.getExpiresAt());
	}
}
