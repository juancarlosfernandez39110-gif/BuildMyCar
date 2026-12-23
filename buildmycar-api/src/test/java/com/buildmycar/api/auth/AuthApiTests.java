package com.buildmycar.api.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.buildmycar.api.TestcontainersConfiguration;
import com.buildmycar.api.user.User;
import com.buildmycar.api.user.UserRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthApiTests {

	private static final String PASSWORD = "contraseña-segura";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository users;

	@Autowired
	private JwtEncoder jwtEncoder;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void registerCreatesUserWithHashedPassword() throws Exception {
		String email = newEmail();

		register(email, PASSWORD)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(content().string(not(containsString("assword"))));

		User user = users.findByEmail(email).orElseThrow();
		assertThat(user.getPasswordHash()).startsWith("$2").doesNotContain(PASSWORD);
	}

	@Test
	void registerRejectsRepeatedEmailIgnoringCaseAndSpaces() throws Exception {
		String email = newEmail();
		register(email, PASSWORD).andExpect(status().isCreated());

		register("  " + email.toUpperCase() + " ", PASSWORD)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Ya existe una cuenta con ese correo"));
	}

	@ParameterizedTest
	@CsvSource({
			"'', contraseña-segura, email",
			"no-es-un-correo, contraseña-segura, email",
			"ana@example.com, '', password",
			"ana@example.com, corta, password",
			// 40 letras, pero 80 bytes: BCrypt no lo admite.
			"ana@example.com, ññññññññññññññññññññññññññññññññññññññññ, password" })
	void registerRejectsInvalidData(String email, String password, String field) throws Exception {
		register(email, password)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isNotEmpty());
	}

	@Test
	void malformedJsonIsBadRequest() throws Exception {
		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("El contenido enviado no es válido"));
	}

	@Test
	void loginFailsTheSameWayForWrongPasswordAndUnknownEmail() throws Exception {
		String email = newEmail();
		register(email, PASSWORD).andExpect(status().isCreated());

		String wrongPassword = login(email, "otra-contraseña")
				.andExpect(status().isUnauthorized())
				.andReturn().getResponse().getContentAsString();
		String unknownEmail = login(newEmail(), PASSWORD)
				.andExpect(status().isUnauthorized())
				.andReturn().getResponse().getContentAsString();

		assertThat(wrongPassword).isEqualTo(unknownEmail);
	}

	@Test
	void eachTokenOnlyGivesAccessToItsOwnUser() throws Exception {
		String ana = newEmail();
		String luis = newEmail();
		String anaToken = registerAndLogin(ana);
		String luisToken = registerAndLogin(luis);
		Long luisId = users.findByEmail(luis).orElseThrow().getId();

		me(anaToken).andExpect(status().isOk()).andExpect(jsonPath("$.email").value(ana));
		me(luisToken).andExpect(status().isOk()).andExpect(jsonPath("$.email").value(luis));
		// Un userId enviado por el cliente no cambia de usuario.
		mockMvc.perform(get("/api/users/me").param("userId", luisId.toString())
				.header("Authorization", "Bearer " + anaToken))
				.andExpect(jsonPath("$.email").value(ana));
	}

	@Test
	void protectedRoutesRequireToken() throws Exception {
		mockMvc.perform(get("/api/users/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string("WWW-Authenticate", "Bearer"))
				.andExpect(jsonPath("$.detail").value("Inicia sesión para continuar"));
		mockMvc.perform(post("/api/auth/logout")).andExpect(status().isUnauthorized());
	}

	@Test
	void rejectsExpiredAndForgedTokens() throws Exception {
		String email = newEmail();
		registerAndLogin(email);
		Long id = users.findByEmail(email).orElseThrow().getId();
		JwtEncoder otherKey = NimbusJwtEncoder.withSecretKey(new SecretKeySpec(
				"otra-clave-distinta-de-la-del-servidor".getBytes(StandardCharsets.UTF_8), "HmacSHA256")).build();
		Instant now = Instant.now();

		me(token(jwtEncoder, id, now.plus(Duration.ofHours(1)))).andExpect(status().isOk());
		me(token(jwtEncoder, id, now.minus(Duration.ofHours(1)))).andExpect(status().isUnauthorized());
		me(token(otherKey, id, now.plus(Duration.ofHours(1)))).andExpect(status().isUnauthorized());
	}

	@Test
	void logoutRevokesOnlyThatSession() throws Exception {
		String email = newEmail();
		String phone = registerAndLogin(email);
		String tablet = accessToken(login(email, PASSWORD));

		logout(phone).andExpect(status().isNoContent());

		me(phone).andExpect(status().isUnauthorized());
		logout(phone).andExpect(status().isUnauthorized());
		me(tablet).andExpect(status().isOk());
	}

	@Test
	void logoutDeletesRevokedTokensThatAlreadyExpired() throws Exception {
		String old = UUID.randomUUID().toString();
		jdbc.update("INSERT INTO revoked_tokens VALUES (?, UTC_TIMESTAMP(6) - INTERVAL 1 HOUR)", old);
		String current = UUID.randomUUID().toString();
		jdbc.update("INSERT INTO revoked_tokens VALUES (?, UTC_TIMESTAMP(6) + INTERVAL 1 HOUR)", current);

		logout(registerAndLogin(newEmail())).andExpect(status().isNoContent());

		assertThat(jdbc.queryForList("SELECT token_id FROM revoked_tokens", String.class))
				.contains(current).doesNotContain(old);
	}

	@Test
	void revokedTokenInHeaderDoesNotBlockLogin() throws Exception {
		String email = newEmail();
		String token = registerAndLogin(email);
		logout(token).andExpect(status().isNoContent());

		mockMvc.perform(post("/api/auth/login").header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON).content(credentials(email, PASSWORD)))
				.andExpect(status().isOk());
	}

	private String registerAndLogin(String email) throws Exception {
		register(email, PASSWORD).andExpect(status().isCreated());
		return accessToken(login(email, PASSWORD));
	}

	private ResultActions register(String email, String password) throws Exception {
		return mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON).content(credentials(email, password)));
	}

	private ResultActions login(String email, String password) throws Exception {
		return mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON).content(credentials(email, password)));
	}

	private ResultActions logout(String token) throws Exception {
		return mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token));
	}

	private ResultActions me(String token) throws Exception {
		return mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token));
	}

	private static String accessToken(ResultActions login) throws Exception {
		String body = login.andExpect(status().isOk())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.expiresAt").isNotEmpty())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.accessToken");
	}

	private static String token(JwtEncoder encoder, Long userId, Instant expiresAt) {
		JwtClaimsSet claims = JwtClaimsSet.builder().id(UUID.randomUUID().toString()).subject(userId.toString())
				.issuedAt(expiresAt.minus(Duration.ofHours(1))).expiresAt(expiresAt).build();
		return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
	}

	private static String credentials(String email, String password) {
		return """
				{"email": "%s", "password": "%s"}""".formatted(email, password);
	}

	private static String newEmail() {
		return "user-" + UUID.randomUUID() + "@example.com";
	}
}
