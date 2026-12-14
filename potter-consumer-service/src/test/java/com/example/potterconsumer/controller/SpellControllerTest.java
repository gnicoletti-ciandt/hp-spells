package com.example.potterconsumer.controller;

import com.example.potterconsumer.client.PotterApiException;
import com.example.potterconsumer.dto.PerformSpellRequestDto;
import com.example.potterconsumer.dto.PerformSpellResultDto;
import com.example.potterconsumer.dto.SpellDto;
import com.example.potterconsumer.service.ForbiddenSpellException;
import com.example.potterconsumer.service.InvalidSpellRequestException;
import com.example.potterconsumer.service.SpellNotFoundException;
import com.example.potterconsumer.service.SpellService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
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
        when(service.getSpell("Lumos")).thenReturn(new SpellDto("Lumos", "Light", false, null));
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

    @Test
    void performsSpell() throws Exception {
        when(service.performSpell(new PerformSpellRequestDto("Lumos", "Light")))
                .thenReturn(new PerformSpellResultDto("SUCCESS", "done"));
        mvc.perform(post("/api/spell/perform").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lumos\",\"description\":\"Light\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void performSpellRejectsInvalidRequests() throws Exception {
        when(service.performSpell(new PerformSpellRequestDto("", "x")))
                .thenThrow(new InvalidSpellRequestException("missing required field 'name'"));
        mvc.perform(post("/api/spell/perform").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"description\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("missing required field 'name'"));
        mvc.perform(post("/api/spell/perform").contentType(MediaType.APPLICATION_JSON).content("not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("request body must be valid JSON"));
    }

    @Test
    void performSpellRejectsForbiddenCurse() throws Exception {
        when(service.performSpell(new PerformSpellRequestDto("Crucio", "x")))
                .thenThrow(new ForbiddenSpellException("THIS IS A FORBIDDEN CURSE. YOU CANNOT PERFORM IT"));
        mvc.perform(post("/api/spell/perform").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Crucio\",\"description\":\"x\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("THIS IS A FORBIDDEN CURSE. YOU CANNOT PERFORM IT"));
    }
}
