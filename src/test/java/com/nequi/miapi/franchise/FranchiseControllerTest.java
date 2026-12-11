package com.nequi.miapi.franchise;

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
class FranchiseControllerTest {

	@Autowired
	private MockMvc mockMvc;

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

}
