package com.buildmycar.api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.buildmycar.api.user.User;
import com.buildmycar.api.user.UserRepository;
import com.jayway.jsonpath.JsonPath;

/** Peticiones a la API en nombre de un usuario, compartidas por las pruebas de proyectos y modificaciones. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class ApiTestSupport {

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	private UserRepository users;

	protected Long newUser() {
		return users.save(new User("user-" + UUID.randomUUID() + "@example.com", "sin-uso")).getId();
	}

	protected Long newCar(Long userId) throws Exception {
		return create("/api/cars", userId, """
				{"brand": "SEAT", "model": "Ibiza", "year": 2004, "engine": "1.9 TDI"}""");
	}

	protected Long newProject(Long userId, Long carId, String name) throws Exception {
		return create("/api/cars/" + carId + "/projects", userId, "{\"name\": \"" + name + "\"}");
	}

	protected Long create(String url, Long userId, String body) throws Exception {
		String response = send(post(url), userId, body)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(response, "$.id")).longValue();
	}

	protected ResultActions send(MockHttpServletRequestBuilder request, Long userId, String body) throws Exception {
		return send(request.contentType(MediaType.APPLICATION_JSON).content(body), userId);
	}

	protected ResultActions send(AbstractMockHttpServletRequestBuilder<?> request, Long userId) throws Exception {
		return mockMvc.perform(request.with(jwt().jwt(token -> token.subject(userId.toString()))));
	}
}
