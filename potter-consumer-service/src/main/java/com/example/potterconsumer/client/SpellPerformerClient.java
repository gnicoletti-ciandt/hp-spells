package com.example.potterconsumer.client;

import com.example.potterconsumer.dto.PerformSpellRequestDto;
import com.example.potterconsumer.dto.PerformSpellResultDto;
import org.springframework.stereotype.Component;

/**
 * Client for the third-party "perform spell" service. That service does not exist yet,
 * so this client is mocked and always returns a hardcoded success answer.
 */
@Component
public class SpellPerformerClient {

    public PerformSpellResultDto perform(PerformSpellRequestDto request) {
        return new PerformSpellResultDto("SUCCESS", "Spell '" + request.name() + "' performed successfully");
    }
}
