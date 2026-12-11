package com.nequi.miapi.franchise;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FranchiseControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private FranchiseRepository franchises;

	@Test
	void createsFranchiseAndReturns201() throws Exception {
		this.mockMvc.perform(post("/api/franchises")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Nequi\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", matchesPattern("/api/franchises/\\d+")))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value("Nequi"));
	}

	@Test
	void rejectsBlankName() throws Exception {
		this.mockMvc.perform(post("/api/franchises")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"  \"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsDuplicateName() throws Exception {
		String body = "{\"name\":\"Duplicate\"}";
		this.mockMvc.perform(post("/api/franchises").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated());
		this.mockMvc.perform(post("/api/franchises").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isConflict());
	}

	@Test
	void renamesFranchiseAndReturns200() throws Exception {
		Franchise franchise = this.franchises.save(new Franchise("Old " + UUID.randomUUID()));
		String newName = "New " + UUID.randomUUID();

		this.mockMvc.perform(patch("/api/franchises/{franchiseId}", franchise.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"" + newName + "\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(franchise.getId()))
				.andExpect(jsonPath("$.name").value(newName));

		assertEquals(newName, this.franchises.findById(franchise.getId()).orElseThrow().getName());
	}

	@Test
	void rejectsRenameToBlankName() throws Exception {
		Franchise franchise = this.franchises.save(new Franchise("Franchise " + UUID.randomUUID()));

		this.mockMvc.perform(patch("/api/franchises/{franchiseId}", franchise.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"  \"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returns404WhenRenamingMissingFranchise() throws Exception {
		this.mockMvc.perform(patch("/api/franchises/{franchiseId}", 9_999_999L)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Nuevo\"}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("FRANCHISE_NOT_FOUND"));
	}

	@Test
	void rejectsRenameToExistingName() throws Exception {
		Franchise taken = this.franchises.save(new Franchise("Taken " + UUID.randomUUID()));
		Franchise franchise = this.franchises.save(new Franchise("Other " + UUID.randomUUID()));

		this.mockMvc.perform(patch("/api/franchises/{franchiseId}", franchise.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"" + taken.getName() + "\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("FRANCHISE_DUPLICATE_NAME"));
	}

}
