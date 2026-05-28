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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.mapper.OwnerMapper;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link OwnerRestController} city-based filtering endpoint
 *
 * @author TDD Test Generator
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class OwnerRestControllerByCityTests {

    @Autowired
    private OwnerRestController ownerRestController;

    @Autowired
    private OwnerMapper ownerMapper;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;

    private List<OwnerDto> madisonOwners;

    private List<OwnerDto> sunPrairieOwners;

    @BeforeEach
    void initOwners() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(ownerRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();

        madisonOwners = new ArrayList<>();
        OwnerDto owner1 = new OwnerDto();
        madisonOwners.add(owner1.id(1).firstName("George").lastName("Franklin").address("110 W. Liberty St.").city("Madison").telephone("6085551023"));
        OwnerDto owner2 = new OwnerDto();
        madisonOwners.add(owner2.id(5).firstName("Peter").lastName("McTavish").address("2387 S. Fair Way").city("Madison").telephone("6085552765"));
        OwnerDto owner3 = new OwnerDto();
        madisonOwners.add(owner3.id(8).firstName("Maria").lastName("Escobito").address("345 Maple St.").city("Madison").telephone("6085557683"));

        sunPrairieOwners = new ArrayList<>();
        OwnerDto owner4 = new OwnerDto();
        sunPrairieOwners.add(owner4.id(2).firstName("Betty").lastName("Davis").address("638 Cardinal Ave.").city("Sun Prairie").telephone("6085551749"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCitySuccess() throws Exception {
        var pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        var pageOwners = ownerMapper.toOwners(madisonOwners).stream().toList();
        given(this.clinicService.findOwnersByCity("Madison", pageRequest))
            .willReturn(new PageImpl<>(pageOwners, pageRequest, madisonOwners.size()));

        this.mockMvc.perform(get("/api/owners/bycity?city=Madison")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].firstName").value("George"))
            .andExpect(jsonPath("$.content[0].lastName").value("Franklin"))
            .andExpect(jsonPath("$.content[0].city").value("Madison"))
            .andExpect(jsonPath("$.content[1].id").value(5))
            .andExpect(jsonPath("$.content[1].firstName").value("Peter"))
            .andExpect(jsonPath("$.content[1].city").value("Madison"))
            .andExpect(jsonPath("$.content[2].id").value(8))
            .andExpect(jsonPath("$.content[2].firstName").value("Maria"))
            .andExpect(jsonPath("$.content[2].city").value("Madison"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(20))
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityWithPaginationParams() throws Exception {
        var pageRequest = PageRequest.of(1, 5, Sort.by("id"));
        var pageOwners = ownerMapper.toOwners(madisonOwners.subList(0, 2)).stream().toList();
        given(this.clinicService.findOwnersByCity("Madison", pageRequest))
            .willReturn(new PageImpl<>(pageOwners, pageRequest, 7));

        this.mockMvc.perform(get("/api/owners/bycity?city=Madison&page=1&size=5")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].city").value("Madison"))
            .andExpect(jsonPath("$.content[1].id").value(5))
            .andExpect(jsonPath("$.content[1].city").value("Madison"))
            .andExpect(jsonPath("$.page").value(1))
            .andExpect(jsonPath("$.size").value(5))
            .andExpect(jsonPath("$.totalElements").value(7))
            .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityNotFound() throws Exception {
        var pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        List<Owner> emptyList = new ArrayList<>();
        given(this.clinicService.findOwnersByCity("NonexistentCity", pageRequest))
            .willReturn(new PageImpl<>(emptyList, pageRequest, 0));

        this.mockMvc.perform(get("/api/owners/bycity?city=NonexistentCity")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content").isEmpty())
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(20))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityMissingCityParam() throws Exception {
        this.mockMvc.perform(get("/api/owners/bycity")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityCaseInsensitive() throws Exception {
        var pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        var pageOwners = ownerMapper.toOwners(madisonOwners).stream().toList();
        given(this.clinicService.findOwnersByCity("MADISON", pageRequest))
            .willReturn(new PageImpl<>(pageOwners, pageRequest, madisonOwners.size()));

        this.mockMvc.perform(get("/api/owners/bycity?city=MADISON")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].city").value("Madison"))
            .andExpect(jsonPath("$.content[1].id").value(5))
            .andExpect(jsonPath("$.content[1].city").value("Madison"))
            .andExpect(jsonPath("$.content[2].id").value(8))
            .andExpect(jsonPath("$.content[2].city").value("Madison"))
            .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityWithDefaultPagination() throws Exception {
        var pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        var pageOwners = ownerMapper.toOwners(sunPrairieOwners).stream().toList();
        given(this.clinicService.findOwnersByCity("Sun Prairie", pageRequest))
            .willReturn(new PageImpl<>(pageOwners, pageRequest, sunPrairieOwners.size()));

        this.mockMvc.perform(get("/api/owners/bycity?city=Sun Prairie")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content[0].id").value(2))
            .andExpect(jsonPath("$.content[0].firstName").value("Betty"))
            .andExpect(jsonPath("$.content[0].city").value("Sun Prairie"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(20))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityWithBlankCityParam() throws Exception {
        this.mockMvc.perform(get("/api/owners/bycity?city=")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityWithWhitespaceCityParam() throws Exception {
        this.mockMvc.perform(get("/api/owners/bycity?city=   ")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersByCityUnauthorized() throws Exception {
        this.mockMvc.perform(get("/api/owners/bycity?city=Madison")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void testGetOwnersByCityForbiddenForWrongRole() throws Exception {
        this.mockMvc.perform(get("/api/owners/bycity?city=Madison")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden());
    }

}
