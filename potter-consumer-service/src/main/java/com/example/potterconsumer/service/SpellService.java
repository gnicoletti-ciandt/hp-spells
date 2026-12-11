package com.example.potterconsumer.service;

import com.example.potterconsumer.client.PotterApiClient;
import com.example.potterconsumer.dto.SpellDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpellService {

    private final PotterApiClient potterApiClient;

    public SpellService(PotterApiClient potterApiClient) {
        this.potterApiClient = potterApiClient;
    }

    public SpellDto getSpell(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidSpellRequestException("missing required query parameter 'name'");
        }
        String trimmed = name.trim();
        return SpellSelector.pick(potterApiClient.searchSpells(trimmed), trimmed)
                .map(SpellDtoMapper::toDto)
                .orElseThrow(() -> new SpellNotFoundException(name));
    }

    /** All valid spells, de-duplicated and sorted A-Z. */
    public List<SpellDto> listSpells() {
        return SpellDtoMapper.toSortedDtos(potterApiClient.getAllSpells());
    }
}
