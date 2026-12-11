package com.nequi.miapi.franchise;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BranchControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private FranchiseRepository franchises;

	@Test
	void createsBranchUnderFranchiseAndReturns201() throws Exception {
		Long franchiseId = newFranchise().getId();
		String name = "Sucursal " + UUID.randomUUID();

		this.mockMvc.perform(post("/api/franchises/{franchiseId}/branches", franchiseId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"" + name + "\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location",
						matchesPattern("/api/franchises/" + franchiseId + "/branches/\\d+")))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value(name))
				.andExpect(jsonPath("$.franchiseId").value(franchiseId));
	}

	@Test
	void rejectsBlankName() throws Exception {
		Long franchiseId = newFranchise().getId();

		this.mockMvc.perform(post("/api/franchises/{franchiseId}/branches", franchiseId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"  \"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returns404WhenFranchiseDoesNotExist() throws Exception {
		this.mockMvc.perform(post("/api/franchises/{franchiseId}/branches", 9_999_999L)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Sucursal\"}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("FRANCHISE_NOT_FOUND"));
	}

	private Franchise newFranchise() {
		return this.franchises.save(new Franchise("Franchise " + UUID.randomUUID()));
	}

}
