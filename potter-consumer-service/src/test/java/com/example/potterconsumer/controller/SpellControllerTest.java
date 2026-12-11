package com.example.potterconsumer.controller;

import com.example.potterconsumer.client.PotterApiException;
import com.example.potterconsumer.dto.SpellDto;
import com.example.potterconsumer.service.InvalidSpellRequestException;
import com.example.potterconsumer.service.SpellNotFoundException;
import com.example.potterconsumer.service.SpellService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SpellController.class)
class SpellControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SpellService service;

    @Test
    void returnsSpell() throws Exception {
        when(service.getSpell("Lumos")).thenReturn(new SpellDto("Lumos", "Light"));
        mvc.perform(get("/api/spell").param("name", "Lumos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lumos"));
    }

    @Test
    void mapsErrorsToStatusCodes() throws Exception {
        when(service.getSpell("")).thenThrow(new InvalidSpellRequestException("missing required query parameter 'name'"));
        when(service.getSpell("xyz")).thenThrow(new SpellNotFoundException("xyz"));
        when(service.getSpell("boom")).thenThrow(new PotterApiException("down"));

        mvc.perform(get("/api/spell").param("name", "")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/spell").param("name", "xyz")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("no spell found for name 'xyz'"));
        mvc.perform(get("/api/spell").param("name", "boom")).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("upstream potterapi error: down"));
    }

    @Test
    void rejectsNonGet() throws Exception {
        mvc.perform(post("/api/spells")).andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("method not allowed"));
    }
}
