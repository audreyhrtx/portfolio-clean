package com.porfolio.portfolio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

// Contexte et base H2 dédiés : le quota bas ne doit pas affecter les autres tests
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = { "app.rate-limit.auth-per-minute=3", "spring.datasource.url=jdbc:h2:mem:ratelimitdb" })
class AuthRateLimitTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void loginIsThrottledAfterTooManyAttempts() throws Exception {
		String body = "{\"email\":\"x@example.com\",\"password\":\"mauvais\"}";
		for (int i = 0; i < 3; i++) {
			mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
					.andExpect(status().isUnauthorized());
		}
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isTooManyRequests());
	}
}
