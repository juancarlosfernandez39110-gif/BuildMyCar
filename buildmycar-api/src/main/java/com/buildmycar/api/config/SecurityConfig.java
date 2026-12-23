package com.buildmycar.api.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

	/** Rutas públicas. No leen el token, así que un token caducado no impide volver a iniciar sesión. */
	@Bean
	@Order(1)
	SecurityFilterChain publicEndpoints(HttpSecurity http) throws Exception {
		return stateless(http)
				.securityMatchers(matchers -> matchers
						.requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login")
						// Builds abiertos con su código QR, sin cuenta: ver documentation/social.md.
						.requestMatchers(HttpMethod.GET, "/actuator/health", "/api/public/builds/**"))
				.authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
				.build();
	}

	/** Todo lo demás exige un token válido. */
	@Bean
	@Order(2)
	SecurityFilterChain protectedEndpoints(HttpSecurity http, AuthenticationEntryPoint entryPoint) throws Exception {
		return stateless(http)
				.authorizeHttpRequests(requests -> requests.anyRequest().authenticated())
				.exceptionHandling(errors -> errors.authenticationEntryPoint(entryPoint))
				.oauth2ResourceServer(server -> server
						.authenticationEntryPoint(entryPoint)
						.jwt(Customizer.withDefaults()))
				.build();
	}

	/** Envía los fallos de autenticación al mismo gestor de errores que el resto de la API. */
	@Bean
	AuthenticationEntryPoint authenticationEntryPoint(
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
		return (request, response, ex) -> resolver.resolveException(request, response, null, ex);
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/** Sin cookies ni sesión en el servidor: la autenticación va en la cabecera, por eso no hace falta CSRF. */
	private static HttpSecurity stateless(HttpSecurity http) throws Exception {
		return http
				.csrf(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
	}
}
