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
import org.springframework.samples.petclinic.mapper.OwnerMapper;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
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
 * Test class for pet count endpoint in {@link OwnerRestController}
 *
 * @author TDD Test Generator
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class OwnerPetCountRestControllerTests {

    @Autowired
    private OwnerRestController ownerRestController;

    @Autowired
    private OwnerMapper ownerMapper;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(ownerRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetPetCountSuccess() throws Exception {
        // given
        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        
        List<Pet> pets = new ArrayList<>();
        
        PetType petType = new PetType();
        petType.setId(1);
        petType.setName("dog");
        
        Pet pet1 = new Pet();
        pet1.setId(1);
        pet1.setName("Rosy");
        pet1.setBirthDate(LocalDate.now());
        pet1.setType(petType);
        pets.add(pet1);
        
        Pet pet2 = new Pet();
        pet2.setId(2);
        pet2.setName("Max");
        pet2.setBirthDate(LocalDate.now());
        pet2.setType(petType);
        pets.add(pet2);
        
        owner.setPets(pets);
        
        given(this.clinicService.findOwnerById(1)).willReturn(owner);
        
        // when & then
        this.mockMvc.perform(get("/api/owners/1/pets/count")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.count").value(2));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetPetCountOwnerNotFound() throws Exception {
        // given
        given(this.clinicService.findOwnerById(99999)).willReturn(null);
        
        // when & then
        this.mockMvc.perform(get("/api/owners/99999/pets/count")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetPetCountWithNoPets() throws Exception {
        // given
        Owner owner = new Owner();
        owner.setId(3);
        owner.setFirstName("Betty");
        owner.setLastName("Davis");
        owner.setPets(new ArrayList<>());
        
        given(this.clinicService.findOwnerById(3)).willReturn(owner);
        
        // when & then
        this.mockMvc.perform(get("/api/owners/3/pets/count")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.count").value(0));
    }

}
