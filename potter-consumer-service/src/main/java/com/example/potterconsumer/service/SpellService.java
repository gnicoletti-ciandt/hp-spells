package com.example.potterconsumer.service;

import com.example.potterconsumer.client.PotterApiClient;
import com.example.potterconsumer.client.SpellPerformerClient;
import com.example.potterconsumer.dto.PerformSpellRequestDto;
import com.example.potterconsumer.dto.PerformSpellResultDto;
import com.example.potterconsumer.dto.SpellDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpellService {

    private final PotterApiClient potterApiClient;

    private final SpellPerformerClient spellPerformerClient;

    public SpellService(PotterApiClient potterApiClient, SpellPerformerClient spellPerformerClient) {
        this.potterApiClient = potterApiClient;
        this.spellPerformerClient = spellPerformerClient;
    }

    public PerformSpellResultDto performSpell(PerformSpellRequestDto request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new InvalidSpellRequestException("missing required field 'name'");
        }
        if (ForbiddenCurses.isForbidden(request.name())) {
            throw new ForbiddenSpellException(ForbiddenCurses.WARNING);
        }
        String description = request.description() == null ? "" : request.description().trim();
        return spellPerformerClient.perform(new PerformSpellRequestDto(request.name().trim(), description));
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
