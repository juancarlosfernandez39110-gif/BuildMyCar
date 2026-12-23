package com.buildmycar.api.social;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.buildmycar.api.user.UserRepository;

/** Los moderadores son las cuentas cuyo correo está en la configuración del servidor. */
@Component
public class Moderators {

	private final Set<String> emails;
	private final UserRepository users;

	Moderators(@Value("${app.moderation.emails:}") List<String> emails, UserRepository users) {
		this.emails = emails.stream()
				.map(email -> email.strip().toLowerCase(Locale.ROOT))
				.filter(email -> !email.isEmpty())
				.collect(Collectors.toUnmodifiableSet());
		this.users = users;
	}

	/** Con null, quien pregunta no ha iniciado sesión. */
	boolean includes(Long userId) {
		return userId != null && !emails.isEmpty() && users.findById(userId).filter(user -> emails.contains(user.getEmail())).isPresent();
	}

	void require(Long userId) {
		if (!includes(userId)) {
			throw SocialRuleException.moderatorsOnly();
		}
	}
}
