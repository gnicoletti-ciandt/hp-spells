package com.example.potterconsumer.service;

import com.example.potterconsumer.client.SpellPerformerClient;
import com.example.potterconsumer.dto.PerformSpellRequestDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpellPerformerClientTest {

    @Test
    void mockedClientAlwaysSucceeds() {
        var result = new SpellPerformerClient().perform(new PerformSpellRequestDto("Lumos", "Light"));
        assertEquals("SUCCESS", result.status());
        assertEquals("Spell 'Lumos' performed successfully", result.message());
    }
}
