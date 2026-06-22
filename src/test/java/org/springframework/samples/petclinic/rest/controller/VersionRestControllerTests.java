/*
 * Copyright 2016-2017 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link VersionRestController}
 *
 * @author Test Engineer
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class VersionRestControllerTests {

	@Autowired
	private VersionRestController versionRestController;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		this.mockMvc = MockMvcBuilders.standaloneSetup(versionRestController)
			.setControllerAdvice(new ExceptionControllerAdvice())
			.build();
	}

	@Test
	void testGetVersionReturnsOkStatus() throws Exception {
		this.mockMvc.perform(get("/api/version")
			.accept(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isOk());
	}

	@Test
	void testGetVersionReturnsJsonContentType() throws Exception {
		this.mockMvc.perform(get("/api/version")
			.accept(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(content().contentType("application/json"));
	}

	@Test
	void testGetVersionReturnsCorrectVersion() throws Exception {
		this.mockMvc.perform(get("/api/version")
			.accept(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isOk())
			.andExpect(content().contentType("application/json"))
			.andExpect(jsonPath("$.version").value("1.0.0"));
	}

	@Test
	void testGetVersionIsPublicEndpoint() throws Exception {
		// Test that endpoint is accessible without @PreAuthorize (anonymous access)
		this.mockMvc.perform(get("/api/version")
			.accept(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.version").value("1.0.0"));
	}

	@Test
	void testGetVersionResponseHasVersionField() throws Exception {
		// Test that response has the required 'version' field
		this.mockMvc.perform(get("/api/version")
			.accept(MediaType.APPLICATION_JSON_VALUE))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.version").exists());
	}
}
