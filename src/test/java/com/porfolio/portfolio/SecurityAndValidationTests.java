package com.porfolio.portfolio;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAndValidationTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void usersEndpointIsClosedToAnonymousAndSimpleUsers() throws Exception {
		mvc.perform(get("/users")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/admin/paints")).andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "USER")
	void usersEndpointIsForbiddenForNonAdmin() throws Exception {
		mvc.perform(get("/users")).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void adminWritesRequireCsrfAndValidInput() throws Exception {
		String paint = "{\"name\":\"Test\",\"category\":\"Fleur\",\"price\":10,\"imageUrls\":[\"/images/a.jpg\"]}";
		mvc.perform(post("/api/admin/paints").contentType(MediaType.APPLICATION_JSON).content(paint))
				.andExpect(status().isForbidden());
		mvc.perform(post("/api/admin/paints").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(paint))
				.andExpect(status().isCreated());
		mvc.perform(post("/api/admin/paints").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"\",\"category\":\"x\",\"price\":-1,\"imageUrls\":[\"javascript:alert(1)\"]}"))
				.andExpect(status().isBadRequest());
		mvc.perform(delete("/api/admin/paints/999999").with(csrf())).andExpect(status().isNotFound());
	}

	@Test
	void registerLoginMeFlowNeverLeaksPasswordNorAcceptsRole() throws Exception {
		String register = "{\"pseudo\":\"alice\",\"email\":\"Alice@Example.com\",\"password\":\"motdepasse123\",\"role\":\"ADMIN\"}";
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.password").doesNotExist());
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register))
				.andExpect(status().isConflict());

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"alice@example.com\",\"password\":\"mauvais\"}"))
				.andExpect(status().isUnauthorized());

		MockHttpSession session = (MockHttpSession) mvc
				.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"alice@example.com\",\"password\":\"motdepasse123\"}"))
				.andExpect(status().isOk()).andReturn().getRequest().getSession(false);

		mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.pseudo").value("alice"));
		mvc.perform(get("/users").session(session)).andExpect(status().isForbidden());
	}

	@Test
	void cartRejectsInvalidQuantityAndUnknownProduct() throws Exception {
		mvc.perform(post("/api/cart/add").contentType(MediaType.APPLICATION_JSON)
				.content("{\"productId\":1,\"quantity\":-5}")).andExpect(status().isBadRequest());
		mvc.perform(post("/api/cart/add").contentType(MediaType.APPLICATION_JSON)
				.content("{\"productId\":999999,\"quantity\":1}")).andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void paintToCartFlowKeepsExactPricesAndStatusFormat() throws Exception {
		String paint = "{\"name\":\"Lune\",\"category\":\"Cosmos\",\"price\":19.99,\"quantity\":3,\"status\":\"available\",\"imageUrls\":[\"/images/a.jpg\"]}";
		String created = mvc.perform(post("/api/admin/paints").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content(paint)).andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("available"))
				.andReturn().getResponse().getContentAsString();
		long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(created).get("idPaint").asLong();

		mvc.perform(post("/api/admin/paints").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"X\",\"category\":\"c\",\"price\":1.234,\"status\":\"inconnu\"}"))
				.andExpect(status().isBadRequest());

		MockHttpSession session = new MockHttpSession();
		mvc.perform(post("/api/cart/add").session(session).contentType(MediaType.APPLICATION_JSON)
				.content("{\"productId\":" + id + ",\"quantity\":3}")).andExpect(status().isAccepted());
		mvc.perform(post("/api/cart/add").session(session).contentType(MediaType.APPLICATION_JSON)
				.content("{\"productId\":" + id + ",\"quantity\":1}")).andExpect(status().isConflict());
		mvc.perform(get("/api/cart").session(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(59.97))
				.andExpect(jsonPath("$.items[0].idPaint").value(id))
				.andExpect(jsonPath("$.items[0].imagesUrl[0].url").value("/images/a.jpg"));
		mvc.perform(get("/paints/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.price").value(19.99));
	}

	@Test
	void publicEndpointsWorkAndSearchTreatsWildcardsAsText() throws Exception {
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
		mvc.perform(get("/paints/mayLike")).andExpect(status().is2xxSuccessful());
		mvc.perform(get("/paints/query/50_off")).andExpect(status().isNoContent());
		mvc.perform(get("/paints/query/" + "a".repeat(101))).andExpect(status().isBadRequest());
		mvc.perform(get("/paints/999999")).andExpect(status().isNotFound());
		mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
	}
}
