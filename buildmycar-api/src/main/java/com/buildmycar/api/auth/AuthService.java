package com.buildmycar.api.auth;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.buildmycar.api.user.User;
import com.buildmycar.api.user.UserRepository;
import com.buildmycar.api.user.UserResponse;

@Service
public class AuthService {

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokens;
	private final String unknownUserHash;

	public AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokens) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.tokens = tokens;
		this.unknownUserHash = passwordEncoder.encode("usuario-inexistente");
	}

	public UserResponse register(RegisterRequest request) {
		if (users.existsByEmail(request.email())) {
			throw new EmailAlreadyRegisteredException();
		}
		User user = new User(request.email(), passwordEncoder.encode(request.password()));
		try {
			return UserResponse.from(users.saveAndFlush(user));
		}
		catch (DataIntegrityViolationException ex) {
			// Dos registros simultáneos con el mismo correo: la restricción única rechaza el segundo.
			throw new EmailAlreadyRegisteredException();
		}
	}

	public LoginResponse login(LoginRequest request) {
		Optional<User> user = users.findByEmail(request.email());
		// Se comprueba siempre un hash: así el tiempo de respuesta no revela si el correo existe.
		String hash = user.map(User::getPasswordHash).orElse(unknownUserHash);
		boolean passwordMatches = passwordEncoder.matches(request.password(), hash);
		if (user.isEmpty() || !passwordMatches) {
			throw new BadCredentialsException("Credenciales incorrectas");
		}
		return tokens.issue(user.get().getId());
	}
}
